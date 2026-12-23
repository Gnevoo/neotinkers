import java.nio.file.*; import java.util.*; import java.util.zip.*; import org.objectweb.asm.*;
/** Method-level reachability from root jars; reports members missing from vanilla Minecraft. args: tweaker minecraft.jar neoforge.jars mod.jars library.jars (each list separated by ;) */
public class LinkCheck {
  static class C { String name, sup; String[] itf; int acc; Set<String> m = new HashSet<>(), f = new HashSet<>(); Map<String, List<String>> refs = new HashMap<>(); char origin; List<String> extra = new ArrayList<>(); }
  static Map<String, C> cs = new HashMap<>();
  /** Supertypes whose class was not given: members inherited from them show up as missing, never as found. */
  static Set<String> unresolved = new TreeSet<>();
  /** Whether the last lookup crossed an unresolved supertype. */
  static boolean incomplete;
  static void load(String jar, char origin, boolean code) throws Exception {
    try (ZipFile z = new ZipFile(jar)) { for (var e : Collections.list(z.entries())) { if (!e.getName().endsWith(".class") || e.getName().startsWith("META-INF")) continue;
      C c = new C(); c.origin = origin;
      new ClassReader(z.getInputStream(e).readAllBytes()).accept(new ClassVisitor(Opcodes.ASM9) {
        public void visit(int v, int a, String n, String s, String su, String[] i) { c.name = n; c.sup = su; c.itf = i == null ? new String[0] : i; c.acc = a; }
        public FieldVisitor visitField(int a, String n, String d, String s, Object v) { c.f.add(n + ":" + d); return null; }
        public MethodVisitor visitMethod(int a, String n, String d, String s, String[] x) { c.m.add(n + d); if (!code) return null; List<String> r = new ArrayList<>(); c.refs.put(n + d, r);
          return new MethodVisitor(Opcodes.ASM9) {
            public void visitMethodInsn(int op, String o, String n, String d, boolean i) { r.add((op == Opcodes.INVOKESTATIC ? "S" : n.equals("<init>") ? "N" : "V") + " " + o + " " + n + d); }
            public void visitFieldInsn(int op, String o, String n, String d) { r.add("F " + o + " " + n + ":" + d); }
            public void visitTypeInsn(int op, String t) { r.add("T " + t + " "); }
            public void visitInvokeDynamicInsn(String n, String d, Handle b, Object... as) { for (Object x : as) if (x instanceof Handle h) { int t = h.getTag(); r.add((t <= 4 ? "F " : t == 6 ? "S " : t == 8 ? "N " : "V ") + h.getOwner() + " " + h.getName() + (t <= 4 ? ":" : "") + h.getDesc()); } }
          }; }
      }, ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG); cs.putIfAbsent(c.name, c); } } }
  static boolean jdk(String n) { return n.startsWith("java/") || n.startsWith("javax/"); }
  /** owner class, or "?" if unknown hierarchy, or null if missing */
  static String find(String o, String mem, boolean field, Set<String> seen) {
    if (o == null || !seen.add(o)) return null; C c = cs.get(o); if (c == null) { if (jdk(o)) return jfind(o, mem, field); unresolved.add(o); incomplete = true; return null; }
    if ((field ? c.f : c.m).contains(mem)) return o; if (mem.startsWith("<init>")) return null;
    String r = find(c.sup, mem, field, seen); if (r != null) return r;
    for (String i : c.itf) if ((r = find(i, mem, field, seen)) != null) return r; for (String i : c.extra) if ((r = find(i, mem, field, seen)) != null) return r; return null; }
  static String jfind(String o, String mem, boolean f) { try { Class<?> k = Class.forName(o.replace('/', '.'), false, null); for (Class<?> x = k; x != null; x = x.getSuperclass()) { if (f) { for (var y : x.getDeclaredFields()) if (mem.startsWith(y.getName() + ":")) return o; } else for (var y : x.getDeclaredMethods()) if (mem.equals(y.getName() + Type.getMethodDescriptor(y))) return o; } if (!f) for (var y : k.getMethods()) if (mem.startsWith(y.getName() + "(")) return o; if (mem.startsWith("<init>")) return o; } catch (Throwable t) { return "?"; } return null; }
  public static void main(String[] a) throws Exception {
    load(a[1], 'M', false); if (a.length > 4) for (String j : a[4].split(";")) load(j, 'L', false); for (String j : a[2].split(";")) load(j, 'N', true); for (String j : a[3].split(";")) load(j, 'R', true);
    for (String l : Files.readAllLines(Path.of(a[0]))) if (l.startsWith("inject-interface")) { var p = l.split(" "); C c = cs.get(p[1]); if (c != null) c.extra.add(p[2].split("<")[0]); }
    Deque<String> q = new ArrayDeque<>(); Map<String, String> why = new HashMap<>();
    for (C c : cs.values()) if (c.origin == 'R') { if (isData(c)) continue; for (String m : c.refs.keySet()) if (!m.startsWith("gatherData(")) { q.add(c.name + " " + m); why.put(c.name + " " + m, ""); } }
    // api interfaces injected in vanilla are always live
    Map<String, Set<String>> miss = new TreeMap<>(), unsure = new TreeMap<>(); Set<String> nfClasses = new TreeSet<>(); Set<String> unk = new TreeSet<>();
    while (!q.isEmpty()) { String k = q.poll(); int sp = k.indexOf(' '); C c = cs.get(k.substring(0, sp)); if (c.origin == 'N') nfClasses.add(c.name);
      var rs = c.refs.get(k.substring(sp + 1)); if (rs == null) continue;
      for (String r : rs) { var p = r.split(" ", 3); String o = p[1]; if (o.startsWith("[")) continue; C oc = cs.get(o);
        if (oc == null) { if (!jdk(o) && (o.startsWith("net/minecraft") || o.startsWith("com/mojang/blaze") || o.startsWith("net/neoforged"))) unk.add(o + "   <- " + k); continue; }
        if (oc.origin == 'N' && oc.refs.containsKey("<clinit>()V")) push(q, why, o + " <clinit>()V", k);
        if (p[0].equals("T")) continue;
        incomplete = false; String t = find(o, p[2], p[0].equals("F"), new HashSet<>());
        if (t == null) { String root = o; (incomplete ? unsure : miss).computeIfAbsent(p[0] + " " + o + "." + p[2], x -> new TreeSet<>()).add(c.name + (c.origin == 'N' ? " [NF]" : "")); }
        else if (!t.equals("?") && cs.containsKey(t) && cs.get(t).origin == 'N' && !p[0].equals("F")) { push(q, why, t + " " + p[2], k); } } }
    System.out.println("## missing " + miss.size() + "  not checked (optional libraries) " + unsure.size() + "  neoforge classes reached " + nfClasses.size() + "  unknown classes " + unk.size() + "  unresolved supertypes " + unresolved);
    for (var e : miss.entrySet()) { var v = e.getValue(); boolean onlyNF = v.stream().allMatch(x -> x.endsWith("[NF]")); System.out.println((onlyNF ? "nf " : "TC ") + e.getKey() + "  <" + v.size() + "> " + v.iterator().next()); }
    for (var e : unsure.entrySet()) System.out.println("?? " + e.getKey() + "  <" + e.getValue().size() + "> " + e.getValue().iterator().next());
    Files.write(Path.of("nfclasses.txt"), nfClasses); Files.write(Path.of("unknown.txt"), unk); }
  static void push(Deque<String> q, Map<String, String> w, String k, String from) { if (w.putIfAbsent(k, from) == null) q.add(k); }
  static boolean isData(C c) { for (C x = c; x != null; x = cs.get(x.sup == null ? "" : x.sup)) { if (x.name.startsWith("net/minecraft/data/") ) return true; for (String i : x.itf) if (i.equals("net/minecraft/data/DataProvider")) return true; } int d = c.name.indexOf('$'); if (d > 0) { C o = cs.get(c.name.substring(0, d)); if (o != null && o != c) return isData(o); } return c.name.contains("/data/") && c.name.contains("Provider") || c.name.contains("/datagen/"); }
}

"""Convert NeoForge access transformers + injected-interfaces.json to a Fabric class tweaker.
usage: at2ct.py <mojmap minecraft jar> <out.classtweaker> [--inject injected-interfaces.json] <at.cfg>...
"""
import sys, re, json, zipfile, struct
def members(b):
    """name -> (access, super, fields{name:(desc,acc)}, methods{(name,desc):acc})"""
    n = struct.unpack('>H', b[8:10])[0]; i = 10; cp = [None]*n; k = 1
    while k < n:
        t = b[i]
        if t == 1:
            l = struct.unpack('>H', b[i+1:i+3])[0]; cp[k] = b[i+3:i+3+l].decode('utf-8', 'replace'); i += 3+l
        elif t in (3, 4, 9, 10, 11, 12, 17, 18): i += 5
        elif t in (5, 6): i += 9; k += 1
        elif t in (7, 8, 16, 19, 20): cp[k] = struct.unpack('>H', b[i+1:i+3])[0]; i += 3
        elif t == 15: i += 4
        else: raise ValueError(t)
        k += 1
    u = lambda: None
    acc, this, sup, ni = struct.unpack('>HHHH', b[i:i+8]); i += 8 + 2*ni
    out = []
    for _ in range(2):
        c = struct.unpack('>H', b[i:i+2])[0]; i += 2; d = []
        for _ in range(c):
            a, nm, ds, na = struct.unpack('>HHHH', b[i:i+8]); i += 8
            for _ in range(na): i += 6 + struct.unpack('>I', b[i+2:i+6])[0]
            d.append((cp[nm], cp[ds], a))
        out.append(d)
    return acc, {n: (d, a) for n, d, a in out[0]}, {(n, d): a for n, d, a in out[1]}
jar, outp, rest = sys.argv[1], sys.argv[2], sys.argv[3:]
inj = None
if '--inject' in rest:
    i = rest.index('--inject'); inj = rest[i+1]; del rest[i:i+2]
z = zipfile.ZipFile(jar); names = set(z.namelist()); cache = {}
def cls(c):
    if c not in cache: cache[c] = members(z.read(c+'.class')) if c+'.class' in names else None
    return cache[c]
lines, miss = set(), []
FINAL, PRIV, STATIC = 0x10, 2, 8
def method(o, n, d, a, mod, prot):
    lines.add(f'accessible method {o} {n} {d}')
    if n != '<init>' and not a & STATIC and (prot or '-f' in mod or not a & PRIV or True): lines.add(f'extendable method {o} {n} {d}')
def field(o, n, d, a, mod):
    lines.add(f'accessible field {o} {n} {d}')
    if '-f' in mod and a & FINAL: lines.add(f'mutable field {o} {n} {d}')
for f in rest:
    for raw in open(f, encoding='utf-8'):
        l = raw.split('#')[0].split()
        if not l: continue
        mod, o = l[0], l[1].replace('.', '/'); m = ''.join(l[2:])
        c = cls(o)
        if c is None: miss.append(raw.strip()); continue
        if not m:
            lines.add(f'accessible class {o}')
            if '-f' in mod: lines.add(f'extendable class {o}')
        elif m == '*': [field(o, n, d, a, mod) for n, (d, a) in c[1].items()]
        elif m == '*()': [method(o, n, d, a, mod, 0) for (n, d), a in c[2].items() if n != '<clinit>']
        elif '(' in m:
            n, d = m.split('(', 1); d = '('+d
            if (n, d) in c[2]: method(o, n, d, c[2][(n, d)], mod, mod.startswith('protected'))
            else: miss.append(raw.strip())
        elif m in c[1]: field(o, m, *c[1][m], mod)
        else: miss.append(raw.strip())
def generic(o, s):
    base, g = s.split('<', 1); g = g[:-1]
    if g == 'T': return f'{base}<TT;>'
    return {'Object': f'{base}<Ljava/lang/Object;>', 'ResourceKey<?>': f'{base}<L{o}<*>;>'}[g]
if inj:
    for o, l in json.load(open(inj)).items():
        if cls(o) is None: miss.append('inject '+o); continue
        for s in (l if isinstance(l, list) else [l]): lines.add(f'inject-interface {o} {generic(o, s) if "<" in s else s}')
open(outp, 'w', newline='\n').write('classTweaker v1 named\n' + '\n'.join(sorted(lines)) + '\n')
print(len(lines), 'lines;', len(miss), 'not found'); print('\n'.join(miss[:25]))

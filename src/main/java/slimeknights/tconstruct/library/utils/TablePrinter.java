package slimeknights.tconstruct.library.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

/**
 * Builds a plain text table with aligned columns, for command output and logs.
 * @param <T>  Row type
 */
public class TablePrinter<T> {
  /** Columns of the table, in print order */
  private final List<Column<T>> columns = new ArrayList<>();
  /** Rows to print */
  private final List<T> rows = new ArrayList<>();

  /**
   * Adds a column to the table. Columns print in the order they are added.
   * @param name    Column header
   * @param getter  Gets the text of the column for a row
   */
  public void header(String name, Function<T,String> getter) {
    columns.add(new Column<>(name, getter));
  }

  /**
   * Adds a row to the table
   * @param row  Row to add
   */
  public void add(T row) {
    rows.add(row);
  }

  /**
   * Adds several rows to the table
   * @param rows  Rows to add
   */
  public void add(Collection<T> rows) {
    this.rows.addAll(rows);
  }

  /** Builds the formatted table into the given builder, one line per header or row */
  public void build(StringBuilder builder) {
    if (columns.isEmpty()) {
      return;
    }
    int count = columns.size();
    int[] widths = new int[count];
    for (int i = 0; i < count; i++) {
      widths[i] = columns.get(i).name().length();
    }
    // format every row once so each cell is computed only once
    List<String[]> formatted = new ArrayList<>(rows.size());
    for (T row : rows) {
      String[] cells = new String[count];
      for (int i = 0; i < count; i++) {
        cells[i] = columns.get(i).getter().apply(row);
        widths[i] = Math.max(widths[i], cells[i].length());
      }
      formatted.add(cells);
    }
    // header and its underline
    String[] header = new String[count];
    StringBuilder underline = new StringBuilder();
    for (int i = 0; i < count; i++) {
      header[i] = columns.get(i).name();
      if (i > 0) {
        underline.append("-+-");
      }
      underline.append("-".repeat(widths[i]));
    }
    appendRow(builder, header, widths);
    builder.append(underline).append(System.lineSeparator());
    for (String[] cells : formatted) {
      appendRow(builder, cells, widths);
    }
  }

  /** Appends one padded row followed by a line separator */
  private static void appendRow(StringBuilder builder, String[] cells, int[] widths) {
    for (int i = 0; i < cells.length; i++) {
      if (i > 0) {
        builder.append(" | ");
      }
      builder.append(cells[i]);
      int padding = widths[i] - cells[i].length();
      if (padding > 0) {
        builder.append(" ".repeat(padding));
      }
    }
    builder.append(System.lineSeparator());
  }

  /** A single table column */
  private record Column<T>(String name, Function<T,String> getter) {}
}

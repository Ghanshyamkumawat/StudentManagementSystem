package util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Utility for printing formatted console tables.
 * Demonstrates: utility class design, String.format.
 */
public class TablePrinter {

    public static void printLine(int width) {
        System.out.println("-".repeat(width));
    }

    public static void printHeader(String title, int width) {
        printLine(width);
        System.out.println(center(title, width));
        printLine(width);
    }

    public static void printMapList(List<Map<String, Object>> data) {
        if (data == null || data.isEmpty()) {
            System.out.println("  (no records found)");
            return;
        }
        List<String> keys = new ArrayList<>(data.get(0).keySet());
        int[] widths = new int[keys.size()];
        for (int i = 0; i < keys.size(); i++) widths[i] = keys.get(i).length();
        for (Map<String, Object> row : data)
            for (int i = 0; i < keys.size(); i++) {
                String val = String.valueOf(row.get(keys.get(i)));
                widths[i] = Math.max(widths[i], val.length());
            }
        String fmt  = buildFormat(widths);
        String sep  = buildSeparator(widths);
        System.out.println(sep);
        System.out.printf(fmt, keys.toArray());
        System.out.println(sep);
        for (Map<String, Object> row : data) {
            Object[] vals = keys.stream().map(k -> row.getOrDefault(k, "")).toArray();
            System.out.printf(fmt, vals);
        }
        System.out.println(sep);
    }

    private static String buildFormat(int[] widths) {
        StringBuilder sb = new StringBuilder("| ");
        for (int w : widths) sb.append("%-").append(w).append("s | ");
        return sb.append("\n").toString();
    }

    private static String buildSeparator(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) sb.append("-".repeat(w + 2)).append("+");
        return sb.toString();
    }

    public static String center(String s, int width) {
        int pad = (width - s.length()) / 2;
        return " ".repeat(Math.max(0, pad)) + s;
    }
}

package com.example.ps;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultFormatter {

    private static final int MAX_COLUMN_WIDTH = 30;

    public static String formatTable(List<ProcessInfo> processes) {
        if (processes.isEmpty()) {
            return "No processes found.\n";
        }

        List<String> headers = ProcessInfo.getFieldNames();
        List<List<String>> rows = new ArrayList<>();
        for (ProcessInfo process : processes) {
            rows.add(process.toValues());
        }

        List<Integer> columnWidths = calculateColumnWidths(headers, rows);

        StringBuilder sb = new StringBuilder();
        
        printSeparatorLine(sb, columnWidths);
        printHeaderRow(sb, headers, columnWidths);
        printSeparatorLine(sb, columnWidths);
        
        for (List<String> row : rows) {
            printDataRow(sb, row, columnWidths);
        }
        
        printSeparatorLine(sb, columnWidths);
        
        sb.append(String.format("(%d process%s)\n", processes.size(), 
            processes.size() == 1 ? "" : "es"));
        
        return sb.toString();
    }

    private static List<Integer> calculateColumnWidths(List<String> headers, List<List<String>> rows) {
        List<Integer> widths = new ArrayList<>();
        
        for (int i = 0; i < headers.size(); i++) {
            int maxWidth = headers.get(i).length();
            
            for (List<String> row : rows) {
                String value = row.get(i);
                int valueLength = value.length();
                if (valueLength > maxWidth) {
                    maxWidth = valueLength;
                }
            }
            
            maxWidth = Math.min(maxWidth, MAX_COLUMN_WIDTH);
            widths.add(maxWidth);
        }
        
        return widths;
    }

    private static void printSeparatorLine(StringBuilder sb, List<Integer> columnWidths) {
        sb.append("+");
        for (int width : columnWidths) {
            sb.append(String.join("", Collections.nCopies(width + 2, "-")));
            sb.append("+");
        }
        sb.append("\n");
    }

    private static void printHeaderRow(StringBuilder sb, List<String> headers, List<Integer> columnWidths) {
        sb.append("|");
        for (int i = 0; i < headers.size(); i++) {
            String header = headers.get(i);
            int width = columnWidths.get(i);
            sb.append(" ");
            sb.append(String.format("%-" + width + "s", header));
            sb.append(" |");
        }
        sb.append("\n");
    }

    private static void printDataRow(StringBuilder sb, List<String> row, List<Integer> columnWidths) {
        sb.append("|");
        for (int i = 0; i < row.size(); i++) {
            String value = row.get(i);
            int width = columnWidths.get(i);
            boolean rightAlign = isNumericColumn(i);
            String formattedValue = formatValue(value, width);
            
            if (rightAlign) {
                sb.append(" ");
                sb.append(String.format("%" + width + "s", formattedValue));
                sb.append(" |");
            } else {
                sb.append(" ");
                sb.append(String.format("%-" + width + "s", formattedValue));
                sb.append(" |");
            }
        }
        sb.append("\n");
    }

    private static boolean isNumericColumn(int columnIndex) {
        return columnIndex == 1 || columnIndex == 2 || columnIndex == 3 || 
               columnIndex == 4 || columnIndex == 7 || columnIndex == 8 || 
               columnIndex == 9 || columnIndex == 10 || columnIndex == 12;
    }

    private static String formatValue(String value, int maxWidth) {
        if (value == null) {
            return "";
        }
        
        if (value.length() <= maxWidth) {
            return value;
        }
        
        return value.substring(0, maxWidth - 3) + "...";
    }
}

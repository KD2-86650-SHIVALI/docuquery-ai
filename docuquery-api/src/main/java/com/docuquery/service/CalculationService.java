package com.docuquery.service;

import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.*;

@Service
public class CalculationService {

    // Parse CSV string into list of maps
    public List<Map<String, String>> parseCsvToMaps(String csvContent) {
        List<Map<String, String>> rows = new ArrayList<>();
        String[] lines = csvContent.split("\n");
        if (lines.length < 2) return rows;

        String[] headers = lines[0].split(",");
        for (int i = 0; i < headers.length; i++) {
            headers[i] = headers[i].trim().toLowerCase();
        }

        for (int i = 1; i < lines.length; i++) {
            String[] values = lines[i].split(",");
            Map<String, String> row = new HashMap<>();
            for (int j = 0; j < headers.length && j < values.length; j++) {
                row.put(headers[j], values[j].trim());
            }
            rows.add(row);
        }
        return rows;
    }

    // Calculate sum of a numeric column
    public double sum(List<Map<String, String>> data, String column) {
        return data.stream()
                .mapToDouble(row -> parseNumber(row.getOrDefault(column, "0")))
                .sum();
    }

    // Calculate average of a numeric column
    public double average(List<Map<String, String>> data, String column) {
        return data.stream()
                .mapToDouble(row -> parseNumber(row.getOrDefault(column, "0")))
                .average()
                .orElse(0);
    }

    // Calculate max of a numeric column
    public double max(List<Map<String, String>> data, String column) {
        return data.stream()
                .mapToDouble(row -> parseNumber(row.getOrDefault(column, "0")))
                .max()
                .orElse(0);
    }

    // Calculate min of a numeric column
    public double min(List<Map<String, String>> data, String column) {
        return data.stream()
                .mapToDouble(row -> parseNumber(row.getOrDefault(column, "0")))
                .min()
                .orElse(0);
    }

    // Count rows
    public long count(List<Map<String, String>> data) {
        return data.size();
    }

    // Group by a column and sum another
    public Map<String, Double> groupByAndSum(List<Map<String, String>> data,
                                              String groupColumn, String sumColumn) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        row -> row.getOrDefault(groupColumn, "unknown"),
                        Collectors.summingDouble(row -> parseNumber(row.getOrDefault(sumColumn, "0")))
                ));
    }

    // Group by a column and count
    public Map<String, Long> groupByAndCount(List<Map<String, String>> data, String groupColumn) {
        return data.stream()
                .collect(Collectors.groupingBy(
                        row -> row.getOrDefault(groupColumn, "unknown"),
                        Collectors.counting()
                ));
    }

    // Get unique values of a column
    public List<String> uniqueValues(List<Map<String, String>> data, String column) {
        return data.stream()
                .map(row -> row.getOrDefault(column, ""))
                .distinct()
                .collect(Collectors.toList());
    }

    // Generate data summary
    public String generateSummary(String csvContent) {
        List<Map<String, String>> data = parseCsvToMaps(csvContent);
        if (data.isEmpty()) return "No data available";

        StringBuilder summary = new StringBuilder();
        summary.append("DATA SUMMARY:\n");
        summary.append("Total Rows: ").append(data.size()).append("\n");

        // Get all columns
        Set<String> columns = data.get(0).keySet();
        summary.append("Columns: ").append(String.join(", ", columns)).append("\n\n");

        // For each numeric column, show stats
        for (String col : columns) {
            if (isNumericColumn(data, col)) {
                summary.append(String.format("Column '%s':\n", col));
                summary.append(String.format("  Sum: %.2f\n", sum(data, col)));
                summary.append(String.format("  Average: %.2f\n", average(data, col)));
                summary.append(String.format("  Max: %.2f\n", max(data, col)));
                summary.append(String.format("  Min: %.2f\n", min(data, col)));
                summary.append("\n");
            } else {
                List<String> unique = uniqueValues(data, col);
                summary.append(String.format("Column '%s': %d unique values: %s\n\n",
                        col, unique.size(), String.join(", ", unique)));
            }
        }

        // Group by calculations for common patterns
        for (String col : columns) {
            if (!isNumericColumn(data, col)) {
                for (String numCol : columns) {
                    if (isNumericColumn(data, numCol)) {
                        Map<String, Double> grouped = groupByAndSum(data, col, numCol);
                        summary.append(String.format("%s by %s: %s\n",
                                numCol, col, grouped.toString()));
                    }
                }
                summary.append("\n");
            }
        }

        return summary.toString();
    }

    // Check if a column is numeric
    private boolean isNumericColumn(List<Map<String, String>> data, String column) {
        try {
            for (Map<String, String> row : data) {
                Double.parseDouble(row.getOrDefault(column, "0"));
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private double parseNumber(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
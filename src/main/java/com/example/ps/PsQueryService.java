package com.example.ps;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PsQueryService {

    private static final String CALCITE_URL_BASE = "jdbc:calcite:lex=JAVA;conformance=LENIENT";
    
    private String model;

    public PsQueryService() {
        this.model = buildCalciteModel();
    }

    private String buildCalciteModel() {
        StringBuilder b = new StringBuilder();
        b.append("{")
         .append("  version: '1.0',")
         .append("  defaultSchema: 'os',")
         .append("  schemas: [")
         .append("    {")
         .append("      \"name\": \"os\",")
         .append("      \"tables\": [{")
         .append("        \"name\": \"ps\",")
         .append("        \"type\": \"view\",")
         .append("        \"sql\": \"select * from table(\\\"ps\\\"(true))\"")
         .append("      }],")
         .append("      \"functions\": [{")
         .append("        \"name\": \"ps\",")
         .append("        \"className\": \"org.apache.calcite.adapter.os.PsTableFunction\"")
         .append("      }]")
         .append("    }")
         .append("  ]")
         .append("}");
        return b.toString();
    }

    public List<ProcessInfo> queryProcesses() throws SQLException {
        return queryProcessesWithCondition(null, null, null, null, null);
    }

    public List<ProcessInfo> queryProcessesByUser(String user) throws SQLException {
        List<ProcessInfo> allProcesses = queryProcesses();
        return allProcesses.stream()
            .filter(p -> user != null && user.equals(p.getUser()))
            .toList();
    }

    public List<ProcessInfo> queryProcessesByUserAndSort(String user, String sortBy) throws SQLException {
        return queryProcessesWithCondition("user", "=", user, sortBy, null);
    }

    public List<ProcessInfo> queryWithLimit(int limit) throws SQLException {
        return queryProcessesWithCondition(null, null, null, null, limit);
    }

    public List<ProcessInfo> executeCustomSql(String sql) throws SQLException {
        if (sql == null || sql.trim().isEmpty()) {
            throw new IllegalArgumentException("SQL query cannot be empty");
        }
        
        String trimmedSql = sql.trim();
        String upperSql = trimmedSql.toUpperCase();
        
        if (!upperSql.startsWith("SELECT")) {
            throw new IllegalArgumentException("Only SELECT queries are allowed. Query was: " + sql);
        }
        
        if (upperSql.contains("DELETE ") || upperSql.contains("DROP ") || 
            upperSql.contains("UPDATE ") || upperSql.contains("INSERT ") ||
            upperSql.contains("CREATE ") || upperSql.contains("ALTER ") ||
            upperSql.contains("TRUNCATE ")) {
            throw new IllegalArgumentException("Only SELECT queries are allowed. Query was: " + sql);
        }

        try (Connection conn = DriverManager.getConnection(CALCITE_URL_BASE + ";model=inline:" + model);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(trimmedSql)) {
            
            List<ProcessInfo> processes = new ArrayList<>();
            while (rs.next()) {
                processes.add(ProcessInfo.fromResultSet(rs));
            }
            
            return processes;
        }
    }

    public List<ProcessInfo> queryProcessesWithCondition(String field, String operator, String value, 
                                                          String sortBy, Integer limit) throws SQLException {
        String sql = buildSqlQuery(field, operator, value, sortBy, limit);
        
        try (Connection conn = DriverManager.getConnection(CALCITE_URL_BASE + ";model=inline:" + model);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            List<ProcessInfo> processes = new ArrayList<>();
            while (rs.next()) {
                processes.add(ProcessInfo.fromResultSet(rs));
            }
            
            return processes;
        }
    }

    private String buildSqlQuery(String field, String operator, String value, String sortBy, Integer limit) {
        StringBuilder sql = new StringBuilder("SELECT * FROM os.ps");
        
        if (field != null && operator != null && value != null) {
            sql.append(" WHERE ").append(field).append(" ").append(operator);
            if (isNumericField(field)) {
                sql.append(" ").append(value);
            } else {
                sql.append(" '").append(value).append("'");
            }
        }
        
        if (sortBy != null) {
            sql.append(" ORDER BY ").append(sortBy);
            if ("pcpu".equalsIgnoreCase(sortBy) || "pmem".equalsIgnoreCase(sortBy)) {
                sql.append(" DESC");
            }
        }
        
        if (limit != null && limit > 0) {
            sql.append(" LIMIT ").append(limit);
        }
        
        return sql.toString();
    }

    private boolean isNumericField(String field) {
        return "pid".equalsIgnoreCase(field) || "ppid".equalsIgnoreCase(field) ||
               "pgrp".equalsIgnoreCase(field) || "tpgid".equalsIgnoreCase(field) ||
               "vsz".equalsIgnoreCase(field) || "rss".equalsIgnoreCase(field);
    }
}

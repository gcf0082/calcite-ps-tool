package com.example.ps;

import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

@Command(name = "calcite-ps-tool", 
         mixinStandardHelpOptions = true,
         version = "Calcite Process Query Tool 1.0.0",
         description = "A command-line tool for querying system processes using SQL via Apache Calcite")
public class PsToolMain implements Callable<Integer> {

    @Option(names = {"--user"}, description = "Filter processes by username")
    private String user;

    @Option(names = {"--sort"}, description = "Sort by field (pid, pcpu, pmem, time, vsz, rss)")
    private String sortBy;

    @Option(names = {"--limit"}, description = "Limit number of results")
    private Integer limit;

    @Option(names = {"--cpu-greater-than"}, description = "Filter by CPU usage greater than value (percentage)")
    private Double cpuGreaterThan;

    @Option(names = {"--mem-greater-than"}, description = "Filter by memory usage greater than value (percentage)")
    private Double memGreaterThan;

    @Option(names = {"--sql"}, description = "Execute custom SQL query (overrides other filters)")
    private String customSql;

    @Parameters(index = "0..*", description = "Additional SQL WHERE clause (advanced usage)")
    private String[] customWhere;

    @Override
    public Integer call() throws Exception {
        try {
            PsQueryService queryService = new PsQueryService();
            List<ProcessInfo> processes;

            if (customSql != null && !customSql.trim().isEmpty()) {
                if (user != null || sortBy != null || limit != null || 
                    cpuGreaterThan != null || memGreaterThan != null ||
                    (customWhere != null && customWhere.length > 0)) {
                    System.err.println("Warning: --sql overrides other filter options. They will be ignored.");
                }
                processes = queryService.executeCustomSql(customSql);
            } else if (customWhere != null && customWhere.length > 0) {
                System.err.println("Custom WHERE clause not yet implemented. Use --user, --sort, --limit instead.");
                return 1;
            } else if (user != null) {
                if (sortBy != null) {
                    processes = queryService.queryProcessesByUserAndSort(user, sortBy);
                } else {
                    processes = queryService.queryProcessesByUser(user);
                }
            } else {
                processes = queryService.queryProcesses();
            }

            processes = applyAdvancedFilters(processes);

            if (sortBy != null && user == null) {
                processes = sortProcesses(processes, sortBy);
            }

            if (limit != null && limit > 0) {
                if (processes.size() > limit) {
                    processes = processes.subList(0, limit);
                }
            }

            if (processes.isEmpty()) {
                System.out.println("No processes found matching the criteria.");
            } else {
                String output = ResultFormatter.formatTable(processes);
                System.out.println(output);
            }

            return 0;
        } catch (SQLException e) {
            System.err.println("Error querying processes: " + e.getMessage());
            e.printStackTrace();
            return 1;
        } catch (Exception e) {
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
            return 1;
        }
    }

    private List<ProcessInfo> applyAdvancedFilters(List<ProcessInfo> processes) {
        List<ProcessInfo> filtered = processes;

        if (cpuGreaterThan != null) {
            filtered = processes.stream()
                .filter(p -> p.getPcpu() != null && p.getPcpu().doubleValue() > cpuGreaterThan)
                .toList();
        }

        if (memGreaterThan != null) {
            filtered = filtered.stream()
                .filter(p -> p.getPmem() != null && p.getPmem().doubleValue() > memGreaterThan)
                .toList();
        }

        return filtered;
    }

    private List<ProcessInfo> sortProcesses(List<ProcessInfo> processes, String sortBy) {
        List<ProcessInfo> sorted = new ArrayList<>(processes);
        
        switch (sortBy.toLowerCase()) {
            case "pid":
                sorted.sort((a, b) -> Integer.compare(a.getPid(), b.getPid()));
                break;
            case "pcpu":
                sorted.sort((a, b) -> {
                    double cpuA = a.getPcpu() != null ? a.getPcpu().doubleValue() : 0;
                    double cpuB = b.getPcpu() != null ? b.getPcpu().doubleValue() : 0;
                    return Double.compare(cpuB, cpuA);
                });
                break;
            case "pmem":
                sorted.sort((a, b) -> {
                    double memA = a.getPmem() != null ? a.getPmem().doubleValue() : 0;
                    double memB = b.getPmem() != null ? b.getPmem().doubleValue() : 0;
                    return Double.compare(memB, memA);
                });
                break;
            case "time":
                sorted.sort((a, b) -> Long.compare(b.getTime(), a.getTime()));
                break;
            case "vsz":
                sorted.sort((a, b) -> Integer.compare(b.getVsz(), a.getVsz()));
                break;
            case "rss":
                sorted.sort((a, b) -> Integer.compare(b.getRss(), a.getRss()));
                break;
            default:
                System.err.println("Warning: Unknown sort field '" + sortBy + "'. Ignoring sort.");
                break;
        }
        
        return sorted;
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new PsToolMain()).execute(args);
        System.exit(exitCode);
    }
}

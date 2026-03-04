package com.example.ps;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ResultFormatterTest {

    @Test
    public void testFormatTableEmpty() {
        List<ProcessInfo> processes = new ArrayList<>();
        String result = ResultFormatter.formatTable(processes);
        
        assertEquals("No processes found.", result);
    }

    @Test
    public void testFormatTableSingleProcess() {
        ProcessInfo process = new ProcessInfo();
        process.setUser("root");
        process.setPid(1);
        process.setPpid(0);
        process.setPgrp(1);
        process.setTpgid(1);
        process.setStat("Ss");
        process.setPcpu(new BigDecimal("0.1"));
        process.setPmem(new BigDecimal("0.2"));
        process.setVsz(1024);
        process.setRss(512);
        process.setTty("?");
        process.setStartTime("10:00");
        process.setTime(100L);
        process.setEuid("0");
        process.setRuid("0");
        process.setSess("1");
        process.setComm("init");
        
        List<ProcessInfo> processes = List.of(process);
        String result = ResultFormatter.formatTable(processes);
        
        assertNotNull(result);
        assertTrue(result.contains("USER"));
        assertTrue(result.contains("PID"));
        assertTrue(result.contains("root"));
        assertTrue(result.contains("1"));
        assertTrue(result.contains("(1 process)"));
    }

    @Test
    public void testFormatTableMultipleProcesses() {
        ProcessInfo process1 = new ProcessInfo();
        process1.setUser("root");
        process1.setPid(1);
        process1.setPcpu(new BigDecimal("0.1"));
        process1.setComm("init");
        
        ProcessInfo process2 = new ProcessInfo();
        process2.setUser("user");
        process2.setPid(1234);
        process2.setPcpu(new BigDecimal("1.5"));
        process2.setComm("bash");
        
        List<ProcessInfo> processes = List.of(process1, process2);
        String result = ResultFormatter.formatTable(processes);
        
        assertNotNull(result);
        assertTrue(result.contains("root"));
        assertTrue(result.contains("user"));
        assertTrue(result.contains("(2 processes)"));
    }

    @Test
    public void testFormatTableLongCommand() {
        ProcessInfo process = new ProcessInfo();
        process.setUser("root");
        process.setPid(1);
        process.setComm("this is a very long command name that should be truncated");
        
        List<ProcessInfo> processes = List.of(process);
        String result = ResultFormatter.formatTable(processes);
        
        assertNotNull(result);
        assertTrue(result.contains("..."));
    }
}

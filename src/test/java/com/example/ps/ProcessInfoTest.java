package com.example.ps;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ProcessInfoTest {

    @Test
    public void testFromResultSet() throws SQLException {
        ResultSet mockRs = mock(ResultSet.class);
        when(mockRs.getString("user")).thenReturn("root");
        when(mockRs.getInt("pid")).thenReturn(1234);
        when(mockRs.getInt("ppid")).thenReturn(1);
        when(mockRs.getInt("pgrp")).thenReturn(1234);
        when(mockRs.getInt("tpgid")).thenReturn(1234);
        when(mockRs.getString("stat")).thenReturn("R");
        when(mockRs.getBigDecimal("pcpu")).thenReturn(new BigDecimal("0.5"));
        when(mockRs.getBigDecimal("pmem")).thenReturn(new BigDecimal("1.2"));
        when(mockRs.getInt("vsz")).thenReturn(102400);
        when(mockRs.getInt("rss")).thenReturn(51200);
        when(mockRs.getString("tty")).thenReturn("pts/0");
        when(mockRs.getString("start_time")).thenReturn("10:00");
        when(mockRs.getLong("time")).thenReturn(60000L);
        when(mockRs.getString("euid")).thenReturn("0");
        when(mockRs.getString("ruid")).thenReturn("0");
        when(mockRs.getString("sess")).thenReturn("1234");
        when(mockRs.getString("comm")).thenReturn("java");

        ProcessInfo info = ProcessInfo.fromResultSet(mockRs);

        assertEquals("root", info.getUser());
        assertEquals(1234, info.getPid());
        assertEquals(1, info.getPpid());
        assertEquals(1234, info.getPgrp());
        assertEquals(1234, info.getTpgid());
        assertEquals("R", info.getStat());
        assertEquals(new BigDecimal("0.5"), info.getPcpu());
        assertEquals(new BigDecimal("1.2"), info.getPmem());
        assertEquals(102400, info.getVsz());
        assertEquals(51200, info.getRss());
        assertEquals("pts/0", info.getTty());
        assertEquals("10:00", info.getStartTime());
        assertEquals(60000L, info.getTime());
        assertEquals("0", info.getEuid());
        assertEquals("0", info.getRuid());
        assertEquals("1234", info.getSess());
        assertEquals("java", info.getComm());
    }

    @Test
    public void testGetFieldNames() {
        assertEquals(17, ProcessInfo.getFieldNames().size());
        assertTrue(ProcessInfo.getFieldNames().contains("USER"));
        assertTrue(ProcessInfo.getFieldNames().contains("PID"));
        assertTrue(ProcessInfo.getFieldNames().contains("PCPU"));
    }

    @Test
    public void testToValues() {
        ProcessInfo info = new ProcessInfo();
        info.setUser("testuser");
        info.setPid(123);
        info.setPcpu(new BigDecimal("2.5"));
        
        var values = info.toValues();
        assertEquals(17, values.size());
        assertEquals("testuser", values.get(0));
        assertEquals("123", values.get(1));
        assertEquals("2.5", values.get(6));
    }

    @Test
    public void testToString() {
        ProcessInfo info = new ProcessInfo();
        info.setUser("testuser");
        info.setPid(123);
        info.setPcpu(new BigDecimal("2.5"));
        info.setPmem(new BigDecimal("3.0"));
        info.setComm("testapp");
        
        String str = info.toString();
        assertTrue(str.contains("testuser"));
        assertTrue(str.contains("123"));
    }
}

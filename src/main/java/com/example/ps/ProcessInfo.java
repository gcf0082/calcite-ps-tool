package com.example.ps;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ProcessInfo {

    private String user;
    private int pid;
    private int ppid;
    private int pgrp;
    private int tpgid;
    private String stat;
    private BigDecimal pcpu;
    private BigDecimal pmem;
    private int vsz;
    private int rss;
    private String tty;
    private String startTime;
    private long time;
    private String euid;
    private String ruid;
    private String sess;
    private String comm;

    public ProcessInfo() {
    }

    public static ProcessInfo fromResultSet(ResultSet rs) throws SQLException {
        ProcessInfo info = new ProcessInfo();
        info.setUser(getStringSafely(rs, "user"));
        info.setPid(parseIntSafely(getStringSafely(rs, "pid")));
        info.setPpid(parseIntSafely(getStringSafely(rs, "ppid")));
        info.setPgrp(parseIntSafely(getStringSafely(rs, "pgrp")));
        info.setTpgid(parseIntSafely(getStringSafely(rs, "tpgid")));
        info.setStat(getStringSafely(rs, "stat"));
        info.setPcpu(parseBigDecimalSafely(getStringSafely(rs, "pcpu")));
        info.setPmem(parseBigDecimalSafely(getStringSafely(rs, "pmem")));
        info.setVsz(parseIntSafely(getStringSafely(rs, "vsz")));
        info.setRss(parseIntSafely(getStringSafely(rs, "rss")));
        info.setTty(getStringSafely(rs, "tty"));
        info.setStartTime(getStringSafely(rs, "start_time"));
        info.setTime(parseLongSafely(getStringSafely(rs, "time")));
        info.setEuid(getStringSafely(rs, "euid"));
        info.setRuid(getStringSafely(rs, "ruid"));
        info.setSess(getStringSafely(rs, "sess"));
        info.setComm(getStringSafely(rs, "command"));
        info.setComm(getStringSafely(rs, "comm"));
        return info;
    }

    private static String getStringSafely(ResultSet rs, String columnName) {
        try {
            String value = rs.getString(columnName);
            return rs.wasNull() ? "" : value;
        } catch (SQLException e) {
            return "";
        }
    }

    private static int parseIntSafely(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static long parseLongSafely(String value) {
        if (value == null || value.trim().isEmpty()) {
            return 0L;
        }
        try {
            return Long.parseLong(value.trim());
        } catch (NumberFormatException e) {
            return 0L;
        }
    }

    private static java.math.BigDecimal parseBigDecimalSafely(String value) {
        if (value == null || value.trim().isEmpty()) {
            return java.math.BigDecimal.ZERO;
        }
        try {
            return new java.math.BigDecimal(value.trim());
        } catch (NumberFormatException e) {
            return java.math.BigDecimal.ZERO;
        }
    }

    public static List<String> getFieldNames() {
        return Arrays.asList(
            "USER", "PID", "PPID", "PGRP", "TPGID", "STAT", 
            "PCPU", "PMEM", "VSZ", "RSS", "TTY", "START_TIME",
            "TIME", "EUID", "RUID", "SESS", "COMM"
        );
    }

    public List<String> toValues() {
        List<String> values = new ArrayList<>();
        values.add(user != null ? user : "");
        values.add(String.valueOf(pid));
        values.add(String.valueOf(ppid));
        values.add(String.valueOf(pgrp));
        values.add(String.valueOf(tpgid));
        values.add(stat != null ? stat : "");
        values.add(pcpu != null ? pcpu.toString() : "0");
        values.add(pmem != null ? pmem.toString() : "0");
        values.add(String.valueOf(vsz));
        values.add(String.valueOf(rss));
        values.add(tty != null ? tty : "");
        values.add(startTime != null ? startTime : "");
        values.add(String.valueOf(time));
        values.add(euid != null ? euid : "");
        values.add(ruid != null ? ruid : "");
        values.add(sess != null ? sess : "");
        values.add(comm != null ? comm : "");
        return values;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public int getPid() {
        return pid;
    }

    public void setPid(int pid) {
        this.pid = pid;
    }

    public int getPpid() {
        return ppid;
    }

    public void setPpid(int ppid) {
        this.ppid = ppid;
    }

    public int getPgrp() {
        return pgrp;
    }

    public void setPgrp(int pgrp) {
        this.pgrp = pgrp;
    }

    public int getTpgid() {
        return tpgid;
    }

    public void setTpgid(int tpgid) {
        this.tpgid = tpgid;
    }

    public String getStat() {
        return stat;
    }

    public void setStat(String stat) {
        this.stat = stat;
    }

    public BigDecimal getPcpu() {
        return pcpu;
    }

    public void setPcpu(BigDecimal pcpu) {
        this.pcpu = pcpu;
    }

    public BigDecimal getPmem() {
        return pmem;
    }

    public void setPmem(BigDecimal pmem) {
        this.pmem = pmem;
    }

    public int getVsz() {
        return vsz;
    }

    public void setVsz(int vsz) {
        this.vsz = vsz;
    }

    public int getRss() {
        return rss;
    }

    public void setRss(int rss) {
        this.rss = rss;
    }

    public String getTty() {
        return tty;
    }

    public void setTty(String tty) {
        this.tty = tty;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public long getTime() {
        return time;
    }

    public void setTime(long time) {
        this.time = time;
    }

    public String getEuid() {
        return euid;
    }

    public void setEuid(String euid) {
        this.euid = euid;
    }

    public String getRuid() {
        return ruid;
    }

    public void setRuid(String ruid) {
        this.ruid = ruid;
    }

    public String getSess() {
        return sess;
    }

    public void setSess(String sess) {
        this.sess = sess;
    }

    public String getComm() {
        return comm;
    }

    public void setComm(String comm) {
        this.comm = comm;
    }

    @Override
    public String toString() {
        return String.format("ProcessInfo{user='%s', pid=%d, pcpu=%s, pmem=%s, comm='%s'}",
            user, pid, pcpu, pmem, comm);
    }
}

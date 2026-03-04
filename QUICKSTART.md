# Calcite Process Query Tool - Quick Start Guide

## Build

```bash
mvn clean package -DskipTests
```

## Basic Usage

### Display Help
```bash
java -jar target/calcite-ps-tool-1.0.0.jar --help
```

### Query All Processes (first 5)
```bash
java -jar target/calcite-ps-tool-1.0.0.jar --limit 5
```

### Custom SQL Queries (Advanced)
```bash
# Basic query
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps LIMIT 5"

# Query with WHERE clause
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE user = 'root' AND rss > 100000"

# Query with ORDER BY and LIMIT
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE pcpu > 5.0 ORDER BY pcpu DESC LIMIT 10"

# Query specific columns
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT pid, user, pcpu, pmem, command FROM os.ps ORDER BY pmem DESC LIMIT 5"
```

### Built-in Filtering Options

### Filter by Username
```bash
java -jar target/calcite-ps-tool-1.0.0.jar --user root --limit 5
```

### Sort by CPU Usage (descending)
```bash
java -jar target/calcite-ps-tool-1.0.0.jar --sort pcpu --limit 10
```

### Sort by Memory Usage (descending)
```bash
java -jar target/calcite-ps-tool-1.0.0.jar --sort pmem --limit 10
```

### Filter by High CPU Usage (> 10%)
```bash
java -jar target/calcite-ps-tool-1.0.0.jar --cpu-greater-than 10 --limit 10
```

### Filter by High Memory Usage (> 5%)
```bash
java -jar target/calcite-ps-tool-1.0.0.jar --mem-greater-than 5 --limit 10
```

### Combine Filters
```bash
# All root processes with CPU > 5%, sorted by memory, limit 10
java -jar target/calcite-ps-tool-1.0.0.jar --user root --cpu-greater-than 5 --sort pmem --limit 10
```

## Available Sort Fields
- `pid`     - Process ID (ascending)
- `pcpu`    - CPU usage (descending)
- `pmem`    - Memory usage (descending)
- `time`    - Running time (descending)
- `vsz`     - Virtual memory size (descending)
- `rss`     - Resident set size (descending)

## Custom SQL Examples

You can use the `--sql` option to execute any SELECT query against the process table:

```bash
# Find processes using more than 100MB of memory
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE rss > 100000 ORDER BY rss DESC LIMIT 10"

# Find processes with high CPU by a specific user
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE user = 'root' AND pcpu > 5.0"

# Simple query with only process ID and command
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT pid, command FROM os.ps ORDER BY pmem DESC LIMIT 5"
```

**Note**: When using `--sql`, it overrides the built-in filter options (--user, --sort, --limit, etc.).

## Displayed Fields
- USER       - User name
- PID        - Process ID
- PPID       - Parent process ID
- PGRP       - Process group ID
- TPGID      - Foreground process group ID
- STAT       - Process state
- PCPU       - CPU usage (percentage)
- PMEM       - Memory usage (percentage)
- VSZ        - Virtual memory size (KB)
- RSS        - Resident set size (KB)
- TTY        - Controlling terminal
- START_TIME - Process start time
- TIME       - Total CPU time
- EUID       - Effective user ID
- RUID       - Real user ID
- SESS       - Session ID
- COMM       - Command name

## Notes
- Only works on Linux and macOS
- Requires Java 11 or higher
- Requires appropriate system permissions

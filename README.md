# Calcite Process Query Tool

A command-line tool for querying system processes using SQL via Apache Calcite's OS Adapter.

## Features

- Query system processes using SQL
- Filter processes by username
- Sort by various fields (PID, CPU usage, memory usage, etc.)
- Limit the number of results
- Filter by CPU/memory usage thresholds
- Beautiful table-based output formatting
- **Custom SQL queries for advanced filtering and analysis**

## Requirements

- Java 11 or higher
- Linux or macOS (OS Adapter only supports these platforms)
- Maven 3.x (for building)

## Building

```bash
mvn clean package
```

This will create an executable JAR file at `target/calcite-ps-tool-1.0.0.jar`.

## Usage

### Query all processes

```bash
java -jar target/calcite-ps-tool-1.0.0.jar
```

### Filter by username (built-in option)

```bash
java -jar target/calcite-ps-tool-1.0.0.jar --user root
java -jar target/calcite-ps-tool-1.0.0.jar --user postgres
```

### Custom SQL queries (advanced)

The `--sql` parameter allows you to execute any SELECT query against the process table for maximum flexibility.

**Important Notes:**
- The process table is named `os.ps`
- Only `SELECT` queries are allowed (SQL injection protection)
- When using `--sql`, it overrides all other filter options (--user, --sort, --limit, etc.)
- The output always displays all 17 fields, even if you SELECT only specific columns

#### Available Columns
The following columns are available in the `os.ps` table:
- `user` - Username
- `pid` - Process ID
- `ppid` - Parent process ID
- `pgrp` - Process group ID
- `tpgid` - Foreground process group ID
- `stat` - Process state
- `pcpu` - CPU usage (percentage)
- `pmem` - Memory usage (percentage)
- `vsz` - Virtual memory size (KB)
- `rss` - Resident set size (KB)
- `tty` - Controlling terminal
- `start_time` - Process start time
- `time` - Total CPU time
- `euid` - Effective user ID
- `ruid` - Real user ID
- `sess` - Session ID
- `command` - Command name (or use `comm` for short name)

#### Example Queries

**Basic queries:**
```bash
# Query all processes (equivalent to --limit 5)
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps LIMIT 5"

# Query with a simple WHERE clause
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE user = 'root'"
```

**Advanced filtering:**
```bash
# Find processes using more than 100MB of memory
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE rss > 100000 ORDERBY rss DESC LIMIT 10"

# Find processes with high CPU by a specific user
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE user = 'root' AND pcpu > 5.0 ORDER BY pcpu DESC"

# Multiple conditions: root user, CPU > 1%, memory > 50MB
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE user = 'root' AND pcpu > 1.0 AND rss > 50000 ORDER BY pcpu DESC LIMIT 20"
```

**Pattern matching:**
```bash
# Find processes with command containing 'java'
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE command LIKE '%java%'"

# Find processes with specific terminal
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE tty = 'pts/0'"
```

**Resource analysis:**
```bash
# Show top 10 processes by memory usage
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps ORDER BY pmem DESC, pcpu DESC LIMIT 10"

# Find zombie processes
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE stat LIKE '%Z%'"

# Find processes with specific parent process ID
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE ppid = 1"
```

**Query specific columns:**
```bash
# Simple output with only PID, user, and command
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT pid, user, command FROM os.ps LIMIT 5"

# Resource-focused query
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT pid, user, pcpu, pmem, rss, command FROM os.ps WHERE rss > 0 ORDER BY pmem DESC LIMIT 10"
```

**Security:**
```bash
# SQL injection protection - dangerous queries are blocked
java -jar target/calcite-ps-tool-1.0.0.jar --sql "DELETE FROM os.ps"
# Output: "Only SELECT queries are allowed. Query was: DELETE FROM os.ps"

# UPDATE is also blocked
java -jar target/calcite-ps-tool-1.0.0.jar --sql "UPDATE os.ps SET user = 'hacker'"
# Output: "Only SELECT queries are allowed. Query was: UPDATE os.ps SET user = 'hacker'"
```

**Parameter conflict handling:**
```bash
# When --sql is used with other options, a warning is shown
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps LIMIT 1" --user root --sort pcpu --limit 10
# Output: "Warning: --sql overrides other filter options. They will be ignored."
```

### Sort by field (built-in options)

```bash
# Sort by CPU usage (descending)
java -jar target/calcite-ps-tool-1.0.0.jar --sort pcpu

# Sort by memory usage (descending)
java -jar target/calcite-ps-tool-1.0.0.jar --sort pmem

# Sort by process ID
java -jar target/calcite-ps-tool-1.0.0.jar --sort pid

# Sort by virtual memory size
java -jar target/calcite-ps-tool-1.0.0.jar --sort vsz

# Sort by resident set size
java -jar target/calcite-ps-tool-1.0.0.jar --sort rss

# Sort by running time
java -jar target/calcite-ps-tool-1.0.0.jar --sort time
```

### Limit results

```bash
java -jar target/calcite-ps-tool-1.0.0.jar --limit 10
```

### Filter by CPU usage

```bash
# Show processes with CPU > 10%
java -jar target/calcite-ps-tool-1.0.0.jar --cpu-greater-than 10

# Show processes with CPU > 50%
java -jar target/calcite-ps-tool-1.0.0.jar --cpu-greater-than 50
```

### Filter by memory usage

```bash
# Show processes with memory > 5%
java -jar target/calcite-ps-tool-1.0.0.jar --mem-greater-than 5

# Show processes with memory > 20%
java -jar target/calcite-ps-tool-1.0.0.jar --mem-greater-than 20
```

### Combine filters

```bash
# Query root's processes, sort by CPU, show top 5
java -jar target/calcite-ps-tool-1.0.0.jar --user root --sort pcpu --limit 5

# Show processes with CPU > 5%, sort by memory usage
java -jar target/calcite-ps-tool-1.0.0.jar --cpu-greater-than 5 --sort pmem

# Query postgres's processes with memory > 10%, limit 20
java -jar target/calcite-ps-tool-1.0.0.jar --user postgres --mem-greater-than 10 --limit 20
```

## Tips and Best Practices

### When to use built-in options vs. --sql
- **Use built-in options (--user, --sort, --limit)** for simple, common queries
- **Use --sql** for complex filtering, multiple conditions, or custom sorting requirements

### Performance Considerations
- Use `--limit` to reduce output for large process lists
- When using `--sql`, always include `LIMIT` to avoid excessive output
- Filter by numeric fields (PCPU, PMEM, RSS, VSZ) for better performance than string matching

### Common Use Cases

**System monitoring:**
```bash
# Find top CPU consumers
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE pcpu > 10 ORDER BY pcpu DESC LIMIT 10"

# Find top memory consumers
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE rss > 100000 ORDER BY rss DESC LIMIT 10"
```

**User-specific analysis:**
```bash
# Monitor user's processes
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE user = 'your_user' ORDER BY pcpu DESC"

# Check for specific application
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE command LIKE '%application_name%'"
```

**Troubleshooting:**
```bash
# Find zombie processes
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE stat LIKE '%Z%'"

# Get process tree (find children of PID 1)
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE ppid = 1"
```

### Get help

```bash
java -jar target/calcite-ps-tool-1.0.0.jar --help
```

## Command-Line Options

| Option | Description |
|--------|-------------|
| `--user <username>` | Filter processes by username |
| `--sort <field>` | Sort by field (pid, pcpu, pmem, time, vsz, rss) |
| `--limit <number>` | Limit number of results |
| `--cpu-greater-than <value>` | Filter by CPU usage greater than value (percentage) |
| `--mem-greater-than <value>` | Filter by memory usage greater than value (percentage) |
| `--sql <query>` | Execute custom SQL query (overrides other filter options) |
| `--help` | Show help message |
| `--version` | Show version information |

## Process Fields

The tool displays the following process information:

- **USER**: User name
- **PID**: Process ID
- **PPID**: Parent process ID
- **PGRP**: Process group ID
- **TPGID**: Foreground process group ID
- **STAT**: Process state
- **PCPU**: CPU usage (percentage)
- **PMEM**: Memory usage (percentage)
- **VSZ**: Virtual memory size (KB)
- **RSS**: Resident set size (KB)
- **TTY**: Controlling terminal
- **START_TIME**: Process start time
- **TIME**: Total CPU time
- **EUID**: Effective user ID
- **RUID**: Real user ID
- **SESS**: Session ID
- **COMM**: Command name

## How It Works

This tool uses Apache Calcite's OS Adapter to execute system commands and present the results as SQL tables. It:

1. Builds an in-line Calcite model that defines the `ps` table function
2. Establishes a JDBC connection to Calcite
3. Executes SQL queries against the `os.ps` view
4. Formats and displays the results in a tabular format

## Limitations

- Only works on Linux and macOS (OS Adapter limitation)
- Requires appropriate permissions to read process information
- The `ps` command must be available on the system
- Custom SQL queries (--sql) always display all 17 fields (even when SELECTing specific columns)
- SQL aggregate functions (COUNT, SUM, AVG, etc.) may not work due to schema constraints
- Complex SQL features (JOIN, subqueries, etc.) are limited by the OS Adapter implementation

## Technology Stack

- **Java 11+**
- **Apache Calcite 1.35.0** - SQL parser, optimizer, and runtime
- **Apache Calcite OS Adapter** - Operating system adapter
- **Picocli 4.7.5** - Command-line argument parsing

## Project Structure

```
calcite-ps-tool/
├── pom.xml                                    # Maven configuration
├── src/
│   ├── main/
│   │   └── java/com/example/ps/
│   │       ├── PsToolMain.java               # Main entry point
│   │       ├── PsQueryService.java           # Query service
│   │       ├── ProcessInfo.java              # Process data model
│   │       └── ResultFormatter.java          # Result formatter
│   └── test/
│       └── java/com/example/ps/
│           └── PsToolMainTest.java           # Unit tests
└── README.md
```

## License

This project is provided as-is for educational purposes.

## References

- [Apache Calcite](https://calcite.apache.org/)
- [Apache Calcite OS Adapter](https://github.com/apache/calcite/tree/main/plus/src/main/java/org/apache/calcite/adapter/os)
- [Apache Calcite Tutorial](https://calcite.apache.org/docs/tutorial.html)

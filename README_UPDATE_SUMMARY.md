# README Update Summary - Custom SQL Feature

## Updates Made to README.md

### 1. Features Section (Line 13)
Added new feature:
- **Custom SQL queries for advanced filtering and analysis**

### 2. Custom SQL Queries Section (Lines 44-205)
Extensively expanded the `--sql` parameter documentation with:

**New Content:**
- Important notes about table name, security, and parameter conflicts
- Complete list of 17 available columns in the `os.ps` table
- Organized example queries by category:
  - Basic queries
  - Advanced filtering
  - Pattern matching
  - Resource analysis
  - Security examples (showing blocked queries)
  - Parameter conflict handling

**Example Categories:**
- Basic: Simple SELECT and WHERE clauses
- Advanced: Multiple conditions, complex filtering
- Pattern: LIKE operator for string matching
- Resource: Memory/CPU analysis, process finding
- Security: Demonstrates SQL injection protection

### 3. Tips and Best Practices Section (Lines 206-245)
Newly added section covering:

**Topics:**
- When to use built-in options vs. --sql
- Performance considerations
- Common use cases with ready-to-use examples:
  - System monitoring (CPU/Memory consumers)
  - User-specific analysis
  - Troubleshooting (zombie processes, process trees)

### 4. Limitations Section (Lines 301-304)
Added limitations specific to custom SQL:
- Output displays all fields regardless of SELECT list
- Aggregate functions may not work
- Complex SQL features are limited

## Example Commands Added

The README now includes over 20 practical examples:

```bash
# Memory analysis
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE rss > 100000 ORDER BY rss DESC LIMIT 10"

# Pattern matching
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE command LIKE '%java%'"

# Zombie processes
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE stat LIKE '%Z%'"

# Process tree
java -jar target/calcite-ps-tool-1.0.0.jar --sql "SELECT * FROM os.ps WHERE ppid = 1"
```

## Documentation Quality Improvements

✅ Complete column reference for the `os.ps` table
✅ Security considerations clearly stated
✅ Parameter conflict warnings explained
✅ Real-world use cases provided
✅ Performance tips included
✅ Limitations transparently documented

## File Statistics

- Previous size: ~209 lines
- New size: ~315 lines
- Added content: ~106 lines
- New examples: 20+ practical commands

## Conclusion

The README now provides comprehensive documentation for the `--sql` feature, making it easy for users to:
1. Understand available columns and their meanings
2. Get started quickly with basic queries
3. Advance to complex filtering and analysis
4. Apply best practices for performance and security
5. Troubleshoot common issues

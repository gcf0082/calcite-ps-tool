#!/bin/bash
# Test script for --sql feature

JAR="target/calcite-ps-tool-1.0.0.jar"

echo "=== Test 1: Basic SQL query ==="
java -jar $JAR --sql "SELECT * FROM os.ps LIMIT 2" 2>&1 | grep -E "USER|PID" | head -1
echo ""

echo "=== Test 2: SQL with WHERE clause ==="
java -jar $JAR --sql "SELECT * FROM os.ps WHERE user = 'root' LIMIT 2" 2>&1 | grep -E "USER|root" | head -2
echo ""

echo "=== Test 3: SQL with ORDER BY ==="
java -jar $JAR --sql "SELECT * FROM os.ps ORDER BY pcpu DESC LIMIT 2" 2>&1 | grep -E "USER|PID" | head -1
echo ""

echo "=== Test 4: SQL injection protection (DELETE) ==="
java -jar $JAR --sql "DELETE FROM os.ps" 2>&1 | grep -E "Only SELECT|Error"
echo ""

echo "=== Test 5: Parameter conflict warning ==="
java -jar $JAR --sql "SELECT * FROM os.ps LIMIT 1" --user root 2>&1 | grep -E "Warning|USER" | head -2
echo ""

echo "=== All tests completed ==="

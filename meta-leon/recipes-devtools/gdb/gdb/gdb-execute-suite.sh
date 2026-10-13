#!/bin/sh

# Execute gdb tests for each test suite provided in the input file
while read -r line; do
    echo "Executing test suite: $line"
    ./gdb-execute-test.sh "$line"
done < $1

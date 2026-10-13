#!/bin/sh

current_letter='a'
current_gdb_test=$1
outdir='./gdb-results'

# gdb or gdbserver configuration
: "${MY_GDB_TARGET:=leon}"

# Create subdirectory if it doesn't exist
mkdir -p "${outdir}/${current_gdb_test}"

while [ "$current_letter" != 'aa' ]; do
    search_pattern="${current_letter}-${current_letter}"
    new_filename="${current_gdb_test}_${search_pattern}"

    # Check if the pattern exists in the output directory
    if [ -e "${outdir}/${current_gdb_test}/${new_filename}.log" ] || [ -e "${outdir}/${current_gdb_test}/${new_filename}.sum" ]; then
        echo "Pattern found: $search_pattern"
    else
        echo "Pattern not found: $search_pattern"

        # Run current gdb test
        make check RUNTESTFLAGS="GDB=/usr/bin/gdb --all -v --target_board=${MY_GDB_TARGET}" TESTS="$current_gdb_test/[$search_pattern]*.exp"

        # Move gdb.log and gdb.sum with the new name convention
        mv "gdb.log" "${outdir}/${current_gdb_test}/${new_filename}.log"
        mv "gdb.sum" "${outdir}/${current_gdb_test}/${new_filename}.sum"
        echo "Files moved to: ${outdir}/${current_gdb_test}/${new_filename}.log, ${outdir}/${current_gdb_test}/${new_filename}.sum"
    fi

    # Increment the current letter
    if [ "$current_letter" = 'y' ]; then
	    current_letter='z'
    else
	    current_letter=$(echo "$current_letter" | tr 'a-y' 'b-z' | sed 's/z/aa/')
    fi

done

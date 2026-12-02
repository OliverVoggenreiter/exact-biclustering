# Fixtures

Synthetic binary matrices. One row per line, characters `0` and `1`, no separator.
Every row of a file has the same length. These are not gene-expression data.

`*.expected` is the output of the Java enumerator at minimum size 2×2: one bicluster per line, `rows | columns`, lines sorted. The C++ tests and `node docs/check-fixtures.js` compare against these files.

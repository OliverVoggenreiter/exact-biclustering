# Exact biclustering

Exact enumeration of maximal biclusters in a binary matrix, from Oliver Voggenreiter's ETH Zurich doctorate (2014), plus the surrounding SuperBiclustering pipeline.

A bicluster here is an all-ones submatrix. The exact biclusters are the inclusion-maximal ones, which are the maximal bicliques of the bipartite graph with genes on one side and experiments on the other. The enumerator is Bron–Kerbosch adapted to that graph.

- Paper: Voggenreiter, Bleuler, Gruissem. *Exact biclustering algorithm for the analysis of large gene expression data sets.* BMC Bioinformatics 13 (Suppl 18), A10 (2012). [doi:10.1186/1471-2105-13-S18-A10](https://doi.org/10.1186/1471-2105-13-S18-A10)
- Thesis: *Biclustering for the Analysis of Global Regulatory Patterns in Large-Scale Gene Expression Data.* ETH Zurich, Diss. No. 21797, 2014. [doi:10.3929/ethz-a-010223063](https://doi.org/10.3929/ethz-a-010223063)

## Layout

| Path | What |
|---|---|
| `java/bimax2` | Enumeration core. `ExactBiclusterer` runs `BronKerboschBipartiteV3`. `V2` stays for comparison. |
| `java/superbiclustering` | 2014 pipeline: generators, splitters, density, MinHash, filters. See its [README](java/superbiclustering/README.md). |
| `cpp/` | C++ enumerator and `bimax` command line. Same bicluster sets as the Java core. |
| `docs/` | GitHub Pages summary, three examples, and an in-browser runner. |
| `fixtures/` | Synthetic matrices and the Java output they must match. |

License: GPL-3. See `NOTICE.md` for where the sources came from.

## Status

Open work is tracked in [issues](https://github.com/OliverVoggenreiter/exact-biclustering/issues). The pages live at `docs/index.html` (GitHub Pages, once enabled, serves that directory).

## Build

Java 17:

```bash
mvn -B -f java/bimax2/pom.xml test
mvn -B -f java/superbiclustering/pom.xml test
```

C++17, no libraries beyond the standard library:

```bash
cmake -S cpp -B cpp/build
cmake --build cpp/build
ctest --test-dir cpp/build --output-on-failure
./cpp/build/bimax_cli --min-rows 2 --min-cols 2 fixtures/disjoint.txt
```

The browser enumerator is checked with `node docs/check-fixtures.js`. A timing snapshot is in [docs/benchmarks.md](docs/benchmarks.md).

`fixtures/` holds the synthetic matrices. `*.expected` is the Java output at minimum size 2×2, one bicluster per line, lines sorted. SuperBiclustering's pipelines are described in [java/superbiclustering/README.md](java/superbiclustering/README.md).

## Command line

```bash
mvn -q -f java/bimax2/pom.xml -DincludeScope=runtime exec:java \
  -Dexec.mainClass=bimax.Bimax2 -Dexec.args="--min-rows 2 --min-cols 2 fixtures/disjoint.txt"
```

Prints one bicluster per line, `rows | columns`, indexes sorted. `--min-rows` and `--min-cols` default to 2. `--max` stops after that many biclusters. The public entry point in code is `bimax.ExactBiclusterer`.

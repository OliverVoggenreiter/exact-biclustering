# Exact biclustering

Exact enumeration of maximal biclusters in a binary matrix, from Oliver Voggenreiter's ETH Zurich doctorate (2014), plus the surrounding SuperBiclustering pipeline.

A bicluster here is an all-ones submatrix. The exact biclusters are the inclusion-maximal ones, which are the maximal bicliques of the bipartite graph with genes on one side and experiments on the other. The enumerator is Bron–Kerbosch adapted to that graph.

- Paper: Voggenreiter, Bleuler, Gruissem. *Exact biclustering algorithm for the analysis of large gene expression data sets.* BMC Bioinformatics 13 (Suppl 18), A10 (2012). [doi:10.1186/1471-2105-13-S18-A10](https://doi.org/10.1186/1471-2105-13-S18-A10)
- Thesis: *Biclustering for the Analysis of Global Regulatory Patterns in Large-Scale Gene Expression Data.* ETH Zurich, Diss. No. 21797, 2014. [doi:10.3929/ethz-a-010223063](https://doi.org/10.3929/ethz-a-010223063)

## Layout

| Path | What |
|---|---|
| `java/bimax2` | Enumeration core. `BronKerboschBipartiteV2` and the degeneracy-ordered `V3`. |
| `java/superbiclustering` | 2014 pipeline: generators, splitters, density, MinHash, filters. Not yet wired into a build. |

License: GPL-3. See `NOTICE.md` for where the sources came from.

## Status

The sources are imported and otherwise unchanged. Open work is tracked in [issues](https://github.com/OliverVoggenreiter/exact-biclustering/issues):

1. [#1](https://github.com/OliverVoggenreiter/exact-biclustering/issues/1) Maven build and CI for Bimax2
2. [#2](https://github.com/OliverVoggenreiter/exact-biclustering/issues/2) Synthetic fixtures and enumeration tests
3. [#3](https://github.com/OliverVoggenreiter/exact-biclustering/issues/3) Tidy the Bimax2 API once V2 and V3 agree
4. [#4](https://github.com/OliverVoggenreiter/exact-biclustering/issues/4) `HashBinaryMatrix` reports the wrong shape
5. [#5](https://github.com/OliverVoggenreiter/exact-biclustering/issues/5) Command-line demo for a text 0/1 matrix
6. [#6](https://github.com/OliverVoggenreiter/exact-biclustering/issues/6) Runtime and memory comparison
7. [#7](https://github.com/OliverVoggenreiter/exact-biclustering/issues/7) Build SuperBiclustering without vendored jars
8. [#8](https://github.com/OliverVoggenreiter/exact-biclustering/issues/8) CLI ignores `-o` and always writes `GSB.biclusters`
9. [#9](https://github.com/OliverVoggenreiter/exact-biclustering/issues/9) C++ port of the enumeration core
10. [#10](https://github.com/OliverVoggenreiter/exact-biclustering/issues/10) GitHub Pages summary, examples, in-browser runner
11. [#11](https://github.com/OliverVoggenreiter/exact-biclustering/issues/11) Document the SuperBiclustering pipelines

## Build

Bimax2 is a Java 17 Maven module. From the repository root:

```bash
mvn -B -f java/bimax2/pom.xml test
```

`fixtures/` holds the synthetic matrices those tests lock. SuperBiclustering is imported but not on the build yet.

## Command line

```bash
mvn -q -f java/bimax2/pom.xml -DincludeScope=runtime exec:java \
  -Dexec.mainClass=bimax.Bimax2 -Dexec.args="--min-rows 2 --min-cols 2 fixtures/disjoint.txt"
```

Prints one bicluster per line, `rows | columns`, indexes sorted. `--min-rows` and `--min-cols` default to 2. `--max` stops after that many biclusters. The public entry point in code is `bimax.ExactBiclusterer`.

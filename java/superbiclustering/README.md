# SuperBiclustering pipeline

This tree is the 2014 code that sits on top of exact enumeration. It is not, by itself, a statement of which composite produced which figure in the thesis. The source never names a thesis figure. What follows is only what the factory and the command line actually do.

`main.SuperBiclusterAlgorithm` always builds `SuperBiclusteringFactory.getBBKPlusGenerator`. The other factory methods are not selectable from the command line.

Defaults on the command line: `-s` minimum size 10, `-d` minimum density 0.9, `-c` one core. Inside `getBBKPlusGenerator` the enumerator itself is called with minimum size 5; `-s` is then applied again by `SmallBiclusterFilter`.

| Factory method | Stages, in order |
|---|---|
| `getBBKPlusGenerator` | `BipartiteBronKerboschPlusGenerator` (min size 5), MinHash, remove low significance, greedy expand, increase density, small-bicluster filter (`-s`), remove low significance again. This is the command-line pipeline. |
| `getSuperBiclusterer` | Restrictive generator, block splitter, MinHash, increase density, small-bicluster filter, remove low significance, greedy expand, increase density, remove low significance. |
| `getMinHashBiclusterer` | `BiclusterGenerator`, MinHash, increase density, small-bicluster filter, remove low significance. |
| `getGreedySplitterBiclusterer` | Restrictive generator, greedy block splitter, MinHash, greedy expand, increase density, small-bicluster filter, remove low significance. |
| `getRestrictedBiclusterer` | `RestrictedBiclusterGenerator`, MinHash, greedy expand, increase density, small-bicluster filter, remove low significance. |
| `getDegenerativeDrillBiclusterer` | Restrictive generator, degenerative drill, MinHash, increase density, small-bicluster filter, remove low significance, greedy expand, increase density, remove low significance. |

`-o` is the output path. The default file name is `BBKPlus.biclusters` (Java serialization, same writer as before). Several input matrices with one `-o` are refused. Several inputs and no `-o` write `BBKPlus-1.biclusters`, `BBKPlus-2.biclusters`, and so on.

```bash
mvn -B -f java/superbiclustering/pom.xml test
```

Dependencies are `args4j` and `slf4j-simple` from Maven Central. The jars that used to be checked into `lib/` are not in this repository.

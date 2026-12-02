# Runtime snapshot

Not a performance gate. Counts are the check; times are one informal sample.

Command: `mvn -q -f java/bimax2/pom.xml -DincludeScope=runtime compile exec:java -Dexec.mainClass=bimax.Benchmark`

Each cell is the mean of 40 runs. Minimum size is 2×2. The matrices are synthetic, seeded, and the same object is reused, so the later runs sit in cache. Harness: `bimax.Benchmark`.

Machine: Linux x86_64, OpenJDK 17.0.20.1 (Debian), one core of a shared sandbox, 2026-12-02.

| rows | cols | density | backend | version | biclusters | avg ms |
|---|---|---|---|---|---|---|
| 12 | 12 | 0.12 | bitset | V2 | 1 | 0.227 |
| 12 | 12 | 0.12 | bitset | V3 | 1 | 0.107 |
| 12 | 12 | 0.12 | hash | V2 | 1 | 0.214 |
| 12 | 12 | 0.12 | hash | V3 | 1 | 0.144 |
| 12 | 12 | 0.26 | bitset | V2 | 9 | 0.038 |
| 12 | 12 | 0.26 | bitset | V3 | 9 | 0.154 |
| 12 | 12 | 0.26 | hash | V2 | 9 | 0.073 |
| 12 | 12 | 0.26 | hash | V3 | 9 | 0.083 |
| 16 | 16 | 0.11 | bitset | V2 | 1 | 0.018 |
| 16 | 16 | 0.11 | bitset | V3 | 1 | 0.021 |
| 16 | 16 | 0.11 | hash | V2 | 1 | 0.078 |
| 16 | 16 | 0.11 | hash | V3 | 1 | 0.030 |
| 16 | 16 | 0.25 | bitset | V2 | 23 | 0.109 |
| 16 | 16 | 0.25 | bitset | V3 | 23 | 0.087 |
| 16 | 16 | 0.25 | hash | V2 | 23 | 0.111 |
| 16 | 16 | 0.25 | hash | V3 | 23 | 0.108 |
| 20 | 14 | 0.11 | bitset | V2 | 3 | 0.022 |
| 20 | 14 | 0.11 | bitset | V3 | 3 | 0.022 |
| 20 | 14 | 0.11 | hash | V2 | 3 | 0.022 |
| 20 | 14 | 0.11 | hash | V3 | 3 | 0.023 |
| 20 | 14 | 0.24 | bitset | V2 | 29 | 0.085 |
| 20 | 14 | 0.24 | bitset | V3 | 29 | 0.100 |
| 20 | 14 | 0.24 | hash | V2 | 29 | 0.082 |
| 20 | 14 | 0.24 | hash | V3 | 29 | 0.107 |

On these sizes every backend and both traversals returned the same count. The times are too small, and too close to the timer noise, to rank V2 against V3 or hash against bitset. A larger comparison belongs in a later run of the same harness, not in this table.

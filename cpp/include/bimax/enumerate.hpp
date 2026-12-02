/* Exact biclustering — maximal all-ones submatrices.
 * Copyright (C) 2014-2026 Oliver Voggenreiter
 *
 * This program is free software: you can redistribute it and/or
 * modify it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of
 * the License, or (at your option) any later version.
 */

#pragma once

#include <string>
#include <utility>
#include <vector>

namespace bimax {

struct Bicluster {
  std::vector<int> rows;
  std::vector<int> columns;
};

// Inclusion-maximal all-ones submatrices with at least min_rows and
// min_columns. The set matches BronKerboschBipartite in the Java module.
// The traversal itself is column-closure enumeration, not a line-by-line
// copy of the Java search, so the order can differ.
std::vector<Bicluster> enumerate(const std::vector<std::string>& matrix, int min_rows, int min_columns);

}  // namespace bimax

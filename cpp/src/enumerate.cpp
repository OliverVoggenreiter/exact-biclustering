#include "bimax/enumerate.hpp"

#include <algorithm>
#include <stdexcept>

namespace bimax {
namespace {

bool covers(const std::vector<std::string>& matrix, const std::vector<int>& rows, int column) {
  for (int row : rows) {
    if (matrix[row][column] != '1') {
      return false;
    }
  }
  return true;
}

}  // namespace

std::vector<Bicluster> enumerate(const std::vector<std::string>& matrix, int min_rows, int min_columns) {
  if (matrix.empty()) {
    throw std::invalid_argument("matrix is empty");
  }
  const int num_columns = static_cast<int>(matrix[0].size());
  for (const std::string& row : matrix) {
    if (static_cast<int>(row.size()) != num_columns) {
      throw std::invalid_argument("ragged matrix");
    }
    for (char bit : row) {
      if (bit != '0' && bit != '1') {
        throw std::invalid_argument("matrix contains a character other than 0 or 1");
      }
    }
  }
  if (min_rows <= 0 || min_columns <= 0) {
    throw std::invalid_argument("minimum size must be positive");
  }

  const int num_rows = static_cast<int>(matrix.size());
  std::vector<int> all_rows(num_rows);
  for (int row = 0; row < num_rows; ++row) {
    all_rows[row] = row;
  }

  std::vector<Bicluster> found;
  std::vector<int> chosen;
  const auto visit = [&](auto&& self, const std::vector<int>& rows, int next_column) -> void {
    if (static_cast<int>(rows.size()) >= min_rows && static_cast<int>(chosen.size()) >= min_columns) {
      bool maximal = true;
      for (int column = 0; column < num_columns; ++column) {
        if (std::binary_search(chosen.begin(), chosen.end(), column)) {
          continue;
        }
        if (covers(matrix, rows, column)) {
          maximal = false;
          break;
        }
      }
      if (maximal) {
        found.push_back(Bicluster{rows, chosen});
      }
    }
    for (int column = next_column; column < num_columns; ++column) {
      std::vector<int> narrowed;
      narrowed.reserve(rows.size());
      for (int row : rows) {
        if (matrix[row][column] == '1') {
          narrowed.push_back(row);
        }
      }
      if (static_cast<int>(narrowed.size()) < min_rows) {
        continue;
      }
      chosen.push_back(column);
      self(self, narrowed, column + 1);
      chosen.pop_back();
    }
  };
  visit(visit, all_rows, 0);
  return found;
}

}  // namespace bimax

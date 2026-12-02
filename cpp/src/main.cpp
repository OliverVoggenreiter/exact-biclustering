#include "bimax/enumerate.hpp"

#include <fstream>
#include <iostream>
#include <sstream>
#include <string>

namespace {

void usage() {
  std::cerr << "Usage: bimax [--min-rows N] [--min-cols N] [file]\n";
}

std::vector<std::string> read_matrix(std::istream& input) {
  std::vector<std::string> rows;
  std::string line;
  while (std::getline(input, line)) {
    if (!line.empty() && line.back() == '\r') {
      line.pop_back();
    }
    if (line.empty() || line[0] == '#') {
      continue;
    }
    rows.push_back(line);
  }
  return rows;
}

}  // namespace

int main(int argc, char** argv) {
  int min_rows = 2;
  int min_cols = 2;
  std::string path;
  for (int i = 1; i < argc; ++i) {
    std::string arg = argv[i];
    if (arg == "--min-rows" || arg == "--min-cols") {
      if (i + 1 >= argc) {
        usage();
        return 1;
      }
      int value = std::stoi(argv[++i]);
      if (value <= 0) {
        std::cerr << arg << " must be positive\n";
        return 1;
      }
      if (arg == "--min-rows") {
        min_rows = value;
      } else {
        min_cols = value;
      }
    } else if (arg == "-h" || arg == "--help") {
      usage();
      return 0;
    } else if (!arg.empty() && arg[0] == '-') {
      std::cerr << "Unknown option: " << arg << "\n";
      usage();
      return 1;
    } else if (!path.empty()) {
      std::cerr << "Only one matrix file is accepted\n";
      return 1;
    } else {
      path = arg;
    }
  }

  std::vector<std::string> matrix;
  try {
    if (path.empty() || path == "-") {
      matrix = read_matrix(std::cin);
    } else {
      std::ifstream input(path);
      if (!input) {
        std::cerr << "Cannot read " << path << "\n";
        return 1;
      }
      matrix = read_matrix(input);
    }
    for (const bimax::Bicluster& bicluster : bimax::enumerate(matrix, min_rows, min_cols)) {
      for (size_t i = 0; i < bicluster.rows.size(); ++i) {
        if (i > 0) {
          std::cout << ',';
        }
        std::cout << bicluster.rows[i];
      }
      std::cout << " | ";
      for (size_t i = 0; i < bicluster.columns.size(); ++i) {
        if (i > 0) {
          std::cout << ',';
        }
        std::cout << bicluster.columns[i];
      }
      std::cout << '\n';
    }
  } catch (const std::exception& exception) {
    std::cerr << exception.what() << '\n';
    return 1;
  }
  return 0;
}

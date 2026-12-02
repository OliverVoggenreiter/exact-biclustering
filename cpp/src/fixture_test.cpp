#include "bimax/enumerate.hpp"

#include <algorithm>
#include <filesystem>
#include <fstream>
#include <iostream>
#include <sstream>
#include <string>

namespace {

std::string signature(const bimax::Bicluster& bicluster) {
  std::ostringstream out;
  for (size_t i = 0; i < bicluster.rows.size(); ++i) {
    if (i > 0) {
      out << ',';
    }
    out << bicluster.rows[i];
  }
  out << " | ";
  for (size_t i = 0; i < bicluster.columns.size(); ++i) {
    if (i > 0) {
      out << ',';
    }
    out << bicluster.columns[i];
  }
  return out.str();
}

std::vector<std::string> load_lines(const std::filesystem::path& path, bool keep_blank) {
  std::ifstream input(path);
  if (!input) {
    throw std::runtime_error("cannot read " + path.string());
  }
  std::vector<std::string> lines;
  std::string line;
  while (std::getline(input, line)) {
    if (!line.empty() && line.back() == '\r') {
      line.pop_back();
    }
    if (!keep_blank && (line.empty() || line[0] == '#')) {
      continue;
    }
    if (keep_blank && line.empty()) {
      continue;
    }
    lines.push_back(line);
  }
  return lines;
}

}  // namespace

int main(int argc, char** argv) {
  if (argc != 2) {
    std::cerr << "usage: bimax_fixtures <fixtures-dir>\n";
    return 2;
  }
  int checked = 0;
  for (const auto& entry : std::filesystem::directory_iterator(argv[1])) {
    if (entry.path().extension() != ".txt") {
      continue;
    }
    auto expected_path = entry.path();
    expected_path.replace_extension(".expected");
    if (!std::filesystem::exists(expected_path)) {
      continue;
    }
    std::vector<std::string> got;
    for (const bimax::Bicluster& bicluster : bimax::enumerate(load_lines(entry.path(), false), 2, 2)) {
      got.push_back(signature(bicluster));
    }
    std::vector<std::string> expected = load_lines(expected_path, true);
    std::sort(got.begin(), got.end());
    std::sort(expected.begin(), expected.end());
    if (got != expected) {
      std::cerr << entry.path().filename() << " mismatch\n";
      return 1;
    }
    ++checked;
  }
  if (checked < 5) {
    std::cerr << "expected at least 5 fixtures, checked " << checked << "\n";
    return 1;
  }
  std::cout << "checked " << checked << " fixtures\n";
  return 0;
}

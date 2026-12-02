/* Exact biclustering in the browser.
 * Copyright (C) 2014-2026 Oliver Voggenreiter
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Same set of biclusters as the Java Bron–Kerbosch enumerator.
 * Column-closure traversal; order is not significant.
 */
(function (root) {
  function enumerateMaximal(matrix, minRows, minCols) {
    if (!matrix.length) {
      throw new Error("matrix is empty");
    }
    var numColumns = matrix[0].length;
    for (var r = 0; r < matrix.length; r++) {
      if (matrix[r].length !== numColumns) {
        throw new Error("ragged matrix");
      }
      if (!/^[01]+$/.test(matrix[r])) {
        throw new Error("matrix contains a character other than 0 or 1");
      }
    }
    if (minRows <= 0 || minCols <= 0) {
      throw new Error("minimum size must be positive");
    }
    var found = [];
    var chosen = [];
    function covers(rows, column) {
      for (var i = 0; i < rows.length; i++) {
        if (matrix[rows[i]][column] !== "1") {
          return false;
        }
      }
      return true;
    }
    function visit(rows, nextColumn) {
      if (rows.length >= minRows && chosen.length >= minCols) {
        var maximal = true;
        for (var column = 0; column < numColumns; column++) {
          if (chosen.indexOf(column) !== -1) {
            continue;
          }
          if (covers(rows, column)) {
            maximal = false;
            break;
          }
        }
        if (maximal) {
          found.push({ rows: rows.slice(), columns: chosen.slice() });
        }
      }
      for (var column = nextColumn; column < numColumns; column++) {
        var narrowed = [];
        for (var i = 0; i < rows.length; i++) {
          if (matrix[rows[i]][column] === "1") {
            narrowed.push(rows[i]);
          }
        }
        if (narrowed.length < minRows) {
          continue;
        }
        chosen.push(column);
        visit(narrowed, column + 1);
        chosen.pop();
      }
    }
    var allRows = [];
    for (var row = 0; row < matrix.length; row++) {
      allRows.push(row);
    }
    visit(allRows, 0);
    return found;
  }

  function formatBicluster(bicluster) {
    return bicluster.rows.join(",") + " | " + bicluster.columns.join(",");
  }

  var api = { enumerateMaximal: enumerateMaximal, formatBicluster: formatBicluster };
  if (typeof module !== "undefined" && module.exports) {
    module.exports = api;
  } else {
    root.bimax = api;
  }
})(typeof globalThis !== "undefined" ? globalThis : this);

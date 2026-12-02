#!/usr/bin/env node
const fs = require("fs");
const path = require("path");
const { enumerateMaximal, formatBicluster } = require("./bimax.js");

const fixtures = path.resolve(__dirname, "../fixtures");
let checked = 0;
for (const name of fs.readdirSync(fixtures)) {
  if (!name.endsWith(".txt")) {
    continue;
  }
  const expectedPath = path.join(fixtures, name.replace(/\.txt$/, ".expected"));
  if (!fs.existsSync(expectedPath)) {
    continue;
  }
  const matrix = fs
    .readFileSync(path.join(fixtures, name), "utf8")
    .split(/\r?\n/)
    .map((line) => line.trim())
    .filter((line) => line && !line.startsWith("#"));
  const got = enumerateMaximal(matrix, 2, 2)
    .map(formatBicluster)
    .sort();
  const expected = fs
    .readFileSync(expectedPath, "utf8")
    .split(/\r?\n/)
    .filter((line) => line.length > 0)
    .sort();
  if (got.join("\n") !== expected.join("\n")) {
    console.error(name + " mismatch");
    console.error("got: " + got.join(" | "));
    console.error("expected: " + expected.join(" | "));
    process.exit(1);
  }
  checked += 1;
}
if (checked < 5) {
  console.error("expected at least 5 fixtures, checked " + checked);
  process.exit(1);
}
console.log("checked " + checked + " fixtures");

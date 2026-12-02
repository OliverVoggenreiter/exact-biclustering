package bipartite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import datatype.bicluster.Bicluster;
import datatype.matrix.BitSetBinaryMatrix;
import util.BitSetBinaryMatrixFactory;

/**
 * Locks the set of inclusion-maximal all-ones submatrices. Order is ignored.
 * V2 is the reference traversal; V3 is the degeneracy-ordered traversal.
 */
class EnumerationTest {

	private static final int MIN = 2;

	static Stream<String> fixtureNames() {
		return Stream.of("disjoint.txt", "full3.txt", "overlap.txt", "corners.txt", "diagonal.txt");
	}

	@ParameterizedTest
	@MethodSource("fixtureNames")
	void fixturesMatchOracleAndBothVersions(String name) throws IOException {
		BitSetBinaryMatrix matrix = readFixture(name);
		assertAgrees(matrix, MIN, MIN);
	}

	@Test
	void randomMatricesUpTo6By6MatchOracle() {
		for (int rows = MIN; rows <= 6; rows++) {
			for (int cols = MIN; cols <= 6; cols++) {
				for (int seed = 1; seed <= 4; seed++) {
					assertAgrees(randomMatrix(rows, cols, seed * 17 + rows * 31 + cols), MIN, MIN);
				}
			}
		}
	}

	@Test
	void minimumSizeOneAgreesOnASmallMatrix() {
		assertAgrees(randomMatrix(4, 4, 99), 1, 1);
	}

	@Test
	void diagonalHasNoBiclusterOfSizeTwo() throws IOException {
		BitSetBinaryMatrix matrix = readFixture("diagonal.txt");
		assertEquals(Set.of(), enumerate(new BronKerboschBipartiteV2(), matrix, MIN, MIN));
		assertEquals(Set.of(), enumerate(new BronKerboschBipartiteV3(), matrix, MIN, MIN));
	}

	@Test
	void rejectsNonPositiveOrTooLargeMinimums() {
		BitSetBinaryMatrix matrix = new BitSetBinaryMatrix(3, 4);
		assertThrows(IllegalArgumentException.class, () -> enumerate(new BronKerboschBipartiteV2(), matrix, 0, 2));
		assertThrows(IllegalArgumentException.class, () -> enumerate(new BronKerboschBipartiteV2(), matrix, 2, 0));
		assertThrows(IllegalArgumentException.class, () -> enumerate(new BronKerboschBipartiteV3(), matrix, 4, 2));
		assertThrows(IllegalArgumentException.class, () -> enumerate(new BronKerboschBipartiteV3(), matrix, 2, 5));
	}

	@Test
	void nullMatrixIsRejected() {
		BronKerboschBipartite algorithm = new BronKerboschBipartiteV3();
		algorithm.setMinRows(1);
		algorithm.setMinColumns(1);
		assertThrows(IllegalArgumentException.class,
				() -> algorithm.findBiclusters(null, new BitSetBinaryMatrixFactory()));
	}

	private static void assertAgrees(BitSetBinaryMatrix matrix, int minRows, int minCols) {
		Set<String> expected = oracle(matrix, minRows, minCols);
		Set<String> v2 = enumerate(new BronKerboschBipartiteV2(), matrix, minRows, minCols);
		Set<String> v3 = enumerate(new BronKerboschBipartiteV3(), matrix, minRows, minCols);
		assertEquals(expected, v2, () -> "V2 disagrees with the oracle\n" + render(matrix));
		assertEquals(expected, v3, () -> "V3 disagrees with the oracle\n" + render(matrix));
		for (String signature : v2) {
			assertTrue(isAllOnesAndMaximal(matrix, signature, minRows, minCols), signature);
		}
	}

	private static Set<String> enumerate(BronKerboschBipartite algorithm, BitSetBinaryMatrix matrix, int minRows,
			int minCols) {
		algorithm.setMinRows(minRows);
		algorithm.setMinColumns(minCols);
		List<Bicluster> found = algorithm.findBiclusters(matrix, new BitSetBinaryMatrixFactory());
		Set<String> signatures = new HashSet<>();
		for (Bicluster bicluster : found) {
			String signature = signature(bicluster.getRows(), bicluster.getColumns());
			assertTrue(signatures.add(signature), "duplicate bicluster " + signature);
		}
		return signatures;
	}

	private static Set<String> oracle(BitSetBinaryMatrix matrix, int minRows, int minCols) {
		int numRows = matrix.getNumRows();
		int numCols = matrix.getNumColumns();
		Set<String> expected = new HashSet<>();
		int rowLimit = 1 << numRows;
		int colLimit = 1 << numCols;
		for (int rowMask = 1; rowMask < rowLimit; rowMask++) {
			if (Integer.bitCount(rowMask) < minRows) {
				continue;
			}
			for (int colMask = 1; colMask < colLimit; colMask++) {
				if (Integer.bitCount(colMask) < minCols) {
					continue;
				}
				if (maximalAllOnes(matrix, rowMask, colMask)) {
					expected.add(signature(indices(rowMask), indices(colMask)));
				}
			}
		}
		return expected;
	}

	private static boolean maximalAllOnes(BitSetBinaryMatrix matrix, int rowMask, int colMask) {
		if (!blockIsAllOnes(matrix, rowMask, colMask)) {
			return false;
		}
		int numRows = matrix.getNumRows();
		int numCols = matrix.getNumColumns();
		for (int row = 0; row < numRows; row++) {
			if (((rowMask >> row) & 1) == 1) {
				continue;
			}
			if (rowCovers(matrix, row, colMask)) {
				return false;
			}
		}
		for (int col = 0; col < numCols; col++) {
			if (((colMask >> col) & 1) == 1) {
				continue;
			}
			if (columnCovers(matrix, rowMask, col)) {
				return false;
			}
		}
		return true;
	}

	private static boolean isAllOnesAndMaximal(BitSetBinaryMatrix matrix, String signature, int minRows, int minCols) {
		String[] parts = signature.split("\\|", -1);
		int rowMask = mask(parts[0]);
		int colMask = mask(parts[1]);
		return Integer.bitCount(rowMask) >= minRows && Integer.bitCount(colMask) >= minCols
				&& maximalAllOnes(matrix, rowMask, colMask);
	}

	private static boolean blockIsAllOnes(BitSetBinaryMatrix matrix, int rowMask, int colMask) {
		int numRows = matrix.getNumRows();
		int numCols = matrix.getNumColumns();
		for (int row = 0; row < numRows; row++) {
			if (((rowMask >> row) & 1) == 0) {
				continue;
			}
			for (int col = 0; col < numCols; col++) {
				if (((colMask >> col) & 1) == 1 && !matrix.get(row, col)) {
					return false;
				}
			}
		}
		return true;
	}

	private static boolean rowCovers(BitSetBinaryMatrix matrix, int row, int colMask) {
		int numCols = matrix.getNumColumns();
		for (int col = 0; col < numCols; col++) {
			if (((colMask >> col) & 1) == 1 && !matrix.get(row, col)) {
				return false;
			}
		}
		return true;
	}

	private static boolean columnCovers(BitSetBinaryMatrix matrix, int rowMask, int col) {
		int numRows = matrix.getNumRows();
		for (int row = 0; row < numRows; row++) {
			if (((rowMask >> row) & 1) == 1 && !matrix.get(row, col)) {
				return false;
			}
		}
		return true;
	}

	private static BitSetBinaryMatrix randomMatrix(int numRows, int numCols, int seed) {
		BitSetBinaryMatrix matrix = new BitSetBinaryMatrix(numRows, numCols);
		int state = seed == 0 ? 1 : seed;
		for (int row = 0; row < numRows; row++) {
			for (int col = 0; col < numCols; col++) {
				state = state * 1103515245 + 12345;
				if (((state >>> 16) & 1) == 1) {
					matrix.set(row, col);
				}
			}
		}
		return matrix;
	}

	private static BitSetBinaryMatrix readFixture(String name) throws IOException {
		List<String> lines = Files.readAllLines(fixturesDir().resolve(name));
		List<String> rows = new ArrayList<>();
		for (String line : lines) {
			String trimmed = line.trim();
			if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
				rows.add(trimmed);
			}
		}
		int numCols = rows.get(0).length();
		BitSetBinaryMatrix matrix = new BitSetBinaryMatrix(rows.size(), numCols);
		for (int row = 0; row < rows.size(); row++) {
			String line = rows.get(row);
			if (line.length() != numCols) {
				throw new IllegalArgumentException(name + " has a ragged row");
			}
			for (int col = 0; col < numCols; col++) {
				char bit = line.charAt(col);
				if (bit == '1') {
					matrix.set(row, col);
				} else if (bit != '0') {
					throw new IllegalArgumentException(name + " contains '" + bit + "'");
				}
			}
		}
		return matrix;
	}

	private static Path fixturesDir() {
		Path cwd = Path.of("").toAbsolutePath();
		Path direct = cwd.resolve("fixtures");
		if (Files.isDirectory(direct)) {
			return direct;
		}
		Path fromModule = cwd.resolve("../../fixtures").normalize();
		if (Files.isDirectory(fromModule)) {
			return fromModule;
		}
		throw new IllegalStateException("fixtures directory not found from " + cwd);
	}

	private static String signature(Collection<Integer> rows, Collection<Integer> columns) {
		return join(rows) + "|" + join(columns);
	}

	private static String join(Collection<Integer> indexes) {
		TreeSet<Integer> sorted = new TreeSet<>(indexes);
		StringBuilder builder = new StringBuilder();
		for (Integer index : sorted) {
			if (builder.length() > 0) {
				builder.append(',');
			}
			builder.append(index);
		}
		return builder.toString();
	}

	private static List<Integer> indices(int mask) {
		List<Integer> indexes = new ArrayList<>();
		for (int bit = 0; mask != 0; bit++, mask >>>= 1) {
			if ((mask & 1) == 1) {
				indexes.add(bit);
			}
		}
		return indexes;
	}

	private static int mask(String csv) {
		if (csv.isEmpty()) {
			return 0;
		}
		int mask = 0;
		for (String part : csv.split(",")) {
			mask |= 1 << Integer.parseInt(part);
		}
		return mask;
	}

	private static String render(BitSetBinaryMatrix matrix) {
		StringBuilder builder = new StringBuilder();
		for (int row = 0; row < matrix.getNumRows(); row++) {
			for (int col = 0; col < matrix.getNumColumns(); col++) {
				builder.append(matrix.get(row, col) ? '1' : '0');
			}
			builder.append('\n');
		}
		return builder.toString();
	}
}

package bimax;

import bipartite.BronKerboschBipartite;
import bipartite.BronKerboschBipartiteV2;
import bipartite.BronKerboschBipartiteV3;
import datatype.matrix.BinaryMatrix;
import datatype.matrix.BitSetBinaryMatrix;
import datatype.matrix.HashBinaryMatrix;
import util.BinaryMatrixFactory;
import util.BitSetBinaryMatrixFactory;
import util.HashSetBinaryMatrixFactory;

/**
 * Informal timing snapshot. Not part of the unit tests.
 * Run: mvn -q -f java/bimax2/pom.xml -DincludeScope=runtime exec:java -Dexec.mainClass=bimax.Benchmark
 */
public class Benchmark {

	public static void main(String[] args) {
		int[][] shapes = { { 12, 12 }, { 16, 16 }, { 20, 14 } };
		double[] densities = { 0.15, 0.30 };
		System.out.println("rows\tcols\tdensity\tbackend\tversion\tbiclusters\tavg_ms");
		for (int[] shape : shapes) {
			for (double density : densities) {
				BitSetBinaryMatrix bitset = randomBitSet(shape[0], shape[1], density, 42);
				HashBinaryMatrix hash = copyHash(bitset);
				int bitV2 = time("V2", new BitSetBinaryMatrixFactory(), bitset);
				int bitV3 = time("V3", new BitSetBinaryMatrixFactory(), bitset);
				int hashV2 = time("V2", new HashSetBinaryMatrixFactory(), hash);
				int hashV3 = time("V3", new HashSetBinaryMatrixFactory(), hash);
				if (bitV2 != bitV3 || bitV2 != hashV2 || bitV2 != hashV3) {
					throw new IllegalStateException("counts diverged for " + shape[0] + "x" + shape[1] + " d=" + density
							+ " bitV2=" + bitV2 + " bitV3=" + bitV3 + " hashV2=" + hashV2 + " hashV3=" + hashV3);
				}
			}
		}
	}

	private static int time(String version, BinaryMatrixFactory factory, BinaryMatrix matrix) {
		BronKerboschBipartite algorithm = "V2".equals(version) ? new BronKerboschBipartiteV2()
				: new BronKerboschBipartiteV3();
		algorithm.setMinRows(2);
		algorithm.setMinColumns(2);
		long start = System.nanoTime();
		int count = 0;
		int repeats = 40;
		for (int i = 0; i < repeats; i++) {
			count = algorithm.findBiclusters(matrix, factory).size();
		}
		double ms = (System.nanoTime() - start) / 1_000_000.0 / repeats;
		String backend = matrix instanceof HashBinaryMatrix ? "hash" : "bitset";
		System.out.printf("%d\t%d\t%s\t%s\t%s\t%d\t%.3f%n", matrix.getNumRows(), matrix.getNumColumns(),
				density(matrix), backend, version, count, ms);
		return count;
	}

	private static String density(BinaryMatrix matrix) {
		int ones = 0;
		for (int row = 0; row < matrix.getNumRows(); row++) {
			for (int column = 0; column < matrix.getNumColumns(); column++) {
				if (matrix.get(row, column)) {
					ones++;
				}
			}
		}
		return String.format("%.2f", ones / (double) (matrix.getNumRows() * matrix.getNumColumns()));
	}

	private static BitSetBinaryMatrix randomBitSet(int rows, int cols, double density, int seed) {
		BitSetBinaryMatrix matrix = new BitSetBinaryMatrix(rows, cols);
		int state = seed;
		for (int row = 0; row < rows; row++) {
			for (int column = 0; column < cols; column++) {
				state = state * 1103515245 + 12345;
				if (((state >>> 16) & 0xffff) / 65536.0 < density) {
					matrix.set(row, column);
				}
			}
		}
		return matrix;
	}

	private static HashBinaryMatrix copyHash(BitSetBinaryMatrix source) {
		HashBinaryMatrix copy = new HashBinaryMatrix(source.getNumRows(), source.getNumColumns());
		for (int row = 0; row < source.getNumRows(); row++) {
			for (int column = 0; column < source.getNumColumns(); column++) {
				if (source.get(row, column)) {
					copy.set(row, column);
				}
			}
		}
		return copy;
	}
}

package bimax;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeSet;

import bipartite.BronKerboschBipartite;
import bipartite.BronKerboschBipartiteV3;
import datatype.bicluster.Bicluster;
import datatype.matrix.BinaryMatrix;
import util.BitSetBinaryMatrixFactory;

/**
 * Entry point for exact enumeration. Each call builds a fresh
 * {@link BronKerboschBipartiteV3}, so the search state is not reused.
 * {@link BronKerboschBipartiteV2} remains available for comparison.
 */
public final class ExactBiclusterer {

	private final int minRows;
	private final int minColumns;
	private final long maxBiclusters;

	private ExactBiclusterer(int minRows, int minColumns, long maxBiclusters) {
		this.minRows = minRows;
		this.minColumns = minColumns;
		this.maxBiclusters = maxBiclusters;
	}

	public static Builder builder() {
		return new Builder();
	}

	public List<Bicluster> find(BinaryMatrix matrix) {
		BronKerboschBipartite algorithm = new BronKerboschBipartiteV3();
		algorithm.setMinRows(minRows);
		algorithm.setMinColumns(minColumns);
		algorithm.setMaxBiclusters(maxBiclusters);
		return algorithm.findBiclusters(matrix, new BitSetBinaryMatrixFactory());
	}

	/**
	 * Each element is {@code {sorted row indexes, sorted column indexes}}.
	 */
	public List<int[][]> findIndexPairs(BinaryMatrix matrix) {
		List<Bicluster> biclusters = find(matrix);
		List<int[][]> pairs = new ArrayList<>(biclusters.size());
		for (Bicluster bicluster : biclusters) {
			pairs.add(new int[][] { sorted(bicluster.getRows()), sorted(bicluster.getColumns()) });
		}
		return pairs;
	}

	public static String format(int[] rows, int[] columns) {
		return join(rows) + " | " + join(columns);
	}

	private static int[] sorted(Collection<Integer> indexes) {
		TreeSet<Integer> ordered = new TreeSet<>(indexes);
		int[] values = new int[ordered.size()];
		int i = 0;
		for (Integer index : ordered) {
			values[i++] = index;
		}
		return values;
	}

	private static String join(int[] indexes) {
		StringBuilder builder = new StringBuilder();
		for (int i = 0; i < indexes.length; i++) {
			if (i > 0) {
				builder.append(',');
			}
			builder.append(indexes[i]);
		}
		return builder.toString();
	}

	public static final class Builder {
		private int minRows = 1;
		private int minColumns = 1;
		private long maxBiclusters = Long.MAX_VALUE;

		public Builder minRows(int minRows) {
			this.minRows = minRows;
			return this;
		}

		public Builder minColumns(int minColumns) {
			this.minColumns = minColumns;
			return this;
		}

		public Builder maxBiclusters(long maxBiclusters) {
			this.maxBiclusters = maxBiclusters;
			return this;
		}

		public ExactBiclusterer build() {
			if (minRows <= 0 || minColumns <= 0) {
				throw new IllegalArgumentException("minimum size must be positive");
			}
			if (maxBiclusters <= 0) {
				throw new IllegalArgumentException("maxBiclusters must be positive");
			}
			return new ExactBiclusterer(minRows, minColumns, maxBiclusters);
		}
	}
}

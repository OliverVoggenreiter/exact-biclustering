package datatype.matrix;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Sparse binary matrix. The shape is explicit: a row or column of zeros still
 * counts toward {@link #getNumRows()} and {@link #getNumColumns()}. {@code set}
 * past the current bound grows the shape. Clearing a 1 does not shrink it.
 */
public class HashBinaryMatrix implements BinaryMatrix {

	private static final long serialVersionUID = 1L;
	private Map<Integer, Set<Integer>> data;
	private Map<Integer, Integer> columnCounts;
	private int numRows;
	private int numColumns;

	public HashBinaryMatrix() {
		this(0, 0);
	}

	public HashBinaryMatrix(int numRows, int numColumns) {
		if (numRows < 0 || numColumns < 0) {
			throw new IllegalArgumentException("dimensions must be non-negative");
		}
		this.numRows = numRows;
		this.numColumns = numColumns;
		data = new HashMap<>();
		columnCounts = new HashMap<>();
	}

	@Override
	public int getNumRows() {
		return numRows;
	}

	@Override
	public int getNumColumns() {
		return numColumns;
	}

	@Override
	public boolean get(int rowIndex, int columnIndex) {
		check(rowIndex, columnIndex);
		return data.containsKey(rowIndex) && data.get(rowIndex).contains(columnIndex);
	}

	@Override
	public void set(int rowIndex, int columnIndex, boolean value) {
		if (rowIndex < 0 || columnIndex < 0) {
			throw new IndexOutOfBoundsException("negative index");
		}
		growToFit(rowIndex, columnIndex);
		if (value) {
			setOne(rowIndex, columnIndex);
		} else if (data.containsKey(rowIndex) && data.get(rowIndex).contains(columnIndex)) {
			data.get(rowIndex).remove(columnIndex);
			if (data.get(rowIndex).isEmpty()) {
				data.remove(rowIndex);
			}
			columnCounts.put(columnIndex, columnCounts.get(columnIndex) - 1);
			if (columnCounts.get(columnIndex) == 0) {
				columnCounts.remove(columnIndex);
			}
		}
	}

	@Override
	public void set(int rowIndex, int columnIndex) {
		if (rowIndex < 0 || columnIndex < 0) {
			throw new IndexOutOfBoundsException("negative index");
		}
		growToFit(rowIndex, columnIndex);
		setOne(rowIndex, columnIndex);
	}

	private void growToFit(int rowIndex, int columnIndex) {
		if (rowIndex >= numRows) {
			numRows = rowIndex + 1;
		}
		if (columnIndex >= numColumns) {
			numColumns = columnIndex + 1;
		}
	}

	private void setOne(int rowIndex, int columnIndex) {
		if (data.containsKey(rowIndex) && data.get(rowIndex).contains(columnIndex)) {
			return;
		}
		if (!data.containsKey(rowIndex)) {
			data.put(rowIndex, new HashSet<>());
		}
		data.get(rowIndex).add(columnIndex);
		columnCounts.put(columnIndex, columnCounts.getOrDefault(columnIndex, 0) + 1);
	}

	@Override
	public float getDensity() {
		if (numRows == 0 || numColumns == 0) {
			return 0f;
		}
		int count = 0;
		for (Integer columnCount : columnCounts.values()) {
			count += columnCount;
		}
		return count / ((float) numRows * numColumns);
	}

	@Override
	// TODO: Can we do this more efficiently?
	public BinaryMatrix getSubMatrix(Collection<Integer> rows, Collection<Integer> columns) {
		HashBinaryMatrix subMatrix = new HashBinaryMatrix(rows.size(), columns.size());
		int dstRow = 0;
		for (int row : rows) {
			int dstColumn = 0;
			for (int column : columns) {
				if (get(row, column)) {
					subMatrix.set(dstRow, dstColumn);
				}
				dstColumn++;
			}
			dstRow++;
		}
		return subMatrix;
	}

	@Override
	public BinaryMatrix getSubRows(Collection<Integer> rows) {
		ArrayList<Integer> columns = new ArrayList<>(numColumns);
		for (int column = 0; column < numColumns; column++) {
			columns.add(column);
		}
		return getSubMatrix(rows, columns);
	}

	@Override
	public BinaryMatrix getSubColumns(Collection<Integer> columns) {
		ArrayList<Integer> rows = new ArrayList<>(numRows);
		for (int row = 0; row < numRows; row++) {
			rows.add(row);
		}
		return getSubMatrix(rows, columns);
	}

	@Override
	public String toString() {
		StringBuilder output = new StringBuilder();
		for (int row = 0; row < numRows; row++) {
			for (int column = 0; column < numColumns; column++) {
				if (column > 0) {
					output.append(' ');
				}
				output.append(containsOne(row, column) ? '1' : '0');
			}
			output.append('\n');
		}
		return output.toString();
	}

	private boolean containsOne(int rowIndex, int columnIndex) {
		return data.containsKey(rowIndex) && data.get(rowIndex).contains(columnIndex);
	}

	private void check(int rowIndex, int columnIndex) {
		if (rowIndex < 0 || rowIndex >= numRows) {
			throw new IndexOutOfBoundsException("invalid rowIndex");
		}
		if (columnIndex < 0 || columnIndex >= numColumns) {
			throw new IndexOutOfBoundsException("invalid columnIndex");
		}
	}

}

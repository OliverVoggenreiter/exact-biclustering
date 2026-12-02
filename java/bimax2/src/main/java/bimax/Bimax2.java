package bimax;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import datatype.matrix.BitSetBinaryMatrix;

/**
 * Reads a text 0/1 matrix and prints one maximal bicluster per line.
 *
 * <pre>
 * java -cp ... bimax.Bimax2 [--min-rows N] [--min-cols N] [--max N] [file]
 * </pre>
 *
 * Omit the file, or pass {@code -}, to read stdin. Each line is a row of
 * {@code 0} and {@code 1} with no separator. Output lines are
 * {@code rows | columns}, indexes sorted and comma-separated.
 */
public class Bimax2 {

	public static void main(String[] args) throws IOException {
		try {
			run(args);
		} catch (IllegalArgumentException exception) {
			System.err.println(exception.getMessage());
			usage(1);
		}
	}

	static void run(String[] args) throws IOException {
		int minRows = 2;
		int minCols = 2;
		long max = Long.MAX_VALUE;
		String path = null;
		for (int i = 0; i < args.length; i++) {
			String arg = args[i];
			if ("--min-rows".equals(arg)) {
				minRows = parsePositive(next(args, ++i), arg);
			} else if ("--min-cols".equals(arg)) {
				minCols = parsePositive(next(args, ++i), arg);
			} else if ("--max".equals(arg)) {
				max = parsePositiveLong(next(args, ++i), arg);
			} else if ("-h".equals(arg) || "--help".equals(arg)) {
				usage(0);
				return;
			} else if (arg.startsWith("-")) {
				System.err.println("Unknown option: " + arg);
				usage(1);
				return;
			} else if (path != null) {
				System.err.println("Only one matrix file is accepted");
				usage(1);
				return;
			} else {
				path = arg;
			}
		}
		List<String> lines = readLines(path);
		BitSetBinaryMatrix matrix = parseMatrix(lines);
		List<int[][]> biclusters = ExactBiclusterer.builder()
				.minRows(minRows)
				.minColumns(minCols)
				.maxBiclusters(max)
				.build()
				.findIndexPairs(matrix);
		for (int[][] bicluster : biclusters) {
			System.out.println(ExactBiclusterer.format(bicluster[0], bicluster[1]));
		}
	}

	private static String next(String[] args, int index) {
		if (index >= args.length) {
			throw new IllegalArgumentException("Missing value for option");
		}
		return args[index];
	}

	private static int parsePositive(String text, String option) {
		long value = parsePositiveLong(text, option);
		if (value > Integer.MAX_VALUE) {
			throw new IllegalArgumentException(option + " is too large");
		}
		return (int) value;
	}

	private static long parsePositiveLong(String text, String option) {
		try {
			long value = Long.parseLong(text);
			if (value <= 0) {
				throw new IllegalArgumentException(option + " must be positive");
			}
			return value;
		} catch (NumberFormatException exception) {
			throw new IllegalArgumentException(option + " is not an integer");
		}
	}

	static List<String> readLines(String path) throws IOException {
		if (path == null || "-".equals(path)) {
			List<String> lines = new ArrayList<>();
			try (BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
				String line;
				while ((line = reader.readLine()) != null) {
					lines.add(line);
				}
			}
			return lines;
		}
		return Files.readAllLines(Path.of(path));
	}

	static BitSetBinaryMatrix parseMatrix(List<String> rawLines) {
		List<String> rows = new ArrayList<>();
		for (String raw : rawLines) {
			String line = raw.trim();
			if (line.isEmpty() || line.startsWith("#")) {
				continue;
			}
			rows.add(line);
		}
		if (rows.isEmpty()) {
			throw new IllegalArgumentException("matrix is empty");
		}
		int numColumns = rows.get(0).length();
		BitSetBinaryMatrix matrix = new BitSetBinaryMatrix(rows.size(), numColumns);
		for (int row = 0; row < rows.size(); row++) {
			String line = rows.get(row);
			if (line.length() != numColumns) {
				throw new IllegalArgumentException("ragged row " + row);
			}
			for (int column = 0; column < numColumns; column++) {
				char bit = line.charAt(column);
				if (bit == '1') {
					matrix.set(row, column);
				} else if (bit != '0') {
					throw new IllegalArgumentException("row " + row + " contains '" + bit + "'");
				}
			}
		}
		return matrix;
	}

	private static void usage(int code) {
		System.err.println("Usage: bimax.Bimax2 [--min-rows N] [--min-cols N] [--max N] [file]");
		System.exit(code);
	}
}

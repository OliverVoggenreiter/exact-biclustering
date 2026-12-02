package bimax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;

import datatype.matrix.BitSetBinaryMatrix;

class BimaxCommandTest {

	@Test
	void parsesARectangularMatrix() {
		BitSetBinaryMatrix matrix = Bimax2.parseMatrix(List.of("# comment", "110", "001"));
		assertEquals(2, matrix.getNumRows());
		assertEquals(3, matrix.getNumColumns());
	}

	@Test
	void rejectsARaggedMatrix() {
		assertThrows(IllegalArgumentException.class, () -> Bimax2.parseMatrix(List.of("11", "1")));
	}

	@Test
	void printsSortedBiclustersForTheDisjointFixture() throws Exception {
		Path fixture = Path.of("fixtures/disjoint.txt");
		if (!Files.exists(fixture)) {
			fixture = Path.of("../../fixtures/disjoint.txt");
		}
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		PrintStream original = System.out;
		System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
		try {
			Bimax2.run(new String[] { "--min-rows", "2", "--min-cols", "2", fixture.toString() });
		} finally {
			System.setOut(original);
		}
		List<String> lines = List.of(buffer.toString(StandardCharsets.UTF_8).split("\n"));
		assertEquals(List.of("0,1 | 0,1", "2,3 | 2,3"), lines.stream().sorted().toList());
	}
}

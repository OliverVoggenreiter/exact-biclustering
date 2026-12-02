package main;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;

import org.junit.jupiter.api.Test;

import algorithms.generators.BipartiteBronKerboschPlusGenerator;
import datatype.bicluster.Bicluster;
import datatype.matrix.BitSetBinaryMatrix;

class SuperBiclusterAlgorithmTest {

	@Test
	void plusGeneratorKeepsAPlantedBlock() {
		BitSetBinaryMatrix matrix = new BitSetBinaryMatrix(6, 6);
		for (int row = 0; row < 5; row++) {
			for (int column = 0; column < 5; column++) {
				matrix.set(row, column);
			}
		}
		matrix.set(5, 5);
		Collection<? extends Bicluster> found = new BipartiteBronKerboschPlusGenerator().setMinSize(4).setCoreCount(1)
				.createCandidates(matrix);
		assertFalse(found.isEmpty());
		boolean planted = false;
		for (Bicluster bicluster : found) {
			if (bicluster.getNumberOfRows() >= 4 && bicluster.getNumberOfColumns() >= 4) {
				planted = true;
			}
		}
		assertTrue(planted);
	}

	@Test
	void outputFlagIsHonouredAndMultipleInputsAreRefused() throws Exception {
		Path dir = Files.createTempDirectory("super-cli");
		Path matrix = dir.resolve("planted.txt");
		StringBuilder text = new StringBuilder();
		for (int row = 0; row < 6; row++) {
			text.append(row < 5 ? "111110\n" : "000001\n");
		}
		Files.writeString(matrix, text.toString());
		Path output = dir.resolve("chosen.biclusters");
		new SuperBiclusterAlgorithm().run(new String[] { "-s", "4", "-c", "1", "-o", output.toString(), matrix.toString() });
		assertTrue(Files.exists(output));
		assertTrue(Files.size(output) > 0);

		Path other = dir.resolve("other.txt");
		Files.writeString(other, text.toString());
		Path refused = dir.resolve("refused.biclusters");
		new SuperBiclusterAlgorithm().run(new String[] { "-s", "4", "-c", "1", "-o", refused.toString(), matrix.toString(),
				other.toString() });
		assertFalse(Files.exists(refused));
	}
}

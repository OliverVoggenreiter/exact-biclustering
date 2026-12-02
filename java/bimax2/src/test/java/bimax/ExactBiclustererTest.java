package bimax;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import bipartite.BronKerboschBipartiteV2;
import datatype.matrix.BitSetBinaryMatrix;
import util.BitSetBinaryMatrixFactory;

class ExactBiclustererTest {

	@Test
	void defaultMinimumSizeIsOne() {
		BitSetBinaryMatrix matrix = new BitSetBinaryMatrix(2, 2);
		matrix.set(0, 1);
		List<int[][]> found = ExactBiclusterer.builder().build().findIndexPairs(matrix);
		assertEquals(1, found.size());
		assertEquals("0 | 1", ExactBiclusterer.format(found.get(0)[0], found.get(0)[1]));
	}

	@Test
	void secondRunOnTheSameV2InstanceMatchesTheFirst() {
		BitSetBinaryMatrix matrix = new BitSetBinaryMatrix(4, 4);
		matrix.set(0, 0);
		matrix.set(0, 1);
		matrix.set(1, 0);
		matrix.set(1, 1);
		matrix.set(2, 2);
		matrix.set(2, 3);
		matrix.set(3, 2);
		matrix.set(3, 3);
		BronKerboschBipartiteV2 algorithm = new BronKerboschBipartiteV2();
		algorithm.setMinRows(2);
		algorithm.setMinColumns(2);
		BitSetBinaryMatrixFactory factory = new BitSetBinaryMatrixFactory();
		assertEquals(algorithm.findBiclusters(matrix, factory).size(),
				algorithm.findBiclusters(matrix, factory).size());
		assertEquals(2, algorithm.findBiclusters(matrix, factory).size());
	}

	@Test
	void builderRejectsNonPositiveLimits() {
		assertThrows(IllegalArgumentException.class, () -> ExactBiclusterer.builder().minRows(0).build());
		assertThrows(IllegalArgumentException.class, () -> ExactBiclusterer.builder().maxBiclusters(0).build());
	}
}

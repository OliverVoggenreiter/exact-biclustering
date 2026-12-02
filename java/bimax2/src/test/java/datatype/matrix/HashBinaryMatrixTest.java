package datatype.matrix;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import bimax.ExactBiclusterer;
import util.HashSetBinaryMatrixFactory;

class HashBinaryMatrixTest {

	@Test
	void emptyRowKeepsTheShapeAndThePlantedBicluster() {
		HashBinaryMatrix matrix = new HashBinaryMatrix(3, 3);
		matrix.set(0, 0);
		matrix.set(2, 0);
		matrix.set(0, 2);
		matrix.set(2, 2);

		assertEquals(3, matrix.getNumRows());
		assertEquals(3, matrix.getNumColumns());
		assertFalse(matrix.get(1, 0));
		assertFalse(matrix.get(1, 1));

		List<int[][]> biclusters = ExactBiclusterer.builder().minRows(2).minColumns(2).build().findIndexPairs(matrix);
		assertEquals(1, biclusters.size());
		assertEquals("0,2 | 0,2", ExactBiclusterer.format(biclusters.get(0)[0], biclusters.get(0)[1]));
	}

	@Test
	void clearingAOneDoesNotShrinkTheShape() {
		HashBinaryMatrix matrix = new HashBinaryMatrix(2, 2);
		matrix.set(0, 0);
		matrix.set(0, 0, false);
		assertEquals(2, matrix.getNumRows());
		assertEquals(2, matrix.getNumColumns());
		assertFalse(matrix.get(0, 0));
	}

	@Test
	void setPastTheBoundGrowsTheShape() {
		HashBinaryMatrix matrix = new HashBinaryMatrix();
		matrix.set(2, 1);
		assertEquals(3, matrix.getNumRows());
		assertEquals(2, matrix.getNumColumns());
		assertTrue(matrix.get(2, 1));
		assertFalse(matrix.get(0, 0));
	}

	@Test
	void factoryStoresTheRequestedShape() {
		BinaryMatrix matrix = new HashSetBinaryMatrixFactory().createBinaryMatrix(4, 5);
		assertEquals(4, matrix.getNumRows());
		assertEquals(5, matrix.getNumColumns());
		assertFalse(matrix.get(3, 4));
	}

	@Test
	void subMatrixCompactsIndexes() {
		HashBinaryMatrix matrix = new HashBinaryMatrix(3, 3);
		matrix.set(0, 2);
		matrix.set(2, 2);
		BinaryMatrix sub = matrix.getSubMatrix(List.of(0, 2), List.of(2));
		assertEquals(2, sub.getNumRows());
		assertEquals(1, sub.getNumColumns());
		assertTrue(sub.get(0, 0));
		assertTrue(sub.get(1, 0));
	}
}

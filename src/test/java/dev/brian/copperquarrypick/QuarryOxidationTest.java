package dev.brian.copperquarrypick;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QuarryOxidationTest {
	private static QuarryOxidation mine(QuarryOxidation o, int times) {
		for (int i = 0; i < times; i++) {
			o = o.afterMine();
		}
		return o;
	}

	@Test
	void dropRangesPerStage() {
		int[][] expected = {{2, 4}, {2, 3}, {1, 2}, {1, 1}};
		for (int stage = 0; stage < 4; stage++) {
			var o = new QuarryOxidation(stage, 0, false);
			assertEquals(expected[stage][0], o.minDrops(), "min at stage " + stage);
			assertEquals(expected[stage][1], o.maxDrops(), "max at stage " + stage);
		}
	}

	@Test
	void rollStaysInRange() {
		var fresh = QuarryOxidation.NEW;
		assertEquals(2, fresh.rollDrops(bound -> 0));
		assertEquals(4, fresh.rollDrops(bound -> bound - 1));
		assertEquals(1, new QuarryOxidation(3, 0, false).rollDrops(bound -> bound - 1));
	}

	@Test
	void advancesOneStageEvery250Blocks() {
		var o = mine(QuarryOxidation.NEW, 249);
		assertEquals(0, o.stage());
		assertEquals(249, o.mined());
		o = o.afterMine();
		assertEquals(1, o.stage());
		assertEquals(0, o.mined());
	}

	@Test
	void capsAtOxidized() {
		var o = mine(QuarryOxidation.NEW, QuarryOxidation.BLOCKS_PER_STAGE * 10);
		assertEquals(QuarryOxidation.OXIDIZED, o.stage());
	}

	@Test
	void waxFreezesTheStage() {
		var o = mine(QuarryOxidation.NEW, 100).wax();
		assertEquals(o, mine(o, 1000));
		assertFalse(o.canWax());
	}

	@Test
	void scrapeRemovesWaxFirstThenStepsBack() {
		var waxed = new QuarryOxidation(2, 40, true);
		var unwaxed = waxed.scrape();
		assertEquals(new QuarryOxidation(2, 40, false), unwaxed);
		assertEquals(new QuarryOxidation(1, 0, false), unwaxed.scrape());
	}

	@Test
	void freshUnwaxedCannotBeScraped() {
		assertFalse(QuarryOxidation.NEW.canScrape());
		assertEquals(QuarryOxidation.NEW, QuarryOxidation.NEW.scrape());
		assertTrue(new QuarryOxidation(1, 0, false).canScrape());
	}

	@Test
	void rejectsBadStage() {
		assertThrows(IllegalArgumentException.class, () -> new QuarryOxidation(4, 0, false));
	}
}

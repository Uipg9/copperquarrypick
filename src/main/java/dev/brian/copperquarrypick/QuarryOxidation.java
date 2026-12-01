package dev.brian.copperquarrypick;

/**
 * Pure oxidation rules for the Copper Quarry Pick (no Minecraft types, unit-tested).
 *
 * @param stage  0 fresh, 1 exposed, 2 weathered, 3 oxidized
 * @param mined  bonus-eligible blocks mined in the current stage
 * @param waxed  waxed picks never advance
 */
public record QuarryOxidation(int stage, int mined, boolean waxed) {
	public static final int FRESH = 0;
	public static final int OXIDIZED = 3;
	public static final int BLOCKS_PER_STAGE = 120;
	/** Overrides ToolMaterial.COPPER durability (190) so oxidation, not wear, limits the pick. */
	public static final int MAX_DURABILITY = 1500;
	public static final QuarryOxidation NEW = new QuarryOxidation(FRESH, 0, false);

	private static final int[] MIN_DROPS = {2, 2, 1, 1};
	private static final int[] MAX_DROPS = {4, 3, 2, 1};
	private static final String[] NAMES = {"fresh", "exposed", "weathered", "oxidized"};

	public QuarryOxidation {
		if (stage < FRESH || stage > OXIDIZED) {
			throw new IllegalArgumentException("stage out of range: " + stage);
		}
		mined = Math.max(0, mined);
	}

	public int minDrops() {
		return MIN_DROPS[stage];
	}

	public int maxDrops() {
		return MAX_DROPS[stage];
	}

	/** Lower-case stage name, used for translation keys. */
	public String stageName() {
		return NAMES[stage];
	}

	/** Called once per bonus-eligible block mined. */
	public QuarryOxidation afterMine() {
		if (waxed || stage == OXIDIZED) {
			return this;
		}
		int next = mined + 1;
		if (next >= BLOCKS_PER_STAGE) {
			return new QuarryOxidation(stage + 1, 0, false);
		}
		return new QuarryOxidation(stage, next, false);
	}

	public boolean canWax() {
		return !waxed;
	}

	public QuarryOxidation wax() {
		return new QuarryOxidation(stage, mined, true);
	}

	/** Vanilla-style: scraping a waxed pick removes the wax first, otherwise it goes back one stage. */
	public boolean canScrape() {
		return waxed || stage > FRESH;
	}

	public QuarryOxidation scrape() {
		if (waxed) {
			return new QuarryOxidation(stage, mined, false);
		}
		return canScrape() ? new QuarryOxidation(stage - 1, 0, false) : this;
	}

	/** Roll a drop count in [minDrops, maxDrops] from a uniform source in [0, bound). */
	public int rollDrops(java.util.function.IntUnaryOperator nextIntBelow) {
		return minDrops() + nextIntBelow.applyAsInt(maxDrops() - minDrops() + 1);
	}
}

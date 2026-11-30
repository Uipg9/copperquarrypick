package dev.brian.copperquarrypick;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CopperquarrypickTest {
	@Test
	void idUsesModNamespace() {
		var id = Copperquarrypick.id("example");
		assertEquals(Copperquarrypick.MOD_ID, id.getNamespace());
		assertEquals("example", id.getPath());
	}

	@Test
	void langKeyFollowsMinecraftConvention() {
		assertEquals("item.copperquarrypick.example", Copperquarrypick.langKey("item", "example"));
	}
}

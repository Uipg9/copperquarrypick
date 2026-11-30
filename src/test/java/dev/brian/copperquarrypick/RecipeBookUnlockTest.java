package dev.brian.copperquarrypick;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Every recipe must be unlocked by an advancement, or it never shows up in the recipe book. */
class RecipeBookUnlockTest {
	private static final String NS = "copperquarrypick";
	private static final Path DATA = Path.of("src/main/resources/data", NS);

	private static boolean isBookRecipe(Path p) {
		try {
			return JsonParser.parseString(Files.readString(p)).getAsJsonObject().get("type").getAsString().startsWith("minecraft:crafting_shaped");
		} catch (IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	@Test
	void everyRecipeIsUnlockedForTheRecipeBook() throws IOException {
		List<String> recipes;
		try (Stream<Path> s = Files.list(DATA.resolve("recipe"))) {
			// Special recipes (wax/scrape) are not recipe-book recipes.
			recipes = s.filter(RecipeBookUnlockTest::isBookRecipe)
				.map(p -> NS + ":" + p.getFileName().toString().replace(".json", "")).toList();
		}
		assertFalse(recipes.isEmpty(), "no recipes found");

		Set<String> unlocked = new HashSet<>();
		Path adv = DATA.resolve("advancement/recipes");
		assertTrue(Files.isDirectory(adv), "missing " + adv);
		try (Stream<Path> s = Files.walk(adv)) {
			for (Path p : s.filter(f -> f.toString().endsWith(".json")).toList()) {
				JsonObject json = JsonParser.parseString(Files.readString(p)).getAsJsonObject();
				assertTrue(json.toString().contains("minecraft:inventory_changed"), p + " needs an item trigger");
				assertFalse(json.toString().contains("\"recipe\":"), p + ": 26.3 recipe_unlocked uses \"recipes\"");
				json.getAsJsonObject("rewards").getAsJsonArray("recipes").forEach(r -> unlocked.add(r.getAsString()));
			}
		}
		for (String recipe : recipes) {
			assertTrue(unlocked.contains(recipe), recipe + " is never unlocked in the recipe book");
		}
	}
}

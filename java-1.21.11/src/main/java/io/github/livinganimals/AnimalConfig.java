package io.github.livinganimals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** config/living_animals.json */
public class AnimalConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	public static AnimalConfig INSTANCE = new AnimalConfig();

	/** Dire wolves, sabertooths, cave bears, hyenas, terror birds and mammoths turn up by themselves. */
	public boolean dangerousAnimals = true;
	/** More of them after dark, and night stalkers. */
	public boolean dangerousNights = true;
	/** One of the four giants comes with every cycle of the moon. */
	public boolean giants = true;

	static void load() {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("living_animals.json");
		try {
			if (Files.exists(file)) {
				AnimalConfig read = GSON.fromJson(Files.readString(file), AnimalConfig.class);
				if (read != null) {
					INSTANCE = read;
				}
			} else {
				Files.writeString(file, GSON.toJson(INSTANCE));
			}
		} catch (IOException | RuntimeException e) {
			LivingAnimals.LOGGER.warn("Could not read {}, going on with the usual settings", file, e);
		}
	}
}

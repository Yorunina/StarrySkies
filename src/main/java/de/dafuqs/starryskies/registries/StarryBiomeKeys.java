package de.dafuqs.starryskies.registries;

import de.dafuqs.starryskies.StarrySkies;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;

public class StarryBiomeKeys {

	public static final ResourceKey<Biome> OVERWORLD_KEY = ResourceKey.create(Registries.BIOME, StarrySkies.id("overworld"));

}

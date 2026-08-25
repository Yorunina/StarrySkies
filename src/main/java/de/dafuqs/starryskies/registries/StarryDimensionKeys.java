package de.dafuqs.starryskies.registries;

import de.dafuqs.starryskies.StarrySkies;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class StarryDimensionKeys {

	public static final ResourceLocation STARRY_SKIES_DIMENSION_ID = StarrySkies.id("overworld");
	public static final ResourceKey<Level> OVERWORLD_KEY = ResourceKey.create(Registries.DIMENSION, STARRY_SKIES_DIMENSION_ID);

}

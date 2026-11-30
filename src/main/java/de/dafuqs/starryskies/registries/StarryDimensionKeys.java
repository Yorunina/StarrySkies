package de.dafuqs.starryskies.registries;

import de.dafuqs.starryskies.StarrySkies;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public class StarryDimensionKeys {

	public static final ResourceLocation STARRY_DIMENSION_ID = StarrySkies.id("starry");
	public static final ResourceKey<Level> STARRY_DIMENSION_KEY = ResourceKey.create(Registries.DIMENSION, STARRY_DIMENSION_ID);

}

package de.dafuqs.starryskies.worldgen;

import com.mojang.serialization.*;
import de.dafuqs.starryskies.registries.*;
import de.dafuqs.starryskies.util.LazyCodec;
import net.minecraft.core.*;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.world.level.WorldGenLevel;


public record ConfiguredSphereDecorator<FC extends SphereDecoratorConfig, F extends SphereDecorator<FC>>(F feature,
																										 FC config) {

	public static final Codec<ConfiguredSphereDecorator<?, ?>> CODEC = new LazyCodec<>(() -> StarryRegistries.SPHERE_DECORATOR.get().getCodec().dispatch((f) -> f.feature, (feature) -> feature.getCodec().codec()));
	public static final Codec<Holder<ConfiguredSphereDecorator<?, ?>>> REGISTRY_CODEC = RegistryFileCodec.create(StarryRegistryKeys.CONFIGURED_SPHERE_DECORATOR, CODEC);
	
	public boolean generate(WorldGenLevel world, net.minecraft.util.RandomSource random, BlockPos pos, PlacedSphere<?> sphere) {
		return this.feature.generateIfValid(this.config, world, random, pos, sphere);
	}

	public String toString() {
		return "Decorator: " + this.feature + ": " + this.config;
	}

	public F feature() {
		return this.feature;
	}

	public FC config() {
		return this.config;
	}
}

package de.dafuqs.starryskies.worldgen.decorators;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import de.dafuqs.starryskies.worldgen.*;
import net.minecraft.resources.ResourceLocation;

public record RuinedPortalDecoratorConfig(ResourceLocation lootTable) implements SphereDecoratorConfig {

	public static final Codec<RuinedPortalDecoratorConfig> CODEC = RecordCodecBuilder.create((instance) ->
			instance.group(
					ResourceLocation.CODEC.fieldOf("loot_table").forGetter(config -> config.lootTable)
			).apply(instance, RuinedPortalDecoratorConfig::new));

}

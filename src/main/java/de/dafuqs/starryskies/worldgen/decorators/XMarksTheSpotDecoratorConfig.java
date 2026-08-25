package de.dafuqs.starryskies.worldgen.decorators;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import de.dafuqs.starryskies.worldgen.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public record XMarksTheSpotDecoratorConfig(ResourceLocation lootTable,
                                           BlockState markingState) implements SphereDecoratorConfig {

	public static final Codec<XMarksTheSpotDecoratorConfig> CODEC = RecordCodecBuilder.create(
			instance -> instance.group(
					ResourceLocation.CODEC.fieldOf("loot_table").forGetter(decorator -> decorator.lootTable),
					BlockState.CODEC.fieldOf("marking_block").forGetter(decorator -> decorator.markingState)
			).apply(instance, XMarksTheSpotDecoratorConfig::new)
	);

}

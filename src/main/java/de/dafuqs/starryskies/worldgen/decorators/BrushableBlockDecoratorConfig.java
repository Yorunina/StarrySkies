package de.dafuqs.starryskies.worldgen.decorators;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import de.dafuqs.starryskies.worldgen.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public record BrushableBlockDecoratorConfig(BlockState state, ResourceLocation lootTable,
                                            float chance) implements SphereDecoratorConfig {
	
	public static final Codec<BrushableBlockDecoratorConfig> CODEC = RecordCodecBuilder.create((instance) ->
			instance.group(
					BlockState.CODEC.fieldOf("block").forGetter(decorator -> decorator.state),
					ResourceLocation.CODEC.fieldOf("loot_table").forGetter((t) -> t.lootTable),
					Codec.floatRange(0.0F, 1.0F).fieldOf("chance").forGetter(decorator -> decorator.chance)
			).apply(instance, BrushableBlockDecoratorConfig::new));

}

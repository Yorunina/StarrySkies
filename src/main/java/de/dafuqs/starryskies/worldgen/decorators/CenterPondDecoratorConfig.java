package de.dafuqs.starryskies.worldgen.decorators;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import de.dafuqs.starryskies.worldgen.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;

public record CenterPondDecoratorConfig(BlockState beachState, BlockState fluidState, ResourceLocation lootTable,
                                        float lootTableChance) implements SphereDecoratorConfig {

	public static final Codec<CenterPondDecoratorConfig> CODEC = RecordCodecBuilder.create(
			instance -> instance.group(
					BlockState.CODEC.fieldOf("beach_block").forGetter(decorator -> decorator.beachState),
					BlockState.CODEC.fieldOf("fluid_block").forGetter(decorator -> decorator.fluidState),
					ResourceLocation.CODEC.fieldOf("loot_table").forGetter(decorator -> decorator.lootTable),
					Codec.FLOAT.fieldOf("loot_table_chance").forGetter(decorator -> decorator.lootTableChance)
			).apply(instance, CenterPondDecoratorConfig::new)
	);

}

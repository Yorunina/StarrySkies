package de.dafuqs.starryskies.worldgen.decorators;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.*;
import de.dafuqs.starryskies.worldgen.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;


public record LootChestDecoratorConfig(ResourceLocation lootTable,
                                       Position position) implements SphereDecoratorConfig {
	
	public enum Position implements StringRepresentable {
		CENTER("center"),
		TOP_CENTER("top_center"),
		CAVE_FLOOR("cave_floor");
		
		private final String id;
		
		Position(final String id) {
			this.id = id;
		}
		
		@Override
		public String getSerializedName() {
			return id;
		}
		
	}
	
	public static final Codec<LootChestDecoratorConfig> CODEC = RecordCodecBuilder.create(
			instance -> instance.group(
					ResourceLocation.CODEC.fieldOf("loot_table").forGetter(decorator -> decorator.lootTable),
					StringRepresentable.fromEnum(Position::values).fieldOf("position").forGetter(decorator -> decorator.position)
			).apply(instance, LootChestDecoratorConfig::new)
	);
	
}

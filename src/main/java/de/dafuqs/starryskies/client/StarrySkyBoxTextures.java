package de.dafuqs.starryskies.client;

import de.dafuqs.starryskies.StarrySkies;
import net.minecraft.resources.ResourceLocation;

public enum StarrySkyBoxTextures {
		INSTANCE;

		public ResourceLocation UP;
		public ResourceLocation DOWN;
		public ResourceLocation WEST;
		public ResourceLocation EAST;
		public ResourceLocation NORTH;
		public ResourceLocation SOUTH;
		
		public void set(String up, String down, String west, String east, String north, String south) {
			UP = StarrySkies.id(up);
			DOWN = StarrySkies.id(down);
			WEST = StarrySkies.id(west);
			EAST = StarrySkies.id(east);
			NORTH = StarrySkies.id(north);
			SOUTH = StarrySkies.id(south);
		}
	}
package de.dafuqs.starryskies.configs;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class StarrySkyConfig {

	public static final StarrySkyConfig CONFIG;
	public static final ForgeConfigSpec CONFIG_SPEC;

	static {
		Pair<StarrySkyConfig, ForgeConfigSpec> pair = new ForgeConfigSpec.Builder().configure(StarrySkyConfig::new);
		CONFIG = pair.getLeft();
		CONFIG_SPEC = pair.getRight();
	}

	public ForgeConfigSpec.ConfigValue<Integer> systemSizeChunks;
	public ForgeConfigSpec.BooleanValue rainbowSkybox;
	public ForgeConfigSpec.ConfigValue<Integer> locateSphereCommandRequiredPermissionLevel;
	public ForgeConfigSpec.ConfigValue<Integer> generateSphereCommandRequiredPermissionLevel;

	private StarrySkyConfig(ForgeConfigSpec.Builder builder) {
		systemSizeChunks = builder
				.comment("The amount of chunks each sphere system spans.\n" +
						"Higher values make spheres spread out farther, having more air in between")
				.defineInRange("system_size_chunks", 75, 1, 1_000_000);
		rainbowSkybox = builder
				.comment("Use a fancy rainbow skybox instead of a generic one.")
				.define("rainbow_skybox", true);
		locateSphereCommandRequiredPermissionLevel = builder
				.comment("The '/starryskies_locate' command lists all the data of the closest sphere (position, blocks, ...)")
				.defineInRange("locate_sphere_command_permission_level", 2, 0, 4);
		generateSphereCommandRequiredPermissionLevel = builder
				.comment("The '/starryskies_generate' command lets users generate new spheres")
				.defineInRange("generate_sphere_command_permission_level", 3, 0, 4);
	}

}

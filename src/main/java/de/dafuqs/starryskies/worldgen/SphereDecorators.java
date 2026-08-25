package de.dafuqs.starryskies.worldgen;

import de.dafuqs.starryskies.StarrySkies;
import de.dafuqs.starryskies.registries.StarryRegistryKeys;
import de.dafuqs.starryskies.worldgen.decorators.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class SphereDecorators {

	private static final DeferredRegister<SphereDecorator<?>> REGISTRAR = DeferredRegister.create(StarryRegistryKeys.SPHERE_DECORATOR, StarrySkies.MOD_ID);

	public static RegistryObject<BambooDecorator> BAMBOO = register("bamboo", () -> new BambooDecorator(BambooDecoratorConfig.CODEC));
	public static RegistryObject<SingleBlockDecorator> SINGLE_BLOCK = register("single_block", () -> new SingleBlockDecorator(SingleBlockDecoratorConfig.CODEC));
	public static RegistryObject<SingleBlockProviderDecorator> SINGLE_BLOCK_PROVIDER = register("single_block_provider", () -> new SingleBlockProviderDecorator(SingleBlockProviderDecoratorConfig.CODEC));
	public static RegistryObject<DoubleBlockDecorator> DOUBLE_BLOCK = register("double_block", () -> new DoubleBlockDecorator(DoubleBlockDecoratorConfig.CODEC));
	public static RegistryObject<StackedBlockDecorator> STACKED_BLOCK = register("stacked_block", () -> new StackedBlockDecorator(StackedBlockDecoratorConfig.CODEC));
	public static RegistryObject<GroundBlockDecorator> GROUND_BLOCK = register("ground_block", () -> new GroundBlockDecorator(GroundBlockDecoratorConfig.CODEC));
	public static RegistryObject<CaveBottomDecorator> CAVE_BOTTOM_BLOCK = register("cave_bottom_block", () -> new CaveBottomDecorator(CaveBottomDecoratorConfig.CODEC));
	public static RegistryObject<PlantAroundPondDecorator> PLANT_AROUND_POND = register("plant_around_pond", () -> new PlantAroundPondDecorator(PlantAroundPondDecoratorConfig.CODEC));
	public static RegistryObject<CenterPondDecorator> CENTER_POND = register("center_pond", () -> new CenterPondDecorator(CenterPondDecoratorConfig.CODEC));
	public static RegistryObject<MultifaceGrowthDecorator> MULTIFACE_GROWTH = register("multiface_growth", () -> new MultifaceGrowthDecorator(MultifaceGrowthDecoratorConfig.CODEC));
	public static RegistryObject<HangingBlockDecorator> HANGING_BLOCK = register("hanging_block", () -> new HangingBlockDecorator(HangingBlockDecoratorConfig.CODEC));
	public static RegistryObject<HangingCaveBlockDecorator> HANGING_CAVE_BLOCK = register("hanging_cave_block", () -> new HangingCaveBlockDecorator(HangingCaveBlockDecoratorConfig.CODEC));
	public static RegistryObject<XMarksTheSpotDecorator> X_SPOT = register("x_spot", () -> new XMarksTheSpotDecorator(XMarksTheSpotDecoratorConfig.CODEC));
	public static RegistryObject<HugePlantDecorator> HUGE_PLANT = register("huge_plant", () -> new HugePlantDecorator(HugePlantDecoratorConfig.CODEC));
	public static RegistryObject<HugeHangingPlantDecorator> HUGE_HANGING_PLANT = register("huge_hanging_plant", () -> new HugeHangingPlantDecorator(HugePlantDecoratorConfig.CODEC));
	public static RegistryObject<DripleafDecorator> DRIPLEAF = register("dripleaf", () -> new DripleafDecorator(DripleafDecoratorConfig.CODEC));
	public static RegistryObject<CocoaDecorator> COCOA = register("cocoa", () -> new CocoaDecorator(SphereDecoratorConfig.DefaultSphereDecoratorConfig.CODEC));
	public static RegistryObject<SeaGreensDecorator> SEA_GREENS = register("sea_greens", () -> new SeaGreensDecorator(SphereDecoratorConfig.DefaultSphereDecoratorConfig.CODEC));
	public static RegistryObject<RuinedPortalDecorator> RUINED_PORTAL = register("ruined_portal", () -> new RuinedPortalDecorator(RuinedPortalDecoratorConfig.CODEC));
	public static RegistryObject<EndGatewayDecorator> END_GATEWAY = register("end_gateway", () -> new EndGatewayDecorator(SphereDecoratorConfig.DefaultSphereDecoratorConfig.CODEC));
	public static RegistryObject<ChorusFruitDecorator> CHORUS_FRUIT = register("chorus_fruit", () -> new ChorusFruitDecorator(ChorusFruitDecoratorConfig.CODEC));
	public static RegistryObject<BrushableBlockDecorator> BRUSHABLE_BLOCK = register("brushable_block", () -> new BrushableBlockDecorator(BrushableBlockDecoratorConfig.CODEC));
	public static RegistryObject<CaveColumnDecorator> CAVE_COLUMN = register("cave_column", () -> new CaveColumnDecorator(CaveColumnDecoratorConfig.CODEC));
	public static RegistryObject<LootChestDecorator> LOOT_CHEST = register("loot_chest", () -> new LootChestDecorator(LootChestDecoratorConfig.CODEC));
	public static RegistryObject<ScatteredLootChestsDecorator> SCATTERED_LOOT_CHESTS = register("scattered_loot_chests", () -> new ScatteredLootChestsDecorator(ScatteredLootChestsDecoratorConfig.CODEC));
	public static RegistryObject<MobSpawnerDecorator> MOB_SPAWNER = register("mob_spawner", () -> new MobSpawnerDecorator(MobSpawnerDecoratorConfig.CODEC));
	public static RegistryObject<BottomBlocksDecorator> BOTTOM_BLOCKS = register("bottom_blocks", () -> new BottomBlocksDecorator(BottomBlocksDecoratorConfig.CODEC));
	public static RegistryObject<PointedDripstoneDecorator> POINTED_DRIPSTONE = register("pointed_dripstone", () -> new PointedDripstoneDecorator(PointedDripstoneDecoratorConfig.CODEC));

	public static void register(IEventBus modBus) {
		REGISTRAR.register(modBus);
	}

	private static <C extends SphereDecoratorConfig, F extends SphereDecorator<C>> RegistryObject<F> register(String name, Supplier<F> feature) {
		return REGISTRAR.register(name, feature);
	}

}

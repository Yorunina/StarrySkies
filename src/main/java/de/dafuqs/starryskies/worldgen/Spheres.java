package de.dafuqs.starryskies.worldgen;

import de.dafuqs.starryskies.*;
import de.dafuqs.starryskies.registries.*;
import de.dafuqs.starryskies.worldgen.spheres.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class Spheres<C extends SphereConfig, F extends Sphere<C>> {

	private static final DeferredRegister<Sphere<?>> REGISTRAR = DeferredRegister.create(StarryRegistryKeys.SPHERE, StarrySkies.MOD_ID);
	
	// Highly configurable
	public static final RegistryObject<SimpleSphere> SIMPLE = register("simple", () -> new SimpleSphere(SimpleSphere.Config.CODEC));
	public static final RegistryObject<ShellSphere<ShellSphere.Config>> SHELL = register("shell", () -> new ShellSphere<>(ShellSphere.Config.CODEC));
	public static final RegistryObject<CoreSphere> CORE = register("core", () -> new CoreSphere(CoreSphere.Config.CODEC));
	public static final RegistryObject<ModularSphere> MODULAR = register("modular", () -> new ModularSphere(ModularSphere.Config.CODEC));
	public static final RegistryObject<CaveSphere> CAVE = register("cave", () -> new CaveSphere(CaveSphere.Config.CODEC));
	public static final RegistryObject<FluidSphere> FLUID = register("fluid", () -> new FluidSphere(FluidSphere.Config.CODEC));
	public static final RegistryObject<FluidCoreSphere> FLUID_CORE = register("fluid_core", () -> new FluidCoreSphere(FluidCoreSphere.Config.CODEC));
	public static final RegistryObject<ShellCoreSphere> SHELL_CORE = register("shell_core", () -> new ShellCoreSphere(ShellCoreSphere.Config.CODEC));
	public static final RegistryObject<HorizontalStackedSphere> HORIZONTAL_STACKED = register("horizontal_stacked", () -> new HorizontalStackedSphere(HorizontalStackedSphere.Config.CODEC));
	public static final RegistryObject<StructureInteriorSphere> STRUCTURE_INTERIOR = register("structure_interior", () -> new StructureInteriorSphere(StructureInteriorSphere.Config.CODEC));
	
	// Kind of specialized ones
	public static final RegistryObject<MushroomSphere> MUSHROOM = register("mushroom", () -> new MushroomSphere(MushroomSphere.Config.CODEC));
	public static final RegistryObject<GeodeSphere> GEODE = register("geode", () -> new GeodeSphere(GeodeSphere.Config.CODEC));
	public static final RegistryObject<CoralsSphere> CORALS = register("corals", () -> new CoralsSphere(CoralsSphere.Config.CODEC));
	public static final RegistryObject<BeeHiveSphere> BEE_HIVE = register("bee_hive", () -> new BeeHiveSphere(BeeHiveSphere.Config.CODEC));
	public static final RegistryObject<OceanMonumentSphere> OCEAN_MONUMENT = register("ocean_monument", () -> new OceanMonumentSphere(OceanMonumentSphere.Config.CODEC));

	private static <C extends SphereConfig, F extends Sphere<C>> RegistryObject<F> register(String name, Supplier<F> feature) {
		return REGISTRAR.register(name, feature);
	}

	public static void register(IEventBus modBus) {
		REGISTRAR.register(modBus);
	}

}

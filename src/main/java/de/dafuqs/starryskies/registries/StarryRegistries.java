package de.dafuqs.starryskies.registries;

import de.dafuqs.starryskies.StarrySkies;
import de.dafuqs.starryskies.worldgen.*;
import de.dafuqs.starryskies.worldgen.dimension.SystemGenerator;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DataPackRegistryEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryBuilder;

import java.util.function.Supplier;

public class StarryRegistries {

	public static final DeferredRegister<Sphere<?>> SPHERE_REGISTRAR = DeferredRegister.create(StarryRegistryKeys.SPHERE, StarrySkies.MOD_ID);
	public static final Supplier<IForgeRegistry<Sphere<?>>> SPHERE = SPHERE_REGISTRAR.makeRegistry(RegistryBuilder::of);

	public static final DeferredRegister<SphereDecorator<?>> SPHERE_DECORATOR_REGISTRAR = DeferredRegister.create(StarryRegistryKeys.SPHERE_DECORATOR, StarrySkies.MOD_ID);
	public static final Supplier<IForgeRegistry<SphereDecorator<?>>> SPHERE_DECORATOR = SPHERE_DECORATOR_REGISTRAR.makeRegistry(RegistryBuilder::of);

	public static void registerRegistries(IEventBus modBus) {
		SPHERE_REGISTRAR.register(modBus);
		SPHERE_DECORATOR_REGISTRAR.register(modBus);
	}

	public static void registerDynamicRegistries(DataPackRegistryEvent.NewRegistry event) {
		event.dataPackRegistry(StarryRegistryKeys.SYSTEM_GENERATOR, SystemGenerator.CODEC);
		event.dataPackRegistry(StarryRegistryKeys.GENERATION_GROUP, GenerationGroup.CODEC);
		event.dataPackRegistry(StarryRegistryKeys.CONFIGURED_SPHERE, ConfiguredSphere.CODEC, ConfiguredSphere.CODEC); // Synced since it is used in the locate command
		event.dataPackRegistry(StarryRegistryKeys.CONFIGURED_SPHERE_DECORATOR, ConfiguredSphereDecorator.CODEC, ConfiguredSphereDecorator.CODEC);
	}

}

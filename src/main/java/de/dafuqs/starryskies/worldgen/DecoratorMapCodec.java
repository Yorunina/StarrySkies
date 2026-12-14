package de.dafuqs.starryskies.worldgen;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.*;
import de.dafuqs.starryskies.registries.StarryRegistryKeys;
import it.unimi.dsi.fastutil.objects.Reference2ObjectLinkedOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryOps;

import java.util.*;

final class DecoratorMapCodec implements Codec<Map<Holder<ConfiguredSphereDecorator<?, ?>>, Float>> {
	private static final Codec<Map<Holder<ConfiguredSphereDecorator<?, ?>>, Float>> BY_ID =
			Codec.unboundedMap(ConfiguredSphereDecorator.REGISTRY_CODEC, Codec.FLOAT);
	private static final Codec<List<Pair<ConfiguredSphereDecorator<?, ?>, Float>>> INLINE = Codec.mapPair(
			ConfiguredSphereDecorator.CODEC.fieldOf("decorator"), Codec.FLOAT.fieldOf("chance")
	).codec().listOf();

	// Login uses only built-in registries. RegistryFileCodec would inline a compound as an NBT key
	// on write, then require a missing dynamic registry on read. Send the value in a list instead.
	private static boolean hasRegistry(DynamicOps<?> ops) {
		return ops instanceof RegistryOps<?> registries && registries.getter(StarryRegistryKeys.CONFIGURED_SPHERE_DECORATOR).isPresent();
	}

	@Override
	public <T> DataResult<T> encode(Map<Holder<ConfiguredSphereDecorator<?, ?>>, Float> input, DynamicOps<T> ops, T prefix) {
		if (hasRegistry(ops) || input.isEmpty()) {
			return BY_ID.encode(input, ops, prefix);
		}
		List<Pair<ConfiguredSphereDecorator<?, ?>, Float>> entries = new ArrayList<>(input.size());
		for (var entry : input.entrySet()) {
			if (!entry.getKey().isBound()) {
				return DataResult.error(() -> "Unbound sphere decorator: " + entry.getKey().unwrapKey());
			}
			entries.add(Pair.of(entry.getKey().value(), entry.getValue()));
		}
		return INLINE.encode(entries, ops, prefix);
	}

	@Override
	public <T> DataResult<Pair<Map<Holder<ConfiguredSphereDecorator<?, ?>>, Float>, T>> decode(DynamicOps<T> ops, T input) {
		if (hasRegistry(ops) || ops.getMap(input).result().isPresent()) {
			return BY_ID.decode(ops, input);
		}
		return INLINE.decode(ops, input).map(result -> result.mapFirst(entries -> {
			// Distinct IDs can have equal definitions. Keep both rolls in their original order.
			var decorators = new Reference2ObjectLinkedOpenHashMap<Holder<ConfiguredSphereDecorator<?, ?>>, Float>();
			entries.forEach(entry -> decorators.put(Holder.direct(entry.getFirst()), entry.getSecond()));
			return Collections.unmodifiableMap(decorators);
		}));
	}
}

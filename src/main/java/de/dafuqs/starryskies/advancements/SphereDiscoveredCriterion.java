package de.dafuqs.starryskies.advancements;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import de.dafuqs.starryskies.StarrySkies;
import de.dafuqs.starryskies.worldgen.PlacedSphere;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public class SphereDiscoveredCriterion extends SimpleCriterionTrigger<SphereDiscoveredCriterion.Conditions> {

	public static final ResourceLocation ID = StarrySkies.id("sphere_discovered");

	@Override
	public ResourceLocation getId() {
		return ID;
	}

	@Override
	protected Conditions createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
		List<ResourceLocation> identifiers = new ArrayList<>();
		if (json.has("ids")) {
			JsonArray array = json.getAsJsonArray("ids");
			for (JsonElement element : array) {
				identifiers.add(new ResourceLocation(element.getAsString()));
			}
		}
		return new Conditions(player, identifiers);
	}

	public void trigger(ServerPlayer player, PlacedSphere<?> sphere) {
		this.trigger(player, (conditions) -> conditions.matches(sphere.getID(player.level().registryAccess())));
	}

	public static class Conditions extends AbstractCriterionTriggerInstance {

		private final List<ResourceLocation> identifiers;

		public Conditions(ContextAwarePredicate player, List<ResourceLocation> identifiers) {
			super(ID, player);
			this.identifiers = identifiers;
		}

		public boolean matches(ResourceLocation id) {
			if (id == null) {
				return true;
			}
			if (this.identifiers.isEmpty()) {
				return true;
			}
			for (ResourceLocation identifier : identifiers) {
				if (identifier.equals(id)) {
					return true;
				}
			}
			return false;
		}

	}

}

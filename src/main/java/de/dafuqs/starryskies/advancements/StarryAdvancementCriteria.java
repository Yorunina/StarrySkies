package de.dafuqs.starryskies.advancements;

import de.dafuqs.starryskies.*;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraftforge.eventbus.api.IEventBus;

public class StarryAdvancementCriteria {

    public static final SphereDiscoveredCriterion SPHERE_DISCOVERED = CriteriaTriggers.register(new SphereDiscoveredCriterion());

    public static void register(IEventBus modBus) {
        // criterion triggers are registered in the static initializer above
	}


}

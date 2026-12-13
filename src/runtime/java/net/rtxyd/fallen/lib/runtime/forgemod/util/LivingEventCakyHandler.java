package net.rtxyd.fallen.lib.runtime.forgemod.util;

import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.rtxyd.fallen.lib.util.CakyKey;
import net.rtxyd.fallen.lib.util.IObjectCaky;

public interface LivingEventCakyHandler {
    public static <T> T resolve(LivingEvent LivingEvent, CakyKey key, IObjectCaky.CakyLoader<LivingEvent, T> loader, IObjectCaky.CakyReviewer<LivingEvent> reviewer) {
        return ((LivingEventCakyHandler) LivingEvent).fallen_lib$getObjectCakyWith(key, loader, reviewer);
    }

    <T> T fallen_lib$getObjectCakyWith(CakyKey key, IObjectCaky.CakyLoader<LivingEvent, T> loader, IObjectCaky.CakyReviewer<LivingEvent> reviewer);
}

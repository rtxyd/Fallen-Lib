package net.rtxyd.fallen.lib.runtime.forgemod.util;

import net.minecraft.world.entity.Entity;
import net.rtxyd.fallen.lib.util.CakyKey;
import net.rtxyd.fallen.lib.util.IObjectCaky;

public interface EntityCakyHandler {
    public static <T> T resolve(Entity entity, CakyKey key, IObjectCaky.CakyLoader<Entity, T> loader, IObjectCaky.CakyReviewer<Entity> reviewer) {
        return ((EntityCakyHandler) entity).fallen_lib$getObjectCakyWith(key, loader, reviewer);
    }

    <T> T fallen_lib$getObjectCakyWith(CakyKey key, IObjectCaky.CakyLoader<Entity, T> loader, IObjectCaky.CakyReviewer<Entity> reviewer);
}

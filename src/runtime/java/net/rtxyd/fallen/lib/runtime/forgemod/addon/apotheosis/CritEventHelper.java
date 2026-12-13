package net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Common;
import net.rtxyd.fallen.lib.runtime.forgemod.util.IDamageEventContext;
import net.rtxyd.fallen.lib.runtime.forgemod.util.LivingEventCakyHandler;
import net.rtxyd.fallen.lib.util.CakyKey;
import net.rtxyd.fallen.lib.util.IObjectCaky;

public class CritEventHelper {
    public static final CakyKey APOTH_CRIT = CakyKey.of("fallen.lib.apoth_crit", CakyKey.Type.MANUAL);
    public static ApothCritContext getEventApothCritContext(LivingIncomingDamageEvent event) {
        return LivingEventCakyHandler.resolve(event, APOTH_CRIT, a -> ApothCritContext.create(), a -> 0);
    }

    public static ApothCritContext getEntityApothCritContext(Entity entity) {
        return entity.getData(Common.AttachmentTypes.APOTH_CRIT_CONTEXT);
    }

    public static void clearEntityApothCritContext(LivingEntity living) {
        living.removeData(Common.AttachmentTypes.APOTH_CRIT_CONTEXT);
    }
}

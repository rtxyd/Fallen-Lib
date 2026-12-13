package net.rtxyd.fallen.lib.runtime.forgemod.mixin;

import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.util.LivingEventCakyHandler;
import net.rtxyd.fallen.lib.util.CakyKey;
import net.rtxyd.fallen.lib.util.IObjectCaky;
import net.rtxyd.fallen.lib.util.UniObjectCaky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEvent.class)
public class LivingEventMixin implements LivingEventCakyHandler {
    @Unique
    private volatile IObjectCaky fallen_lib$caky = null;

    @Override
    public <T> T fallen_lib$getObjectCakyWith(CakyKey key, IObjectCaky.CakyLoader<LivingEvent, T> loader, IObjectCaky.CakyReviewer<LivingEvent> reviewer) {
        if (fallen_lib$caky == null) {
            synchronized (this) {
                fallen_lib$caky = new UniObjectCaky();
            }
        }
        return fallen_lib$caky.resolve((LivingEvent) (Object) this, key, loader, reviewer);
    }

}

package net.rtxyd.fallen.lib.runtime.forgemod.mixin;

import net.minecraft.world.entity.Entity;
import net.rtxyd.fallen.lib.runtime.forgemod.util.EntityCakyHandler;
import net.rtxyd.fallen.lib.util.CakyKey;
import net.rtxyd.fallen.lib.util.UniObjectCaky;
import net.rtxyd.fallen.lib.util.IObjectCaky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public class EntityMixin implements EntityCakyHandler {
    @Unique
    private volatile IObjectCaky fallen_lib$caky = null;

    @Override
    public <T> T fallen_lib$getObjectCakyWith(CakyKey key, IObjectCaky.CakyLoader<Entity, T> loader, IObjectCaky.CakyReviewer<Entity> reviewer) {
        if (fallen_lib$caky == null) {
            synchronized (this) {
                fallen_lib$caky = new UniObjectCaky();
            }
        }
        return fallen_lib$caky.resolve((Entity) (Object) this, key, loader, reviewer);
    }
}

package net.rtxyd.fallen.lib.runtime.forgemod.mixin;

import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ItemStackCakyHandler;
import net.rtxyd.fallen.lib.util.CakyKey;
import net.rtxyd.fallen.lib.util.UniObjectCaky;
import net.rtxyd.fallen.lib.util.IObjectCaky;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemStack.class)
public class ItemStackMixin implements ItemStackCakyHandler {
    @Unique
    private volatile IObjectCaky fallen_lib$caky = null;

    @Override
    public <T> T fallen_lib$getObjectCakyWith(CakyKey key, IObjectCaky.CakyLoader<ItemStack, T> loader, IObjectCaky.CakyReviewer<ItemStack> reviewer) {
        if (fallen_lib$caky == null) {
            synchronized (this) {
                fallen_lib$caky = new UniObjectCaky();
            }
        }
        return fallen_lib$caky.resolve((ItemStack) (Object) this, key, loader, reviewer);
    }
}

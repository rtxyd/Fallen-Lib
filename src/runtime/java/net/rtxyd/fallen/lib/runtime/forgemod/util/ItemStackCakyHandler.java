package net.rtxyd.fallen.lib.runtime.forgemod.util;

import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.util.CakyKey;
import net.rtxyd.fallen.lib.util.IObjectCaky;

public interface ItemStackCakyHandler {
    public static <T> T resolve(ItemStack stack, CakyKey key, IObjectCaky.CakyLoader<ItemStack, T> loader, IObjectCaky.CakyReviewer<ItemStack> reviewer) {
        return ((ItemStackCakyHandler)(Object)stack).fallen_lib$getObjectCakyWith(key, loader, reviewer);
    }
    <T> T fallen_lib$getObjectCakyWith(CakyKey key, IObjectCaky.CakyLoader<ItemStack, T> loader, IObjectCaky.CakyReviewer<ItemStack> reviewer);
}

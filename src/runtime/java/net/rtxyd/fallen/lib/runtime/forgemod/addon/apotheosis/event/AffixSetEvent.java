package net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.event;

import dev.shadowsoffire.apotheosis.affix.ItemAffixes;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;

public class AffixSetEvent extends Event {
    private final ItemStack stack;
    private final ItemAffixes affixes;
    private ItemAffixes.Builder builder;

    public AffixSetEvent(ItemStack stack, ItemAffixes affixes) {
        this.stack = stack;
        this.affixes = affixes;
    }
    public ItemStack getItem() {
        return stack;
    }

    public ItemAffixes.Builder getBuilder() {
        if (builder == null) {
            builder = affixes.toBuilder();
        }
        return builder;
    }
}

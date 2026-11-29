package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;


import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

public interface ICooldownHandler {
    void startCooldown(ResourceLocation id, long gameTime, int cooldown, boolean flag);

    boolean isOnCooldown(ResourceLocation id, long gameTime);

    void clear(ResourceLocation id);

    void applyModifier(ResourceLocation id, InsAttributeModifier modifier);

    long getRemaining(ResourceLocation id, long gameTime);
}

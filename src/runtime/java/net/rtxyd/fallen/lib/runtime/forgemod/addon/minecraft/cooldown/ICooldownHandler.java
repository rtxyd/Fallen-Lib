package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;


import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

public interface ICooldownHandler {
    void startCooldown(ResourceLocation id, long gameTime, int cooldown, boolean flag);

    boolean isOnCooldown(ResourceLocation id, long gameTime);

    long getAttributeRemaining(ResourceLocation id, long gameTime);

    void clear(ResourceLocation id);

    void applyModifier(ResourceLocation id, InsAttributeModifier modifier);

    void commitPostModifierMatches(Cooldowns.IDMatcher matcher, InsAttributeModifier modifier);

    void applyGlobalModifier(Cooldowns.IDMatcher checker, InsAttributeModifier modifier);

    void removeGlobalModifier(Cooldowns.IDMatcher checker);

    void clearGlobalModifier();

    long getRemaining(ResourceLocation id, long gameTime);

    void commitPostModifier(ResourceLocation id, InsAttributeModifier modifier);

    void clean(long gameTime);
}

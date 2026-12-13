package net.rtxyd.fallen.lib.runtime.forgemod.addon;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown.ICooldownHandler;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * Works like apoth, but use {@link InsAttributeModifier},
 * allows flat modifier or percentage, unmodifiable or modifiable
 */
public final class Cooldowns {

    private Cooldowns() {}

    public static boolean isOnCooldown(ResourceLocation id, Entity entity) {
        return getHandler(entity).isOnCooldown(id, entity.level().getGameTime());
    }

    public static void startCooldown(ResourceLocation id, Entity entity, int cooldown) {
        startCooldown(id, entity, cooldown, true);
    }

    public static void startCooldown(ResourceLocation id, Entity entity, int cooldown, boolean isModifiable) {
        getHandler(entity).startCooldown(id, entity.level().getGameTime(), cooldown, isModifiable);
    }

    public static long getRemaining(ResourceLocation id, Entity entity) {
        return getHandler(entity).getRemaining(id, entity.level().getGameTime());
    }

    public static void applyModifier(ResourceLocation id, Entity entity, InsAttributeModifier modifier) {
        getHandler(entity).applyModifier(id, modifier);
    }

    public static void applyGlobalModifier(IDMatcher matcher, Entity entity, InsAttributeModifier modifier) {
        getHandler(entity).applyGlobalModifier(matcher, modifier);
    }

    public static void commitPostModifier(ResourceLocation id, Entity entity, InsAttributeModifier modifier) {
        getHandler(entity).commitPostModifier(id, modifier);
    }

    public static void commitPostModifierMatches(IDMatcher matcher, Entity entity, InsAttributeModifier modifier) {
        getHandler(entity).commitPostModifierMatches(matcher, modifier);
    }

    public static void removeGlobalModifier(IDMatcher matcher, Entity entity) {
        getHandler(entity).removeGlobalModifier(matcher);
    }

    public static void clear(ResourceLocation id, Entity entity) {
        getHandler(entity).clear(id);
    }

    private static ICooldownHandler getHandler(Entity entity) {
        return entity.getData(Common.AttachmentTypes.CD_HANDLER);
    }

    public record IDMatcher(ResourceLocation id, Predicate<ResourceLocation> checker) {
        @Override
        public boolean equals(Object obj) {
            if (obj == this) return true;
            if (obj == null || obj.getClass() != this.getClass()) return false;
            var that = (IDMatcher) obj;
            return Objects.equals(this.id, that.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return "IDMatcher[" +
                    "id=" + id + ", " +
                    "checker=" + checker + ']';
        }
    }
}
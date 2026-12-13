package net.rtxyd.fallen.lib.runtime.forgemod.addon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown.ICooldownHandler;
import net.rtxyd.fallen.lib.runtime.forgemod.util.EnumCodec;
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

    public record IDMatcher(ResourceLocation id, MatchRule rule) {
        public static Codec<IDMatcher> CODEC = RecordCodecBuilder.create(inst -> {
            return inst.group(
                    ResourceLocation.CODEC.fieldOf("id").forGetter(IDMatcher::id),
                    MatchRule.CODEC.fieldOf("rule").forGetter(IDMatcher::rule)
            ).apply(inst, IDMatcher::new);
        });
        public boolean matches(ResourceLocation target) {
            return rule.matches(target);
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) return true;
            if (obj == null || obj.getClass() != this.getClass()) return false;
            return Objects.equals(id, ((IDMatcher) obj).id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }
    }

    public record MatchRule(MatchPart part, MatchType type, String value) {
        public static Codec<MatchRule> CODEC = RecordCodecBuilder.create(inst -> {
            return inst.group(
                    EnumCodec.of(MatchPart.class).fieldOf("match_part").forGetter(MatchRule::part),
                    EnumCodec.of(MatchType.class).fieldOf("match_type").forGetter(MatchRule::type),
                    Codec.STRING.fieldOf("value").forGetter(MatchRule::value)
            ).apply(inst, MatchRule::new);
        });
        public boolean matches(ResourceLocation target) {
            String candidate = switch (part) {
                case NAMESPACE -> target.getNamespace();
                case PATH -> target.getPath();
                case FULL -> target.toString();
            };

            return switch (type) {
                case EXACT -> candidate.equals(value);
                case STARTS_WITH -> candidate.startsWith(value);
                case ENDS_WITH -> candidate.endsWith(value);
                case CONTAINS -> candidate.contains(value);
            };
        }
    }
    public enum MatchPart {
        NAMESPACE, PATH, FULL
    }

    public enum MatchType {
        EXACT, STARTS_WITH, ENDS_WITH, CONTAINS
    }
}
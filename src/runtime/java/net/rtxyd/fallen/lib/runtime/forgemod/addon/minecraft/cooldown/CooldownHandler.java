package net.rtxyd.fallen.lib.runtime.forgemod.addon.minecraft.cooldown;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;
import net.rtxyd.fallen.lib.runtime.forgemod.util.Serialization;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

import java.util.HashMap;
import java.util.Map;

public class CooldownHandler implements ICooldownHandler {
    public static final int MAX_COOLDOWN_TICKS = 20 * 60 * 60;
    final CooldownContainer container;
    Map<Cooldowns.IDMatcher, InsAttributeModifier> globalModifier = new HashMap<>();
    public static final Codec<CooldownHandler> CODEC = RecordCodecBuilder.create(inst -> {
        return inst.group(
                Codec.unboundedMap(ResourceLocation.CODEC, CooldownAttribute.CODEC).fieldOf("container").forGetter(a -> a.container.byId),
                Codec.unboundedMap(Cooldowns.IDMatcher.CODEC, Serialization.INSATTR_MODIFIER_CODEC).fieldOf("global_modifiers").forGetter(a -> a.globalModifier)
        ).apply(inst, (a, b) -> new CooldownHandler(new CooldownContainer(a), b));
    });

    public CooldownHandler() {
        this.container = new CooldownContainer(new HashMap<>());
    }

    private CooldownHandler(CooldownContainer container, Map<Cooldowns.IDMatcher, InsAttributeModifier> globalModifier) {
        this.container = container;
        this.globalModifier = globalModifier;
    }

    @Override
    public void startCooldown(ResourceLocation id, long gameTime, int cooldown, boolean isModifiable) {
        if (isModifiable) {
            startFlex(id, gameTime, cooldown);
        } else {
            startUnmodifiable(id, gameTime, cooldown);
        }
    }

    private void startUnmodifiable(ResourceLocation id, long gameTime, int cooldown) {
        container.put(id, CooldownAttribute.ofUnmodifiable(id, gameTime, cooldown));
    }

    private void startFlex(ResourceLocation id, long gameTime, int cooldown) {
        container.put(id, CooldownAttribute.of(id, gameTime, cooldown));
    }

    @Override
    public boolean isOnCooldown(ResourceLocation id, long gameTime) {
        return process(id, gameTime) >= gameTime;
    }

    private long process(ResourceLocation id, long gameTime) {
        return container.process(id, gameTime,
                globalModifier.entrySet().stream()
                        .filter(a -> a.getKey().matches(id))
                        .map(a -> a.getValue().withLifetime(InsAttributeModifier.Lifetime.INSTANTANEOUS))
        );
    }

    @Override
    public void applyModifier(ResourceLocation id, InsAttributeModifier modifier) {
        container.applyModifier(id, modifier);
    }

    @Override
    public void commitPostModifier(ResourceLocation id, InsAttributeModifier modifier) {
        container.commitPostModifier(id, modifier);
    }

    @Override
    public void commitPostModifierMatches(Cooldowns.IDMatcher matcher, InsAttributeModifier modifier) {
        container.commitPostModifierMatches(matcher, modifier);
    }

    @Override
    public void applyGlobalModifier(Cooldowns.IDMatcher checker, InsAttributeModifier modifier) {
        globalModifier.put(checker, modifier);
    }

    @Override
    public void removeGlobalModifier(Cooldowns.IDMatcher checker) {
        globalModifier.remove(checker);
    }

    @Override
    public void clearGlobalModifier() {
        globalModifier = new HashMap<>();
    }

    @Override
    public long getRemaining(ResourceLocation id, long gameTime) {
        long time = process(id, gameTime);
        if (time < 0) return -1L;
        return Math.clamp(time - gameTime, 0L, MAX_COOLDOWN_TICKS);
    }

    @Override
    public long getAttributeRemaining(ResourceLocation id, long gameTime) {
        long time = container.getAttributeCooledTime(id);
        if (time < 0) return -1L;
        return Math.clamp(time - gameTime, 0L, MAX_COOLDOWN_TICKS);
    }

    @Override
    public void clear(ResourceLocation id) {
        container.clear(id);
    }

    @Override
    public void clean(long gameTime) {
        container.clean(gameTime);
    }
}

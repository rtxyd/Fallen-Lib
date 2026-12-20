package net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis;

import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import dev.shadowsoffire.apothic_attributes.compat.CurioEquipmentSlot;
import dev.shadowsoffire.apothic_attributes.modifiers.EntityEquipmentSlot;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.rtxyd.fallen.lib.runtime.forgemod.FallenLib;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Common;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public record EquipmentSlotWrapper(@Nullable EquipmentSlot slot, @NotNull String identifier) {
    private static final Map<EquipmentSlot, EquipmentSlotWrapper> vanillaEquipmentWrapper = new IdentityHashMap<>();
    private static final Map<String, EquipmentSlotWrapper> allEquipmentWrappers = new HashMap<>();
    private static final Map<String, Holder<EntityEquipmentSlot>> extraEntries = new HashMap<>();
    private static final Map<String, EquipmentSlotWrapper> curioWrappers = new HashMap<>();

    private static final Map<EquipmentSlot, EquipmentSlotWrapper> vanillaEquipmentWrapperView = new IdentityHashMap<>();
    private static final Map<String, EquipmentSlotWrapper> allEquipmentWrappersView = new HashMap<>();
    private static final Map<String, Holder<EntityEquipmentSlot>> extraEntriesView = new HashMap<>();
    private static final Map<String, EquipmentSlotWrapper> curioWrappersView = new HashMap<>();

    private static final Map<Holder<EntityEquipmentSlot>, EquipmentSlotWrapper> instanceEntries = new IdentityHashMap<>();
    private static boolean initialized = false;

    static {
        vanillaEquipmentWrapper.put(EquipmentSlot.BODY, EquipmentSlotWrappers.BODY);
        vanillaEquipmentWrapper.put(EquipmentSlot.HEAD, EquipmentSlotWrappers.HEAD);
        vanillaEquipmentWrapper.put(EquipmentSlot.CHEST, EquipmentSlotWrappers.CHEST);
        vanillaEquipmentWrapper.put(EquipmentSlot.MAINHAND, EquipmentSlotWrappers.MAIN_HAND);
        vanillaEquipmentWrapper.put(EquipmentSlot.LEGS, EquipmentSlotWrappers.LEGS);
        vanillaEquipmentWrapper.put(EquipmentSlot.FEET, EquipmentSlotWrappers.FEET);
        vanillaEquipmentWrapper.put(EquipmentSlot.OFFHAND, EquipmentSlotWrappers.OFF_HAND);
    }

    public static void init() {
        if (initialized || FallenLib.getStage() != FallenLib.Stage.LOADING) {
            throw new RuntimeException("Wrong timing invoke init method!");
        }
        if (Common.APOTH_LOADED) {
            EquipmentSlotWrappers.BODY.updateDatabases(ALObjects.EquipmentSlots.BODY);
            EquipmentSlotWrappers.HEAD.updateDatabases(ALObjects.EquipmentSlots.HEAD);
            EquipmentSlotWrappers.CHEST.updateDatabases(ALObjects.EquipmentSlots.CHEST);
            EquipmentSlotWrappers.MAIN_HAND.updateDatabases(ALObjects.EquipmentSlots.MAINHAND);
            EquipmentSlotWrappers.LEGS.updateDatabases(ALObjects.EquipmentSlots.LEGS);
            EquipmentSlotWrappers.FEET.updateDatabases(ALObjects.EquipmentSlots.FEET);
            EquipmentSlotWrappers.OFF_HAND.updateDatabases(ALObjects.EquipmentSlots.OFFHAND);
            if (Common.CURIOS_LOADED) {
                curioWrappers.putAll(
                        ALObjects.BuiltInRegs.ENTITY_EQUIPMENT_SLOT.holders()
                                .filter(a -> a.getDelegate().isBound() && a.getDelegate().value() instanceof CurioEquipmentSlot)
                                .map(a -> new EquipmentSlotWrapper(null, ((CurioEquipmentSlot) a.getDelegate().value()).curioType()).updateDatabases(a.getDelegate()))
                                .collect(Collectors.toMap(EquipmentSlotWrapper::toString, Function.identity()))
                );
            }
        }
        initialized = true;
    }

    EquipmentSlotWrapper updateDatabases(@NotNull Holder<EntityEquipmentSlot> extra) {
        allEquipmentWrappers.put(identifier, this);
        if (extra.isBound()) {
            extraEntries.put(identifier, extra);
            instanceEntries.put(extra, this);
        }
        return this;
    }

    public static Map<EquipmentSlot, EquipmentSlotWrapper> getVanillaWrapper() {
        return vanillaEquipmentWrapperView;
    }

    public static Map<String, Holder<EntityEquipmentSlot>> getExtraEntries() {
        return extraEntriesView;
    }

    public static Map<String, EquipmentSlotWrapper> getCurioWrappers() {
        return curioWrappersView;
    }

    public static Map<String, EquipmentSlotWrapper> getAll() {
        return allEquipmentWrappersView;
    }

    public Holder<EntityEquipmentSlot> extractApothHolder() {
        return extraEntries.get(identifier);
    }

    public boolean isEmpty() {
        return this == EquipmentSlotWrappers.NONE || !this.extractApothHolder().isBound();
    }

    public static EquipmentSlotWrapper byESlot(Holder<EntityEquipmentSlot> eSlot) {
        EquipmentSlotWrapper wrapper = instanceEntries.get(eSlot);
        if (wrapper == null) return EquipmentSlotWrappers.NONE;
        return wrapper;
    }
}

package net.rtxyd.fallen.lib.runtime.forgemod.util;

import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;

import java.util.*;
import java.util.function.Predicate;

public class ItemAttributeModifierFactory {
    private final Map<Holder<Attribute>, OperationValues<ResourceLocation>> ATTR_ID_CACHE = new HashMap<>();
    private final Map<Holder<Attribute>, OperationValues<String>> ATTR_NAME_CACHE = new HashMap<>();
    private final Map<Holder<Attribute>, ItemModifierValues> MODIFIER_VALUES = new HashMap<>();
    private final String nameSpace;
    private final String pathPrefix;

    public ItemAttributeModifierFactory(String nameSpace, String pathPrefix) {
        this.nameSpace = nameSpace;
        this.pathPrefix = pathPrefix;
    }

    public static final class ItemModifierValues {
        private final Holder<Attribute> attr;
        private double addValue;
        private double multipliedBase;
        private double multipliedTotal;

        public ItemModifierValues(Holder<Attribute> attr, double addValue, double multipliedBase, double multipliedTotal) {
            this.attr = attr;
            this.addValue = addValue;
            this.multipliedBase = multipliedBase;
            this.multipliedTotal = multipliedTotal;
        }

        public Holder<Attribute> attr() {
            return attr;
        }

        public double addValue() {
            return addValue;
        }

        public double multipliedBase() {
            return multipliedBase;
        }

        public double multipliedTotal() {
            return multipliedTotal;
        }
    }

    public record OperationValues<T>(T addValue, T addMultipliedBase, T addMultipliedTotal) {}

    public Map<Holder<Attribute>, ItemModifierValues> computeModifierFinalValues(ItemAttributeModifierEvent event, Predicate<ItemAttributeModifiers.Entry> checker) {
        var multiModifiers = event.getModifiers();
        for (ItemAttributeModifiers.Entry en : multiModifiers) {
            if (checker.negate().test(en)) continue;
            AttributeModifier v = en.modifier();
            Holder<Attribute> attr = en.attribute();
            ItemModifierValues values = MODIFIER_VALUES.computeIfAbsent(attr, (a) -> new ItemModifierValues(a, 0, 0, 0));
            switch (v.operation()) {
                case ADD_VALUE -> {
                    values.addValue += v.amount();
                }
                case ADD_MULTIPLIED_BASE -> {
                    values.multipliedBase += v.amount();
                }
                case ADD_MULTIPLIED_TOTAL -> {
                    values.multipliedTotal += v.amount();
                }
            }
        }
        return Collections.unmodifiableMap(MODIFIER_VALUES);
    }

    public OperationValues<ResourceLocation> getGlobalIDs(Holder<Attribute> attr) {
        return ATTR_ID_CACHE.computeIfAbsent(attr, v -> {
            OperationValues<String> names = getAttrNames(attr);
            return new OperationValues<>(
                    ResourceLocation.fromNamespaceAndPath(nameSpace, names.addValue),
                    ResourceLocation.fromNamespaceAndPath(nameSpace, names.addMultipliedBase),
                    ResourceLocation.fromNamespaceAndPath(nameSpace, names.addMultipliedTotal)
            );
        });
    }
    public OperationValues<String> getAttrNames(Holder<Attribute> attr) {
        return ATTR_NAME_CACHE.computeIfAbsent(attr, a -> new OperationValues<>(
                pathPrefix + attr.getKey() + 0 ,
                pathPrefix + attr.getKey() + 1,
                pathPrefix + attr.getKey() + 2)
        );
    }
}

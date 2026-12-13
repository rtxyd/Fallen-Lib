package net.rtxyd.fallen.lib.runtime.forgemod.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.EquipmentSlotWrapper;

@EventBusSubscriber
public class CommonSetup {

    @SubscribeEvent
    public static void postRegister(FMLCommonSetupEvent event) {
        EquipmentSlotWrapper.init();
    }
}

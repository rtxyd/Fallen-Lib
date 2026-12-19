package net.rtxyd.fallen.lib.runtime.forgemod.util;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.rtxyd.fallen.lib.runtime.forgemod.FallenLib;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Common;
import net.rtxyd.fallen.lib.runtime.forgemod.util.eventkey.EventKey;
import net.rtxyd.fallen.lib.util.call.ContextKeyRegistry;

import java.util.*;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

@EventBusSubscriber
public class GameLifecycleHelper {
    public static IClientPlayerSupplier pSupplier = () -> null;
    static volatile Thread clientThread = null;
    static volatile Thread serverThread = null;
    private static int maxContainerMapSize = -1;
    static int serverCycleTickCount = -2;
    static int clientCycleTickCount = -2;

    private static final ContextKeyRegistry CTX_KEY_REG = new ContextKeyRegistry();
    static final ServerClientCallBox CALL_BOX = new ServerClientCallBox();
    private static final Map<Container, Set<Player>> CONTAINER_PLAYER_MAP = new HashMap<>();
    private static final Map<Player, AbstractContainerMenu> PLAYER_MENU_SNAPSHOT = new HashMap<>();

    public static final CallKey<AbstractContainerMenu> LAST_MENU = CTX_KEY_REG.register("fallen_lib.player.menu", CallKey::new);
    public static final Consumer<Exception> EMPTY_EX = o -> {};

    public static <T> CallKey<T> registerCallKey(String id) {
        if (FallenLib.getStage() == FallenLib.Stage.COMPLETE) {
            throw new UnsupportedOperationException("ContextKey can only be registered on mod loading phase");
        }
        return CTX_KEY_REG.register(id, CallKey::new);
    }

    public static <T> CallKey<T> getCallKey(String id) {
        return CTX_KEY_REG.get(id);
    }

    public static <C, H> void submitCallback(EventKey<C, H> eventKey, C anchor, H handler) {
        eventKey.submit(anchor, handler);
    }

    public static Set<Player> getContainerActivePlayers(Container menu) {
        return CONTAINER_PLAYER_MAP.get(menu);
    }

    public static <T> void submitContextCall(CallKey<T> key, Callable<T> call) {
        key.init();
        CALL_BOX.submit(key, call);
    }

    public static <T> T callIfPresent(CallKey<T> key, Consumer<Exception> handleEx) {
        if (!key.isInitialized()) return null;
        key.updateCallCount();
        return CALL_BOX.getAndCallIfPresent(key, handleEx);
    }

    public static <T> T callAndRemoveIfPresent(CallKey<T> key, Consumer<Exception> handleEx) {
        key.resetCallCount();
        return CALL_BOX.takeAndCallIfPresent(key, handleEx);
    }

    public static <T> T callAndRemoveIfFirst(CallKey<T> key, Consumer<Exception> handleEx) {
        if (key.isCalled()) return null;
        key.resetCallCount();
        return CALL_BOX.takeAndCallIfPresent(key, handleEx);
    }

    public static <T> T callAndRemoveIfCalled(CallKey<T> key, Consumer<Exception> handleEx) {
        if (!key.isCalled()) return null;
        key.resetCallCount();
        return CALL_BOX.takeAndCallIfPresent(key, handleEx);
    }

    public static <T> T callIfSameTick(CallKey<T> key, Consumer<Exception> handleEx) {
        if (!key.isInitialized() || !isInSameTick(key)) return null;
        key.updateCallCount();
        return CALL_BOX.getAndCallIfPresent(key, handleEx);
    }

    public static <T> T callAndRemoveIfSameTick(CallKey<T> key, Consumer<Exception> handleEx) {
        if (!isInSameTick(key)) return null;
        key.resetCallCount();
        return CALL_BOX.takeAndCallIfPresent(key, handleEx);
    }

    public static <T> T callAndRemoveIfSameTickFirst(CallKey<T> key, Consumer<Exception> handleEx) {
        if (key.isCalled() || !isInSameTick(key)) return null;
        key.resetCallCount();
        return CALL_BOX.takeAndCallIfPresent(key, handleEx);
    }

    public static void removeWithoutCall(CallKey<?> key) {
        key.resetCallCount();
        CALL_BOX.remove(key);
    }

    public static int getClientCycleTickCount() {
        return clientCycleTickCount;
    }

    public static int getServerCycleTickCount() {
        return serverCycleTickCount;
    }

    public static boolean isClientSide() {
        return !CALL_BOX.isThread0();
    }

    public static boolean isInSameTick(CallKey<?> key) {
        if (key.getCallCount() > -1) {
            if (isClientSide()) {
                int client = key.getClientFingerprint();
                if (client > -1) {
                    return client == clientCycleTickCount;
                }
            } else {
                int server = key.getServerFingerprint();
                if (server > -1) {
                    return server == serverCycleTickCount;
                }
            }
        }
        return false;
    }

    public static Player getClientPlayer() {
        return pSupplier.player();
    }

    public static Optional<Level> safeGetClientLevel() {
        if (FMLLoader.getDist() == Dist.CLIENT) {
            Player player = pSupplier.player();
            if (player != null) {
                return Optional.of(player.level());
            }
        }
        return Optional.empty();
    }

    public static Level getClientLevel() {
        Player localPlayer = pSupplier.player();
        if (localPlayer == null) return null;
        return localPlayer.level();
    }

    public static boolean removeEntityOnServer(UUID uuid, Predicate<Entity> entityPredicate) {
        Entity entity = getEntityOnServer(uuid, entityPredicate);
        if (entity == null) return false;
        entity.discard();
        return true;
    }

    public static Entity getEntityOnServer(UUID uuid, Predicate<Entity> entityPredicate) {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (!isRunOnServerThread() || server == null) return null;
        for (ServerLevel le : server.getAllLevels()) {
            Entity entity = le.getEntity(uuid);
            if (entity != null && entityPredicate.test(entity)) {
                return entity;
            }
        }
        return null;
    }

    public static boolean isRunOnServerThread() {
        return Thread.currentThread() == serverThread;
    }
    public static boolean isRunOnClientThread() {
        return Thread.currentThread() == clientThread;
    }

    @SubscribeEvent
    static void onServerStart(ServerStartedEvent event) {
        Thread st = Thread.currentThread();
        CALL_BOX.setThread(0, st);
        serverThread = st;
        serverCycleTickCount = 0;
    }
    @SubscribeEvent
    static void onServerTickStart(ServerTickEvent.Pre e) {
        ++serverCycleTickCount;
    }
    @SubscribeEvent
    static void onClientTickStart(ClientTickEvent.Pre e) {
        clientCycleTickCount++;
    }
    @SubscribeEvent
    static void onServerStopped(ServerStoppedEvent e) {
        serverThread = null;
        CALL_BOX.clear();
        CALL_BOX.setThread(0, null);
        CONTAINER_PLAYER_MAP.clear();
        PLAYER_MENU_SNAPSHOT.clear();
        CTX_KEY_REG.forEachContextKey(c -> {
            if (c instanceof CallKey<?> callKey) {
                callKey.resetCallCount();
            }
        });
        serverCycleTickCount = 0;
    }
    @SubscribeEvent
    static void onPlayerLogOut(PlayerEvent.PlayerLoggedOutEvent e) {
        removePlayerFromAllContainers(e.getEntity());
        PLAYER_MENU_SNAPSHOT.remove(e.getEntity());
    }
    @SubscribeEvent
    static void onPlayerLogIn(PlayerEvent.PlayerLoggedInEvent e) {
        e.getEntity().getData(Common.AttachmentTypes.CD_HANDLER).clean(e.getEntity().level().getGameTime());
    }
    static void removePlayerFromAllContainers(Player p) {
        for (Set<Player> set : CONTAINER_PLAYER_MAP.values()) {
            set.remove(p);
        }
        CONTAINER_PLAYER_MAP.entrySet().removeIf(e -> e.getValue().isEmpty());
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    static void onPlayerTick(PlayerTickEvent.Post e) {
        Player p = e.getEntity();
        if (p.level().isClientSide) return;
//        if (p.tickCount % 3 != 0) return;
        AbstractContainerMenu menu = PLAYER_MENU_SNAPSHOT.get(p);
        if (menu == null) return;
        if (p.containerMenu == menu) {
            return;
        } else {
            if (p.containerMenu == p.inventoryMenu) {
                updateContainerMap(menu, p);
            } else {
                if (p.containerMenu != null && p.containerMenu.stillValid(p)) {
                    PLAYER_MENU_SNAPSHOT.put(p, p.containerMenu);
                    storeContainerMap(p);
                    updateContainerMap(menu, p);
                }
            }
        }
    }
    @SubscribeEvent
    static void onContainerOpen(PlayerContainerEvent.Open e) {
        Player p = e.getEntity();
        if (p.level().isClientSide) return;
        AbstractContainerMenu menu = e.getContainer();
        PLAYER_MENU_SNAPSHOT.put(p, menu);
        if (menu != p.inventoryMenu) {
            storeContainerMap(p);
            int size = CONTAINER_PLAYER_MAP.size();
//            if (size > 400) {
//                FallenLib.LOGGER.warn("Container map unusually large: {}", size);
//            }
            if (size > maxContainerMapSize) {
                maxContainerMapSize = size;
                FallenLib.LOGGER.info("New max container map size: {}", size);
            }
        }
    }
    @SubscribeEvent
    static void onContainerClose(PlayerContainerEvent.Close e) {
        Player p = e.getEntity();
        if (p.level().isClientSide) return;
        AbstractContainerMenu menu = e.getContainer();
        PLAYER_MENU_SNAPSHOT.remove(p);
        if (menu != p.inventoryMenu) {
            updateContainerMap(e.getContainer(), e.getEntity());
        }
    }
    private static void storeContainerMap(Player p) {
        if (p.containerMenu == null) return;
        Container last = null;
        for (Slot slot : p.containerMenu.slots) {
            if (last != slot.container) {
                last = slot.container;
                CONTAINER_PLAYER_MAP.computeIfAbsent(last, c -> new HashSet<>()).add(p);
            }
        }
    }
    private static void updateContainerMap(AbstractContainerMenu menu, Player p) {
        if (p.containerMenu == null || menu == null) return;
        Container last = null;
        for (Slot slot : menu.slots) {
            if (last != slot.container) {
                last = slot.container;
                Set<Player> pSet = CONTAINER_PLAYER_MAP.get(last);
                if (pSet == null) continue;
                pSet.remove(p);
                if (pSet.isEmpty()) {
                    CONTAINER_PLAYER_MAP.remove(last);
                }
            }
        }
    }
}

package net.rtxyd.fallen.lib.util;

public record CakyKey(String id, Type type) {

    public static CakyKey of(String id, Type type) {
        return new CakyKey(id, type);
    }
    /**
     * When first create, type can't be changed.
     */
    public enum Type {
        /**
         * once create, loader and reviewer can't be changed
         */
        FINAL,
        /**
         * loader and reviewer are directly from your parameters
         */
        MANUAL,
        /**
         * once there's an instance, the value can't be changed
         */
        SINGLETON
    }
}
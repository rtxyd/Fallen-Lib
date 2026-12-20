package net.rtxyd.fallen.lib.util;

public final class MutableBoolean {
    private boolean value;

    public MutableBoolean(boolean initVal) {
        this.value = initVal;
    }
    public boolean get() {
        return this.value;
    }
    public void revert() {
        this.value = !value;
    }
    public void set(boolean para) {
        this.value = para;
    }
}

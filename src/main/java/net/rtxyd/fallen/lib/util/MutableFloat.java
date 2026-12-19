package net.rtxyd.fallen.lib.util;

public final class MutableFloat {
    private float value;

    public MutableFloat(float initVal) {
        this.value = initVal;
    }
    public float get() {
        return this.value;
    }
    public void set(float para) {
        this.value = para;
    }
    public void add(float para) {
        this.value += para;
    }
    public float addAndGet(float value) {
        return this.value += value;
    }
    public float getAndAdd(float para) {
        float old = this.value;
        this.value += para;
        return old;
    }
}

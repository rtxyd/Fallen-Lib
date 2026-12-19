package net.rtxyd.fallen.lib.util;

public class MutableInteger {
    private int value;

    public MutableInteger(int initVal) {
        this.value = initVal;
    }
    public int get() {
        return this.value;
    }
    public void set(int para) {
        this.value = para;
    }
    public void add(int para) {
        this.value += para;
    }
    public int addAndGet(int para) {
        this.value += para;
        return this.value;
    }
    public int getAndAdd(int para) {
        int old = this.value;
        this.value += para;
        return old;
    }
}

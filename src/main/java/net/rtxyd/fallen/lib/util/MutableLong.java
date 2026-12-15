package net.rtxyd.fallen.lib.util;

public class MutableLong {
    private long value;

    public MutableLong(long initVal) {
        this.value = initVal;
    }
    public long get() {
        return this.value;
    }
    public void set(long para) {
        this.value = para;
    }
    public void add(long para) {
        this.value += para;
    }
    public long addAndGet(long para) {
        this.value += para;
        return this.value;
    }
    public long getAndAdd(long para) {
        long old = this.value;
        this.value += para;
        return old;
    }
}

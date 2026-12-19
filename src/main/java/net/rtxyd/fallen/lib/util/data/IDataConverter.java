package net.rtxyd.fallen.lib.util.data;

public interface IDataConverter<T> {

    T createBoolean(boolean value);

    boolean getBoolean(T value);

    T createByte(byte value);

    byte getByte(T value);

    T createShort(short value);

    short getShort(T value);

    T createInt(int value);

    int getInt(T value);

    T createLong(long value);

    long getLong(T value);

    T createFloat(float value);

    float getFloat(T value);

    T createDouble(double value);

    double getDouble(T value);

    T createString(String value);

    String getString(T value);
}
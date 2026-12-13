package net.rtxyd.fallen.lib.runtime.forgemod.util;

import com.mojang.serialization.DynamicOps;
import net.rtxyd.fallen.lib.util.data.DataConversionException;
import net.rtxyd.fallen.lib.util.data.IDataConverter;

import java.util.Objects;

public class DynamicOpsConverter<T> implements IDataConverter<T> {

    private final DynamicOps<T> ops;

    public DynamicOpsConverter(DynamicOps<T> ops) {
        this.ops = Objects.requireNonNull(ops);
    }

    private Number getNumber(T value) {
        return ops.getNumberValue(value).getOrThrow(DataConversionException::new);
    }

    private long getIntegral(T value, long min, long max) {
        Number number = getNumber(value);

        if (number instanceof Byte
                || number instanceof Short
                || number instanceof Integer
                || number instanceof Long) {
            long result = number.longValue();

            if (result < min || result > max) {
                throw new DataConversionException("Integer out of range: " + number);
            }

            return result;
        }

        double d = number.doubleValue();
        if (!Double.isFinite(d)
                || d != Math.rint(d)
                || d < min
                || d > max) {
            throw new DataConversionException("Cannot convert number to integer: " + number);
        }

        return (long) d;
    }

    private float getFloating(T value) {
        Number number = getNumber(value);
        float result = number.floatValue();

        if (!Float.isFinite(result)) {
            throw new DataConversionException("Float overflow: " + number);
        }

        return result;
    }

    private double getFloatingDouble(T value) {
        Number number = getNumber(value);
        double result = number.doubleValue();

        if (!Double.isFinite(result)) {
            throw new DataConversionException("Double overflow: " + number);
        }

        return result;
    }

    @Override
    public T createBoolean(boolean value) {
        return ops.createBoolean(value);
    }

    @Override
    public boolean getBoolean(T value) {
        return ops.getBooleanValue(value).getOrThrow(DataConversionException::new);
    }

    @Override
    public T createByte(byte value) {
        return ops.createByte(value);
    }

    @Override
    public byte getByte(T value) {
        return (byte) getIntegral(value, Byte.MIN_VALUE, Byte.MAX_VALUE);
    }

    @Override
    public T createShort(short value) {
        return ops.createShort(value);
    }

    @Override
    public short getShort(T value) {
        return (short) getIntegral(value, Short.MIN_VALUE, Short.MAX_VALUE);
    }

    @Override
    public T createInt(int value) {
        return ops.createInt(value);
    }

    @Override
    public int getInt(T value) {
        return (int) getIntegral(value, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    @Override
    public T createLong(long value) {
        return ops.createLong(value);
    }

    @Override
    public long getLong(T value) {
        return getIntegral(value, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    @Override
    public T createFloat(float value) {
        return ops.createFloat(value);
    }

    @Override
    public float getFloat(T value) {
        return getFloating(value);
    }

    @Override
    public T createDouble(double value) {
        return ops.createDouble(value);
    }

    @Override
    public double getDouble(T value) {
        return getFloatingDouble(value);
    }

    @Override
    public T createString(String value) {
        return ops.createString(value);
    }

    @Override
    public String getString(T value) {
        return ops.getStringValue(value).getOrThrow(DataConversionException::new);
    }
}
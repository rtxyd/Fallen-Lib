package net.rtxyd.fallen.lib.util.ins_attr;

import net.rtxyd.fallen.lib.util.data.IDataConverter;

import java.util.HashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class AttrCalc<I> {
    private final I instance;
    private final float initBase;
    private float setInitial;
    private float multiplyBase;
    private float addBase;
    private float setBase;
    private float setBaseCalc;
    private float multiplyFinal;
    private float addFinal;
    private float setFinal;
    private float setFinalCalc;
    private long setInitialPriority = Long.MIN_VALUE;
    private long setBasePriority = Long.MIN_VALUE;
    private long setFinalPriority = Long.MIN_VALUE;

    public AttrCalc(I instance, float initBase) {
        this.instance = instance;
        this.initBase = initBase;
        this.multiplyBase = 1.0f;
        this.addBase = 0;
        this.setInitial = initBase;
        this.setBase = initBase;
        this.multiplyFinal = 1.0f;
        this.addFinal = 0;
        this.setFinal = initBase;
    }

    private AttrCalc(I instance, float initBase, float setInitial, float multiplyBase, float addBase, float setBase, float multiplyFinal, float addFinal, float setFinal, long setInitialPriority, long setBasePriority, long setFinalPriority) {
        this.instance = instance;
        this.initBase = initBase;
        this.setInitial = setInitial;
        this.multiplyBase = multiplyBase;
        this.addBase = addBase;
        this.multiplyFinal = multiplyFinal;
        this.addFinal = addFinal;
        this.setFinal = setFinal;
        this.setInitialPriority = setInitialPriority;
        this.setBasePriority = setBasePriority;
        this.setFinalPriority = setFinalPriority;
    }

    public void reset() {
        this.setFinal = initBase;
        this.setInitial = initBase;
        this.multiplyBase = 1.0f;
        this.addBase = 0;
        this.setBase = initBase;
        this.multiplyFinal = 1.0f;
        this.addFinal = 0;
        this.setInitialPriority = Long.MIN_VALUE;
        this.setBasePriority = Long.MIN_VALUE;
        this.setFinalPriority = Long.MIN_VALUE;
    }

    public I getInstance() {
        return instance;
    }

    public float getInitBase() {
        return initBase;
    }

    public I output(BiFunction<I, Float, I> function) {
        if (setFinalPriority != Long.MAX_VALUE) {
            throw new IllegalStateException("Must compute final before output!");
        }
        return function.apply(instance, setFinal);
    }

    public AttrCalc<I> computeFinal() {
        calcSetBaseCalc();
        calcSetBase(setBaseCalc, Long.MAX_VALUE);
        calcSetFinalCalc();
        calcSetFinal(setFinalCalc, Long.MAX_VALUE);
        return this;
    }

    public AttrCalc<I> calc(InsAttributeModifier modifier) {
        float value = modifier.value();
        long priority = modifier.priority();
        switch (modifier.type()) {
            case ADD_MULTIPLIED_BASE -> {
                this.calcMultiplyBase(value);
            }
            case ADD_BASE -> {
                this.calcAddBase(value);
            }
            case SET_BASE -> {
                this.calcSetBase(value, priority);
            }
            case ADD_MULTIPLIED_FINAL -> {
                this.calcMultiplyFinal(value);
            }
            case ADD_FINAL -> {
                this.calcAddFinal(value);
            }
            case SET_FINAL -> {
                this.calcSetFinal(value, priority);
            }
            case SET_INITIAL -> {
                this.calcSetInitial(value, priority);
            }
            case NONE -> {
            }
            default -> {
                throw new UnsupportedOperationException("Attempt to add null modifier!");
            }
        }
        return this;
    }

    private void calcMultiplyBase(float value) {
        this.multiplyBase += value;
    }

    private void calcAddBase(float value) {
        this.addBase += value;
    }

    private void calcSetBase(float value, long priority) {
        if (priority > this.setBasePriority) {
            this.setBase = value;
            this.setBasePriority = priority;
        } else if (this.setBasePriority == priority && this.setBase < value) {
            this.setBase = value;
        }
    }

    private void calcMultiplyFinal(float value) {
        this.multiplyFinal += value;
    }

    private void calcAddFinal(float value) {
        this.addFinal += value;
    }

    private void calcSetFinal(float value, long priority) {
        if (priority > this.setFinalPriority) {
            this.setFinal = value;
            this.setFinalPriority = priority;
        } else if (this.setFinalPriority == priority && this.setFinal < value) {
            this.setFinal = value;
        }
    }

    private void calcSetInitial(float value, long priority) {
        if (priority > this.setInitialPriority) {
            this.setInitial = value;
            this.setInitialPriority = priority;
        } else if (this.setInitialPriority == priority && this.setInitial < value) {
            this.setInitial = value;
        }
    }

    private void calcSetBaseCalc() {
        this.setBaseCalc = setInitial * Math.max(0, multiplyBase) + addBase;
    }

    private void calcSetFinalCalc() {
        this.setFinalCalc = setBase * Math.max(0, multiplyFinal) + addFinal;
    }

    public boolean hasSetBase() {
        return this.setBasePriority != Long.MIN_VALUE;
    }

    public boolean hasSetFinal() {
        return this.setFinalPriority != Long.MIN_VALUE;
    }

    public boolean hasSetInitial() {
        return this.setInitialPriority != Long.MIN_VALUE;
    }

    public <T> Map<String, T> serializeToMap(IDataConverter<T> converter, Function<I, T> serializer) {
        Map<String, T> result = new HashMap<>();
        result.put("instance", serializer.apply(instance));
        result.put("init_base", converter.createFloat(initBase));
        result.put("multiply_base", converter.createFloat(multiplyBase));
        result.put("multiply_final", converter.createFloat(multiplyFinal));
        result.put("add_base", converter.createFloat(addBase));
        result.put("add_final", converter.createFloat(addFinal));
        result.put("set_initial", converter.createFloat(setInitial));
        result.put("set_base", converter.createFloat(setBase));
        result.put("set_final", converter.createFloat(setFinal));
        result.put("set_initial_priority", converter.createLong(setInitialPriority));
        result.put("set_base_priority", converter.createLong(setBasePriority));
        result.put("set_final_priority", converter.createLong(setFinalPriority));
        return result;
    }

    public static <I, T> AttrCalc<I> deserializeFromMap(Map<String, T> map, IDataConverter<T> converter, Function<T, I> deserializer) {
        return new AttrCalc<>(
                deserializer.apply(map.get("instance")),
                converter.getFloat(map.get("init_base")),
                converter.getFloat(map.get("set_initial")),
                converter.getFloat(map.get("multiply_base")),
                converter.getFloat(map.get("add_base")),
                converter.getFloat(map.get("set_base")),
                converter.getFloat(map.get("multiply_final")),
                converter.getFloat(map.get("add_final")),
                converter.getFloat(map.get("set_final")),
                converter.getLong(map.get("set_initial_priority")),
                converter.getLong(map.get("set_base_priority")),
                converter.getLong(map.get("set_final_priority"))
        );
    }

    public static <I> AttrCalc<I> fromSnapshot(I instance, Snapshot snapshot) {
        return new AttrCalc<I>(instance, snapshot.initBase(), snapshot.setInitial(), snapshot.multiplyBase(), snapshot.addBase(), snapshot.setBase(), snapshot.multiplyFinal(), snapshot.addFinal(), snapshot.setFinal(), snapshot.setInitialPriority(), snapshot.setBasePriority(), snapshot.setFinalPriority());
    }
    public Snapshot toSnapshot() {
        return Snapshot.of(initBase, setInitial, multiplyBase, addBase, setBase, multiplyFinal, addFinal, setFinal, setInitialPriority, setBasePriority, setFinalPriority);
    }
    public AttrCalc<I> copy(I instance) {
        return new AttrCalc<>(instance, this.initBase, this.setInitial, this.multiplyBase, this.addBase, this.setBase, this.multiplyFinal, this.addFinal, this.setFinal, this.setInitialPriority, this.setBasePriority, this.setFinalPriority);
    }
    public static record Snapshot(long[] data) {

        public static final int DATA_LENGTH = 7;

        public Snapshot {
            if (data.length != DATA_LENGTH) {
                throw new IllegalArgumentException("Invalid AttrCalcSnapshot length: " + data.length);
            }
            data = data.clone();
        }

        @Override
        public long[] data() {
            return data.clone();
        }

        private static long pack(float high, float low) {
            return ((long) Float.floatToRawIntBits(high) << 32)
                    | (Float.floatToRawIntBits(low) & 0xFFFFFFFFL);
        }

        private static float highFloat(long value) {
            return Float.intBitsToFloat((int) (value >>> 32));
        }

        private static float lowFloat(long value) {
            return Float.intBitsToFloat((int) value);
        }

        public static Snapshot of(float initBase, float setInitial, float multiplyBase, float addBase, float setBase, float multiplyFinal, float addFinal, float setFinal, long setInitialPriority, long setBasePriority, long setFinalPriority) {
            return new Snapshot(new long[]{
                    pack(initBase, setInitial),
                    pack(multiplyBase, addBase),
                    pack(setBase, multiplyFinal),
                    pack(addFinal, setFinal),
                    setInitialPriority,
                    setBasePriority,
                    setFinalPriority
            });
        }

        public float initBase() {
            return highFloat(data[0]);
        }

        public float setInitial() {
            return lowFloat(data[0]);
        }

        public float multiplyBase() {
            return highFloat(data[1]);
        }

        public float addBase() {
            return lowFloat(data[1]);
        }

        public float setBase() {
            return highFloat(data[2]);
        }

        public float multiplyFinal() {
            return lowFloat(data[2]);
        }

        public float addFinal() {
            return highFloat(data[3]);
        }

        public float setFinal() {
            return lowFloat(data[3]);
        }

        public long setInitialPriority() {
            return data[4];
        }

        public long setBasePriority() {
            return data[5];
        }

        public long setFinalPriority() {
            return data[6];
        }
    }
}
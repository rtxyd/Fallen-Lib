package net.rtxyd.fallen.lib.util.ins_attr;  
  
import java.util.function.BiFunction;  
  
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
  
    public final I getInstance() {  
        return instance;  
    }  
  
    public I output(BiFunction<I, Float, I> function) {  
        if (setFinalPriority != Long.MAX_VALUE) {  
            throw new IllegalStateException("Must compute final before output!");  
        }  
        return function.apply(instance, setFinal);  
    }  
  
    public final AttrCalc<I> computeFinal() {  
        calcSetBaseCalc();  
        calcSetBase(setBaseCalc, Long.MAX_VALUE);  
        calcSetFinalCalc();  
        calcSetFinal(setFinalCalc, Long.MAX_VALUE);  
        return this;  
    }  
  
    public final AttrCalc<I> calc(InsAttributeModifier modifier) {  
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
            case NONE -> {}  
            default -> {  
                throw new UnsupportedOperationException("Attempt to add null modifier!");  
            }  
        }  
        return this;  
    }  
  
    private final void calcMultiplyBase(float value) {  
        this.multiplyBase += value;  
    }  
  
    private final void calcAddBase(float value) {  
        this.addBase += value;  
    }  
  
    private final void calcSetBase(float value, long priority) {  
        if (priority > this.setBasePriority) {  
            this.setBase = value;  
            this.setBasePriority = priority;  
        }  
        else if (this.setBasePriority == priority && this.setBase < value) {  
            this.setBase = value;  
        }  
    }  
  
    private final void calcMultiplyFinal(float value) {  
        this.multiplyFinal += value;  
    }  
  
    private final void calcAddFinal(float value) {  
        this.addFinal += value;  
    }  
  
    private final void calcSetFinal(float value, long priority) {  
        if (priority > this.setFinalPriority) {  
            this.setFinal = value;  
            this.setFinalPriority = priority;  
        }  
        else if (this.setFinalPriority == priority && this.setFinal < value) {  
            this.setFinal = value;  
        }  
    }  
  
    private void calcSetInitial(float value, long priority) {  
        if (priority > this.setInitialPriority) {  
            this.setInitial = value;  
            this.setInitialPriority = priority;  
        }  
        else if (this.setInitialPriority == priority && this.setInitial < value) {  
            this.setInitial = value;  
        }  
    }  
  
    private final void calcSetBaseCalc() {  
        this.setBaseCalc = setInitial * Math.max(0, multiplyBase) + addBase;  
    }  
  
    private final void calcSetFinalCalc() {  
        this.setFinalCalc = setBase * Math.max(0, multiplyFinal) + addFinal;  
    }  
  
    public final boolean hasSetBase() {  
        return this.setBasePriority != Long.MIN_VALUE;  
    }  
  
    public final boolean hasSetFinal() {  
        return this.setFinalPriority != Long.MIN_VALUE;  
    }  
  
    public final boolean hasSetInitial() {  
        return this.setInitialPriority != Long.MIN_VALUE;  
    }  
}
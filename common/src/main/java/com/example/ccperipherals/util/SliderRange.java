package com.example.ccperipherals.util;

/** A whole number held between a minimum and a maximum. Plain Java, with nothing from Minecraft. */
public final class SliderRange {
    /** The furthest from zero a bound may be. */
    public static final int LIMIT = 1_000_000;

    private int min = 0;
    private int max = 100;
    private int value = 0;

    public int min() {
        return min;
    }

    public int max() {
        return max;
    }

    public int value() {
        return value;
    }

    /** Sets the value, moved inside the range if needed. @return true if the value changed. */
    public boolean setValue(int newValue) {
        int clamped = Math.max(min, Math.min(max, newValue));
        if (clamped == value) return false;
        value = clamped;
        return true;
    }

    /** @return why this range isn't allowed, or null if it is. */
    public static String problem(int min, int max) {
        if (min < -LIMIT || max > LIMIT) return "limits must be between " + -LIMIT + " and " + LIMIT;
        if (min >= max) return "minimum must be less than maximum";
        return null;
    }

    /** Sets both bounds, keeping the value inside them. @throws IllegalArgumentException if not allowed. */
    public void setRange(int newMin, int newMax) {
        String problem = problem(newMin, newMax);
        if (problem != null) throw new IllegalArgumentException(problem);
        min = newMin;
        max = newMax;
        setValue(value);
    }

    /** Where the value sits along the slider, from 0 (minimum) to 1 (maximum). */
    public double fraction() {
        return (double) (value - min) / (max - min);
    }

    /** The value at a position along the slider, from 0 to 1. */
    public int valueAt(double fraction) {
        return (int) Math.round(min + fraction * (max - min));
    }
}

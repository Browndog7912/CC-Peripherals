package com.example.ccperipherals.util;

/** The joystick's number crunching, in plain Java. Positions are whole numbers from -100 to 100 on each axis. */
public final class JoystickMath {
    public static final int MAX = 100;
    /** Past this the stick counts as leaning that way, for the model. */
    private static final int LEAN = 33;

    private JoystickMath() {
    }

    /** Clamp each axis to -100..100, then pull the point back inside the circle if it is outside. */
    public static int[] limit(int x, int y) {
        x = Math.max(-MAX, Math.min(MAX, x));
        y = Math.max(-MAX, Math.min(MAX, y));
        double length = Math.sqrt((double) x * x + (double) y * y);
        if (length > MAX) {
            x = (int) Math.round(x * MAX / length);
            y = (int) Math.round(y * MAX / length);
        }
        return new int[]{x, y};
    }

    /** 0 = leaning negative, 1 = upright, 2 = leaning positive. */
    public static int lean(int axis) {
        return axis > LEAN ? 2 : axis < -LEAN ? 0 : 1;
    }

    /** 0 to 1. */
    public static double magnitude(int x, int y) {
        return Math.min(1.0, Math.sqrt((double) x * x + (double) y * y) / MAX);
    }

    /** Degrees clockwise from straight forward, 0 to 360. An upright stick gives 0. */
    public static double angle(int x, int y) {
        if (x == 0 && y == 0) return 0;
        double degrees = Math.toDegrees(Math.atan2(x, y));
        return degrees < 0 ? degrees + 360 : degrees;
    }
}

package com.example.ccperipherals.remote;

/**
 * The keys the remote can send. The numbers are GLFW key codes, which is what Minecraft uses and what CC: Tweaked
 * computers expect in {@code key} events (see {@code keys.enter} and friends). They are written out here so the
 * server side doesn't need the client-only GLFW library.
 */
public final class RemoteKeys {
    public static final int SPACE = 32;
    public static final int ENTER = 257;
    public static final int BACKSPACE = 259;
    public static final int RIGHT = 262;
    public static final int LEFT = 263;
    public static final int DOWN = 264;
    public static final int UP = 265;
    public static final int LEFT_CONTROL = 341;
    public static final int RIGHT_CONTROL = 345;

    /** Every key the remote sends. */
    public static final int[] ALL = {SPACE, ENTER, BACKSPACE, RIGHT, LEFT, DOWN, UP, LEFT_CONTROL, RIGHT_CONTROL};

    private RemoteKeys() {
    }

    public static boolean isAllowed(int key) {
        return switch (key) {
            case SPACE, ENTER, BACKSPACE, RIGHT, LEFT, DOWN, UP, LEFT_CONTROL, RIGHT_CONTROL -> true;
            default -> false;
        };
    }
}

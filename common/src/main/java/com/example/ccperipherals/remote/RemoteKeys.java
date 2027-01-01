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
    public static final int TAB = 258;
    public static final int LEFT_SHIFT = 340;
    public static final int RIGHT_SHIFT = 344;
    /** The number keys on the top row: ZERO + 3 is the 3 key. */
    public static final int ZERO = 48;
    /** The number pad keys: KEYPAD_ZERO + 3 is the 3 on the pad. */
    public static final int KEYPAD_ZERO = 320;

    /** Every key the remote sends. */
    public static final int[] ALL = buildAll();

    private RemoteKeys() {
    }

    private static int[] buildAll() {
        int[] named = {SPACE, ENTER, BACKSPACE, TAB, RIGHT, LEFT, DOWN, UP, LEFT_CONTROL, RIGHT_CONTROL, LEFT_SHIFT, RIGHT_SHIFT};
        int[] all = new int[named.length + 20];
        System.arraycopy(named, 0, all, 0, named.length);
        for (int i = 0; i < 10; i++) {
            all[named.length + i] = ZERO + i;
            all[named.length + 10 + i] = KEYPAD_ZERO + i;
        }
        return all;
    }

    /** true for the top row 0-9, which the game also uses to pick a hotbar slot. */
    public static boolean isDigit(int key) {
        return key >= ZERO && key <= ZERO + 9;
    }

    public static boolean isAllowed(int key) {
        for (int allowed : ALL) {
            if (allowed == key) return true;
        }
        return false;
    }
}

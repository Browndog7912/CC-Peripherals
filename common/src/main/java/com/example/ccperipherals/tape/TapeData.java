package com.example.ccperipherals.tape;

import java.util.Arrays;

/**
 * What is recorded on a cassette tape, and where the head is. Plain Java with nothing from Minecraft.
 *
 * <p>The head sits somewhere from 0 (the start) to {@link #length()} (the end of what is recorded). Reading and
 * writing happen at the head and move it along. Writing over the middle replaces what was there; writing at the end
 * makes the recording longer. A tape holds at most {@link #CAPACITY} bytes.
 */
public final class TapeData {
    public static final int CAPACITY = 32768;

    private byte[] data;
    private int position;

    /** @param data the recorded bytes (this takes ownership of the array). @param position where the head is. */
    public TapeData(byte[] data, int position) {
        this.data = data.length > CAPACITY ? Arrays.copyOf(data, CAPACITY) : data;
        this.position = Math.max(0, Math.min(this.data.length, position));
    }

    public static TapeData blank() {
        return new TapeData(new byte[0], 0);
    }

    public int length() {
        return data.length;
    }

    public int position() {
        return position;
    }

    /** The recorded bytes, exactly {@link #length()} of them. Not a copy. */
    public byte[] bytes() {
        return data;
    }

    /** Move the head by {@code offset} bytes (negative goes back), stopping at the start or the end. @return the new position. */
    public int seek(int offset) {
        long target = (long) position + offset;
        position = (int) Math.max(0, Math.min(data.length, target));
        return position;
    }

    public void rewind() {
        position = 0;
    }

    public void seekEnd() {
        position = data.length;
    }

    /** Read up to {@code count} bytes. @return null if the head is at the end of the tape. */
    public byte[] read(int count) {
        if (position >= data.length) return null;
        int n = Math.min(Math.max(0, count), data.length - position);
        byte[] out = Arrays.copyOfRange(data, position, position + n);
        position += n;
        return out;
    }

    /** Read everything from the head to the end. Empty if the head is already there. */
    public byte[] readAll() {
        byte[] out = Arrays.copyOfRange(data, position, data.length);
        position = data.length;
        return out;
    }

    /** Read up to the next newline (not included, and a {@code \r} before it is dropped). @return null at the end of the tape. */
    public byte[] readLine() {
        if (position >= data.length) return null;
        int end = position;
        while (end < data.length && data[end] != '\n') end++;
        int lineEnd = end > position && data[end - 1] == '\r' ? end - 1 : end;
        byte[] out = Arrays.copyOfRange(data, position, lineEnd);
        position = Math.min(data.length, end + 1); // Past the newline, if there was one.
        return out;
    }

    /** Record bytes at the head and move it past them. @return false, changing nothing, if they would not fit. */
    public boolean write(byte[] bytes) {
        long end = (long) position + bytes.length;
        long newLength = Math.max(data.length, end);
        if (newLength > CAPACITY) return false;
        if (newLength > data.length) data = Arrays.copyOf(data, (int) newLength);
        System.arraycopy(bytes, 0, data, position, bytes.length);
        position = (int) end;
        return true;
    }

    /** Erase everything after the head. */
    public void truncate() {
        data = Arrays.copyOf(data, position);
    }

    /** Erase the whole tape and rewind it. */
    public void erase() {
        data = new byte[0];
        position = 0;
    }
}

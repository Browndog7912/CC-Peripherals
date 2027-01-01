package com.example.ccperipherals.tape;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;

import java.util.UUID;

/** Keeps a tape's recording, head position, id and write protection in the NBT of its item stack. */
public final class TapeNbt {
    private static final String DATA = "TapeData";
    private static final String POSITION = "TapePos";
    private static final String ID = "TapeId";
    private static final String PROTECTED = "TapeProtected";

    private TapeNbt() {
    }

    public static boolean isTape(ItemStack stack) {
        return stack.getItem() instanceof CassetteTapeItem;
    }

    public static TapeData load(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        if (nbt == null) return TapeData.blank();
        return new TapeData(nbt.getByteArray(DATA), nbt.getInt(POSITION));
    }

    public static void save(ItemStack stack, TapeData tape) {
        NbtCompound nbt = stack.getOrCreateNbt();
        if (tape.length() == 0) nbt.remove(DATA);
        else nbt.putByteArray(DATA, tape.bytes());
        if (tape.position() == 0) nbt.remove(POSITION);
        else nbt.putInt(POSITION, tape.position());
    }

    /** How many bytes are recorded, without copying them. */
    public static int length(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt == null ? 0 : Math.min(TapeData.CAPACITY, nbt.getByteArray(DATA).length);
    }

    /** The tape's unique id, created the first time it is needed. */
    public static String ensureId(ItemStack stack) {
        NbtCompound nbt = stack.getOrCreateNbt();
        if (!nbt.contains(ID)) nbt.putString(ID, UUID.randomUUID().toString());
        return nbt.getString(ID);
    }

    public static boolean isProtected(ItemStack stack) {
        NbtCompound nbt = stack.getNbt();
        return nbt != null && nbt.getBoolean(PROTECTED);
    }

    public static void setProtected(ItemStack stack, boolean value) {
        NbtCompound nbt = stack.getOrCreateNbt();
        if (value) nbt.putBoolean(PROTECTED, true);
        else nbt.remove(PROTECTED);
    }
}

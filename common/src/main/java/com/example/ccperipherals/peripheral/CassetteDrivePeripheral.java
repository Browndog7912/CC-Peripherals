package com.example.ccperipherals.peripheral;

import com.example.ccperipherals.block.CassetteDriveBlockEntity;
import com.example.ccperipherals.tape.TapeData;
import com.example.ccperipherals.tape.TapeNbt;
import dan200.computercraft.api.lua.LuaException;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.lua.MethodResult;
import dan200.computercraft.api.peripheral.IPeripheral;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.ItemScatterer;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

import java.nio.ByteBuffer;
import java.util.Optional;

/**
 * Peripheral type {@code tape_drive}. A tape is read and written one position at a time, with a head that stays
 * where you leave it (even if the tape is taken out and put back).
 *
 * <p>Data is binary: strings may hold any bytes. Events: {@code tape_inserted, name, id} and
 * {@code tape_removed, name, id}.
 *
 * <pre>
 * local drive = peripheral.find("tape_drive")
 * drive.rewind()
 * drive.write("hello\nworld\n")
 * drive.rewind()
 * print(drive.readLine())  -- hello
 * </pre>
 */
public class CassetteDrivePeripheral extends EventPeripheral {
    private static final String NO_TAPE = "No tape in drive";
    private static final String PROTECTED = "Tape is write protected";
    private static final int MAX_LABEL = 32;

    private final CassetteDriveBlockEntity drive;

    public CassetteDrivePeripheral(CassetteDriveBlockEntity drive) {
        this.drive = drive;
    }

    @Override
    public String getType() {
        return "tape_drive";
    }

    @Override
    public boolean equals(@Nullable IPeripheral other) {
        return other instanceof CassetteDrivePeripheral peripheral && peripheral.drive == drive;
    }

    /** Queue an event on every attached computer: event, peripheral name, tape id. */
    public void fireEvent(String event, ItemStack tape) {
        sendEvent(event, TapeNbt.ensureId(tape));
    }

    private static MethodResult noTape() {
        return MethodResult.of(null, NO_TAPE);
    }

    private static MethodResult bytes(byte[] data) {
        return data == null ? MethodResult.of((Object) null) : MethodResult.of(ByteBuffer.wrap(data));
    }

    // ---- the tape ----

    /** @return true if a tape is in the drive. */
    @LuaFunction(mainThread = true)
    public final boolean hasTape() {
        return drive.hasTape();
    }

    /** @return The tape's label, or nil if it has none or there is no tape. */
    @LuaFunction(mainThread = true)
    public final @Nullable String getLabel() {
        ItemStack tape = drive.getTape();
        return drive.hasTape() && tape.hasCustomName() ? tape.getName().getString() : null;
    }

    /** Sets the label (up to 32 characters), or removes it if given nil. @return true, or false and a reason. */
    @LuaFunction(mainThread = true)
    public final MethodResult setLabel(Optional<String> label) {
        if (!drive.hasTape()) return MethodResult.of(false, NO_TAPE);
        ItemStack tape = drive.getTape();
        if (TapeNbt.isProtected(tape)) return MethodResult.of(false, PROTECTED);
        if (label.isPresent() && label.get().length() > MAX_LABEL) {
            return MethodResult.of(false, "Label too long (max " + MAX_LABEL + " characters)");
        }

        if (label.isPresent() && !label.get().isEmpty()) tape.setCustomName(Text.literal(label.get()));
        else tape.removeCustomName();
        drive.tapeChanged();
        return MethodResult.of(true);
    }

    /** @return The tape's unique id, or nil if there is no tape. */
    @LuaFunction(mainThread = true)
    public final @Nullable String getId() {
        return drive.hasTape() ? TapeNbt.ensureId(drive.getTape()) : null;
    }

    /** @return true if the tape's write protection is on. */
    @LuaFunction(mainThread = true)
    public final boolean isWriteProtected() {
        return drive.hasTape() && TapeNbt.isProtected(drive.getTape());
    }

    /** @return The most bytes any tape can hold. */
    @LuaFunction
    public final int getCapacity() {
        return TapeData.CAPACITY;
    }

    /** @return How many bytes are recorded on the tape, or nil if there is no tape. */
    @LuaFunction(mainThread = true)
    public final @Nullable Integer getLength() {
        return drive.hasTape() ? TapeNbt.load(drive.getTape()).length() : null;
    }

    /** @return Where the head is: 0 at the start, up to getLength() at the end. Nil if there is no tape. */
    @LuaFunction(mainThread = true)
    public final @Nullable Integer getPosition() {
        return drive.hasTape() ? TapeNbt.load(drive.getTape()).position() : null;
    }

    /** Pops the tape out of the drive above the block. @return true, or false and a reason. */
    @LuaFunction(mainThread = true)
    public final MethodResult eject() {
        if (!drive.hasTape()) return MethodResult.of(false, NO_TAPE);

        ItemStack tape = drive.removeTape();
        BlockPos pos = drive.getPos();
        if (drive.getWorld() != null) {
            ItemScatterer.spawn(drive.getWorld(), pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, tape);
        }
        return MethodResult.of(true);
    }

    // ---- moving the head ----

    /** Moves the head by that many bytes (negative goes back), stopping at either end. @return the new position. */
    @LuaFunction(mainThread = true)
    public final MethodResult seek(int offset) {
        if (!drive.hasTape()) return noTape();
        TapeData tape = TapeNbt.load(drive.getTape());
        int position = tape.seek(offset);
        TapeNbt.save(drive.getTape(), tape);
        drive.tapeChanged();
        return MethodResult.of(position);
    }

    /** Moves the head to the start of the tape. @return true, or false and a reason. */
    @LuaFunction(mainThread = true)
    public final MethodResult rewind() {
        if (!drive.hasTape()) return MethodResult.of(false, NO_TAPE);
        TapeData tape = TapeNbt.load(drive.getTape());
        tape.rewind();
        TapeNbt.save(drive.getTape(), tape);
        drive.tapeChanged();
        return MethodResult.of(true);
    }

    /** Moves the head to the end of the recording, ready to add more. @return the new position, or nil and a reason. */
    @LuaFunction(mainThread = true)
    public final MethodResult seekEnd() {
        if (!drive.hasTape()) return noTape();
        TapeData tape = TapeNbt.load(drive.getTape());
        tape.seekEnd();
        TapeNbt.save(drive.getTape(), tape);
        drive.tapeChanged();
        return MethodResult.of(tape.position());
    }

    // ---- reading ----

    /**
     * Reads up to that many bytes from the head and moves it on.
     *
     * @return The bytes, nil at the end of the tape, or nil and a reason if there is no tape.
     */
    @LuaFunction(mainThread = true)
    public final MethodResult read(int count) throws LuaException {
        if (count < 0) throw new LuaException("Count must not be negative");
        if (!drive.hasTape()) return noTape();
        TapeData tape = TapeNbt.load(drive.getTape());
        byte[] data = tape.read(count);
        TapeNbt.save(drive.getTape(), tape);
        drive.tapeChanged();
        return bytes(data);
    }

    /** Reads up to the next newline (not included). @return the line, nil at the end of the tape, or nil and a reason. */
    @LuaFunction(mainThread = true)
    public final MethodResult readLine() {
        if (!drive.hasTape()) return noTape();
        TapeData tape = TapeNbt.load(drive.getTape());
        byte[] data = tape.readLine();
        TapeNbt.save(drive.getTape(), tape);
        drive.tapeChanged();
        return bytes(data);
    }

    /** Reads everything from the head to the end of the tape (an empty string if already there). */
    @LuaFunction(mainThread = true)
    public final MethodResult readAll() {
        if (!drive.hasTape()) return noTape();
        TapeData tape = TapeNbt.load(drive.getTape());
        byte[] data = tape.readAll();
        TapeNbt.save(drive.getTape(), tape);
        drive.tapeChanged();
        return bytes(data);
    }

    // ---- recording ----

    /**
     * Records data at the head, over what is there, and moves the head past it.
     *
     * @return true, or false and a reason (no tape, write protected, or not enough room).
     */
    @LuaFunction(mainThread = true)
    public final MethodResult write(ByteBuffer data) {
        if (!drive.hasTape()) return MethodResult.of(false, NO_TAPE);
        if (TapeNbt.isProtected(drive.getTape())) return MethodResult.of(false, PROTECTED);

        byte[] bytes = new byte[data.remaining()];
        data.duplicate().get(bytes);
        TapeData tape = TapeNbt.load(drive.getTape());
        if (!tape.write(bytes)) {
            return MethodResult.of(false, "Not enough room on the tape (capacity " + TapeData.CAPACITY + " bytes)");
        }
        TapeNbt.save(drive.getTape(), tape);
        drive.tapeChanged();
        return MethodResult.of(true);
    }

    /** Erases everything after the head. @return true, or false and a reason. */
    @LuaFunction(mainThread = true)
    public final MethodResult truncate() {
        if (!drive.hasTape()) return MethodResult.of(false, NO_TAPE);
        if (TapeNbt.isProtected(drive.getTape())) return MethodResult.of(false, PROTECTED);
        TapeData tape = TapeNbt.load(drive.getTape());
        tape.truncate();
        TapeNbt.save(drive.getTape(), tape);
        drive.tapeChanged();
        return MethodResult.of(true);
    }

    /** Erases the whole tape and rewinds it. @return true, or false and a reason. */
    @LuaFunction(mainThread = true)
    public final MethodResult erase() {
        if (!drive.hasTape()) return MethodResult.of(false, NO_TAPE);
        if (TapeNbt.isProtected(drive.getTape())) return MethodResult.of(false, PROTECTED);
        TapeData tape = TapeNbt.load(drive.getTape());
        tape.erase();
        TapeNbt.save(drive.getTape(), tape);
        drive.tapeChanged();
        return MethodResult.of(true);
    }
}

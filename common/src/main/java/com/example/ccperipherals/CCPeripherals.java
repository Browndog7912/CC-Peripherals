package com.example.ccperipherals;

import com.example.ccperipherals.block.AirConditionerBlock;
import com.example.ccperipherals.block.AirConditionerBlockEntity;
import com.example.ccperipherals.block.CassetteDriveBlock;
import com.example.ccperipherals.block.CassetteDriveBlockEntity;
import com.example.ccperipherals.block.ChatBoxBlock;
import com.example.ccperipherals.block.ChatBoxBlockEntity;
import com.example.ccperipherals.block.EnvironmentSensorBlock;
import com.example.ccperipherals.block.EnvironmentSensorBlockEntity;
import com.example.ccperipherals.block.ComputerButtonBlock;
import com.example.ccperipherals.block.ComputerButtonBlockEntity;
import com.example.ccperipherals.block.ComputerLightBlock;
import com.example.ccperipherals.block.ComputerLightBlockEntity;
import com.example.ccperipherals.block.ComputerSliderBlock;
import com.example.ccperipherals.block.ComputerSliderBlockEntity;
import com.example.ccperipherals.block.ComputerSwitchBlock;
import com.example.ccperipherals.block.ComputerSwitchBlockEntity;
import com.example.ccperipherals.block.JoystickBlock;
import com.example.ccperipherals.block.JoystickBlockEntity;
import com.example.ccperipherals.block.NfcReaderBlock;
import com.example.ccperipherals.block.NfcReaderBlockEntity;
import com.example.ccperipherals.block.NfcScannerBlock;
import com.example.ccperipherals.block.NfcScannerBlockEntity;
import com.example.ccperipherals.block.PlayerSensorBlock;
import com.example.ccperipherals.block.RedstonePortBlock;
import com.example.ccperipherals.block.RedstonePortBlockEntity;
import com.example.ccperipherals.block.PlayerSensorBlockEntity;
import com.example.ccperipherals.block.ThermostatBlock;
import com.example.ccperipherals.block.ThermostatBlockEntity;
import com.example.ccperipherals.block.WeatherSensorBlock;
import com.example.ccperipherals.block.WeatherSensorBlockEntity;
import com.example.ccperipherals.nfc.NfcCardItem;
import com.example.ccperipherals.nfc.NfcColor;
import com.example.ccperipherals.peripheral.ChatBoxPeripheral;
import com.example.ccperipherals.peripheral.Locator;
import com.example.ccperipherals.peripheral.WeatherSensorPeripheral;
import com.example.ccperipherals.pocket.PeripheralPocketUpgrade;
import com.example.ccperipherals.remote.RemoteItem;
import com.example.ccperipherals.tablet.TabletItem;
import com.example.ccperipherals.tape.CassetteTapeItem;
import com.example.ccperipherals.platform.Platform;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeSerialiser;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class CCPeripherals {
    public static final String MOD_ID = "ccperipherals";

    private static Platform platform;

    public static Block CHAT_BOX;
    public static Block WEATHER_SENSOR;
    public static Block ENVIRONMENT_SENSOR;
    public static Block PLAYER_SENSOR;
    public static Block NFC_READER;
    public static Block NFC_SCANNER;
    public static Block COMPUTER_LIGHT;
    public static Block COMPUTER_BUTTON;
    public static Block REDSTONE_PORT;
    public static Block COMPUTER_SWITCH;
    public static Block COMPUTER_SLIDER;
    public static Block JOYSTICK;
    public static Block CASSETTE_DRIVE;
    public static Block AIR_CONDITIONER;
    public static Block THERMOSTAT;

    /** The air conditioner's fan hum (see assets/ccperipherals/sounds.json). */
    public static final SoundEvent AIR_CONDITIONER_FAN = SoundEvent.of(id("air_conditioner.fan"));

    /** One NFC card item per colour. */
    public static final Map<NfcColor, Item> NFC_CARDS = new EnumMap<>(NfcColor.class);

    /** A tape that holds data for a Cassette Tape Drive. */
    public static Item CASSETTE_TAPE;

    /** Sends key presses to a linked computer. */
    public static Item REMOTE;

    /** A pocket computer with a bigger screen. */
    public static Item TABLET;

    /** Decorative block with no behaviour, for building computer rooms. */
    public static Block COMPUTER_CASING;

    /** Decorative block with no behaviour. Looks like metal but sounds like stone. */
    public static Block COMPUTER_METAL;

    public static BlockEntityType<ChatBoxBlockEntity> CHAT_BOX_ENTITY;
    public static BlockEntityType<WeatherSensorBlockEntity> WEATHER_SENSOR_ENTITY;
    public static BlockEntityType<EnvironmentSensorBlockEntity> ENVIRONMENT_SENSOR_ENTITY;
    public static BlockEntityType<PlayerSensorBlockEntity> PLAYER_SENSOR_ENTITY;
    public static BlockEntityType<NfcReaderBlockEntity> NFC_READER_ENTITY;
    public static BlockEntityType<NfcScannerBlockEntity> NFC_SCANNER_ENTITY;
    public static BlockEntityType<ComputerLightBlockEntity> COMPUTER_LIGHT_ENTITY;
    public static BlockEntityType<ComputerButtonBlockEntity> COMPUTER_BUTTON_ENTITY;
    public static BlockEntityType<RedstonePortBlockEntity> REDSTONE_PORT_ENTITY;
    public static BlockEntityType<ComputerSwitchBlockEntity> COMPUTER_SWITCH_ENTITY;
    public static BlockEntityType<ComputerSliderBlockEntity> COMPUTER_SLIDER_ENTITY;
    public static BlockEntityType<JoystickBlockEntity> JOYSTICK_ENTITY;
    public static BlockEntityType<CassetteDriveBlockEntity> CASSETTE_DRIVE_ENTITY;
    public static BlockEntityType<AirConditionerBlockEntity> AIR_CONDITIONER_ENTITY;
    public static BlockEntityType<ThermostatBlockEntity> THERMOSTAT_ENTITY;

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    /** Call once, before any of the register methods. */
    public static void init(Platform loader) {
        platform = loader;
    }

    /** Creates and registers the blocks. Must run before the other register methods. */
    public static void registerBlocks() {
        CHAT_BOX = new ChatBoxBlock();
        WEATHER_SENSOR = new WeatherSensorBlock();
        ENVIRONMENT_SENSOR = new EnvironmentSensorBlock();
        PLAYER_SENSOR = new PlayerSensorBlock();
        NFC_READER = new NfcReaderBlock();
        NFC_SCANNER = new NfcScannerBlock();
        COMPUTER_LIGHT = new ComputerLightBlock();
        COMPUTER_BUTTON = new ComputerButtonBlock();
        REDSTONE_PORT = new RedstonePortBlock();
        COMPUTER_SWITCH = new ComputerSwitchBlock();
        COMPUTER_SLIDER = new ComputerSliderBlock();
        JOYSTICK = new JoystickBlock();
        CASSETTE_DRIVE = new CassetteDriveBlock();
        AIR_CONDITIONER = new AirConditionerBlock();
        THERMOSTAT = new ThermostatBlock();
        COMPUTER_CASING = new Block(AbstractBlock.Settings.create()
            .mapColor(MapColor.IRON_GRAY)
            .strength(2.0f, 6.0f)
            .sounds(BlockSoundGroup.METAL));
        COMPUTER_METAL = new Block(AbstractBlock.Settings.create()
            .mapColor(MapColor.LIGHT_GRAY)
            .strength(2.0f, 6.0f)
            .sounds(BlockSoundGroup.STONE));

        registerBlock("chat_box", CHAT_BOX);
        registerBlock("weather_sensor", WEATHER_SENSOR);
        registerBlock("environment_sensor", ENVIRONMENT_SENSOR);
        registerBlock("player_sensor", PLAYER_SENSOR);
        registerBlock("nfc_reader", NFC_READER);
        registerBlock("nfc_scanner", NFC_SCANNER);
        registerBlock("computer_light", COMPUTER_LIGHT);
        registerBlock("computer_button", COMPUTER_BUTTON);
        registerBlock("redstone_port", REDSTONE_PORT);
        registerBlock("computer_switch", COMPUTER_SWITCH);
        registerBlock("computer_slider", COMPUTER_SLIDER);
        registerBlock("joystick", JOYSTICK);
        registerBlock("cassette_drive", CASSETTE_DRIVE);
        registerBlock("air_conditioner", AIR_CONDITIONER);
        registerBlock("thermostat", THERMOSTAT);
        registerBlock("computer_casing", COMPUTER_CASING);
        registerBlock("computer_metal", COMPUTER_METAL);
    }

    public static void registerItems() {
        registerBlockItem("chat_box", CHAT_BOX);
        registerBlockItem("weather_sensor", WEATHER_SENSOR);
        registerBlockItem("environment_sensor", ENVIRONMENT_SENSOR);
        registerBlockItem("player_sensor", PLAYER_SENSOR);
        registerBlockItem("nfc_reader", NFC_READER);
        registerBlockItem("nfc_scanner", NFC_SCANNER);
        registerBlockItem("computer_light", COMPUTER_LIGHT);
        registerBlockItem("computer_button", COMPUTER_BUTTON);
        registerBlockItem("redstone_port", REDSTONE_PORT);
        registerBlockItem("computer_switch", COMPUTER_SWITCH);
        registerBlockItem("computer_slider", COMPUTER_SLIDER);
        registerBlockItem("joystick", JOYSTICK);
        registerBlockItem("cassette_drive", CASSETTE_DRIVE);
        registerBlockItem("air_conditioner", AIR_CONDITIONER);
        registerBlockItem("thermostat", THERMOSTAT);
        registerBlockItem("computer_casing", COMPUTER_CASING);
        registerBlockItem("computer_metal", COMPUTER_METAL);

        for (NfcColor color : NfcColor.values()) {
            Item card = new NfcCardItem(color);
            NFC_CARDS.put(color, card);
            Registry.register(Registries.ITEM, id("nfc_card_" + color.id()), card);
        }
        CASSETTE_TAPE = Registry.register(Registries.ITEM, id("cassette_tape"), new CassetteTapeItem());
        TABLET = Registry.register(Registries.ITEM, id("tablet"), new TabletItem());
        REMOTE = Registry.register(Registries.ITEM, id("remote"), new RemoteItem());
    }

    public static void registerSounds() {
        Registry.register(Registries.SOUND_EVENT, AIR_CONDITIONER_FAN.getId(), AIR_CONDITIONER_FAN);
    }

    public static void registerBlockEntities() {
        CHAT_BOX_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("chat_box"),
            platform.blockEntityType(ChatBoxBlockEntity::new, CHAT_BOX));
        WEATHER_SENSOR_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("weather_sensor"),
            platform.blockEntityType(WeatherSensorBlockEntity::new, WEATHER_SENSOR));
        ENVIRONMENT_SENSOR_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("environment_sensor"),
            platform.blockEntityType(EnvironmentSensorBlockEntity::new, ENVIRONMENT_SENSOR));
        PLAYER_SENSOR_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("player_sensor"),
            platform.blockEntityType(PlayerSensorBlockEntity::new, PLAYER_SENSOR));
        NFC_READER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("nfc_reader"),
            platform.blockEntityType(NfcReaderBlockEntity::new, NFC_READER));
        NFC_SCANNER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("nfc_scanner"),
            platform.blockEntityType(NfcScannerBlockEntity::new, NFC_SCANNER));
        COMPUTER_LIGHT_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("computer_light"),
            platform.blockEntityType(ComputerLightBlockEntity::new, COMPUTER_LIGHT));
        COMPUTER_BUTTON_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("computer_button"),
            platform.blockEntityType(ComputerButtonBlockEntity::new, COMPUTER_BUTTON));
        REDSTONE_PORT_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("redstone_port"),
            platform.blockEntityType(RedstonePortBlockEntity::new, REDSTONE_PORT));
        AIR_CONDITIONER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("air_conditioner"),
            platform.blockEntityType(AirConditionerBlockEntity::new, AIR_CONDITIONER));
        THERMOSTAT_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("thermostat"),
            platform.blockEntityType(ThermostatBlockEntity::new, THERMOSTAT));

        COMPUTER_SWITCH_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("computer_switch"),
            platform.blockEntityType(ComputerSwitchBlockEntity::new, COMPUTER_SWITCH));
        COMPUTER_SLIDER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("computer_slider"),
            platform.blockEntityType(ComputerSliderBlockEntity::new, COMPUTER_SLIDER));

        JOYSTICK_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("joystick"),
            platform.blockEntityType(JoystickBlockEntity::new, JOYSTICK));

        CASSETTE_DRIVE_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("cassette_drive"),
            platform.blockEntityType(CassetteDriveBlockEntity::new, CASSETTE_DRIVE));
    }

    /** Every block entity type that is a peripheral, for the loader to show to CC: Tweaked. */
    public static List<BlockEntityType<?>> peripheralBlockEntityTypes() {
        return List.of(
            CHAT_BOX_ENTITY,
            WEATHER_SENSOR_ENTITY,
            ENVIRONMENT_SENSOR_ENTITY,
            PLAYER_SENSOR_ENTITY,
            NFC_READER_ENTITY,
            NFC_SCANNER_ENTITY,
            COMPUTER_LIGHT_ENTITY,
            COMPUTER_BUTTON_ENTITY,
            REDSTONE_PORT_ENTITY,
            AIR_CONDITIONER_ENTITY,
            THERMOSTAT_ENTITY,
            COMPUTER_SWITCH_ENTITY,
            COMPUTER_SLIDER_ENTITY,
            JOYSTICK_ENTITY,
            CASSETTE_DRIVE_ENTITY);
    }

    public static void registerCreativeTab() {
        ItemGroup tab = platform.creativeTabBuilder()
            .icon(() -> new ItemStack(CHAT_BOX))
            .displayName(Text.translatable("itemGroup." + MOD_ID + ".main"))
            .entries((context, entries) -> {
                entries.add(CHAT_BOX);
                entries.add(WEATHER_SENSOR);
                entries.add(ENVIRONMENT_SENSOR);
                entries.add(PLAYER_SENSOR);
                entries.add(NFC_READER);
                entries.add(NFC_SCANNER);
                entries.add(COMPUTER_LIGHT);
                entries.add(COMPUTER_BUTTON);
                entries.add(COMPUTER_SWITCH);
                entries.add(COMPUTER_SLIDER);
                entries.add(JOYSTICK);
                entries.add(CASSETTE_DRIVE);
                entries.add(CASSETTE_TAPE);
                entries.add(REDSTONE_PORT);
                entries.add(AIR_CONDITIONER);
                entries.add(THERMOSTAT);
                entries.add(TABLET);
                entries.add(REMOTE);
                NFC_CARDS.values().forEach(entries::add);
                entries.add(COMPUTER_CASING);
                entries.add(COMPUTER_METAL);
            })
            .build();
        Registry.register(Registries.ITEM_GROUP, id("main"), tab);
    }

    /**
     * Pocket computer upgrades. Craft a pocket computer or tablet with the Chat Box or Weather Sensor
     * item to get an upgraded one; the peripheral then appears on its "back" side.
     * The upgrades themselves are defined in data/ccperipherals/computercraft/pocket_upgrades/.
     */
    public static void registerPocketUpgrades() {
        Registry<UpgradeSerialiser<? extends IPocketUpgrade>> registry = pocketUpgradeSerialisers();

        Registry.register(registry, id("chat_box"),
            UpgradeSerialiser.<PeripheralPocketUpgrade>simpleWithCustomItem((upgradeId, stack) ->
                new PeripheralPocketUpgrade(upgradeId, stack, access -> new ChatBoxPeripheral(Locator.ofPocket(access)))));

        Registry.register(registry, id("weather_sensor"),
            UpgradeSerialiser.<PeripheralPocketUpgrade>simpleWithCustomItem((upgradeId, stack) ->
                new PeripheralPocketUpgrade(upgradeId, stack, access -> new WeatherSensorPeripheral(Locator.ofPocket(access)))));
    }

    /** CC: Tweaked's registry of pocket upgrade serialisers, which it creates before this mod loads. */
    @SuppressWarnings("unchecked")
    private static Registry<UpgradeSerialiser<? extends IPocketUpgrade>> pocketUpgradeSerialisers() {
        Identifier registryId = IPocketUpgrade.serialiserRegistryKey().getValue();
        Object registry = Registries.REGISTRIES.get(registryId);
        if (registry == null) {
            throw new IllegalStateException("CC: Tweaked's pocket upgrade serialiser registry (" + registryId
                + ") was not found. Is CC: Tweaked installed?");
        }
        return (Registry<UpgradeSerialiser<? extends IPocketUpgrade>>) registry;
    }

    private static void registerBlock(String name, Block block) {
        Registry.register(Registries.BLOCK, id(name), block);
    }

    private static void registerBlockItem(String name, Block block) {
        Registry.register(Registries.ITEM, id(name), new BlockItem(block, new Item.Settings()));
    }
}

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
import com.example.ccperipherals.network.JoystickNetworking;
import com.example.ccperipherals.network.RemoteNetworking;
import com.example.ccperipherals.network.SliderNetworking;
import com.example.ccperipherals.peripheral.ChatBoxPeripheral;
import com.example.ccperipherals.peripheral.Locator;
import com.example.ccperipherals.peripheral.PlayerSensorPeripheral;
import com.example.ccperipherals.peripheral.WeatherSensorPeripheral;
import com.example.ccperipherals.pocket.PeripheralPocketUpgrade;
import com.example.ccperipherals.remote.RemoteItem;
import com.example.ccperipherals.tablet.TabletItem;
import com.example.ccperipherals.tape.CassetteTapeItem;
import dan200.computercraft.api.peripheral.PeripheralLookup;
import dan200.computercraft.api.pocket.IPocketUpgrade;
import dan200.computercraft.api.upgrades.UpgradeSerialiser;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.FabricItemSettings;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.sound.BlockSoundGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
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
import java.util.Map;

public class CCPeripherals implements ModInitializer {
    public static final String MOD_ID = "ccperipherals";

    public static final Block CHAT_BOX = new ChatBoxBlock();
    public static final Block WEATHER_SENSOR = new WeatherSensorBlock();
    public static final Block ENVIRONMENT_SENSOR = new EnvironmentSensorBlock();
    public static final Block PLAYER_SENSOR = new PlayerSensorBlock();
    public static final Block NFC_READER = new NfcReaderBlock();
    public static final Block NFC_SCANNER = new NfcScannerBlock();
    public static final Block COMPUTER_LIGHT = new ComputerLightBlock();
    public static final Block COMPUTER_BUTTON = new ComputerButtonBlock();
    public static final Block REDSTONE_PORT = new RedstonePortBlock();
    public static final Block COMPUTER_SWITCH = new ComputerSwitchBlock();
    public static final Block COMPUTER_SLIDER = new ComputerSliderBlock();
    public static final Block JOYSTICK = new JoystickBlock();
    public static final Block CASSETTE_DRIVE = new CassetteDriveBlock();
    public static final Block AIR_CONDITIONER = new AirConditionerBlock();
    public static final Block THERMOSTAT = new ThermostatBlock();

    /** The air conditioner's fan hum (see assets/ccperipherals/sounds.json). */
    public static final SoundEvent AIR_CONDITIONER_FAN = SoundEvent.of(id("air_conditioner.fan"));

    /** One NFC card item per colour. */
    public static final Map<NfcColor, Item> NFC_CARDS = new EnumMap<>(NfcColor.class);
    static {
        for (NfcColor color : NfcColor.values()) NFC_CARDS.put(color, new NfcCardItem(color));
    }

    /** A tape that holds data for a Cassette Tape Drive. */
    public static final Item CASSETTE_TAPE = new CassetteTapeItem();

    /** Sends key presses to a linked computer. */
    public static final Item REMOTE = new RemoteItem();

    /** A pocket computer with a bigger screen. */
    public static final Item TABLET = new TabletItem();

    /** Decorative block with no behaviour, for building computer rooms. */
    public static final Block COMPUTER_CASING = new Block(FabricBlockSettings.create()
        .mapColor(MapColor.IRON_GRAY)
        .strength(2.0f, 6.0f)
        .sounds(BlockSoundGroup.METAL));

    /** Decorative block with no behaviour. Looks like metal but sounds like stone. */
    public static final Block COMPUTER_METAL = new Block(FabricBlockSettings.create()
        .mapColor(MapColor.LIGHT_GRAY)
        .strength(2.0f, 6.0f)
        .sounds(BlockSoundGroup.STONE));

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

    public static final ItemGroup CREATIVE_TAB = FabricItemGroup.builder()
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

    public static Identifier id(String path) {
        return new Identifier(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        // Blocks + their items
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
        Registry.register(Registries.ITEM, id("cassette_tape"), CASSETTE_TAPE);
        registerBlock("air_conditioner", AIR_CONDITIONER);
        registerBlock("thermostat", THERMOSTAT);
        Registry.register(Registries.SOUND_EVENT, AIR_CONDITIONER_FAN.getId(), AIR_CONDITIONER_FAN);
        NFC_CARDS.forEach((color, item) -> Registry.register(Registries.ITEM, id("nfc_card_" + color.id()), item));
        Registry.register(Registries.ITEM, id("tablet"), TABLET);
        Registry.register(Registries.ITEM, id("remote"), REMOTE);
        registerBlock("computer_casing", COMPUTER_CASING);
        registerBlock("computer_metal", COMPUTER_METAL);

        // Block entities
        CHAT_BOX_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("chat_box"),
            FabricBlockEntityTypeBuilder.create(ChatBoxBlockEntity::new, CHAT_BOX).build());
        WEATHER_SENSOR_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("weather_sensor"),
            FabricBlockEntityTypeBuilder.create(WeatherSensorBlockEntity::new, WEATHER_SENSOR).build());
        ENVIRONMENT_SENSOR_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("environment_sensor"),
            FabricBlockEntityTypeBuilder.create(EnvironmentSensorBlockEntity::new, ENVIRONMENT_SENSOR).build());
        PLAYER_SENSOR_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("player_sensor"),
            FabricBlockEntityTypeBuilder.create(PlayerSensorBlockEntity::new, PLAYER_SENSOR).build());
        NFC_READER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("nfc_reader"),
            FabricBlockEntityTypeBuilder.create(NfcReaderBlockEntity::new, NFC_READER).build());
        NFC_SCANNER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("nfc_scanner"),
            FabricBlockEntityTypeBuilder.create(NfcScannerBlockEntity::new, NFC_SCANNER).build());
        COMPUTER_LIGHT_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("computer_light"),
            FabricBlockEntityTypeBuilder.create(ComputerLightBlockEntity::new, COMPUTER_LIGHT).build());
        COMPUTER_BUTTON_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("computer_button"),
            FabricBlockEntityTypeBuilder.create(ComputerButtonBlockEntity::new, COMPUTER_BUTTON).build());
        REDSTONE_PORT_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("redstone_port"),
            FabricBlockEntityTypeBuilder.create(RedstonePortBlockEntity::new, REDSTONE_PORT).build());
        AIR_CONDITIONER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("air_conditioner"),
            FabricBlockEntityTypeBuilder.create(AirConditionerBlockEntity::new, AIR_CONDITIONER).build());
        THERMOSTAT_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("thermostat"),
            FabricBlockEntityTypeBuilder.create(ThermostatBlockEntity::new, THERMOSTAT).build());

        COMPUTER_SWITCH_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("computer_switch"),
            FabricBlockEntityTypeBuilder.create(ComputerSwitchBlockEntity::new, COMPUTER_SWITCH).build());
        COMPUTER_SLIDER_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("computer_slider"),
            FabricBlockEntityTypeBuilder.create(ComputerSliderBlockEntity::new, COMPUTER_SLIDER).build());

        JOYSTICK_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("joystick"),
            FabricBlockEntityTypeBuilder.create(JoystickBlockEntity::new, JOYSTICK).build());

        CASSETTE_DRIVE_ENTITY = Registry.register(Registries.BLOCK_ENTITY_TYPE, id("cassette_drive"),
            FabricBlockEntityTypeBuilder.create(CassetteDriveBlockEntity::new, CASSETTE_DRIVE).build());

        // Creative tab
        Registry.register(Registries.ITEM_GROUP, id("main"), CREATIVE_TAB);

        // Expose the block entities to CC: Tweaked computers as peripherals.
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), CHAT_BOX_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), WEATHER_SENSOR_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), ENVIRONMENT_SENSOR_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), PLAYER_SENSOR_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), NFC_READER_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), NFC_SCANNER_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), COMPUTER_LIGHT_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), COMPUTER_BUTTON_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), REDSTONE_PORT_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), AIR_CONDITIONER_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), THERMOSTAT_ENTITY);

        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), COMPUTER_SWITCH_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), COMPUTER_SLIDER_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), JOYSTICK_ENTITY);
        PeripheralLookup.get().registerForBlockEntity((be, side) -> be.getPeripheral(), CASSETTE_DRIVE_ENTITY);
        SliderNetworking.register();
        JoystickNetworking.register();
        RemoteNetworking.register();

        // Player Sensor join/leave events go to every sensor that has a computer attached.
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            PlayerSensorPeripheral.broadcast("player_join", handler.getPlayer()));
        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
            PlayerSensorPeripheral.broadcast("player_leave", handler.getPlayer()));

        registerPocketUpgrades();
    }

    /**
     * Pocket computer upgrades. Craft a pocket computer or tablet with the Chat Box or Weather Sensor
     * item to get an upgraded one; the peripheral then appears on its "back" side.
     * The upgrades themselves are defined in data/ccperipherals/computercraft/pocket_upgrades/.
     */
    private static void registerPocketUpgrades() {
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
        Registry.register(Registries.ITEM, id(name), new BlockItem(block, new FabricItemSettings()));
    }
}

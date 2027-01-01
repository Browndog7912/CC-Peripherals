# CC Peripherals (Fabric 1.20.1 and 1.20.4)

Adds peripheral blocks for CC: Tweaked, a tablet computer, pocket computer upgrades for two of the peripherals, and a creative tab ("CC Peripherals") holding them.

Requires Fabric API and Fabric CC: Tweaked, with either:
- Minecraft 1.20.4: Fabric Loader 0.15+, CC: Tweaked 1.110.2
- Minecraft 1.20.1: a current Fabric Loader, CC: Tweaked 1.120.0 or newer

## Chat Box  (peripheral type `chat_box`)
| Method | Description |
|---|---|
| `sendMessage(message [, prefix])` | Message to all players. Prefix defaults to "ChatBox", `""` for none. |
| `sendMessageToPlayer(message, player [, prefix])` | Message to one online player. |
| `getPlayers()` | Names of online players. |

Send methods return `true`, or `false, reason` (cooldown 0.5 s, empty/too long message, player offline).

## Weather Sensor  (peripheral type `weather_sensor`)
`getWeather()` ("clear"/"rain"/"thunder"), `isRaining()`, `isThundering()`, `isClear()`,
`isRainingHere()` (open sky + rain biome), `getRainLevel()`, `getThunderLevel()`,
`hasWeather()`, `getRainTime()`, `getThunderTime()`, `getClearTime()` (ticks).

## Environment Sensor  (peripheral type `environment_sensor`)
`getDimension()` (e.g. "minecraft:overworld"), `getBiome()` (e.g. "minecraft:plains"),
`getPosition()` ({x,y,z}), `getX()`, `getY()`, `getZ()`, `getChunkPosition()` ({x,z}),
`isSlimeChunk()` (Overworld only; false elsewhere. Swamps can also spawn slimes regardless of chunk).

## Player Sensor  (peripheral type `player_sensor`)
Events (the first argument after the event name is the peripheral's name, as with `monitor_touch`):

| Event | Arguments | When |
|---|---|---|
| `player_click` | name, username, uuid, face | A player right-clicks the block (`face` is e.g. "north", "up"). |
| `player_touch` | name, username, uuid | A player touches the block. Fires once per contact. |
| `player_join` | name, username, uuid | A player joins the world. |
| `player_leave` | name, username, uuid | A player leaves the world. |

Methods: `getPlayers()` (online usernames), `isPlayerOnline(username)`.

Touch works from the block's sides; standing on top of it does not count. Join/leave events are delivered to
every Player Sensor that has a computer attached and is in a loaded chunk.

```lua
local sensor = peripheral.find("player_sensor")
while true do
  local event, name, user = os.pullEvent()
  if event == "player_click" or event == "player_touch" then print(user, "used", name)
  elseif event == "player_join" then print(user, "joined")
  elseif event == "player_leave" then print(user, "left") end
end
```

## NFC Reader and NFC Cards  (peripheral type `nfc_reader`)
NFC cards come in six colours: red, green, yellow, purple, blue and white. Craft one from paper, redstone,
an iron nugget and the matching dye (shapeless). Each card gets a unique id and can hold up to 1024 characters.

Right-click the reader with a card to insert it, and right-click it with an empty hand to take the card back.
Breaking the reader gives the card back. The reader's top shows a green light while a card is inside.

| Method | Description |
|---|---|
| `hasCard()` | true if a card is inserted. |
| `getCardColor()` | "red", "green", "yellow", "purple", "blue" or "white" (nil if no card). |
| `getCardId()` | The card's unique id (nil if no card). |
| `read()` | The stored string (nil if blank), or nil and a reason if there is no card. |
| `write(data)` | Stores a string on the card, replacing what was there. true, or false and a reason. |
| `clear()` | Erases the data (the card keeps its id). |
| `eject()` | Pops the card out above the reader. |
| `getMaxLength()` | 1024. |

Events: `nfc_card_inserted` and `nfc_card_removed`, each with (name, color, id).

```lua
local reader = peripheral.find("nfc_reader")
while true do
  local _, name, color, id = os.pullEvent("nfc_card_inserted")
  local data = reader.read()
  if data == "door:open" then print("Access granted for", color, "card", id)
  else reader.write(textutils.serialiseJSON({owner = "Steve", level = 2})) end
end
```
Cards are not copy-protected: anyone with a reader can write any data to a card, so check the card id as well
as the data if you use cards for access control.

## NFC Scanner  (peripheral type `nfc_scanner`)
A keycard-style scanner. Right-click it holding an NFC card (don't sneak): the card is read, the scanner flashes
green, and attached computers get an event. The card **stays in your inventory** and the scanner can only read,
never write. Anything that isn't an NFC card is ignored.

Event: `nfc_scan` with (name, color, id, data, username, uuid). `data` is nil if the card is blank.
`getLastScan()` returns the latest scan as a table, in case your program missed the event.

```lua
while true do
  local _, name, color, id, data, user = os.pullEvent("nfc_scan")
  if color == "green" and data == "door:open" then
    redstone.setOutput("back", true) sleep(2) redstone.setOutput("back", false)
  end
end
```
Anyone can write data to cards with an NFC Reader, so for real security check the card `id` against a list you
trust instead of relying on `data` alone.

## Computer Light  (peripheral type `light`)
A lamp that computers switch on and off. Methods: `setLit(bool)`, `isLit()`, `toggle()` (returns the new state),
`setBrightness(0-15)`, `getBrightness()`. It is dark and gives no light until a computer turns it on.

## Computer Button  (peripheral type `button`)
Right-click it and attached computers get `button_click` with (name, username, uuid). The button stays pressed
in for half a second, and clicks during that time are ignored. `isPressed()` reports whether it is pressed in.

```lua
local lamp = peripheral.find("light")
while true do
  os.pullEvent("button_click")
  lamp.toggle()
end
```

## Computer Switch  (peripheral type `switch`)
An on/off switch that stays where you leave it. Right-click to flip it. Methods: `isOn()`, `setOn(bool)`,
`toggle()` (returns the new state). It does not give out redstone by itself.

Event: `switch_toggle` with (name, on, username, uuid), when a player flips it (not when a computer does).

```lua
local lamp = peripheral.find("light")
while true do
  local _, _, on = os.pullEvent("switch_toggle")
  lamp.setLit(on)
end
```

## Computer Slider  (peripheral type `slider`)
Right-click it to open a screen with a slider, plus - and + buttons for single steps. It holds a whole number,
from 0 to 100 until a computer changes the range.

| Method | Description |
|---|---|
| `getValue()` / `setValue(n)` | The current number. Numbers outside the range are moved to the nearest end. |
| `getMin()` / `getMax()` | The ends of the range. |
| `setMin(n)` / `setMax(n)` | Change one end. The minimum must stay below the maximum. |
| `setRange(min, max)` | Change both at once. |

Limits can be from -1000000 to 1000000. The value moves if a new range leaves it outside.

Event: `slider_change` with (name, value, username, uuid), when a player moves it. Dragging sends many of these.

```lua
local slider = peripheral.find("slider")
local lamp = peripheral.find("light")
slider.setRange(0, 15)
while true do
  local _, _, value = os.pullEvent("slider_change")
  lamp.setBrightness(value)
  lamp.setLit(value > 0)
end
```

## Joystick  (peripheral type `joystick`)
Right-click it to open a screen with a round pad. Drag the red knob to move the stick; let go and it springs back to
the centre. The arrow keys or WASD push it too, and the **Fire** button (or Space) is the joystick's button. The stick on
the block leans to match. The side with the orange button is the front: **forward** is away from that side, and
**right** is the player's right as they face the block.

| Method | Description |
|---|---|
| `getX()` | -1 (left) to 1 (right). |
| `getY()` | -1 (back) to 1 (forward). |
| `getPosition()` | A table `{x = ..., y = ...}`. |
| `getMagnitude()` | How far the stick is pushed, 0 to 1. |
| `getAngle()` | Degrees clockwise from forward: 0 forward, 90 right, 180 back, 270 left. |
| `isCentered()` | true when the stick is upright. |
| `isButtonDown()` | true while the button is held. |

Events: `joystick_move` with (name, x, y, username, uuid) and `joystick_button` with (name, down, username, uuid).
`username` and `uuid` are nil when the stick springs back by itself, which happens if a player stops holding it
(walks away, logs out) for about 1.5 seconds. Dragging sends many `joystick_move` events.

```lua
local stick = peripheral.find("joystick")
while true do
  local _, _, x, y = os.pullEvent("joystick_move")
  print(("x=%.2f y=%.2f"):format(x, y))
end
```

## Cassette Tape Drive and Cassette Tapes  (peripheral type `tape_drive`)
A tape stores up to **32768 bytes** and is read and written like a real tape: in order, with a head that moves along it.
Craft a tape from 2 iron ingots, paper, 2 iron nuggets and redstone (iron, paper, iron on top; nugget, redstone,
nugget below). The slot is on the front of the drive. Right-click the drive with a tape to insert it, and right-click it with an empty hand to take the tape
back out. Breaking the drive gives the tape back.

The head stays where you leave it, even if the tape is taken out and put back. Reading and writing happen at the head
and move it along. Writing in the middle records over what was there; writing at the end makes the recording longer.
Data is binary: strings can hold any bytes.

| Method | Description |
|---|---|
| `hasTape()` | true if a tape is in the drive. |
| `getLength()` | Bytes recorded (nil if no tape). |
| `getPosition()` | Where the head is, from 0 up to `getLength()` (nil if no tape). |
| `getCapacity()` | 32768. |
| `rewind()` | Head to the start. |
| `seek(n)` | Move the head by `n` bytes (negative goes back), stopping at either end. Returns the new position. |
| `seekEnd()` | Head to the end of the recording, ready to add more. Returns the position. |
| `read(n)` | Up to `n` bytes from the head. nil at the end of the tape. |
| `readLine()` | Up to the next newline, which is not included. nil at the end. |
| `readAll()` | Everything from the head to the end ("" if already there). |
| `write(data)` | Records `data` at the head, or false and a reason if it won't fit. |
| `truncate()` | Erases everything after the head. |
| `erase()` | Erases the whole tape and rewinds it. |
| `getLabel()` / `setLabel(text)` | The tape's name (up to 32 characters; `setLabel(nil)` removes it). Anvils name tapes too. |
| `getId()` | The tape's unique id. |
| `isWriteProtected()` | true if write protection is on. |
| `eject()` | Pops the tape out above the drive. |

With no tape, methods that need one return nil (or false) and a reason such as "No tape in drive".

**Write protection:** sneak and right-click a tape to switch it on or off. A protected tape can't be written to,
truncated, erased or relabelled by a computer. Only players can change the protection.

Events: `tape_inserted` and `tape_removed`, each with (name, id).

```lua
local drive = peripheral.find("tape_drive")
drive.rewind()
drive.write("line one\nline two\n")
drive.rewind()
while true do
  local line = drive.readLine()
  if not line then break end
  print(line)
end
```

## Redstone Port  (peripheral type `redstone_port`)
Sends and receives redstone on all six sides of the block, independently. Sides are absolute directions:
`top`, `bottom`, `north`, `south`, `east`, `west` (`up` and `down` also work).

| Method | Description |
|---|---|
| `setOutput(side, bool)` | Signal out of a side: fully on (15) or off. |
| `setAnalogOutput(side, 0-15)` | Signal out of a side at a set strength. |
| `getOutput(side)` / `getAnalogOutput(side)` | What the side is currently sending out. |
| `getInput(side)` / `getAnalogInput(side)` | The signal coming in on that side. |
| `getSides()` | The six side names. |

Event: `redstone_input` with (name, side, power) when the signal coming in on a side changes.
Outputs are saved with the block. The block glows red while any side is sending a signal.

```lua
local port = peripheral.find("redstone_port")
while true do
  os.pullEvent("redstone_input")
  port.setOutput("north", port.getInput("south"))   -- relay a signal straight through
end
```

## Computer Casing
A plain decorative block with no behaviour, for building computer rooms. Craft 2 from 8 iron ingots around a redstone.

## Computer Metal
Another plain decorative block with no behaviour. It looks like metal but has stone sounds. Craft 4 from 4 iron
ingots and 5 stone in a checkerboard.

## Tablet
A handheld computer that works like an advanced pocket computer (colour and mouse support, the `pocket` API,
the same upgrades) with a **51x20** screen instead of 26x20. That is as wide as a desktop computer, so programs
written for one fit. Right-click to use it. Holding it shows the screen in your hand, and using it from the off
hand lets you type without opening the full screen. It can be dyed.

Craft it from 5 gold ingots, a golden apple and 3 glass panes:

| | | |
|---|---|---|
| gold | golden apple | gold |
| glass pane | glass pane | glass pane |
| gold | gold | gold |

The screen size is set by `SCREEN_WIDTH` and `SCREEN_HEIGHT` in `tablet/TabletItem.java`.

## Remote
Controls a computer, turtle or command computer from a distance, as if you were typing on it.

1. **Sneak and right-click** a computer with the remote to link it. The tooltip shows which computer it is linked to.
2. **Right-click in the air** to open the remote.
3. Press the buttons on screen (hold them down, or click Ctrl once to keep it held), or use the same keys on your
   keyboard: Enter, Space, Tab, the four arrow keys, Backspace, Control, Shift and the number keys (0-9 on the top row and on the
   number pad). No other keys are sent. Control and Shift on the screen stay down until you click them again.

The computer gets normal `key` and `key_up` events (with the key held flag, so repeats work), so existing programs
and the shell just work. In `edit`, for example, Control opens the menu and the arrows and Enter pick from it.
```lua
while true do
  local _, key = os.pullEvent("key")
  print("Remote pressed", keys.getName(key))
end
```
**Without the screen:** sneak and right-click the remote (in the air), or right-click with the remote in your **off
hand**, to send keys with no screen open. A reminder shows in the top left corner. The same keys on your keyboard now go
to the computer whenever you are playing (not in a menu or in chat), until you **right-click again**. It also stops if you
stop holding the remote, since only a held remote works. Note that Space still makes you jump and Control still sprints,
because the game sees those keys too (so do Shift, which sneaks, and Tab, which shows the player list). The
number keys won't change your hotbar slot while this is on.

There is no range limit, but the computer must be loaded and turned on. Re-link the remote any time by sneaking and
right-clicking a computer. Only a player holding the linked remote can send keys.
The remote's 3D model is `models/item/remote.json`; the `display` section sets how it sits in your hand.

Craft it from stone, an ender pearl, redstone and an iron ingot:

| | | |
|---|---|---|
| | | iron ingot |
| stone | ender pearl | stone |
| stone | redstone | stone |

## Pocket computers
Craft a pocket computer together with a **Chat Box** or **Weather Sensor** item (pocket computer or tablet in the grid with
the block directly above it, same as the wireless modem). The peripheral is then on the "back" side:
```lua
local chat = peripheral.find("chat_box")        -- or "weather_sensor"
chat.sendMessage("Hello from my pocket!")
```
A pocket weather sensor reports `isRainingHere()` for wherever the player is standing.

## Example
```lua
local chat = peripheral.find("chat_box")
local sensor = peripheral.find("weather_sensor")
local last
while true do
  local w = sensor.getWeather()
  if w ~= last then chat.sendMessage("Weather is now: " .. w, "Weather") last = w end
  sleep(5)
end
```

## Build
`common` holds the shared code and resources and `fabric` the Fabric entry points. Code that differs between
Minecraft versions is in `common/src/<version>/java`, and each version's settings are in `versions/`.

1. Install JDK 21 and Gradle 8.14.3.
2. `gradle build` builds 1.20.4; `gradle build -Pmc=1.20.1` builds 1.20.1.
3. The jar is `fabric/build/libs/cc-peripherals-fabric-<version>-1.0.0.jar`; `gradle :fabric:runClient` to test.

Recipes (stone ring + redstone below + centre item): Chat Box = note block; Weather Sensor = lightning rod; Environment Sensor = compass; Player Sensor = observer; NFC Reader = comparator; NFC Scanner = tripwire hook; Computer Light = redstone lamp; Computer Button = stone button; Redstone Port = repeater; Computer Switch = lever; Computer Slider = rail; Joystick = stick; Cassette Tape Drive = dropper.

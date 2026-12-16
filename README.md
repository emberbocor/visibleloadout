# Visible Loadout

Carry your sword on your back, hang a lantern from your belt and let a trident float beside your shoulder.

Available for NeoForge, Forge and Fabric.

## Features

- **Five extra slots.** Carry two items on your back, two at your waist and one beside your right shoulder. Each slot holds one item and leaves your regular inventory space free.
- **Visible gear.** A single weapon sits diagonally across your back, two weapons cross and a shield sits over the other item. Lanterns swing as you walk, and the floating item trails behind you as you move.
- **Hand shortcuts.** Draw an item, put it away or swap it with the one in either hand without opening your inventory.
- **Floating totem.** A Totem of Undying beside your shoulder can save you when neither hand holds an item that protects you from death. The server can turn this off.
- **Custom equipment.** Data packs control which items fit each slot. Resource packs let you adjust how each item looks on the player.

## How it works

- **Opening the panel.** Open your inventory and click the iron sword beside the helmet slot. Click it again to close the Equipment panel. The game remembers your choice. Opening the recipe book temporarily hides the panel and its button.
- **Back Left and Back Right.** Each takes a sword, axe, pickaxe, shovel, hoe, shield, bow, crossbow, trident, spear, mace or fishing rod. All seven vanilla spears fit only the back slots by default. You can carry only one shield on your back.
- **Waist Left and Waist Right.** Each takes a sword, axe, pair of shears, flint and steel, lantern, soul lantern, compass, clock, spyglass, lead or goat horn.
- **Floating.** This slot takes a trident or a Totem of Undying. The trident turns horizontal while you swim, crawl or glide with elytra. The totem stays upright.
- **Item effects.** Apart from the floating totem, equipped items give you no attributes, enchantment effects or abilities. Each slot holds a real item, even in Creative. Spectators cannot use the panel or shortcuts.

### Survival

- **Moving items.** Click a slot to put an item in, take it out or swap it with the item on your cursor.
- **Shift-clicking.** Shift-click an equipped item to move it to your inventory or hotbar. Shift-clicking in your regular inventory works as usual.
- **Using the keyboard.** With an empty cursor, hover over a slot and press a number key to swap with that hotbar slot, the swap-hands key to swap with your off hand or the drop key to toss the item.

### Creative

Open the **Survival Inventory** tab with an empty cursor. While the panel is open, you select an inventory slot instead of picking up a stack.

- **Equipping and swapping.** Left-click a slot in your inventory, hotbar or off hand, then click the Equipment slot. The server uses the item in the selected slot. Put items from the Creative catalog in your inventory first.
- **Taking an item back.** Select an empty slot first to put the item there. To use any available space, click the equipped item with nothing selected or Shift-click it.
- **Canceling a selection.** Click the selected slot again, right-click in your inventory or close the panel. Close the panel to use the regular Creative cursor.

### Hand shortcuts

- **Default keys.** Press **G** to swap Back Left with your main hand or **H** to swap Back Right with your off hand. Use these shortcuts with no screen open.
- **Changing keys.** Each slot has a shortcut for each hand. The other eight start unbound. Set them under **Options > Controls > Key Binds > Visible Loadout**. Hover over a panel slot to see its name and assigned keys.
- **Swapping.** An empty hand takes the equipped item. An empty slot takes one item from your hand. If both are occupied, the items trade places.
- **Stacks.** If you have more than one item in hand, the rest stay there and the old item goes into your inventory. If it will not fit, nothing moves. The same applies if the new item does not fit the slot or would put a second shield on your back.

### Floating totem

When you take fatal damage, Minecraft checks your main hand first, then your off hand. If neither hand holds an item with the `minecraft:death_protection` component, the server checks the Floating slot. In Floating, only a vanilla Totem of Undying with that component can save you. The component determines which effects you receive. Damage that bypasses a totem still kills you.

Hiding the item on your screen does not stop it from saving you. Turning off protection in the server config or removing the totem from the `floating_items` tag does.

## Requirements

| | NeoForge | Forge | Fabric |
|---|---|---|---|
| Java | 25 | 25 | 25 |
| Minecraft 26.1 | NeoForge 26.1.0.1-beta or newer | Forge 62.0.0 or newer | Fabric Loader 0.18.4 or newer |
| Minecraft 26.1.1 | NeoForge 26.1.1.0-beta or newer | Forge 63.0.0 or newer | Fabric Loader 0.18.4 or newer |
| Minecraft 26.1.2 | NeoForge 26.1.2.0-beta or newer | Forge 64.0.0 or newer | Fabric Loader 0.18.4 or newer |
| Other | | | Fabric API 0.144.0+26.1 or newer |
| Jar | `visibleloadout-neoforge-26.1-26.1.2-<version>.jar` | `visibleloadout-forge-26.1-26.1.2-<version>.jar` | `visibleloadout-fabric-26.1-26.1.2-<version>.jar` |

Choose the jar for your loader. The same jar works on Minecraft 26.1, 26.1.1 and 26.1.2. Use a loader version that matches your Minecraft version.

The Fabric jar bundles [NightConfig](https://github.com/TheElectronWill/night-config) (core and toml) to read the server configuration. NeoForge and Forge already include it.

### Client and server

Install Visible Loadout on the server and every client. If either side is missing the mod, the connection is refused. On Fabric, install Fabric API on both sides too.

In singleplayer, install the mod in your own game.

## Administrator commands

Server permission level 2 or higher is required. Each command targets one online player and includes items that have lost tag eligibility.

| Command | Result |
| --- | --- |
| `/visibleloadout inspect <player>` | Lists all five slots, including empty and locked ones, without changing anything. |
| `/visibleloadout return <player>` | Returns everything to storage and the hotbar together. If even one item cannot fit, all slots stay unchanged. |
| `/visibleloadout clear <player>` | **Permanently deletes** the five equipment slots' contents. Leaves vanilla inventory, armor and hands intact. |

If any slot is locked, both `return` and `clear` leave all slots unchanged. `return` never drops items or falls back to `clear`. Successful changes are saved and synchronized.

## Configuration

### Server

The server reads `config/visibleloadout-server.toml` at startup. Set `enableFloatingTotem = false` to keep the display and disable protection. The default is `true`.

### Client

Edit `config/visibleloadout-client.json` while the game is closed, then restart the client. Your settings affect how you see yourself and other players. Other players keep their own settings.

| Key | Default | Options |
| --- | --- | --- |
| `panelOpen` | `false` | Updated by the Equipment button |
| `elytra` | `FOLDED` | `HIDE` while worn, `FOLDED` outside folded wings and hidden during flight, `ALWAYS` visible |
| `cape` | `OUTSIDE` | `OUTSIDE`, `HIDE_CAPE` with back equipment, or `HIDE_BACK` with an active cape |
| `hideBack` | `false` | Hide back equipment for backpacks |
| `hideWhileSleeping` | `false` | Hide all equipment while sleeping |
| `hideWaistWhileRiding` | `false` | Hide belt equipment while riding |

### Floating settings

These settings go inside the `floating` object in the client file.

| Setting under `floating` | Default | Meaning |
| --- | --- | --- |
| `maxLagFlying` | 7.0 | Elytra flight |
| `maxLagSwimming` | 5.0 | Swimming in water, including sprint swimming |
| `maxLagSprinting` | 5.0 | Sprinting on land while grounded |
| `maxLagOther` | 5.0 | Other movement, including crawling, riding and ordinary Creative flight |
| `followDelay` | 0.30 | Position smoothing time constant in seconds, 0 to 2. Zero follows the shoulder immediately. |
| `firstPersonVisible` | true | Show your own Floating model in first person when it enters view. Motion continues while hidden. |
| `amplitudeMultiplier` | 1.0 | Multiply the resolved bob amplitude. Zero removes bobbing. |
| `speedMultiplier` | 1.0 | Multiply the resolved bob speed. Zero holds the neutral height. |

Each distance accepts decimals from 0 to 16 blocks. It limits how far the item can trail your shoulder in any direction, before bobbing. Set it to 0 to keep the item at your shoulder during that movement. The item's owner determines the limit, in priority order of elytra flight, swimming, land sprint and other movement. The client infers remote movement from available player flags and ground contact. Vanilla sends the Creative flight ability directly only for your own player.

Both multipliers accept finite nonnegative numbers. They apply once after resource pack and per-slot overrides, including in inventory previews. An unrepresentable bob offset or phase falls back to neutral height. Position delay does not change turning, pose transitions or bobbing. None of these settings changes totem protection.

On load, missing fields are filled in automatically. Finite distances and delays outside their ranges are clamped. Invalid values and negative multipliers use their individual defaults. If the file cannot be parsed or read, the client logs a warning and leaves it untouched. Correct the file and restart the client.

<details>
<summary>Default client configuration</summary>

```json
{
  "panelOpen": false,
  "elytra": "FOLDED",
  "cape": "OUTSIDE",
  "hideBack": false,
  "hideWhileSleeping": false,
  "hideWaistWhileRiding": false,
  "floating": {
    "maxLagFlying": 7.0,
    "maxLagSprinting": 5.0,
    "maxLagSwimming": 5.0,
    "maxLagOther": 5.0,
    "followDelay": 0.30,
    "firstPersonVisible": true,
    "amplitudeMultiplier": 1.0,
    "speedMultiplier": 1.0
  }
}
```

</details>

## Data packs

Use data pack format 101.1. Edit `data/visibleloadout/tags/item/back_items.json`, `waist_items.json` or `floating_items.json` in your pack. For example, extend the waist tag with an optional dagger.

```json
{
  "replace": false,
  "values": [
    { "id": "example:dagger", "required": false }
  ]
}
```

Use `/reload` after changing a pack. An item that loses eligibility remains in its slot and can be retrieved. It disappears from the player model, loses protection and cannot be equipped again until allowed.

## Resource packs

Use resource pack format 84.0. Add `assets/visibleloadout/loadout.json` and reload with F3+T. Packs merge individual fields from low to high priority. The renderer then applies the slot group, category, item and exact slot in that order. Later fields override earlier ones. Arrays replace the entire vector.

```json
{
  "presets": {
    "floating": { "speed": 0.06, "amplitude": 0.035, "distance": 0.25 }
  },
  "items": {
    "minecraft:diamond_sword": {
      "scale": 0.95,
      "back_right": {
        "position": [-0.07, 0.37, 0.20],
        "rotation": [0, 0, -78],
        "mirror": false,
        "context": "NONE"
      }
    },
    "minecraft:totem_of_undying": {
      "floating": { "scale": 0.42, "amplitude": 0.055 }
    }
  }
}
```

- Groups are `back`, `waist` and `floating`. Categories are `back_sword`, `back_axe`, `back_hoe`, `fishing_rod`, `back_trident`, `back_spear`, `shield`, `ranged`, `waist_blade`, `waist_axe`, `shears`, `lantern`, `spyglass`, `lead`, `goat_horn` and `floating_trident`. Other items use the group preset.
- Slot keys are `back_left`, `back_right`, `waist_left`, `waist_right` and `floating`.
- Position uses XYZ in blocks relative to the torso, positive toward the player's left, down and back. Armor, cape, wing and single-item offsets apply afterward. Rotation uses XYZ degrees. Scale is a uniform multiplier.
- Right slots mirror left presets automatically except the centered shield. Set `mirror` to `false` for explicit right-side coordinates. Context accepts Minecraft display enum names such as `NONE`, `FIXED`, `GUI` and `THIRD_PERSON_RIGHT_HAND`. The default `NONE` uses the 3D spyglass and trident models.
- Both lanterns use the chainless block models and swing from their top handles.
- Floating speed is in radians per tick. Amplitude and additional distance behind the shoulder are in blocks.

## Saved data

Player data stores the full stacks and their components. Players without Equipment data start with empty slots. Death follows `keep_inventory`. With the rule off, items drop once except those with Curse of Vanishing. Curse of Binding does not lock these slots.

## Upgrading from Minecraft 1.21.1, 1.21.11 or an earlier 26.1 release

Back up the world first. Players can keep their Equipment slots filled. When each player loads, Visible Loadout uses Minecraft's item stack data fixer to upgrade each item from its saved data version to the version you are running. Direct upgrades from 1.20.1 are unsupported.

Stacks from 1.21.11 carry data version 4671. Only unversioned stacks from 1.21.1 use 3955. Minecraft 26.1, 26.1.1 and 26.1.2 use data versions 4786, 4788 and 4790, respectively.

### Recovering locked slots

If a stack cannot be read or comes from a newer data version, the server keeps the original data and version, logs a warning and locks that slot until a later load succeeds. The slot appears empty on the client. Use `/visibleloadout inspect <player>` to identify locked slots. Other slots remain usable. Both `return` and `clear` refuse the entire operation while any slot is locked. Restore missing item or component providers before loading the player again.

If a recovered shield conflicts with a shield already equipped on your back, the recovered shield stays locked. Take off the equipped shield, then disconnect and rejoin to retry recovery. Both items are preserved. If older data contains two shields with no record of which slot was locked, Back Left takes priority.

## Removing the mod

**Before uninstalling, have every player empty all five slots.** Bring offline players online to retrieve their items or use the return command. Back up the world before removing the mod.

## Compatibility

- **Player views.** Equipment shows in third person, in the inventory preview and on other players. Only your floating item can come into view in first person. Invisibility and Spectator mode hide all five items.
- **Inventory screens.** The panel uses the vanilla inventory screens and leaves the vanilla slot numbers unchanged.
- **Custom models and backpacks.** Visible Loadout uses Minecraft's item renderer and has no special GeckoLib integration. You can adjust custom models with a resource pack or use `hideBack` to make room for a backpack.
- **Totem events.** On Forge and NeoForge, if another mod cancels death protection from a held item, the floating totem stays in its slot. Floating has no holding hand, so it does not fire `LivingUseTotemEvent`. Mods that rely on this event will not see the activation. Visible Loadout leaves the loader’s hand checks unchanged. A veto on the last hand can report success without consuming the item or applying effects.

## Building from source

```
./gradlew build
```

Building needs JDK 25. The default build targets Minecraft 26.1.2. On Windows, use `.\gradlew.bat build`. The jars are written to `neoforge/build/libs/`, `forge/build/libs/` and `fabric/build/libs/`.

## License

All Rights Reserved. See [LICENSE](LICENSE) and the [template notice](TEMPLATE_LICENSE.txt). The Fabric jar includes NightConfig, which is licensed under the LGPL-3.0.

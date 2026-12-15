# Visible Loadout

Carry five extra items on your back, waist and shoulder, visible to you and other players.

## Features

- Five independent one-item slots with a collapsible Equipment panel and ten configurable hand shortcuts.
- Crossed back equipment, belt items and a gently floating item beside the right shoulder.
- Optional death protection from a Totem of Undying in the Floating slot.
- Server data packs control eligibility. Each client can customize the rendering with a resource pack.

## How it works

Open your inventory and click the iron sword beside the helmet slot. The panel remembers its last position and hides while the recipe book is open. Hover over a slot to see its name and assigned shortcuts.

| Slot | Default items | Default shortcut |
| --- | --- | --- |
| Back Left | Swords, axes, pickaxes, shovels, hoes, shields, bows, crossbows, tridents, spears, maces and fishing rods | G, main hand |
| Back Right | Same as Back Left | H, off hand |
| Waist Left | Swords, axes, shears, flint and steel, lanterns, soul lanterns, compasses, clocks, spyglasses, leads and goat horns | Unbound |
| Waist Right | Same as Waist Left | Unbound |
| Floating | Trident or Totem of Undying | Unbound |

Each slot holds one real item, including in Creative. Only one shield can occupy the back slots. Displayed items provide no attributes, enchantment effects or abilities except the Floating totem.

### Survival

Click a panel slot to place, take or swap an item with the cursor. Shift-click a panel item to return it to inventory or the hotbar. Shift-clicking ordinary inventory slots keeps its usual behavior. With an empty cursor, use a hotbar number or the swap-hands key over a panel slot to exchange items, or the drop key to toss the displayed item.

### Creative

Use the **Survival Inventory** tab with an empty cursor. Open Equipment, left-click a storage, hotbar or off-hand slot to select it, then click the destination on the panel. Select an empty inventory slot first to take an item into that exact slot. Select the same source again or right-click the inventory to cancel. Closing the panel also cancels selection. Click a filled panel slot without a selection or Shift-click it to return its item to available inventory space.

The server reads the selected slot directly. Put an item from the Creative catalog into your inventory before equipping it. Close Equipment for normal Creative cursor editing.

### Hand shortcuts

Set bindings under **Options > Controls > Key Binds > Visible Loadout**. Each slot has a main-hand and off-hand action. Press a binding during gameplay with no screen open. An empty hand takes the item, an empty slot receives it and two occupied positions swap. From a stack, one item moves and the remainder stays in hand. The displaced item must fit elsewhere in your inventory. An invalid item, second shield or lack of space cancels the transaction. Spectators cannot use the panel or shortcuts.

### Floating totem

For eligible damage, Minecraft checks the main hand and then the off hand. If neither hand has an item with the `minecraft:death_protection` component, the server can consume one valid vanilla Totem of Undying from Floating. The Floating totem must have that component and uses its configured effects. Other items in Floating cannot activate it. Visual hiding does not disable protection. Removing the totem from the tag or disabling protection on the server does.

On Forge and NeoForge, a vetoed hand totem cannot be replaced by Floating. Floating has no holding hand and does not fire a synthetic `LivingUseTotemEvent`. Mods that listen only for that event will not see Floating activations. Visible Loadout leaves the loader’s hand checks unchanged. A veto on the last hand can report success without consuming the item or applying effects.

## Requirements

Minecraft Java Edition **26.1, 26.1.1 or 26.1.2**, Java **25**, and one matching loader. Use the same jar for all three Minecraft versions on that loader.

| Loader | 26.1 minimum | 26.1.1 minimum | 26.1.2 minimum | File |
| --- | --- | --- | --- | --- |
| NeoForge | 26.1.0.1-beta | 26.1.1.0-beta | 26.1.2.0-beta | `visibleloadout-neoforge-26.1-26.1.2-1.0.0.jar` |
| Forge | 62.0.0 | 63.0.0 | 64.0.0 | `visibleloadout-forge-26.1-26.1.2-1.0.0.jar` |
| Fabric Loader / Fabric API | 0.18.4 / 0.144.0+26.1 | 0.18.4 / 0.144.0+26.1 | 0.18.4 / 0.144.0+26.1 | `visibleloadout-fabric-26.1-26.1.2-1.0.0.jar` |

## Client and server

Install the matching mod on the server and every client. Fabric also needs Fabric API on both sides. NightConfig is included on Fabric and supplied by Forge and NeoForge.

### Administrator commands

Server permission level 2 or higher is required. Each command targets one online player and includes items that have lost tag eligibility.

| Command | Result |
| --- | --- |
| `/visibleloadout inspect <player>` | Lists all five slots, including empty ones, without changing anything. |
| `/visibleloadout return <player>` | Returns everything to storage and the hotbar together. If even one item cannot fit, all slots stay unchanged. |
| `/visibleloadout clear <player>` | **Permanently deletes** the five equipment slots' contents. Leaves vanilla inventory, armor and hands intact. |

Return never drops items or falls back to clear. Successful changes are saved and synchronized.

## Configuration

The server reads `config/visibleloadout-server.toml` at startup. Set `enableFloatingTotem = false` to keep the display and disable protection. The default is `true`.

The client uses `config/visibleloadout-client.json`. Close the game before editing it.

| Key | Default | Options |
| --- | --- | --- |
| `panelOpen` | `false` | Updated by the Equipment button |
| `elytra` | `FOLDED` | `HIDE` while worn, `FOLDED` outside folded wings and hidden during flight, `ALWAYS` visible |
| `cape` | `OUTSIDE` | `OUTSIDE`, `HIDE_CAPE` with back equipment, or `HIDE_BACK` with an active cape |
| `hideBack` | `false` | Hide back equipment for backpacks |
| `hideWhileSleeping` | `false` | Hide all equipment while sleeping |
| `hideWaistWhileRiding` | `false` | Hide belt equipment while riding |

### Floating settings

Edit `config/visibleloadout-client.json` while the game is closed, then restart the client. Each client controls the appearance of all players it renders. Preferences stay local. The complete defaults are shown below.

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

Each distance is a decimal from 0 to 16 blocks. It caps the three-dimensional offset from the shoulder target before bobbing. Zero clears positional lag for that movement. The item's owner determines the limit, in priority order of elytra flight, swimming, land sprint and other movement. The client infers remote movement from available player flags and ground contact. Vanilla sends the Creative flight ability directly only for your own player.

Both multipliers accept finite nonnegative numbers. They apply once after resource pack and per-slot overrides, including in inventory previews. An unrepresentable bob offset or phase falls back to neutral height. Position delay does not change turning, pose transitions or bobbing. None of these settings changes totem protection.

On load, missing fields are filled in automatically. Finite distances and delays outside their ranges are clamped. Invalid values and negative multipliers use their individual defaults. If the file cannot be parsed or read, the client logs a warning and leaves it untouched. Correct the file and restart the client.

### Data packs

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

### Resource packs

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
- Right slots mirror left presets automatically except the centered shield. Set `mirror` to `false` for explicit right-side coordinates. Context accepts Minecraft display enum names such as `NONE`, `FIXED`, `GUI` and `THIRD_PERSON_RIGHT_HAND`. The default `NONE` uses the 3D spyglass and trident models. The Floating trident turns horizontal while swimming, crawling or gliding. The totem stays upright. Both lanterns use the chainless block models and swing from their top handles.
- Floating speed is in radians per tick. Amplitude and additional distance behind the shoulder are in blocks.

## Saved data

Player data stores the full stacks and their components. Players without Equipment data start with empty slots. Death follows `keep_inventory`. With the rule off, items drop once except those with Curse of Vanishing. Curse of Binding does not lock these slots.

**Upgrading from 1.21.11, 1.21.1 or an earlier 26.1 release** — Back up the world first. Players can keep their Equipment filled. When each player loads, Visible Loadout uses the vanilla item stack data fixer to upgrade each stack from its saved version to the running Minecraft version. Stacks saved on 1.21.11 use data version 4671. Only unversioned stacks from 1.21.1 use 3955. This migration does not cover direct upgrades from 1.20.1.

If a stack cannot be read, the server keeps the original data and version, logs a warning and locks that slot until a later load succeeds. The slot appears empty on the client. Use `/visibleloadout inspect <player>` to identify locked slots. Other slots remain usable. Both `return` and `clear` refuse the entire operation while any slot is locked. Restore missing item or component providers before loading the player again.

If a recovered shield conflicts with a shield already equipped on your back, the recovered shield stays locked. Take off the equipped shield, then disconnect and rejoin to retry recovery. Both items are preserved. If older data contains two shields with no record of which slot was locked, Back Left takes priority.

**Before uninstalling, have every player empty all five slots.** Bring offline players online to retrieve their items or use the return command. Back up the world before removing the mod.

## Compatibility

Equipment appears in third person, inventory previews and on other players. In first person, only your Floating item can come into view as it follows you. By default, it can trail up to seven blocks while gliding with elytra and five otherwise. Invisibility and Spectator mode hide it. The renderer uses vanilla item rendering and has no special GeckoLib integration. Custom models and backpacks may need client adjustments. The panel uses vanilla inventory screens and does not add indices to the vanilla menu.

## Building

Use JDK 25. The default build targets Minecraft 26.1.2. Run `./gradlew clean build` on Linux or macOS, or `.\gradlew.bat clean build` on Windows. Find each loader's jar under its module's `build/libs` directory.

## License

Copyright (c) 2026 Ember Bocor. All Rights Reserved. See [LICENSE](LICENSE) and the retained [template notice](TEMPLATE_LICENSE.txt).

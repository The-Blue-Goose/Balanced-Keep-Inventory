# Balanced Keep Inventory

**Keep your tools. Recover your cargo.** Balanced Keep Inventory lets Minecraft Java players decide what comes back after death. It's designed for long building projects, automation packs and servers where a death should interrupt the project without wiping out hours of progress.

With the defaults, a player who dies at level 30 keeps their damageable pickaxe and armor, gets 100 XP points back and leaves their building materials for recovery. Enable **Split → Split extra items** and a stack of 64 blocks splits evenly between the player and the death location.

[Download v0.2.11 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.11) · [Update cadence](#update-cadence) · [Configuration](#configuration-reference) · [Soulbound](#soulbound-compatibility) · [Compatibility](#mod-compatibility) · [Testing](#what-was-tested) · [Report an issue](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/issues/new)

## Downloads

Choose **one JAR** for the exact Minecraft version and loader. The loader columns show the tested loader versions. For Current builds, expand the list below the table to download your exact Minecraft version. A dash means no build is offered. The all-builds ZIP is for pack developers. Extract only the JAR you need.

| Track | Minecraft | Fabric | Forge | NeoForge | Java |
| --- | --- | --- | --- | --- | --- |
| Legacy | 1.7.10 | — | [10.13.4.1614](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Forge-1.7.10-0.2.11.jar) | — | 8 |
| Legacy | 1.12.2 | — | [14.23.5.2860](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Forge-1.12.2-0.2.11.jar) | — | 8 |
| Legacy | 1.15.2 | [0.16.14](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.15.2-0.2.11.jar) | [31.2.57](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Forge-1.15.2-0.2.11.jar) | — | 8 |
| Modpack | 1.19.2 | [0.16.14](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.19.2-0.2.11.jar) | [43.4.0](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Forge-1.19.2-0.2.11.jar) | — | 17 |
| Modpack | 1.20.1 | [0.16.14](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.20.1-0.2.11.jar) | [47.4.5](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Forge-1.20.1-0.2.11.jar) | [47.1.106](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-NeoForge-1.20.1-0.2.11.jar) | 17 |
| Modpack | 1.21.1 | [0.16.14](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.1-0.2.11.jar) | [52.1.2](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Forge-1.21.1-0.2.11.jar) | [21.1.211](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-NeoForge-1.21.1-0.2.11.jar) | 21 |
| Current | 1.21.2 – 1.21.11 | [0.20.1](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.11) | — | — | 21 |
| Current | 26.1 – 26.4.1 | [0.20.1](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.11) | — | — | 25 |

<details>
<summary>Download a Current Fabric build by Minecraft version</summary>

**Java 21** · [1.21.2](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.2-0.2.11.jar) · [1.21.3](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.3-0.2.11.jar) · [1.21.4](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.4-0.2.11.jar) · [1.21.5](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.5-0.2.11.jar) · [1.21.6](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.6-0.2.11.jar) · [1.21.7](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.7-0.2.11.jar) · [1.21.8](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.8-0.2.11.jar) · [1.21.9](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.9-0.2.11.jar) · [1.21.10](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.10-0.2.11.jar) · [1.21.11](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-1.21.11-0.2.11.jar)

**Java 25** · [26.1](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-26.1-0.2.11.jar) · [26.1.1](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-26.1.1-0.2.11.jar) · [26.1.2](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-26.1.2-0.2.11.jar) · [26.2](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-26.2-0.2.11.jar) · [26.3](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-26.3-0.2.11.jar) · [26.4](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-26.4-0.2.11.jar) · [26.4.1](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/download/v0.2.11/BalancedKeepInventory-Fabric-26.4.1-0.2.11.jar)

</details>

## Update cadence

| Loader | When to expect updates |
| --- | --- |
| **Fabric** | We target every stable Minecraft Java release, including patches, as the game updates and compatible tooling becomes available. We offer a separate JAR for every release from 1.21.1 through 26.4.1. |
| **Forge** | We target major versions adopted by modpacks. Feature updates and compatibility fixes focus on 1.19.2, 1.20.1 and 1.21.1. |
| **NeoForge** | We follow major modpack versions alongside Forge wherever NeoForge is available, currently 1.20.1 and 1.21.1. |

- **Legacy** covers established Java 8 packs. Maintenance focuses on critical fixes. Forge is the priority, with a Fabric edition for 1.15.2.
- **Modpack** covers 1.19.2, 1.20.1 and 1.21.1. Fabric and Forge are included throughout. NeoForge starts at 1.20.1. Feature updates and compatibility fixes belong here first.
- **Current** follows newer Fabric releases. Use the exact Minecraft version listed, even for a patch update.

All builds are native. No Sinytra Connector, loader translation or separate configuration library is required. This is a beta. Back up an existing world and check the [test coverage](#what-was-tested) before deploying to a shared server.

## Installation

1. Install the matching Minecraft loader. Close the game and stop your server.
2. Put one downloaded JAR in the instance's `mods` folder. For multiplayer, install the matching build on the server and clients. Remove older copies and any competing death-retention mod, including Keep Some Modded Inventory.
3. Start the game or server. The default policy is already enabled. **Leave vanilla Keep Inventory off** so the mod can filter items. If the vanilla rule is on, vanilla keeps the inventory and XP and bypasses the mod's penalties.
4. Check the settings in a test world. Use `/keepinv` on modern editions to see the current policy. If commands are unavailable, use the configuration file.

| Minecraft | Command to enable filtering by turning the vanilla override off |
| --- | --- |
| 1.7.10 through 1.21.10 builds | `/gamerule keepInventory false` |
| 1.21.11 and 26.x builds | `/gamerule minecraft:keep_inventory false` |

The mod has its own `enabled` switch. Turning it off leaves the vanilla rule and other mods in control. It never rewrites the vanilla gamerule.

## Configuration and presets

| Starting point | What happens on death |
| --- | --- |
| [Balanced defaults](presets/default.properties) | Keep damageable gear and supported equipped accessories except portable containers. Recover bags with everything inside. Get the normal recoverable share of XP back automatically. |
| [Create](presets/create.properties) | Also protect the wrench, goggles, schematic and quill, and schematic. The [durability tax](#durability-tax) charges 2% on all retained damageable gear in standard slots, with two uses protected. Create is optional. |
| [Full retention](presets/full.properties) | Keep all ordinary items and all XP, with Vanishing protection enabled and no wear penalty. Useful for a pack that wants full retention by default. |
| [Soulbound only](presets/soulbound.properties) | Let enchantment mods return gear while ordinary items and XP drop normally. Turn on **Split extra items** to keep half of ordinary items with no preference for tools. |
| [Legacy defaults](legacy/defaults.properties) | Java 8 configuration with standard inventory slots, XP, backpack rules and explicit item lists. |

Only Create turns the tax on by default. All presets accept the same whitelist and tax keys.

Download the raw preset, rename it to `balancedkeep.properties` and put it in the appropriate location. The first four presets target modern editions.

### Which file should I edit?

| Goal | File | When it takes effect |
| --- | --- | --- |
| Ship modern pack defaults | `config/balancedkeep.properties` | Copied once when a world first loads with this mod, including existing saves without a world file |
| Change a modern single-player save | `saves/<world>/balancedkeep.properties` | Save from the in-world editor, run `/keepinv reload` or restart the world |
| Change a modern server | `<level-name>/balancedkeep.properties` on the server | Run `/keepinv reload` or restart |
| Change a Java 8 edition | `config/balancedkeep.properties` | Restart the game or server. One file covers every world in that instance |

Changing the template does not overwrite a world's existing settings. On multiplayer, the server decides what happens on death. A client's local defaults cannot override the server.

### In-game editor

**Forge 1.7.10, 1.12.2 and 1.15.2** include a native editor. From the title screen, select **Mods → Balanced Keep Inventory → Config**. No extra config mod is required.

**Fabric 1.15.2** uses optional [Mod Menu 1.10.7](https://modrinth.com/mod/modmenu/version/3umfHb6R) and its Fabric API requirements to open the same editor. Without Mod Menu, edit `config/balancedkeep.properties` directly.

**Legacy workflow.** Hover over a row for help. Click a choice to cycle it, or enter a number or comma-separated IDs and select **Apply**. **Back** discards the field edit. **Cancel** discards the draft. **Save** writes the local file for all worlds. Restart Minecraft to apply it. Dedicated servers read their own file on restart. The editor hides irrelevant options, including offhand and Vanishing on 1.7.10.

#### Modern editor

**1.19.2 and newer.** On Fabric, install a compatible [Mod Menu](https://modrinth.com/mod/modmenu) and its dependencies, select **Balanced Keep Inventory** and open its settings. On Forge and NeoForge, select **Mods → Balanced Keep Inventory → Config**. Configured is optional. The editor is built into the mod.

Opening the editor from the title screen changes defaults for future worlds. In an integrated single-player world it edits that save. When connected to a remote server it edits local defaults only. The text above the tabs shows the scope.

| Tab | Controls |
| --- | --- |
| **Death** | Enable the policy, choose the item mode and select XP behavior |
| **Split** | Enable extra retention, choose the percentage range, distribute items and set rounding |
| **Slots** | Protect equipped accessories, hotbar, worn armor and offhand |
| **Gear** | Set Soulbound IDs, Vanishing and PvP behavior. Classify extra items as tools or armor |
| **Items** | Set preset protections, add to the item whitelist, exclude items, and identify backpacks. From the title screen, toggle **Config commands** here too |
| **Bags** | Drop containers intact by default. Turn this off to customize each type |
| **Cargo** | Appears when intact drops are off. Set independent loss rates and toggle original-slot refill |
| **Tax** | Set the durability cost, the share of retained gear affected, and the minimum remaining durability |

The editor shows controls as they become relevant. Choose CUSTOM for the XP percentage, enable a backpack exception for the extra backpack list, or select a tools or armor mode to edit those classifications. ALL hides redundant protections. Turning the policy off leaves the enable switch and, where available, the global command toggle. Hidden settings keep their saved values until you change or reset them.

Use **Pick** to search loaded registry IDs by item or mod, toggle entries, select **Apply**, then **Save**. Enter tags and namespace wildcards directly in a list field. **Reset page** changes only the current tab's draft. **Cancel** discards unsaved changes. If another administrator changed the file, reopen the editor before saving. Hover over any setting for help, including on 1.19.2.

## How retention works

1. Vanilla Keep Inventory, a disabled policy, or an applicable PvP bypass takes precedence.
2. [Active Soulbound enchantments](#soulbound-compatibility) stay under their owning mod’s control. With **Drop bags intact** on, BKI sends recognized containers to normal drops before applying its other protections. With it off, any positive Cargo rate protects the container, even against `alwaysDrop`, Vanishing and **Drop**. This also applies if a range rolls zero.
3. For remaining items, `alwaysDrop`, respected Vanishing and the whole-item **Drop** rule take priority. **Keep**, `alwaysKeep`, `itemWhitelist`, protected slots and the selected mode protect matching stacks.
4. If **Split extra items** is on, apply the selected percentage to the remaining eligible items in ordinary inventory slots. Equipped accessories have separate rules. A retained [backpack, bundle or shulker box](#keep-the-backpack-and-risk-the-contents) can have its own cargo split.
5. The normal death pipeline handles what remains. Protected gear returns to its original slot where possible. Apply any configured wear and award retained XP.

A drop exclusion means the mod lets normal death handling take the item. A grave can collect it, Vanishing can destroy it, and a different mod can enforce its own rule.

### Split extra items

**Off by default.** Damageable gear and supported equipped accessories are still protected by the default rules. To keep half of your ordinary cargo as well, open **Split** and turn on **Split extra items**. Both limits start at 50% kept.

| Setting | Default | Effect |
| --- | --- | --- |
| `splitEnabled` | `false` | Keep a share of otherwise droppable inventory. Off leaves the other protections in place |
| `minKeepPercent` | `50` | Lowest whole percentage to keep |
| `maxKeepPercent` | `50` | Highest whole percentage to keep. Set both limits equal for a fixed percentage |
| `splitMode` | `EVEN` | EVEN takes a proportional share of each eligible stack. RANDOM draws individual items without replacement |
| `splitRounding` | `RANDOM` | Round the player's **total** kept count UP, DOWN or RANDOM. Each inventory or bag is rounded separately |

**Example with 64 dirt and 2 diamonds at 50%**

| Distribution | Player keeps | Grave or ground receives |
| --- | --- | --- |
| Even | 32 dirt and 1 diamond | 32 dirt and 1 diamond |
| Random | 31 dirt and 2 diamonds, 32 dirt and 1 diamond, or 33 dirt | The remaining 33 items |

Random gives each individual item the same chance. With two diamonds, keeping one is more likely than keeping both. Even spreads indivisible leftovers across shuffled slots. Splitting a stack into smaller stacks cannot change the total kept.

**For an unpredictable death penalty**, the following settings roll one whole percentage from 40 through 60 per death, then pick individual items at random. The limits describe what you keep. To lose 20–30% instead, set the kept range to 70–80%.

```properties
splitEnabled=true
minKeepPercent=40
maxKeepPercent=60
splitMode=RANDOM
splitRounding=RANDOM
```

### How percentages round

At 50% of 65 items, **Up** keeps 33 and **Down** keeps 32. **Random** gives each result an equal chance in this example. At 25% of one item, Random gives the player a 25% chance to keep it. A whole-number result is always exact. Rounding applies to the total before distribution, so many tiny stacks never add extra rounding penalties or bonuses.

Split controls stay hidden when they have no effect. Partial bag losses also use **Choose items** and **Round kept total**, so those two controls remain available when a bag needs them, even with regular inventory splitting off. Bag rates are percentages **dropped**, and Up still favors the player. XP and durability use separate settings.

Older files with `extraKeepPercent` still work. Zero leaves the feature off with the new 50% defaults. A positive value enables splitting with both limits set to that rate. Saving through the editor or a command writes the new keys. Explicit `splitEnabled` takes precedence.

## Configuration reference

Use lowercase `true` or `false` for switches. All percentages accept whole numbers from 0 through 100. Empty lists have no entries. The keys below are case-sensitive.

### Command availability

| Key | Default | Scope |
| --- | --- | --- |
| `commandsEnabled` | `true` | Global, Minecraft 1.19.2 and newer. Controls registration of all [configuration commands](#commands) and aliases |

### Item selection

| Key | Default | Effect |
| --- | --- | --- |
| `enabled` | `true` | Enable the mod's death policy |
| `mode` | `DURABILITY` | Select the base item rule below |
| `alwaysKeep` | Empty | Preset items to protect in every mode unless an exclusion wins |
| `itemWhitelist` | Empty | Add protected items alongside the mode and preset. Select **Items → Item whitelist → Pick** to search the loaded registry |
| `alwaysDrop` | Empty | Exclude these items from all mod protections, including the extra percentage |
| `toolItems` | Empty | Add custom gear to the Tools classification |
| `armorItems` | Empty | Add custom gear to the Armor classification |

| Mode | What qualifies |
| --- | --- |
| `ALL` | Every item except exclusions |
| `DURABILITY` | Stacks that can take durability damage, including damageable modded items |
| `TOOLS_ARMOR` | Both tool and armor classifications |
| `TOOLS` | Standard tools and weapons, plus configured tools |
| `ARMOR` | Armor and elytra where available, plus configured armor. This includes gear carried in the inventory |
| `SPECIFIC` | Items selected in `alwaysKeep` or `itemWhitelist`. Slot protection and percentage retention still apply |
| `NONE` | No base protection. Explicit exceptions and slot rules still apply. Useful for a percentage-only pack |

SPECIFIC and NONE give the same result with identical exception lists. For strict allowlisting, use SPECIFIC, turn off extra splitting, turn off slot protections and use NONE for backpacks.

Modern builds through 1.21.1 recognize tiered gear, projectile weapons, tridents, fishing rods, shears, flint and steel, and shields as tools. Armor includes armor items and elytra. From 1.21.2 onward, builds use equipment and tool components and include damageable non-armor items as tools. The 26.x builds also check the weapon component. Use the extra classification lists for gear with unusual implementations.

### Slots and backpacks

| Key | Default | Effect |
| --- | --- | --- |
| `keepAccessories` | `true` | Keep items equipped through supported modern slot APIs. Setting it to false applies the ordinary item rules |
| `keepHotbar` | `false` | Protect the nine hotbar slots |
| `keepOffhand` | `false` | Protect the offhand where that slot exists |
| `keepWornArmor` | `false` | Protect equipped armor slots independently of the item classification |
| `dropContainersIntact` | `true` | Drop recognized containers with all contents, including those equipped through supported APIs. Hides custom rules and Cargo |
| `backpackRule` | `NONE` | NONE treats bags normally. KEEP protects them. DROP excludes them even when equipped through a supported API |
| `shulkerRule` | `NONE` | Modern only. Whole-item rule for undyed and dyed vanilla shulker boxes |
| `bundleRule` | `NONE` | Modern only. Same three choices as backpacks, independent of their setting. Includes dyed vanilla bundles where available |
| `backpackDropPercent` | `50` | Modern only. Share of eligible cargo to remove from each retained, supported backpack. Zero preserves everything inside |
| `bundleDropPercent` | `50` | Modern only. Share of eligible cargo to remove from each retained bundle |
| `shulkerDropPercent` | `50` | Modern only. Share to remove from each carried vanilla shulker box. Placed boxes are unaffected |
| `refillBags` | `true` | Modern only. Refill the original slot if possible. Off leaves cargo loose when the container is present. Missing containers still cause a ground drop |
| `backpackItems` | Four modern tags, empty on legacy | Additional items or tags to recognize as backpacks |

#### Drop bags intact

**On by default for new configs.** The container goes into normal death drops with the same contents. A grave or corpse that collects those drops can store it. BKI does not open the bag or depend on a cargo adapter. This applies to carried items and supported equipped slots. Private slots, enchantments and mods with their own death handling can change what reaches a grave.

**Turn off Bags → Drop bags intact** to reveal Cargo. On a fresh modern config, a supported backpack with 32 stone stays with the player and 16 stone go to the grave. Each type has its own rate. For example, set the shulker rate to zero and select **Bags → Shulker boxes → Drop** to leave shulkers intact while backpacks still lose half. **None** at zero follows the usual inventory and equipped-slot protections.

**Upgrading a pack** keeps previous behavior. Files without `dropContainersIntact` use the earlier independent rules, including zero for omitted rates. Turn the switch on to adopt the new default. Turning it off again restores saved custom values. Full retention and Soulbound only presets keep their own rules. Legacy versions offer whole-item choices without a Cargo tab.

Modern builds recognize item paths named `backpack` or `rucksack`, ending with `_backpack` or `_rucksack`, or ending with `/backpack`. The default list adds `#c:backpacks`, `#forge:backpacks`, `#travelersbackpack:custom_travelers_backpack` and `#usefulbackpacks:backpack`. Replacing the list removes those tag matches. Add the exact registry ID for a missed bag.

#### Portable storage in other mods

With intact drops off and the pack rate at zero, choose **Bags → Backpacks → Keep** to protect the entire item or **Drop** to leave it behind. **None** keeps the usual item rules. These checks apply to accessible inventory slots. Private slots and shared inventories stay under their owning mod’s control. For another bag, add its registry ID to `backpackItems`.

| Mod | Whole-item recognition |
| --- | --- |
| [Thermal Expansion](https://modrinth.com/mod/thermal-expansion) | Satchels across tiers on Forge 1.7.10 and 1.12.2 |
| [Quark](https://modrinth.com/mod/quark) | Seed pouch and Quark Oddities backpack |
| [Forestry](https://modrinth.com/mod/forestry) | Profession backpacks and woven tiers |
| [Botania](https://modrinth.com/mod/botania) | Flower pouch, including older flowerBag IDs |
| [Create](https://modrinth.com/mod/create) | All 16 toolbox colors |
| [Immersive Engineering](https://modrinth.com/mod/immersiveengineering) | Toolbox |
| [Supplementaries](https://modrinth.com/mod/supplementaries) | Sack and quiver |
| [Occultism](https://modrinth.com/mod/occultism) | Satchel |
| [ProjectE](https://www.curseforge.com/minecraft/mc-mods/projecte) | Alchemical bags. Shared storage stays under ProjectE control |
| [Actually Additions](https://modrinth.com/mod/actually-additions) | Storage bag. Excludes the void bag |
| [Cyclic](https://modrinth.com/mod/cyclic) | Storage bag and lunchbox |
| [Industrial Foregoing](https://modrinth.com/mod/industrial-foregoing) | Infinity backpack via the standard backpack name rule |

Thermal Expansion 4.1.5 and 5.5.7 use the same satchel item across metadata tiers. Quark uses `quark:seed_pouch` and `quark:backpack`. The matcher avoids broad suffix rules for sacks, pouches and bags so crop blocks and loot bags stay ordinary items. The entries above describe ID recognition. They do not imply live pack testing or support for removing and refilling contents. The table below lists the cargo adapters.

#### Keep the backpack and risk the contents

Turn off **Bags → Drop bags intact** and set **Cargo → Pack contents drop %** to **50**. This keeps the backpack and sends half its eligible contents to the death drops. Bundles and shulker boxes have their own rates. To apply 50% to all three, use

```properties
dropContainersIntact=false
backpackDropPercent=50
bundleDropPercent=50
shulkerDropPercent=50
refillBags=true
```

A box with 32 stone in slot 26 keeps 16 there. Bring the **same box** to the grave and the other 16 can return to slot 26. Bring another box of the same color and those 16 fall at your feet. The route clears before the drop so you can pick them up once without a loop.

A fixed rate or a range such as `40-60` uses the distribution and rounding under **Split**. A nonzero upper limit hides the corresponding whole-item setting in **Bags**. Set the rate to zero to restore that rule. Retained containers are exempt from the durability tax. Java 8 builds recognize vanilla shulkers under the whole-backpack rule where available. They do not split cargo.

| Storage | Scope |
| --- | --- |
| Vanilla shulker boxes | All 17 variants. Preserves slot numbers using item NBT on 1.19.2 and 1.20.1 and container components on 1.21.1 and newer |
| Vanilla bundles | NBT on 1.19.2 and 1.20.1, bundle components on 1.21.1 and newer. Availability depends on the game and enabled features |
| [Sophisticated Backpacks](https://modrinth.com/mod/sophisticated-backpacks) | Main inventory via the wrapper and item handler. Tested 3.25.28.1537 |
| [Traveler’s Backpack](https://modrinth.com/mod/travelersbackpack) | Storage handler only. Tested 10.1.33 in a regular inventory slot |
| [Useful Backpacks](https://modrinth.com/mod/useful-backpacks) | The mod’s inventory and save methods. Tested 3.0.2.129 |
| [Inmis](https://modrinth.com/mod/inmis) | Component adapter for 1.21.1 Fabric. Untested in game |

**Intact drops test.** On NeoForge 1.21.1 with Corpse and Curios, a simulated player recovered ten carried containers and one equipped shulker from the corpse, each with its 32 original items. BKI was set to keep all ordinary inventory.

**Recovery test with intact drops off.** On NeoForge 1.21.1 with Corpse 1.1.13, a simulated player kept ten containers at 50% cargo loss. A named red shulker box, a bundle and three backpacks refilled their original slots. Replacing the other five containers with identical types caused their 80 diamonds to fall at the player’s feet. A second pass added nothing. In a separate run, a blue shulker box in a test Curios slot also kept 16 of 32 emeralds and recovered the other 16 into slot 7. Corpse moved the red box to a different inventory slot during transfer and it still refilled correctly.

**Limits and safeguards**

- Cargo goes through available main inventory and hotbar slots, including slots freed by protected items. If those fill, excess stays in the bag. A grave that collects vanilla drops can collect the removed stacks. Grave mods that snapshot earlier or strip item data may behave differently.
- Withdrawals mark the container and the actual stacks with a temporary return route. This can prevent stacking until pickup. After inventory screens close, BKI scans changed inventories once a second and checks for silent changes every five seconds. It checks the inventory and supported equipment at that time. Direct pickups follow the same rules as grave returns. Placing a shulker box or changing its item data can remove its identity.
- A missing original causes a single ground drop. Ambiguous IDs, a blocked slot, a full container or a rejected transfer leave the cargo loose in your inventory. No loot is created from a death record.
- Only regular cargo is eligible. Nested recognized bags and matched Soulbound cargo stay inside. Stored items do not run the equipped enchantment’s death event. Upgrades, tanks and crafting slots are outside the adapters. Ordinary gear and whitelist rules govern the shell, not individual cargo.
- Compatible Curios, Trinkets and Accessories APIs can expose equipped bags. Private wearable slots, shared storage and other mods’ special inventories may be inaccessible. Adding an ID to `backpackItems` identifies the shell only. If BKI cannot open a supported handler, it leaves the contents alone. Test custom setups in a backup save.

### Durability tax

| Editor control | File key | Default | Effect |
| --- | --- | --- | --- |
| Durability tax % | `wearPercent` | `0` | Charge a percentage of each selected item's maximum durability, rounded up. Zero turns the tax off and hides the other controls |
| Items taxed % | `wearCoveragePercent` | `100` | Choose this share of retained damageable gear at random each death. Zero hides the protection controls |
| Protect from breaking | `protectFromBreaking` | `true` | Stop at the minimum. **Off allows the tax to destroy items** and hides the minimum |
| Minimum durability | `minimumDurability` | `2` | Number of uses to leave, at least one. An item already at or below the minimum stays as it is |

The tax applies on respawn to retained damageable stacks in the player's main inventory, armor and offhand. Each occupied eligible slot counts once. Dropped gear, separate accessory slots, unbreakable items and container contents are outside the calculation.

With four eligible tools and 50% coverage, exactly two are selected without replacement. With five, two or three are selected with equal probability. A selected iron pickaxe with 250 maximum durability loses five uses at 2%. If it has four uses left and protection is on, it keeps two. If it has only one left, it keeps that one.

Existing files keep their `wearPercent`. The default minimum has changed from one use to two. Set `minimumDurability=1` for the previous limit.

### Experience and PvP

| Key | Default | Effect |
| --- | --- | --- |
| `experience` | `PARTIAL` | Choose an XP mode from the table below |
| `percent` | `50` | Percentage of XP points kept in CUSTOM mode. Independent of item retention |
| `soulboundEnchantments` | `*:soulbound,*:soul_bound` | Leave items with these applied enchantments to the mod that handles their return. See [Soulbound compatibility](#soulbound-compatibility) |
| `respectVanishing` | `true` | Let normal death handling process Vanishing items. Set false to allow them to qualify for protection where supported |
| `vanillaPvp` | `false` | Bypass this policy when the damage source identifies another player as the attacker. Other mods can still handle that death |

| XP mode | Result for a player with 1,395 points at level 30 on modern Minecraft |
| --- | --- |
| `FULL` | All 1,395 points return |
| `PARTIAL` | 100 points return. Retain seven points per level, capped at 100 and at the player's current total |
| `NONE` | No automatic award. Leave the normal XP drops or grave handling in place |
| `CUSTOM` | With `percent=50`, 697 points return. Fractions round down |

FULL, PARTIAL and CUSTOM withhold XP from normal drops. Unretained points are lost. NONE is different from CUSTOM at 0%, which withholds the XP and returns nothing. Retention is based on points, so half of your XP typically gives more than half your levels.

### List syntax

Values are comma-separated. Use registry IDs such as `minecraft:compass`, whole namespaces such as `create:*`, or modern item tags such as `#minecraft:pickaxes`. Tags depend on the loaded datapacks. An unknown ID in a file matches nothing. The single-item commands validate against the loaded registry.

```properties
mode=DURABILITY
splitEnabled=true
minKeepPercent=50
maxKeepPercent=50
alwaysKeep=create:wrench,create:goggles
itemWhitelist=minecraft:compass,create:schematic
alwaysDrop=minecraft:ender_chest
dropContainersIntact=true
experience=PARTIAL
wearPercent=2
wearCoveragePercent=50
protectFromBreaking=true
minimumDurability=2
```

The pack protects damageable gear, the wrench and goggles. The whitelist adds a compass and a schematic without changing the preset list. Half the ordinary cargo stays with the player. A separate roll selects half the retained damageable gear for the 2% tax.

## Commands

**To hide all mod commands**, open the mod settings from the title screen, select **Items → Config commands → Off**, and save. For a modpack or dedicated server, set the following in `config/balancedkeep.properties`.

```properties
commandsEnabled=false
```

Reopen the world or restart the server. Minecraft builds the command list before it loads the world settings, so this switch applies to all worlds on that installation. The world file and `/keepinv reload` cannot change it. With commands off, the mod registers no commands, aliases or suggestions, even for operators. Death rules still work. Use the editor or files to change them. To restore commands, turn the switch on or set it to `true` and restart.

**With commands enabled**, only `/keepinv` appears in Tab completion. You can also type `/KeepInv`, `/betterkeepinv`, `/betterkeepinventory` or `/bki` with the same arguments. For example, `/KeepInv set extraKeepPercent 50` works just like `/keepinv set extraKeepPercent 50`.

Modern editions require operator permission level 2 or equivalent. Changes are saved to the active world. The current server's settings take precedence over client settings.

| Command | What it does |
| --- | --- |
| `/keepinv` | Show active settings and warn when vanilla Keep Inventory takes precedence |
| `/keepinv reload` | Reread the world file. A failed reload retains the previous working rules |
| `/keepinv set mode TOOLS_ARMOR` | Change a setting by key. Use a world setting from the reference |
| `/keepinv set splitEnabled true` | Turn on extra retention at the saved rate |
| `/keepinv set minKeepPercent 40` then `/keepinv set maxKeepPercent 60` | Roll 40–60% kept each death. Keep the minimum at or below the maximum while editing |
| `/keepinv set splitMode RANDOM` | Choose individual items randomly |
| `/keepinv set splitRounding UP` | Give the player the extra item when the total is fractional |
| `/keepinv set extraKeepPercent 50` | Backward-compatible shortcut to enable a fixed 50% share. Zero turns splitting off |
| `/keepinv set dropContainersIntact true` | Drop all recognized containers intact. Set to false for custom rules |
| `/keepinv set backpackRule DROP` | Drop only backpacks intact when custom rules are active and their cargo rate is zero |
| `/keepinv keep create:wrench` | Add an explicit keep entry and remove its explicit drop entry |
| `/keepinv drop minecraft:compass` | Add an explicit drop entry and remove its explicit keep entry |
| `/keepinv reset minecraft:compass` | Remove that ID from the keep, whitelist and drop lists. Namespace and tag rules still apply |
| `/keepinv set alwaysKeep minecraft:clock,minecraft:compass` | Replace the entire list |
| `/keepinv set itemWhitelist minecraft:compass,create:schematic` | Replace only the additive whitelist |
| `/keepinv set wearPercent 2` | Turn on a 2% tax |
| `/keepinv set wearCoveragePercent 50` | Select half the retained damageable gear |
| `/keepinv set alwaysDrop -` | Clear a list |

## Legacy differences

The Java 8 editions use one global file and require a restart. They support the seven modes, explicit IDs, namespace wildcards, item percentages, XP choices, backpack exceptions, wear, PvP and standard slot protections. The registry picker, commands, item tags, per-world copies and dedicated accessory integrations are modern features. No offhand or Vanishing rule can apply before the game introduced it.

The older backpack matcher includes the [portable storage rules](#portable-storage-in-other-mods) and recognizes `backpack`, names ending in `_backpack`, `rucksack` and common small, medium and large backpack names. Add explicit IDs for other bags. Minecraft 1.7.10 uses its own XP curve.

Legacy Forge observes death and matches actual dropped stacks to the original inventory. It stores the retained portion in the original player's Forge data for respawn. This cannot recover items already taken by a different mod, including Vanishing items already removed by the game. Fabric 1.15.2 uses vanilla death and respawn hooks.

## Mod compatibility

### Soulbound compatibility

**Compatible when Soulbound is active.** Balanced Keep Inventory leaves the enchanted item in place for its owning mod to handle. That mod decides whether the item returns, loses a charge or takes durability damage. Balanced Keep Inventory skips its own retention, forced drops, percentage split and durability tax for that item. Other gear still follows your pack’s rules.

| Soulbound integration | Applied enchantment ID | Verified on Minecraft 1.21.1 with NeoForge 21.1.211 |
| --- | --- | --- |
| [SF’s SoulBound](https://www.curseforge.com/minecraft/mc-mods/sfs-soulbound) 1.0.0 | `soulbound_sf:soulbound` | One enchanted pickaxe returned with no extra damage. |
| [Soul Bound Enchantment](https://www.curseforge.com/minecraft/mc-mods/soul-bound-enchantment) / [Soulbound Enchantment](https://modrinth.com/mod/soulbound-enchantment) 1.0.1 | `soulbound:soulbound` | Compatible alone and alongside Corpse 1.1.13. One pickaxe returned with the enchantment’s own durability loss. No copy appeared in the corpse. |
| [Corail Tombstone](https://modrinth.com/mod/corail-tombstone) 9.5.6 | `tombstone:soulbound` | Compatible. One enchanted pickaxe returned after the respawn event. |
| [You’re in Grave Danger](https://modrinth.com/mod/yigd) 2.0.13 | `yigd:soulbound` | Compatible. One enchanted pickaxe returned without the extra durability tax. |

These tests used a simulated player on a NeoForge development server, with a 100% tax, breakage allowed and 100% extra retention. Each test returned exactly one enchanted pickaxe to the player and left none on the ground. The ordinary control pickaxe broke. Tests covered individual integrations in standard inventory slots. Stacking multiple grave handlers, other game versions and separate equipment slots require pack testing.

#### Level loss and older packs

| Integration | BKI versions and behavior |
| --- | --- |
| [Ensorcellation](https://www.curseforge.com/minecraft/mc-mods/ensorcellation) | `ensorcellation:soulbound`. Reviewed the [1.19.x handler](https://github.com/CoFH/Ensorcellation/blob/1.19.x/src/main/java/cofh/ensorcellation/event/SoulboundEvents.java) for 1.19.2 and tested 5.0.2.24 on Forge 1.20.1. [Ensorcellation’s handler](https://github.com/CoFH/Ensorcellation/blob/1.20.1/src/main/java/cofh/ensorcellation/common/event/SoulboundEvents.java) performs its own roll. With permanence disabled, the chance to lose a level is 1 in (level + 1). Level I can disappear. Permanent mode can normalize excess levels to I. |
| [CoFH Core](https://teamcofh.com/docs/1.12/cofh-core/soulbound/) in Thermal Foundation packs | Forge 1.12.2. CoFH Core supplies the enchantment and decides level loss. ID matching covered, no live pack test. |
| [Ender IO](https://www.curseforge.com/minecraft/mc-mods/ender-io) | Forge 1.7.10 matches `enchantment.enderio.soulBound` by translation key. Forge 1.12.2 matches the registered Soulbound path. Matcher checks only. This applies where the item enchantment exists. |

On Forge 1.20.1 with Ensorcellation 5.0.2.24 and Corpse 1.0.23, each of 100 simulated deaths returned one Soulbound pickaxe and one ordinary protected pickaxe. Neither appeared in the corpse. With permanence off, 50 deaths showed both retained and reduced levels, including loss of the enchantment at level I. With permanence on, all 50 pickaxes returned at level I, including those that started at level II. Ensorcellation handles the roll. BKI leaves the result intact.

These results replace earlier development counts. The earlier Forge launch omitted BKI’s mixins. The corrected runs checked both player and corpse inventories with the hooks active.

Use the [Soulbound only preset](presets/soulbound.properties) with vanilla keepInventory off. Delegation lets the owning mod handle the item. A grave that takes the item before that handler runs can still interfere. BKI does not force a second return.

**Adding another enchantment.** Open **Gear → Soulbound IDs** or edit `soulboundEnchantments` in the properties file. The default matches the exact paths `soulbound` and `soul_bound` in any namespace. To add a different path, keep the defaults and append the registered ID, for example `soulboundEnchantments=*:soulbound,*:soul_bound,example:binding_of_return`. On Forge 1.7.10 the matcher uses the lowercase final part of the enchantment’s translation key under `legacy:`. A namespaced key such as `enderio:soulbound` also matches its corresponding translation key.

Only applied enchantments count. A stored book, an item name or lore alone does not activate this behavior. The check reads enchantment IDs and cannot tell if a pack has disabled the owning mod’s return feature. **If that feature is disabled**, replace the wildcards with only the active IDs or leave the setting empty to use ordinary Balanced Keep Inventory rules. A blank value cannot disable another mod’s own death handling.

### Equipment and graves

| Integration | Scope and test status |
| --- | --- |
| Curios | Modern Forge and NeoForge use the drop-rule event when the compatible API is present. Verified on NeoForge 1.21.1 with Curios 9.5.1 |
| Trinkets and Accessories | Optional callback adapters for compatible API versions. Live pack testing remains open |
| Aether and Baubles-style equipment | Covered when an item uses ordinary inventory or a supported slot API. No direct legacy Baubles adapter |
| Corpse | Tested on NeoForge 1.21.1 with Corpse 1.1.13 |
| Corail Tombstone and You’re in Grave Danger | [Soulbound verified](#soulbound-compatibility) for the versions above. General grave recovery remains unverified |
| GraveStone and other grave mods | Unverified. Modern editions temporarily remove retained items before ordinary death processing, leaving the remainder for drop collectors |

Mods that snapshot inventory before death, cancel death late or independently restore all items can interfere. Remove other retention mods before testing. Invalid slot equipment may be rejected by the owning mod on respawn.

## What was tested

- **Legacy editors** opened through all three Forge factories and the optional Fabric Mod Menu 1.10.7 factory in headless Java 8 checks. Tests exercised tab changes, split controls, file validation, saving and reopening. Graphical rendering and full client modpacks still need testing.

- **All 29 JARs** were compiled and checked for matching loader metadata, Minecraft version, Java class version and required classes. Each packaged retention policy was exercised independently with randomized rounding, XP and item checks.
- **Recovery tests** cover duplicate bag IDs, repeated refill, malformed routing data, full bags and cancelled deaths. In a 1,000-tick idle simulation the recovery hook scanned inventory 11 times, including the initial scan. The previous schedule scanned 50 times. The test measures scan frequency only.
- **Durability tests** cover percentage rounding and damage limits in all packaged builds. Fabric 1.19.2, 1.20.1 and 1.21.1 also exercise the editor, whitelist precedence, half coverage, low durability and breakage with mocked players.
- **Command tests** covered aliases, permissions, the editor switch and disabled registration on Fabric 1.19.2, 1.20.1 and 1.21.1. On 26.4 and 26.4.1, separate tests checked the suggestion and execution trees with commands on and off.
- **All 21 Fabric targets** reached dedicated server settings initialization with the player, server and command classes loaded. Fabric 1.19.2, 1.20.1 and 1.21.1 also ran the editor and death tests using mocked players and actual Minecraft item stacks.
- **Forge 1.20.1** ran 100 simulated deaths with Ensorcellation and Corpse. The test checked counts in both inventories, all three possible 50% outcomes with 64 dirt and two diamonds, the 40–60% range, rounding on 65 items and protected tools.
- **Forge and NeoForge** had early dedicated server startup checks through the EULA prompt. Forge 1.12.2 stops before full mod loading. Startup alone does not confirm a complete death and respawn.
- **NeoForge 1.21.1** also had an in-world server test with a simulated player connection, Curios and Corpse. With 50% retention, 32 dirt split into 16 kept and 16 in the corpse. Equipment and 100 XP returned. A valid Curios ring item survived normally and went to the corpse when classified as a backpack with DROP. In a separate SPECIFIC test, only the selected cargo and equipped accessory stayed, all 1,395 XP returned and the corpse held the gear and zero XP.

Client rendering, multiplayer playthroughs and every combination of accessory and grave mods have not been tested on every version.

## Troubleshooting

| Symptom | Check |
| --- | --- |
| Everything stays | Check the vanilla gamerule, ALL mode, slot protections, the Split tab and competing retention mods |
| Changes have no effect | Confirm the active world file and server. Use `/keepinv reload` on modern builds. Restart legacy builds |
| Nothing stays | Check `enabled`, the PvP rule, exclusions and the log for invalid settings. Initial configuration errors disable filtering |
| The Config button is missing | Check the loader and game version. Install compatible Mod Menu on Fabric. On legacy Forge, open Mods from the title screen and select BKI. The properties file works independently |
| Items go missing or appear twice | Stop testing on that save. Reproduce in a fresh world with just the loader, this mod and the suspected integration |

Before deploying a pack, test a normal death, a cancelled death, a death with a backpack, and reconnecting from the death screen. Count each item across player, grave and ground. Confirm kept XP cannot be collected twice.

## Compatibility reports and requests

Please report any mod incompatibilities in [GitHub Issues](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/issues). Check for an existing report first. If you find one, add your setup and any new details there.

[Open an issue](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/issues/new) with Minecraft, loader, Java and mod versions, relevant config keys, reproduction steps, expected and actual item counts, and a redacted log excerpt. Remove private paths, addresses and tokens.

Want another Minecraft version or loader? [Request it here](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/issues/new). Include the exact game version, loader and the pack you want to use it with. I welcome requests, but I can’t guarantee I’ll get to every port.

## Reviewing a change

Start with [the policy](common/Policy.java) for percentages and XP, [the rules](common/Rules.java) for precedence and [the player mixin](common/PlayerMixin.java) for the order of death and respawn events. Java 8 Forge uses [event handlers](legacy/Forge.java.in) and the [legacy policy](legacy/Legacy.java).

| Review area | What to check |
| --- | --- |
| Death and cancellation | Only move stacks the player actually owns. A cancelled death must rejoin the original split once. A real death must leave the other share available to drop collectors. |
| [Bag recovery](common/Bags.java) | Remove cargo only when a drop slot is available. Route only stacks that physically return. Missing originals drop cargo once. Full or ambiguous destinations leave it in the inventory. |
| [Optional equipment](common/Slots.java) and [storage](common/PackAdapters.java) | Check with and without the integration installed. Preserve native Soulbound events, avoid touching upgrade slots and test a full inventory. |
| New config options | Check defaults, old files, the editor, command suggestions, presets and the Java 8 feature set. |

For a quick review, run `./checks/quick.sh` with JDK 17 or later. It runs the policy checks offline in a temporary directory. For a gameplay change, run `./build.sh fabric19 fabric20 fabric21` for the Minecraft item and mocked-player tests, then exercise affected integrations on a test server.

## Building and maintaining the mod

Use a Bash shell, Python 3.10+, curl and JDKs 17, 21 and 25. Set `JAVA_HOME` and `PATH` to JDK 21 for Gradle and legacy compilation. Point `JAVA25_HOME` at JDK 25 for 26.x. Use the included wrappers. The first build downloads Minecraft, mappings, loader and build dependencies.

```bash
./build.sh                         # all 29 builds
./build.sh fabric19 forge20 neo21  # selected builds
./build.sh fabricUpdates           # Fabric 1.21.2 through 1.21.11
python3 build21.py 1.21.9          # one patch release
./build.sh legacy fabric26         # three Java 8 Forge JARs and seven 26.x Fabric JARs
python3 checks/coverage.py         # flag missing stable Fabric versions and README links
python3 checks/verify.py           # after building all targets
```

The verification script uses `javac` from JAVA25_HOME or PATH. It runs each check with `JAVA8_HOME`, `JAVA17_HOME`, `JAVA21_HOME` or `JAVA25_HOME` when set, falling back to JDK 25. Verified JARs and checksums go to `build/release/`.

| Source or target | Purpose |
| --- | --- |
| `common/`, `mc19_20/`, `mc21/` | Shared modern policy, mixins, commands, editor and version-specific helpers |
| `fabric15`, `fabric19`, `fabric20`, `fabric21` | Fabric Loom builds |
| `forge19`, `forge20`, `forge21` | Forge builds. Forge 1.21.1 uses its own Gradle 8.8 wrapper and official runtime mappings |
| `neo20`, `neo21` | NeoForge builds. NeoForge 1.20.1 uses the older Forge package names |
| `legacy/` | Java 8 policy and generated Forge event handlers. Run `python3 legacy/build.py 1.12.2` for one legacy Forge target |
| `build21.py`, `fabricUpdates/` | Generates separate 1.21.2 through 1.21.11 projects and remaps each with Fabric Loom |
| `build26.py` | Generates and compiles the unobfuscated 26.x ports. Run with JDK 25 on PATH and an exact supported version for a single target |
| `tests/` and `checks/` | Fabric JUnit tests and packaged policy verification |

Edit the shared sources or the port scripts. Gradle runs `port19.py` and `legacy/fabric15.py` automatically for the relevant targets. Each loader writes its own generated sources under `build/generated/`. The 1.21 patch, 26.x and legacy Forge scripts also regenerate during compilation. Gradle JARs land in each project's `build/libs/`. Python builds land in `build/<version>/`.

## License

The mod is published with source available for inspection. All rights reserved. Third-party tools and dependencies retain their respective licenses.

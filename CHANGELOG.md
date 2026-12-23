# Release notes

## [0.2.11 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.11)

**Bags → Drop bags intact** is on for new installations. Backpacks, satchels, shulker boxes and bundles go through normal death drops with their contents inside. Compatible graves can collect them. This takes priority over BKI’s normal gear, slot and extra-item protections, including supported equipped slots.

- Turn it off to reveal **Cargo** on modern versions. Each type starts at 50% contents loss on a fresh config. The container stays with you.
- Set one type’s contents loss to zero to choose **Keep**, **Drop** or **None** under Bags. Java 8 builds offer whole-item rules only.
- Existing configs retain their old settings. Switching intact drops on and off preserves custom rates. Vanilla keepInventory, death bypasses and native enchantment behavior still apply.

Tested on NeoForge 1.21.1 with Curios and Corpse. All eleven containers returned with the same 32 items each, including an equipped shulker. A second run with the switch off verified partial loss and recovery.

[Settings and examples](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#drop-bags-intact)


## [0.2.10 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.10)

**Keep the container and risk the contents.** In the new **Cargo** tab, set the drop rate for supported backpacks, bundles or vanilla shulker boxes independently. Set a fixed percentage like 50 or a range like 40-60. All three default to zero.

- A positive rate automatically protects that type of container from BKI’s ordinary drop rules, including a conflicting Drop setting. Zero restores the saved whole-item rule under **Bags**.
- Recovery checks your inventory and supported equipment for the original container. With refill enabled, it tries the original slot. A different bag of the same type cannot claim the items.
- If the original container is absent, returned cargo falls at your feet once. Pick it up normally. A full or conflicting destination leaves the items loose in your inventory.
- Modern builds support all 17 vanilla shulker boxes. Java 8 builds with shulkers use the whole-backpack rule only.

Grave integrations depend on the grave returning the actual stacks with their item data. [Configuration and recovery limits](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#keep-the-backpack-and-risk-the-contents)


## [0.2.9 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.9)

**Use 0.2.9 for Forge 1.15.2 servers.** Deferred client screen loading so the config factory can be constructed without Minecraft client classes. Added a regression check with full JVM verification. The settings and item rules are unchanged from 0.2.8.

## [0.2.8 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.8)

**The legacy builds now have in-game settings.** On Forge 1.7.10, 1.12.2 and 1.15.2, open **Mods → Balanced Keep Inventory → Config**. On Fabric 1.15.2, use optional [Mod Menu 1.10.7](https://modrinth.com/mod/modmenu/version/3umfHb6R) with its Fabric API requirements. The existing properties file works independently on every loader.

- Hover for help, cycle choices or edit IDs and percentages. Only relevant settings appear. Save and restart the game to apply legacy changes. Dedicated servers use their own file.
- **Bags → Backpacks** recognizes Thermal Expansion satchels across tiers, Quark seed pouches, Quark Oddities backpacks, Forestry backpacks, Botania flower pouches, Create toolboxes and other portable storage. The default remains **None**.
- These additions cover the whole item. Only supported storage adapters can split and refill cargo. No forced changes to third-party storage formats.

Verified 29 packages and exercised all four legacy screen factories in headless tests. Full graphical and modpack tests remain open. [Configuration and storage support](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#in-game-editor)


## [0.2.7 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.7)

**Split extra items is off by default.** Turn it on in **Split** to keep 50% of the items left after gear and other protections. Existing `extraKeepPercent` settings and commands still work.

- **Minimum kept %** and **Maximum kept %** start at 50. Match them for a fixed percentage, or set them to 40 and 60 to roll once per death.
- **Even** keeps a proportional share of each stack. **Random** draws individual items without replacement. At 50% of 64 dirt and two diamonds, Even keeps 32 dirt and one diamond. Random can keep zero, one or both diamonds while still keeping 33 items.
- **Round kept total** applies once per inventory or bag. Up favors the player, Down favors the grave, and Random uses the fractional remainder as the chance to round up.
- Supported backpacks and bundles accept a fixed **drop** percentage or a range such as `40-60` per bag. Partial drops use the same distribution and rounding controls.
- The editor hides settings that have no effect and explains each option on hover. Java 8 editions use the config file for inventory splits. No new dependencies.

Verified all 29 packages and tested 100 simulated deaths on Forge 1.20.1 with Corpse and Ensorcellation, including both Soulbound permanence settings. The Forge development server now loads BKI’s mixins explicitly.

[Try the inventory preview](https://the-blue-goose.github.io/Balanced-Keep-Inventory/) · [Settings and downloads](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#split-extra-items)


## [0.2.6 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.6)

**Less work during play and simpler builds.** Existing config files and presets continue to work. No new runtime dependencies.

- Inventory recovery checks changed inventories every second. A fallback checks every five seconds for direct writes from other mods. A 1,000-tick idle test counted 11 scans, down from 50. This measures scan frequency only.
- Returned stacks share a bag lookup for the recovery pass. Duplicate bag IDs leave cargo loose. Full retention skips partial-stack allocation, and sparse inventories use smaller temporary arrays.
- Gradle generates the Fabric 1.15.2 and Minecraft 1.19.2 sources during builds. Shared 1.19.2 and 1.20.1 helpers now live in one place. Run `./checks/quick.sh` for offline policy checks with JDK 17 or later.
- Retested Corpse transfers with three backpacks and a bundle on NeoForge 1.21.1, plus Ensorcellation and Corpse together on Forge 1.20.1. Other mod combinations still need pack testing.

[Download table](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#downloads) · [Test coverage](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#what-was-tested) · [Review guide](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#reviewing-a-change)

Install one matching JAR and back up existing worlds before testing the beta.

## [0.2.5 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.5)

**Keep the bag and choose how much cargo to risk.** On modern builds, choose Keep under Slots → Backpacks, then set the cargo percentage under Bags. Backpacks and bundles default to 0% dropped. Refill is on by default and moves recovered items back into the matching bag when possible.

- **Soulbound** now includes a Soulbound-only preset and namespaced translation-key matching on Forge 1.7.10. Enchantment owners control level loss and permanence. Tested Ensorcellation on Forge 1.20.1 including Corpse and SF’s SoulBound separately on NeoForge 1.21.1.
- **Cargo recovery** tested with bundles, Sophisticated Backpacks, Traveler’s Backpack and Useful Backpacks through Corpse’s transfer action on NeoForge 1.21.1. Inmis has an unverified component adapter. Legacy builds handle whole bags only.
- **Limits** include available death-drop slots, supported storage APIs and grave event order. Excess stays in the bag. Refill tags can temporarily prevent stacking. Check your mod combination in a backup world.

[Download table](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#downloads) · [Bag settings and tests](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#keep-the-backpack-and-risk-the-contents) · [Soulbound compatibility](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#soulbound-compatibility)

Install one matching JAR. The all-builds ZIP includes all 29 builds, presets and documentation.

## [0.2.4 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.4)

**Soulbound compatibility** is enabled by default for applied enchantments named `soulbound` or `soul_bound` in any namespace. Their owning mod handles item return, charges and damage. Balanced Keep Inventory skips its own tax, drops and percentage rules for those items.

- Tested Soulbound Enchantment 1.0.1 with and without Corpse 1.1.13, Corail Tombstone 9.5.6 and You’re in Grave Danger 2.0.13 on NeoForge 1.21.1 with a simulated player.
- Customize **Gear → Soulbound IDs** or `soulboundEnchantments` in the file. If a pack disables a mod’s return effect, remove its matching rule or clear the list. Legacy builds use the file.
- Stored enchanted books follow normal rules. Other mod combinations and loaders need pack testing.

[Compatibility and setup](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#soulbound-compatibility) · [Download table](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#downloads)

Install one matching JAR and back up your world before testing this beta.

## [0.2.3 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.3)

**Add items to a preset and choose how much gear pays a durability tax.**

- Use **Items → Item whitelist → Pick** to protect more items while preserving the preset's `alwaysKeep` list. Exclusions still take priority.
- Set the tax on the new **Tax** tab. The default is 0%. The Create preset charges 2% of maximum durability. Set **Items taxed %** to 50 to select half the retained damageable gear in standard inventory slots.
- **Protect from breaking** defaults to on and leaves two uses. Gear below the limit stays unchanged. Turning protection off allows breakage.
- The editor hides dependent settings when they have no effect. Legacy builds support the new keys in the properties file.

Existing `wearPercent` values carry over. Use `minimumDurability=1` to keep the previous one-use limit. Install only the JAR for your loader and game version. Back up your world before testing the beta.

[Download table](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#downloads) · [Tax settings](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#durability-tax) · [Example configuration](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#list-syntax)

## [0.2.2 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.2)

**Modpacks can now turn off all configuration commands.** Set `commandsEnabled=false` in `config/balancedkeep.properties` or use **Items → Config commands** in the title-screen editor. Reopen the world or restart the server. Death settings remain available through the menu and files.

- Commands default to on for existing packs. Only `/keepinv` appears in Tab completion. Typed aliases include `/KeepInv`, `/betterkeepinv`, `/betterkeepinventory` and `/bki`.
- The command switch applies to modern builds starting at 1.19.2. Legacy editions already use files only.
- [Report mod incompatibilities or request another loader or Minecraft version](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/issues). I welcome requests, but I can’t guarantee I’ll get to every port.

[Download table](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#downloads) · [Command guide](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#commands)

Install one JAR for your loader and Minecraft version. Back up your world before testing the beta.

## [0.2.1 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.1)

[Choose your download](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#downloads) · [Update cadence](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#update-cadence) · [Configuration](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#configuration-reference)

**Fabric now covers all 18 stable Minecraft releases from 1.21.1 through 26.4.1.** This update adds 15 separate builds for 1.21.2 through 1.21.11, 26.1, 26.1.1, 26.2, 26.3 and 26.4. All earlier targets remain available.

- Fabric follows stable game releases, including patches. Forge and NeoForge follow major modpack versions. Legacy maintenance focuses on critical fixes.
- Install one JAR for your exact loader and game version. Remove the previous JAR and keep your existing settings. Use Java 21 for 1.21.x and Java 25 for 26.x.
- All 29 JARs passed metadata and retention policy checks. The added Fabric builds reached dedicated server settings initialization with the player, command and server classes loaded. Client screens, live death and respawn, and third-party integrations still need in-game testing on these new versions.

Back up your world before testing this beta. Leave vanilla Keep Inventory off to enable filtering.

## [0.2.0 beta](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory/releases/tag/v0.2.0)

**First public release.** Choose one of the 14 native JARs from the [download table](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#downloads). The mod is enabled by default. Leave vanilla Keep Inventory off.

- Protect damageable gear, tools, armor, selected items or the entire inventory.
- Keep a percentage of the remaining items. The default is 0%. At 50%, a 64-stack splits evenly between the player and recoverable loot.
- Choose full, partial, custom or normal XP drops. Optional durability loss lets builders balance the cost of dying.
- Set backpack behavior to None, Keep or Drop. Use custom IDs to identify bags the mod misses.
- On modern editions, use the in-game editor, searchable item picker, per-world rules, operator commands and optional accessory integrations.
- Java 8 editions use a global properties file. They omit the editor, commands, item tags and dedicated accessory integrations.

### Before upgrading

Back up your save, remove the previous JAR and use one matching build. Existing 0.1.0 settings are read with defaults for missing keys. An existing world's configuration takes precedence over a new pack template.

### Testing limits

All 14 packages passed retention policy and archive checks. Startup and gameplay coverage varies by loader. The NeoForge 1.21.1 integration test covered Curios and Corpse. Other mod combinations need pack-specific testing. See [test results and known limitations](https://github.com/The-Blue-Goose/Balanced-Keep-Inventory#what-was-tested).

### Files

The all-builds ZIP includes separate loader folders, presets, documentation and checksums. The individual JARs are ready for the mods folder. GitHub's source archives are for developers.

# Release notes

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

# config-and-commands Specification

## Purpose

Provides live zero-restart JSON configuration, a native Minecraft 26.3 settings UI with optional Mod Menu integration, and `/magicstorage` commands to inspect and adjust mod behavior.

## Requirements

### Requirement: Live validated JSON configuration
The system SHALL persist mod settings (including `enableCopperChests`, `enableBarrels`, and `enableShulkerBoxes`, all defaulting to `false`) to `config/magic_storage.json`, apply updates immediately without restarting, and sanitize out-of-range or malformed values to safe defaults.

#### Scenario: Valid config persists across reloads
- **WHEN** a user updates radius, hotbar exclusion, highlight toggle, highlight color, feedback sound, or extra container toggles
- **THEN** the values are saved to `config/magic_storage.json` and restored identically on reload

#### Scenario: Legacy v0.1.0 config defaults extra containers to disabled
- **WHEN** `config/magic_storage.json` omits `enableCopperChests`, `enableBarrels`, and `enableShulkerBoxes`
- **THEN** all three extra container toggles default to `false` without error

#### Scenario: Out-of-bounds config values are sanitized
- **WHEN** `config/magic_storage.json` contains a radius outside `[1..32]` or malformed JSON
- **THEN** the system clamps valid bounds (`[1..32]`) or falls back to safe defaults without crashing

### Requirement: Native settings screen and optional Mod Menu integration
The client SHALL provide a native Minecraft 26.3 settings screen accessible via keybind and optionally via Mod Menu, displaying live toggles for Copper Chests, Barrels, and Shulker Boxes alongside core settings in a compact layout with inline validation for numeric and hex color inputs.

#### Scenario: Editing and saving settings in config screen
- **WHEN** a player edits radius or toggles options including extra container types in the Magic Storage settings screen and clicks Save
- **THEN** the updated settings are persisted and take effect immediately

#### Scenario: Invalid input shows inline validation feedback
- **WHEN** a player enters an invalid radius or malformed hex color in the settings screen
- **THEN** the input indicates an error and prevents saving invalid values

### Requirement: Command interface
The system SHALL register `/magicstorage` commands to inspect status, trigger Quick Stack, adjust settings (`radius`, `excludeHotbar`, `highlight`, `containers <copper_chests|barrels|shulker_boxes>`), and reset defaults.

#### Scenario: Checking status via command
- **WHEN** a player runs `/magicstorage status`
- **THEN** the system displays the current radius, hotbar exclusion, highlight settings, and enabled extra container types

#### Scenario: Updating radius via command
- **WHEN** an operator runs `/magicstorage radius 12`
- **THEN** the radius is updated to `12`, saved to `config/magic_storage.json`, and applied immediately to Quick Stack and highlighting

#### Scenario: Toggling extra container types via command
- **WHEN** an operator runs `/magicstorage containers barrels true`
- **THEN** Barrels support is enabled immediately, persisted to `config/magic_storage.json`, and reflected in UI, highlighting, and Quick Stack

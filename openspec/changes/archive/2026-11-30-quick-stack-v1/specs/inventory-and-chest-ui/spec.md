# Spec Delta: inventory-and-chest-ui

## Purpose

Provides accessible, vanilla-consistent UI buttons inside the player inventory and supported chest screens along with remappable client keybinds for Quick Stack and settings.

## ADDED Requirements

### Requirement: Inventory screen Quick Stack button
The client SHALL display a Quick Stack button inside the player inventory screen that triggers Quick Stack to nearby chests and stays properly aligned when the Recipe Book is toggled.

#### Scenario: Player clicks Quick Stack button in inventory
- **WHEN** a player opens the player inventory screen and clicks the Quick Stack button
- **THEN** the client sends a Quick Stack trigger request to the server

#### Scenario: Button repositions with Recipe Book toggle
- **WHEN** a player opens or closes the Recipe Book inside the player inventory screen
- **THEN** the Quick Stack button dynamically updates its horizontal position so it never overlaps inventory slots or the Recipe Book

### Requirement: Chest screen Magic Storage opt-in toggle button
The client SHALL display a Magic Storage ON/OFF toggle button inside open supported chest screens reflecting the chest's synchronized opt-in state.

#### Scenario: Chest screen shows current opt-in state
- **WHEN** a player opens a supported chest
- **THEN** the chest screen displays a toggle button labeled with the chest's current Magic Storage state (OFF by default, or ON if enabled)

#### Scenario: Clicking chest toggle button updates state
- **WHEN** a player clicks the Magic Storage toggle button inside an open supported chest screen
- **THEN** the client sends a toggle request to the server and updates the button label once confirmed

#### Scenario: Unsupported container screens do not show toggle button
- **WHEN** a player opens a Barrel, Shulker Box, Ender Chest, or non-chest generic container menu
- **THEN** the client does not show the Magic Storage opt-in toggle button

### Requirement: Remappable client keybinds
The client SHALL register remappable keybinds under a Magic Storage Controls category for triggering Quick Stack (default `G`) and opening the Magic Storage configuration screen (default `K`).

#### Scenario: Pressing Quick Stack keybind during gameplay
- **WHEN** a player presses the Quick Stack keybind in-world with no blocking screen open
- **THEN** the client sends a Quick Stack trigger request to the server

#### Scenario: Pressing Settings keybind during gameplay
- **WHEN** a player presses the Open Settings keybind in-world
- **THEN** the client opens the Magic Storage configuration screen

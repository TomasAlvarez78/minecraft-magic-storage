# Spec Delta: chest-highlighting

## Purpose

Visually highlights nearby opted-in chests in 3D world space whenever the player is within the configured Quick Stack radius so storage coverage is immediately clear.

## ADDED Requirements

### Requirement: Continuous in-radius highlighting of opted-in chests
When highlighting is enabled in configuration, the client SHALL render a 3D outline and subtle translucent highlight around every loaded, supported, opted-in chest within the configured Quick Stack radius.

#### Scenario: Opted-in chest inside radius is highlighted
- **WHEN** highlighting is enabled and an opted-in chest is within the configured radius of the player
- **THEN** the client renders a visible 3D highlight matching the chest's bounds in the configured highlight color

#### Scenario: Opt-out chest inside radius is not highlighted
- **WHEN** a supported chest inside the radius has Magic Storage disabled
- **THEN** the client does not render a Magic Storage highlight around that chest

#### Scenario: Opted-in chest outside radius is not highlighted
- **WHEN** the player moves farther than the configured radius from an opted-in chest
- **THEN** the client stops rendering the Magic Storage highlight for that chest

### Requirement: Unified double-chest highlight geometry
When an opted-in chest is a Double Chest within radius, the client SHALL render a single merged 3D highlight box spanning both halves without a duplicate internal dividing seam.

#### Scenario: Double chest renders one merged highlight
- **WHEN** an opted-in Double Chest is inside the configured radius
- **THEN** the client renders a single combined highlight bounding box enclosing both chest halves

### Requirement: Toggleable highlighting
Players SHALL be able to turn nearby chest highlighting OFF or ON live without restarting the game.

#### Scenario: Highlighting disabled in settings
- **WHEN** the player disables nearby chest highlighting in configuration or via command
- **THEN** no Magic Storage chest highlights are rendered in the world

# Spec Delta: chest-opt-in

## Purpose

Controls which storage containers in the world participate in Magic Storage Quick Stack through an explicit, persistent, client-synced per-chest opt-in toggle.

## ADDED Requirements

### Requirement: Supported container scope in v1
The system SHALL support Regular Chests and Trapped Chests (single and double) through an extensible container-adapter registry and SHALL exclude unsupported container blocks such as barrels, copper chests, shulker boxes, and ender chests in v1.

#### Scenario: Regular or trapped chest is recognized
- **WHEN** a player interacts with a Regular Chest or Trapped Chest
- **THEN** the system recognizes it as a supported Magic Storage container

#### Scenario: Unsupported container is ignored
- **WHEN** a player interacts with a Barrel, Copper Chest, Shulker Box, or Ender Chest
- **THEN** the system does not treat it as a supported Magic Storage container and does not attach Magic Storage controls

### Requirement: Containers default to opt-out
Every newly placed or previously unconfigured supported chest SHALL have Magic Storage Quick Stack disabled by default.

#### Scenario: Newly placed chest is disabled
- **WHEN** a player places a new Regular Chest or Trapped Chest
- **THEN** its Magic Storage opt-in state is disabled (`false`) and Quick Stack ignores it until enabled

### Requirement: Persistent and client-synced opt-in toggle
The system SHALL allow players to toggle a supported chest's opt-in state ON or OFF from its open chest menu, persist that state across world saves and reloads, and synchronize the state to nearby clients.

#### Scenario: Player toggles chest ON
- **WHEN** a player toggles Magic Storage ON while viewing a supported chest within interaction reach
- **THEN** the server persists the enabled state on the chest and synchronizes the updated state to nearby clients

#### Scenario: Player toggles chest OFF
- **WHEN** a player toggles Magic Storage OFF while viewing an enabled supported chest
- **THEN** the server persists the disabled state on the chest and synchronizes the updated state to nearby clients

#### Scenario: Invalid or out-of-reach toggle request is rejected
- **WHEN** the server receives a toggle request for a chest that does not match the player's currently open chest menu or is out of reach
- **THEN** the server rejects the request without modifying chest state

### Requirement: Double chest synchronization
When a supported chest is a Double Chest, the system SHALL keep both connected halves synchronized whenever its opt-in state is queried or toggled.

#### Scenario: Toggling one half updates both halves
- **WHEN** a player opens either half of a Double Chest and toggles Magic Storage ON or OFF
- **THEN** both halves of the Double Chest persist the same opt-in state

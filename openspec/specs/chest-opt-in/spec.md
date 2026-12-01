# chest-opt-in Specification

## Purpose

Controls which storage containers in the world participate in Magic Storage Quick Stack through an explicit, persistent, client-synced per-chest opt-in toggle.

## Requirements

### Requirement: Supported container scope in v1
The system SHALL always support Regular Chests and Trapped Chests (single and double) through the container-adapter registry, SHALL optionally support Copper Chests, Barrels, and Shulker Boxes when their corresponding settings toggle is enabled, and SHALL exclude Ender Chests.

#### Scenario: Regular or trapped chest is recognized
- **WHEN** a player interacts with a Regular Chest or Trapped Chest
- **THEN** the system recognizes it as a supported Magic Storage container regardless of extra container settings

#### Scenario: Unsupported container is ignored
- **WHEN** a player interacts with an Ender Chest, or with a Barrel, Copper Chest, or Shulker Box while its corresponding setting is disabled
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

### Requirement: Copper chest support with double-chest and weathering preservation
When Copper Chests are enabled in settings, the system SHALL recognize all unwaxed and waxed Copper Chest variants (single and double), keep double halves synchronized, and preserve a Copper Chest's opt-in state across weathering or waxing transitions.

#### Scenario: Enabled Copper Chest participates in opt-in and Quick Stack
- **WHEN** Copper Chests are enabled in settings and a player opts in a single or double Copper Chest
- **THEN** the chest shows the Magic Storage toggle, highlights within radius, and receives matching Quick Stack items

#### Scenario: Weathering preserves opt-in state
- **WHEN** an opted-in Copper Chest transitions to another oxidation or waxed state
- **THEN** its Magic Storage opt-in flag remains enabled

### Requirement: Barrel support without lid obstruction
When Barrels are enabled in settings, the system SHALL recognize Barrels as single-block containers that remain eligible for Quick Stack even when solid blocks sit directly above them.

#### Scenario: Surrounded opted-in Barrel receives Quick Stack items
- **WHEN** Barrels are enabled in settings and an opted-in Barrel has a solid block directly above it
- **THEN** Quick Stack deposits matching items into that Barrel

### Requirement: Shulker box support with directional obstruction and anti-nesting
When Shulker Boxes are enabled in settings, the system SHALL recognize all undyed and dyed Shulker Boxes, skip any Shulker Box whose facing lid space is obstructed, and never deposit container-incompatible items such as other Shulker Boxes into a Shulker Box.

#### Scenario: Unobstructed opted-in Shulker Box participates
- **WHEN** Shulker Boxes are enabled in settings and a player opts in an unobstructed Shulker Box from its Shulker Box screen
- **THEN** the Shulker Box highlights within radius and receives matching Quick Stack items

#### Scenario: Obstructed Shulker Box is skipped
- **WHEN** an opted-in Shulker Box has a solid block obstructing its facing direction
- **THEN** Quick Stack skips that Shulker Box without depositing items

#### Scenario: Nested Shulker Boxes are rejected
- **WHEN** a player carries a Shulker Box item matching one or otherwise eligible during Quick Stack near an opted-in Shulker Box
- **THEN** Quick Stack never places a Shulker Box item inside another Shulker Box

### Requirement: Non-destructive container-type disabling
Disabling an extra container type in settings SHALL preserve existing per-block opt-in flags on disk so re-enabling that container type restores previous opt-in state.

#### Scenario: Re-enabling Barrels restores opted-in Barrels
- **WHEN** a player opts in a Barrel, disables Barrels in settings, and later re-enables Barrels
- **THEN** the Barrel is ignored while disabled and immediately resumes Magic Storage participation once re-enabled

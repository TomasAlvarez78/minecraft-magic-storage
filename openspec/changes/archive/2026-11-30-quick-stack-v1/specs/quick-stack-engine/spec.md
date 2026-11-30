# Spec Delta: quick-stack-engine

## Purpose

Defines the server-authoritative Terraria-style Quick Stack rules that transfer matching inventory items into nearby opted-in chests within the configured radius.

## ADDED Requirements

### Requirement: Radius-bounded scanning of opted-in containers
When Quick Stack is triggered, the system SHALL scan only loaded, supported, opted-in, unblocked containers whose distance from the player is less than or equal to the configured radius.

#### Scenario: Opted-in chest within radius participates
- **WHEN** an opted-in, unblocked chest is within the configured radius and contains a matching item
- **THEN** Quick Stack deposits matching inventory items into that chest

#### Scenario: Chest outside radius is ignored
- **WHEN** an opted-in chest is farther from the player than the configured radius
- **THEN** Quick Stack does not deposit any items into that chest

#### Scenario: Blocked chest is skipped
- **WHEN** an opted-in chest has a solid obstruction preventing it from opening
- **THEN** Quick Stack skips that chest without moving items into it

#### Scenario: Double chest is processed once as a unified container
- **WHEN** an opted-in Double Chest is within radius
- **THEN** Quick Stack processes its combined 54-slot inventory once in deterministic distance order

### Requirement: Exact item and component matching
The system SHALL only transfer a player inventory stack into a nearby opted-in chest if that chest already contains at least one stack with the exact same item type and data components, and the destination slot permits placement.

#### Scenario: Matching plain items transfer
- **WHEN** a player carries Cobblestone and a nearby opted-in chest already contains Cobblestone
- **THEN** Quick Stack transfers the player's Cobblestone into that chest

#### Scenario: Different components do not mix
- **WHEN** a player carries a renamed or enchanted sword or a specific potion type and a nearby opted-in chest only contains a plain sword or different potion type
- **THEN** Quick Stack does not transfer the non-matching stack into that chest

#### Scenario: Chest without matching item is not filled
- **WHEN** a nearby opted-in chest is empty or contains only unrelated items
- **THEN** Quick Stack does not deposit the player's items into that chest

### Requirement: Partial-stack fill before empty slots
For each matching opted-in chest, the system SHALL first top off existing partial matching stacks before placing remaining items of that stack into empty slots in the same chest.

#### Scenario: Partial stacks fill before empty slots
- **WHEN** a player has 64 Cobblestone and a nearby opted-in chest has 50 Cobblestone in slot 0 and empty slot 1
- **THEN** Quick Stack adds 14 Cobblestone to slot 0 (making 64) and moves the remaining 50 Cobblestone into empty slot 1

#### Scenario: Closest matching chest receives items first
- **WHEN** two opted-in chests both contain Cobblestone at distances 3 blocks and 8 blocks
- **THEN** Quick Stack fills the closer chest at 3 blocks before transferring any remainder to the chest at 8 blocks

### Requirement: Hotbar, armor, and offhand protection
Quick Stack SHALL never move items from armor or offhand slots, and SHALL exclude hotbar slots (`0..8`) whenever hotbar exclusion is enabled.

#### Scenario: Hotbar is protected by default
- **WHEN** hotbar exclusion is enabled and the player holds matching items in both the hotbar and main inventory
- **THEN** Quick Stack transfers only the main inventory stacks and leaves hotbar, armor, and offhand untouched

#### Scenario: Hotbar participates when exclusion is disabled
- **WHEN** hotbar exclusion is disabled and the player triggers Quick Stack
- **THEN** Quick Stack transfers matching items from both main inventory and hotbar while still leaving armor and offhand untouched

### Requirement: Player feedback on Quick Stack execution
After executing Quick Stack, the system SHALL notify the player of the result and optionally play a feedback sound when at least one item was transferred.

#### Scenario: Items were moved
- **WHEN** Quick Stack moves one or more items into nearby chests
- **THEN** the player sees an action-bar summary of items moved and chests updated and hears a subtle sound if feedback sound is enabled

#### Scenario: No items were moved
- **WHEN** Quick Stack moves zero items
- **THEN** the player sees a concise action-bar message indicating no matching items were stacked

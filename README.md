# Magic Storage (Minecraft 26.3 Fabric)

Terraria-style **Quick Stack to Nearby Chests** for Minecraft Java Edition **26.3** (Fabric), enhanced with explicit **per-container opt-in** controls, **in-world 3D radius highlighting**, configurable extra container support, and live zero-restart configuration.

## Features

- **Per-Container Opt-In (Default OFF):** Supported containers start disabled by default. Toggle **Magic Storage: ON / OFF** directly inside the container's inventory screen. Double chests synchronize both halves automatically.
- **Supported Containers:**
  - **Always enabled:** Regular Chests & Trapped Chests (single and double).
  - **Optional (disabled by default in Settings):**
    - **Copper Chests** — all 8 unwaxed & waxed weathering variants (single and double; preserves opt-in across weathering/waxing).
    - **Barrels** — works even when surrounded by solid blocks.
    - **Shulker Boxes** — all 17 colors, with directional lid-obstruction checks and anti-nesting protection.
  - Disabling an extra container type in Settings preserves per-block saved opt-in flags so re-enabling restores them automatically.
- **Terraria Quick Stack Engine:**
  - Click **Quick Stack** inside your player inventory (tracks Recipe Book open/close shifts) or press `G` (remappable).
  - Scans opted-in, unobstructed containers within the configured radius (default **10 blocks**, configurable `1..32`).
  - Matches items by exact item + data components (preserving enchantments, potions, and custom names).
  - Tops off existing partial stacks first, then fills empty slots in matching containers, closest first.
  - Protects hotbar slots `1–9` by default (toggleable), and always protects armor & offhand.
- **3D Radius Highlighting:** Continuously outlines nearby opted-in containers in 3D while you are in range (merging double chests into one clean box), toggleable and color-customizable live.
- **Live Settings & Commands:** Press `K` (or open via **Mod Menu**) to edit settings without restarting, or use `/magicstorage`:
  - `/magicstorage status`
  - `/magicstorage quickstack`
  - `/magicstorage radius <1..32>`
  - `/magicstorage excludeHotbar <true|false>`
  - `/magicstorage highlight <true|false>`
  - `/magicstorage containers <copper_chests|barrels|shulker_boxes> <true|false>`
  - `/magicstorage reset`

## Development & Verification

Requires **Temurin JDK 25** (pinned in `.sdkmanrc`) and **Node 24 + OpenSpec** for SDD specs (`openspec/`).

```zsh
# Layer 1: Pure-logic JUnit 5 unit tests
./gradlew test

# Layer 2: Headless Minecraft 26.3 Server GameTests + full build
./gradlew build

# Layer 3: Automated Client GameTest + screenshot capture
./gradlew runClientGameTest

# Deploy to Prism Launcher (Fabric 26.3 instance)
./gradlew deployToPrism
```

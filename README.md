# Archaeoia

> A Fabric mod for Minecraft 1.21.4 / 26.2 (Fabric Loader, Java 25) that brings real-world archaeological excavation methods, 3D sub-voxel trenching, and field recording into Minecraft.

---

## Overview

**Archaeoia** is a Minecraft Fabric mod designed to simulate authentic archaeological fieldwork. Players engage with genuine methodologies — from non-invasive geophysical prospection (GPR & Magnetometer) and site demarcation to careful 32x32 sub-voxel stratigraphic excavation — all within a procedurally enriched world.

---

## Core Features

### 1. High-Definition 128x128 Built-In Textures
- **Tools & Equipment**: All tools (Trowel, Shovel, Brush, GPR Scanner, Magnetometer) ship with custom **128x128 HD pixel art textures** with specular metallic highlights, wood grain, illuminated LCD screens, and copper ferrules.
- **Finds & Reconstruction**: High-definition textures for Pottery Sherds, Animal Bones, Bronze Pins, Flint Debitage, Context Sheets, Harris Matrixes, and Kintsugi Reconstructed Vessels.
- **Handheld Item Models**: Tools use `"parent": "minecraft:item/handheld"`, naturally extending the working edge forward when held in hand.

### 2. 32x32 Sub-Voxel Trenching Engine
- **32x32 Heightmap Grid**: Each `ExcavationBlock` contains 1,024 interactive sub-columns (0.03125 block length per sub-cell).
- **Even-Surface Stratigraphic Scraping**: Troweling automatically flattens targeted sub-columns down to a uniform layer depth, producing clean, flat, level archaeological trench floors.
- **Full Double-Sided Mesh Renderer**: Renders smooth top surfaces and connecting side walls without OpenGL back-face culling bugs.

### 3. Stratified 3D Visual Artifact Unearthing
- **Randomized Buried Depths**: Embedded finds are buried at random stratified depth levels inside the block (`findDepth = 2..12`).
- **Progressive Exposure**: 3D artifact models (skulls/ribcages, ceramic vessel sherds, bronze pins, flint flakes) remain hidden under soil layers and **emerge visually in the trench** once you trowel down to their depth.
- **Authentic Material Textures**: 3D artifacts inside trenches render using dedicated block atlas textures (`bone_block_top`, `terracotta`, `raw_copper_block`, `deepslate`).

### 4. Progressive 3D Brushing & Dusting
- **Dusting Particle Effects**: Brushing an excavation block emits dirt block dusting particles (`ParticleTypes.BLOCK`) and plays brushing sound effects.
- **Multi-Stage Unearthing**: Brushing an exposed find gradually removes soil around the object (33%, 66%, 100% revealed) before cleanly extracting the pristine artifact item into your hands.

---

## Excavation Tools & Survey Gear

| Tool | Description |
|---|---|
| **Pointing Trowel** | The primary excavation tool. Scrapes flat, level sub-voxel layers across the trench surface. |
| **Modified Shovel** | Quickly clears larger soil volumes. |
| **Archaeological Brush** | Delicate cleaning tool. Emits dirt dusting particles and unearths exposed 3D finds step-by-step. |
| **GPR Scanner** | Handheld radar unit showing subsurface anomaly reflections on an illuminated green LCD screen. |
| **Magnetometer** | Non-invasive prospection pole detecting magnetic/ferrous anomalies. |
| **Site Poles** | Placed in a 4-corner configuration to bound and convert standard dirt into interactive `ExcavationBlock` variants. |

---

## Artifact Finds & Field Recording

- **Find Types**:
  - `pottery_sherd` (Terracotta ceramic fragment with painted geometric band motifs)
  - `animal_bone` (Weathered bone fragment)
  - `bronze_pin` (Ornamental bronze pin with verdigris patina)
  - `flint_debitage` (Knapped chert stone flake with conchoidal fracture lines)
- **Field Recording**:
  - `context_sheet` (Archaeological context logging clipboard)
  - `harris_matrix` (Stratigraphic matrix relationship diagram)
- **Reconstruction**:
  - `finds_processing_table` (Workbench for processing sherds)
  - `reconstructed_vessel` (Restored ceramic vessel assembled from sherds with gold kintsugi repairs)

---

## Technical Specifications

- **Minecraft Version**: 26.2 (1.21.4)
- **Mod Loader**: Fabric Loader (Java 25)
- **Dependencies**: Fabric API
- **Render Engine**: `BlockEntityRenderer` with custom vertex consumers, normalized sprite UV coordinates, and `RenderTypes.solidMovingBlock()`

---

## Building & Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/MarcoJ03rgensen/Archaeoia.git
   ```
2. Build the mod JAR using Gradle:
   ```bash
   ./gradlew clean build
   ```
3. Copy `build/libs/archaeoia-1.0.0.jar` into your `.minecraft/mods/` directory.

---

## License

All rights reserved. Archaeological methodologies based on standard field practices.

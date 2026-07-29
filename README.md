# Archaeoia

> A Minecraft Java Edition modpack that disseminates real-world archaeological methods through immersive, realistic excavation gameplay.

---

## Overview

**Archaeoia** is a Minecraft Java Edition modpack designed to simulate and teach archaeological fieldwork. Players engage with genuine methodologies — from site survey and geophysical prospection to careful stratigraphic excavation — all within a procedurally enriched world. The modpack is built to work in any standard Minecraft world or custom downloaded map.

### Recommended Texture Pack

Archaeoia is designed to be used alongside the **[Prime Mods texture packs](https://www.primemods.net)**:

- **Minimum:** Free HD (32×) — required for the detail layer system to render correctly
- **Recommended:** Paid 128× — unlocks full visual fidelity of excavation layers, archaeological features, and artifact surfaces

The increased pixel resolution is not cosmetic — it is functional. More pixels per block face allow the excavation system to render partial-block scraping, soil layer differentiation, and surface textures that communicate stratigraphic context to the player. The higher the resolution, the more realistic and meaningful the visual feedback during excavation.

---

## Part 1: The Dig

The Dig is the core system of Archaeoia. It simulates archaeological excavation at the block level, replacing brute-force block breaking with a nuanced, layer-sensitive excavation workflow.

### 1.1 Site Demarcation — The Site Poles

To initiate an excavation, the player places **4 Site Poles** in a square configuration. Once the fourth pole is placed:

- Every block within the bounded area, from the surface down to the **first stone layer** encountered, is converted into **Excavation Block variants**.
- These variants are visually identical to the original blocks but carry internal excavation data: layer depth, embedded features, and find probability.
- The conversion is **contained entirely within the demarcated area**, ensuring no world-wide performance impact. This makes the system compatible with vanilla Minecraft worlds and any custom map.

### 1.2 Excavation Tools

| Tool | Behaviour |
|---|---|
| **Trowel** | The primary excavation instrument. Removes partial surfaces from Excavation Blocks in smooth, curved sweeps — not full-face removal. Only the area directly contacted is affected. Models precise stratigraphic scraping. |
| **Shovel (modified)** | Removes larger volumes but creates irregular **holes** rather than clearing whole blocks. Useful for rapid overburden removal but risks disturbing features beneath. |
| **Brush** *(planned)* | Fine-detail tool for cleaning around fragile finds. Reduces breakage probability on delicate objects. |

Excavation with the Trowel operates on a **sub-block surface system**: a single block face is subdivided into a grid of interactive segments. Each trowel stroke removes one or more contiguous segments, exposing the layer beneath or revealing an embedded archaeological feature.

### 1.3 Site Types

When a site is demarcated, the system **randomly assigns a site type**, which governs the stratigraphic sequence, embedded finds, and feature density within the Excavation Blocks. The three primary categories are:

#### 🏛 Buried Ruins
Structural remains of a built environment. Expect dressed stone, collapsed walls, ceramic assemblages, and post holes. Stratigraphic layers reflect construction, use, and abandonment phases.

#### 🪨 Stone Age Site
Open-air or cave context. Flint knapping debris (debitage), animal bones, charcoal lenses, and postholes. Layers are typically less compressed but more fragile. Bone finds are common and require careful handling.

#### 🥉 Bronze Age Site
Settlement or burial context. Expect bronze objects (pins, blades, fragments), pottery, and occasionally wooden organic remains. Some features require sequential removal — disturbing them out of order may fragment the find.

> Sub-categories (e.g., Iron Age, Neolithic, Roman, underwater context) will be added in future versions.

### 1.4 Archaeological Features and Finds

Excavation Blocks contain embedded **features** and **finds** distributed probabilistically through the stratigraphic column:

- **Features** are structural elements (post holes, hearths, pit fills) that span multiple blocks and must be excavated as a unit.
- **Finds** are discrete objects (pottery sherds, lithics, coins, faunal remains) embedded at specific layer positions.
- **Fragile finds** (e.g., small bones, thin bronze objects) carry a **breakage probability** that increases with aggressive tooling. Using a shovel near flagged fragile finds risks fragmenting them.
- Upon completing the excavation of a feature or find cluster, the player **receives the object(s)** as inventory items — complete if handled carefully, fragmented if not.
- Fragmented objects can potentially be **reconstructed** at a finds processing table (planned feature).

### 1.5 Geophysical Survey Methods

Before committing to a full excavation, players can deploy non-invasive survey instruments to detect sub-surface anomalies:

| Method | In-Game Implementation |
|---|---|
| **Ground-Penetrating Radar (GPR)** | A handheld device the player sweeps across the surface. Returns a visual readout (2D slice render) showing depth and density contrasts — indicates buried features without exposing them. |
| **Magnetometry** | A walking survey tool. Detects ferrous and fired-clay anomalies (hearths, kilns, iron objects). Produces a grayscale plan view of the surveyed area. |
| **Resistivity** *(planned)* | Detects soil moisture contrasts, useful for locating pits and ditches. |

Survey instruments operate on the same bounded area system as the excavation and return **data artefacts** (maps, readout items) that the player can keep, share, or use to plan their trench placement.

---

## Technical Architecture

### Block System
- Excavation Blocks are registered as **block variants** with custom NBT data storing: layer index, feature ID, find ID array, and fragility flag.
- Sub-block surface state is tracked per block using a **16×16 bitmask** (matching the pixel grid of a 16× texture base, scalable with texture pack resolution).
- The bitmask is updated on trowel interaction and drives which texture segments are rendered as "removed".

### World Integration
- Site Poles trigger a **bounded world scan** on placement of the fourth pole. Only blocks within the XZ bounding box and above the first encountered `minecraft:stone` (or stone-equivalent) layer are converted.
- No chunk-wide or world-wide modifications are made. The system is additive and reversible.
- Compatible with: vanilla world generation, superflat, and externally downloaded maps.

### Texture Pack Integration
- The sub-block rendering system requires a minimum of **32× resolution** to display meaningful partial-removal states.
- At **128×**, each block face has sufficient pixels to render fine scraping textures, soil colour gradients, and embedded object silhouettes visible before full exposure.
- Texture atlases for Excavation Block variants are provided in `/resourcepacks/archaeoia-textures/`.

---

## Roadmap

- [x] Core concept and architecture (Part 1: The Dig)
- [x] Site Pole mechanics and bounded conversion system
- [x] Trowel and Shovel sub-block interaction engine
- [x] Stratigraphic layer rendering with texture pack integration
- [x] GPR and Magnetometry survey tools
- [x] Stone Age, Bronze Age, and Buried Ruins site type generation
- [x] Fragility system and find breakage logic
- [x] Finds processing table and object reconstruction
- [x] Additional site type sub-categories (Neolithic Barrow, Roman Villa, Hillfort, Shipwreck)
- [x] Field recording system (context sheets, Harris Matrix integration)
- [x] Multiplayer synchronisation of excavation state

---

## Contributing

Contributions are welcome. Please open an issue before submitting a pull request for new features. For questions about the archaeological methodology underpinning design decisions, open a discussion thread.

---

## License

To be determined. All archaeological content is based on peer-reviewed field methodologies.

# Chrome & Gristle — Mod Design Plan

A cyberpunk/body-horror Minecraft mod built around three connected systems:
1. **Cybernetic Implant Crafting** (core mechanic)
2. **The Biomass Biome** (world content + resource source)
3. **Drone Companion** (crafted ally, ties back into implants/biomass)

All three feed into each other — the biome supplies raw materials, implants are crafted from those materials, and the drone is essentially a "portable implant" you build using the same tech tree.

---

## 1. Cybernetic Implant System (Core Mechanic)

### Concept
Implants are part scrap-metal, part harvested organic matter. They're crafted, surgically installed, and rendered live on the player's body.

### Loop
Harvest → Craft → Install → Render → Effect → Manage Corruption

### Components to build
| Component | Description |
|---|---|
| `SurgeryStationBlock` | Crafting station block where implants are built and installed |
| `ImplantItem` (base class) | Base type for all implants, holds slot type, stats, model reference |
| `PlayerImplantData` (capability) | Tracks which implants a player has installed, per body slot |
| Implant slots | e.g., `EYES`, `ARM_LEFT`, `ARM_RIGHT`, `SPINE`, `TORSO` — prevents stacking infinite implants in one spot |
| Render layer | Custom `RenderLayer`/`GeoRenderer` layer drawn over the player model per installed implant |
| Corruption meter | Hidden stat that rises with each implant installed; high corruption triggers glitch effects, damage ticks, or mutation |

### Example implants (first few to build)
- **Optic Lens** (EYES) — night vision toggle, visible glowing eye overlay
- **Arm Piston** (ARM) — bonus melee damage, visible mechanical forearm
- **Spinal Battery** (SPINE) — powers other implants, visible pulsing vein/wire down the back
- **Subdermal Plating** (TORSO) — damage resistance, visible chrome patches under skin

### Build order
1. Register `ImplantItem` + `SurgeryStationBlock`
2. Implement `PlayerImplantData` capability (attach to player, sync to client)
3. Get **one** implant rendering correctly on the player model (hardest step — validate the pipeline before scaling to more implants)
4. Wire up gameplay effect for that implant
5. Add corruption meter once the core loop is proven

---

## 2. The Biomass Biome

### Concept
A pulsating, organic dimension or biome (your call — see decision box below) that acts as the primary source of "flesh" materials, in contrast to the scrap-metal side of implant crafting. This is where the mod's gore aesthetic gets to be the most visually distinct.

### Decision point: Biome vs. Dimension
- **Biome (in the Overworld)** — simpler to implement, easier to integrate with normal survival progression, good for a first pass.
- **Full Dimension** — bigger scope (custom dimension type, portal, sky, fog), better for isolating the "wrongness" of the place, but significantly more work.

**Recommendation:** start as a biome, promote to a dimension later once the biome content is fleshed out (you can literally reuse the same biome registration inside a custom dimension later).

### World generation content
| Feature | Description |
|---|---|
| Terrain | Fleshy mounds instead of hills, veiny "root" structures connecting terrain features, membrane-like surface blocks |
| Custom blocks | `MuscleBlock` (soft terrain, slows movement slightly), `VeinBlock` (ore-equivalent, harvestable for biomass), `BoneSpireBlock` (vertical generation feature), `PulseSacBlock` (bursts into particles/mobs when broken) |
| Ambient FX | Slow rhythmic pulsing sound loop, subtle screen-tint shader, particle "breathing" effects on terrain |
| Ore-equivalent resource | `Raw Biomass` — harvested from vein blocks, used as the organic ingredient in implant/drone crafting |
| Structures | Organic "hive" structures with loot (implant blueprints, rare biomass, mutated equipment) |
| Hazard | Corruption fog in deeper areas — increases player's corruption meter over time if you don't wear protective implants/gear, tying biome danger directly into the implant system |

### Mobs
- **Parasite Crawler** — small, fast, latches onto players/mobs and can create hybrid "infected" variants of vanilla mobs
- **Bloated Carrier** — slow tanky mob that bursts into biomass + parasites on death
- **Flesh Warden** — biome mini-boss guarding hive structures, drops rare crafting material for top-tier implants

### Build order
1. Register biome + 3–4 custom blocks (terrain first, function later)
2. Add biome-specific world gen features (surface, veins, one structure)
3. Add `Raw Biomass` item as the biome's signature resource
4. Add 1–2 mobs
5. Add the corruption fog hazard once the implant corruption meter already exists (system 1 must be done first)

---

## 3. Drone Companion

### Concept
A player-built flying/crawling drone, assembled from the same scrap + biomass materials as implants. Think of it as an "external implant" — it uses the same tech tree and materials but lives as an entity instead of a body attachment.

### Core features
| Feature | Description |
|---|---|
| Crafting | Built at the Surgery Station (or a dedicated "Drone Bay" block) using scrap + biomass + a core implant-tech item |
| Entity | Custom flying entity, follows player, hovers idle, simple bobbing animation |
| Behavior modes | Follow / Guard / Scout / Mine (toggle via item or command) |
| Combat role | Can zap or shoot weak enemies, or mark them for the player (support role rather than a tank) |
| Utility role | Can auto-collect nearby drops, light up dark areas, or scout ahead and mark points of interest |
| Power tie-in | Optional: drone battery drains over time and must be recharged at the Surgery Station or via a Spinal Battery implant — connects drone upkeep back into system 1 |
| Visual identity | Scrap-metal frame with a visible "biomass core" (glowing organic center) — echoes the mod's fusion theme |

### Build order
1. Register drone entity + basic AI (follow owner, idle hover)
2. Add spawn/despawn via a "Drone Chassis" item (like a totem you place/summon)
3. Add one behavior mode (Follow) fully working before adding others
4. Add one utility function (e.g., auto-pickup) as the first payoff
5. Add combat behavior + power/recharge system last, once the base entity is stable

---

## Suggested Overall Build Order (across all 3 systems)

Because the systems interlock, build in this order so each stage unlocks the next:

1. **Implant system MVP** — one implant, rendering, one effect (no corruption yet)
2. **Biomass biome MVP** — terrain + Raw Biomass resource (no mobs/hazard yet)
3. **Drone MVP** — one entity, follow behavior, craftable from scrap + biomass
4. **Corruption meter** — added to implants, using biome exposure as a contributing factor
5. **Biome hazards + mobs** — now meaningful because corruption exists
6. **Additional implants + drone modes** — expand content once all three core loops function
7. **Structures, boss, endgame implants/drone upgrades** — polish pass

This order means you always have a playable, testable loop at every stage instead of three half-finished systems.

---

## Open questions to decide before coding
- **Mod loader:** Forge or Fabric?
- **Target Minecraft version?**
- **Biome or full dimension** for the Biomass area (recommendation: start biome)
- **Drone rendering:** simple geometric/vanilla-style model first, or custom modeled from the start (e.g., via Blockbench)?

Once you've got answers to these, the natural next step is scaffolding the mod project and building **Implant MVP step 1**: the `ImplantItem` + `SurgeryStationBlock`.

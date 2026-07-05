# One

One is a Fabric mod gallery: a single mod that hosts isolated experiments so a
new gallery entry can be added without depending on the existing ones.

The first entry is **Chrome & Gristle**, a cybernetic/body-horror survival loop:

- install persistent implants at a Surgery Station;
- pay a **fixed corruption cost** for every piece of chrome in your body;
- find the rare Biomass biome and harvest organic resources from the gore;
- loot buried ribcage caches, fight Parasite Crawlers, Bloated Carriers, and
  the Flesh Warden;
- deploy an owned companion drone with Follow, Guard, Scout, and Mine modes.

## Requirements

- Minecraft 26.2
- Java 25
- Fabric Loader 0.19.3 or newer
- Fabric API 0.153.0+26.2 or newer on the Minecraft 26.2 line
- GeckoLib 5.5.3 or newer compatible release
- TerraBlender 26.2.0.0.1 or newer compatible release

## Development

```shell
./gradlew build
./gradlew test
./gradlew runClient
./gradlew runServer
```

The remapped mod jar is written to `build/libs/`.

---

# Chrome & Gristle — Player Guide

## 1. Getting started

Everything begins in the **Biomass** — a rare, meaty Overworld biome of red
muscle terrain, bone remains, glowing pulse sacs, and twitching flesh
tendrils. Crimson spores drift in the air and the ground itself slows you
down slightly. Finding one unlocks the *Chrome & Gristle* advancement tab.

Scattered through the biome are the skeletons of something enormous — rib
cages, half-buried spinal columns, and lone talons clawing out of the meat.
Some hide a **loot chest** where the heart would have been.

What to gather there:

| Resource | Where | Used for |
|---|---|---|
| Raw Biomass | mining Vein Blocks (stone-tier pickaxe) and Pulse Sacs | every implant and drone recipe |
| Bone Spire blocks | bone arches and spires | building, loot |
| Warden Core | dropped by the Flesh Warden | top-tier crafting |
| Loot chests | buried in bone remains (rib cages, spines, talons) | biomass, blueprints, metal, rare goodies |

Watch out: breaking a **Pulse Sac** releases a Parasite Crawler.

### Creatures

- **Parasite Crawler** — small and fast; latches onto you and inflicts a
  lingering *infection* (weakness + hunger pulses) until it wears off.
- **Flesh Husk** — an animal that died infected doesn't stay dead: the
  parasite walks the corpse back out as a shambling, split-open husk.
  Zombie-tier stats; nightmare looks. Protect your livestock.
- **Bloated Carrier** — slow tank; bursts into 2–4 crawlers on death.
- **Flesh Warden** — the biome's mini-boss. 160 HP, hits like a truck, drops
  the Warden Core.

## 2. Implants and the Surgery Station

Craft a **Surgery Station** (recipe uses iron + biomass) and place it down.

- **Install:** hold an implant item and use it on the station — or open the
  body screen and drop it into the matching slot.
- **Body screen:** right-click the station with an **empty hand**. It shows
  one slot per body location (eyes, both arms, torso, spine) with whatever
  is currently grafted in. **Take an implant out of its slot to remove it.**
- The station ignores right-clicks with any other item, so it never swallows
  a stray interaction.
- Standing near a station recharges your Spinal Battery (up to 1000 energy).

| Implant | Slot | Effect | Corruption |
|---|---|---|---|
| Optic Lens | eyes | toggleable night vision (**V** key), 1 energy/s | +15 |
| Arm Piston | left/right arm (stackable) | +2 attack damage each | +20 each |
| Spinal Battery | spine | stores energy for powered implants and the drone | +20 |
| Subdermal Plating | torso | +4 armor, +1 toughness | +25 |

### Corruption is a fixed price

Corruption never accumulates over time — it is exactly the sum of what you
have installed, and removing an implant refunds its share instantly.

| Total | Tier | Effect |
|---|---|---|
| 0–24 | Stable | nothing |
| 25–49 | Glitching | nothing yet — you're fine, probably |
| 50–74 | Sickened | occasional hunger pangs |
| 75–89 | Breaking | periodic weakness pulses |
| 90–100 | Mutated | visible mutation on your skin, glitch-nausea episodes |

There is no corruption meter on the HUD — your body tells you: hunger pangs,
weakness pulses, and finally visible mutation.

Full chrome (all five slots) is exactly 100 — maximum power, mutated flesh.
The trade-off is yours to tune: strip an implant and the tier drops with it.

## 3. The Companion Drone

Craft a **Drone Chassis** and a **Drone Controller** (recipes use iron,
redstone, and biomass — the drone is grown as much as it is built).

- **Deploy:** use the chassis on the ground. The drone binds to you.
- **Modes:** just two you switch by hand — **Follow** and **Guard** (interact
  with the drone, or use the controller in the air). Mining is not a mode you
  pick; it starts automatically when you mark a quarry.

### Drone Controller

| Action | Result |
|---|---|
| Click a block, then a second block | marks a **quarry rectangle** (max 16×16) — the drone starts digging |
| Click a chest (or any container) | assigns it as the drone's **storage** |
| Sneak + click a block | cancel the marking / stop the quarry |
| Click the air | switch Follow / Guard |
| Sneak + click the air | status readout: mode, battery %, cargo |

### Follow

Hovers near you and vacuums up item drops — into your inventory first,
overflow into its own 9-stack cargo hold (sneak-interact to collect).

### Guard

Fully automatic escort: the drone picks out hostile mobs within 12 blocks of
you **on its own** — nothing has to hit you first — and covers you with arrow
fire every 2 seconds. It manages its own firing distance: backs off when a
target closes inside 5 blocks, chases when one drifts past 12, and holds
position in the sweet spot.

### Quarry (mining)

1. Mark two corner blocks with the controller — that rectangle (up to 16×16)
   becomes the dig site.
2. Optionally click a chest to assign it as the drone's storage.
3. The drone digs the whole rectangle **layer by layer down to bedrock**,
   collecting every drop into its cargo hold.
4. When the hold fills up (9 stacks), it flies to the assigned storage,
   empties itself, and returns to the exact spot to keep digging. No storage
   assigned? It pauses and asks for one.
5. When it hits bedrock everywhere, it makes one last delivery and returns
   to Follow.

### Battery & upkeep

- 1000 charge; drains at 1/s following, 2/s guarding, 5/s mining. At zero the
  drone powers down and settles to the ground (**no fall damage — it's a
  machine, not a chicken**). Recharge within 3 blocks of a Surgery Station,
  or passively from your own Spinal Battery implant.
- **Recall:** sneak-interact while holding the controller — cargo is returned
  and the drone folds back into a chassis.
- If the drone is destroyed it drops its chassis (damaged) and cargo.

## 4. Keybinds

| Key | Action |
|---|---|
| `V` | toggle the Optic Lens night vision |

## 5. Advancements

- **Chrome & Gristle** — enter the Biomass biome.
- **Chrome Under Skin** — obtain your first implant.
- **Buzzing Companion** — assemble a Drone Chassis.
- **Heartbreaker** — slay a Flesh Warden.

---

# Module architecture

Core discovers gallery entries through three custom Fabric entrypoints:

- `one:gallery_module`
- `one:gallery_client_module`
- `one:gallery_data_module`

A new entry implements `GalleryModule`, optionally implements the matching
client and data interfaces, and declares those implementation classes in
`fabric.mod.json`. It contributes its items to `GalleryContext.creativeTab()`.
Core never imports a gallery module, and gallery modules do not depend on one
another.

Chrome & Gristle is composed from three feature slices:

```text
chromegristle/
├── implant/   persistent player state, surgery, effects
├── biomass/   biome, worldgen, blocks, infection, creatures
└── drone/     ownership, AI modes, targeting, battery, inventory
```

Client-only renderers and screens live in the client source set. Datagen has a
separate source set. Domain records and rules stay independent of entrypoint
and registry bootstrapping where Minecraft's APIs allow it.

The shared **One** creative inventory tab contains all registered gallery
content.

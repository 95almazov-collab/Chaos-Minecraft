# CHAOS 999

Minecraft Java 1.20.1 / Forge 47.2.0

## New blocks

- **Chaos Block** — decorative glowing purple block.
- **CHAOS 999 Gate** — use (right-click) it to enter the first available CHAOS dimension.

Both blocks are available in the Building Blocks creative tab.

## How to get the blocks

In Creative inventory, open Building Blocks and search for "Chaos".
Or use:

```mcfunction
/give @p chaos999:chaos_block
/give @p chaos999:chaos_gate
```

## How to enter a dimension

1. Place the CHAOS 999 Gate.
2. Right-click it with your main hand.
3. If one of the custom dimensions is loaded by the world datapack, the gate sends you to the first available dimension from `chaos999:dimension_01` to `chaos999:dimension_50`.

The 50 JSON files define dimension data; they are not 50 separate mods. The gate checks whether the dimensions were actually loaded by Minecraft. If the game reports that dimensions are not loaded, the JSON definitions need further validation/registration for that world.

## Events

Every 30 seconds, the mod now starts **two or three different events together** from the current event set:
- Rainbow tornadoes
- Meteor shower
- Rainbow shockwaves

The exact combination is randomized. Events run in the dimension where players are present.

## Install

1. Install Minecraft Java 1.20.1 with Forge 47.2.0.
2. Put the built `.jar` in `.minecraft/mods`.
3. Start the game.

This is an evolving mod. A successful CI build verifies compilation, not every in-game dimension/visual effect; test in a backup world first.

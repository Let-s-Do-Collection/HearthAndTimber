[1.0.7]

**Added**
* Config for thatch weathering and sliding door speed, on Fabric through Mod Menu (now requires Cloth Config) and on NeoForge through the mod list
* Config option to turn off Groutless Rubblestone generation in new chunks
* Config option to turn off all blocks for the woods of other Let's Do mods, together with their recipes and loot

***

[1.0.6]

**Added**
* Reinforced Support Beams: right-clicking a straight Support beam with a Board now lays boards on top while keeping the beam shape
* Railings have a fourth stage without a handrail
* Window Casings now close their inner corners when placed in an L-shape

**Fixed**
* Straight Support beams turning into the L-shaped reinforced Support when right-clicked with a Board
* Board texture on reinforced Supports meeting with mismatched edges when neighboring Supports face opposite directions
* Axe changing the hidden shape of reinforced Supports, so they came back in a different shape once the boards were removed
* Reinforced Support hitbox not matching its model
* Reinforcing a Support not using up a Board. It now costs one Board of the same wood, which is given back when the boards are removed or the Support is broken
* Compat Boards dropping only one Board regardless of how many were stacked
* Sliding Doors not dropping when broken by explosions, commands or pistons, Reinforced Sliding Doors never giving back their Iron Ingot, and Sliding Doors dropping in Creative mode
* Sliding Doors floating when the block below is removed
* Sliding Doors showing a missing texture after being changed to Cherry or Bamboo wood
* Sliding Door animation being choppy and tied to the system clock. It now keeps its position when the world is reloaded
* Sliding Door dust appearing in the wrong place for Stable Doors and for doors facing east or west
* Framework Extension having no name, no loot, not being mineable with an axe and being placeable inside players and mobs
* Window Casing flower pots disappearing when the casing was broken or its bottom removed, and flowers coming back after switching the casing in Creative mode
* Mossy Splitstone Path turning into regular Splitstone
* Compat blocks getting wrong properties or map colors depending on mod load order
* Thatch using up Water Bottles and Wheat in Creative mode and losing the empty bottle when the inventory was full
* Rubble conversion only working with vanilla pickaxes, it now works with any pickaxe
* Arolla Pine Shingle Stairs tag using the wrong namespace
* Compat Shingle Slabs and Stairs being in different block and item tags
* Stonecutting recipes containing an unused count field
* Fabric allowing Minecraft versions other than 1.21.1
* NeoForge using an outdated resource pack format

**Changed**
* Sliding Doors now move like heavy old wooden doors: they start slowly, rumble over the rail joints, hit the stop with a thud and bounce back slightly. Dust trickles from the rail on impact, and Reinforced Sliding Doors rattle with iron
* License is now All Rights Reserved on both platforms
* Farm & Charm is now listed as an optional dependency on NeoForge
* Updated to Foundation 1.1.0
* Foundation is no longer bundled inside the mod. It is now a separate required download that Modrinth and CurseForge install automatically
* The creative tab tooltip now has a colored frame and shows the mod id, like the other Let's Do mods
* Boards no longer reinforce extended Supports or Supports without the brace, they are placed normally instead
* Existing Window Casings update their frame automatically the first time they are loaded. Empty Flower Pots and bottoms toggled with an Axe are not carried over

***

[1.0.5]

**Fixed**
* Swamp Cypress Shingles recipe failing to load due to a misspelled Blooming Nature slab id
* Double Shingle Slabs dropping only one slab
* Pale Oak Board dropping nothing when broken
* Waxed Thatch being unobtainable, Honeycomb now waxes Thatch, Thatch Stairs and Thatch Slabs
* Waxed Thatch names not being translated
* Wheat and Hoe on Thatch Stairs and Slabs turning them into full blocks or doing nothing
* Arolla Pine Beam missing from the logs tag and not being mineable with an axe
* Quicklime not being mineable with a shovel
* Yellow and White Plaster showing red on maps
* Arolla Pine loot tables and recipes checking for BloomingNature instead of AlpineWhispers
* Palm Shingles recipe failing to load due to a wrong Beachparty slab id

**Added**
* VanillaBackport compat: Pale Oak variants are craftable from VanillaBackport Pale Oak
* BloomingNature Cactus wood: Shingles, Stairs, Slabs, Beams, Supports, Pillars, Railings, Boards and Window Casings
* Thatch, Terracotta Shingle and Patchwork Shingle Stairs and Slabs as well as Timber Frame Stairs to the stairs and slabs tags

**Changed**
* Updated to Foundation 1.0.6
* Compat Layer items moved from their own creative tab into a side tab of the Hearth & Timber tab

***

[1.0.4]

**Added**
* AlpineWhispers compat
* Russian translation (thanks to Tefnya)
* Italian translation (thanks to Serenautilus)

**Fixed**
* Arolla Pine Support recipe (thanks to Amakazor)
* Shingles and Trapdoors sharing a recipe (thanks to LettucePie)
* Window Casing flower pots not attaching to the window, instead being placed in the adjacent block
* Dark Cherry Shingles recipe being invalid JSON and failing to load

**Changed**
* Added meaning to the S slab tag (thanks to LettucePie)

***

[1.0.3]

**Fixed** 
* Groutless Rubblestone not spawning on Fabric 

**Changed**
* Removed woodgood compat
* Refactored registry initialization to static class pattern

**Added**
* Dynamic Compat Layer for other Let's Do wood types
* Shingles, Stairs, Slabs, Beams, Supports, Pillars, Railings, Boards and Window Casings for other Let's Do Mods

***

[1.0.2]

**Changed**
* Slightly re-shaded all Timber Blocks

**Fixed**
* Blocks inserted into Timber Frames not being consumed

*** 

[1.0.1]

**Now also available for Fabric!**

**Changed**
* Shingle Block Recipe so it wont clash with the Crafting Table Recipe anymore
* Slightly improved SlidingDoor Animations in a ServerEnvironment
* Changed SlidingDoor opening and closing sound
* Adjusted Acacia Window Texture

**Added**
* A 'reinforced' property to all SupportBlocks – you can toggle it by right-clicking while holding any BoardBlock
* Facing Property to all BoardBlocks

**Fixed**
* Added missing Spruce recipes
* Chiseling behavior of Rubblestone variants now properly keeps the block form (Stairs/Slabs/Walls no longer convert into full blocks)

***

[1.0.0]

**Initial Release**

***

# Grimoria

## Summary

Magic wands, sixteen spells, magic schools, combos, familiars, creatures, ruined towers, a buried library, two bosses, rituals and an arcane altar.

## Description

Grimoria brings magic to your Minecraft world. Mine ether, craft a wand, study spell tomes at the Arcane Altar and imbue the spells you want to carry. Wisps drift through the night, rogue mages guard ruined towers, and when you are ready you can wake the Grimoire Warden.

## Spells

- **Fire Dart:** A burning dart that damages and ignites. It never burns blocks.
- **Frost Nova:** A wave of cold that damages and slows everyone around you.
- **Arcane Leap:** Teleports you where you look, only to safe spots.
- **Remedy:** Heals the ally you look at, or yourself.
- **Gust:** Shoves everything in front of you.
- **Aegis:** A temporary shield of absorption hearts.
- **Chain Lightning:** Lightning that leaps across four foes.
- **Life Drain:** Hurts your target and heals you for half.
- **Roots:** Pins nearby foes to the ground.
- **Feather Step:** Jump high and fall without harm.
- **Magnet:** Pulls items and experience to you.
- **Familiar:** Summons a wisp that fights for you, or heals and hastens your active bonded familiar.
- **Ember Burst:** Detonates embers where you aim and burns everything around.
- **Ice Lance:** A frozen lance that chills its target.
- **Arcane Pulse:** A shockwave that hurts and reveals nearby foes.
- **Hex Mark:** Marks a foe so the next spell that hits it lands harder.

Every spell is learned from its own tome, found in structure chests or crafted. Using a spell raises its mastery up to level 3, which makes it stronger and cheaper.

## Wands and creatures

- **Apprentice Wand:** Holds 2 spells.
- **Adept Wand:** Holds 4 spells.
- **Master Staff:** Holds 6 spells.
- **Archmage Scepter:** Holds 8 spells. You need the Warden's heart to forge it.

Higher tiers cost less mana, recover faster and hit harder.

- **Wisp:** A harmless light adrift at night. It drops essence you will want.
- **Rogue Mage:** Strikes from afar with bolts and frost. Break line of sight, then close in.
- **Grimoire Warden:** The boss. Use an Arcane Seal on an altar in the open to wake it.

## Schools and combos

Craft an emblem and right-click it to pick a school. Using another emblem switches school.

- **Fire:** More power and cheaper fire spells.
- **Frost:** More power, cheaper and faster frost spells.
- **Arcane:** Cheaper, longer-range arcane spells and faster mana regeneration.

Combine spells on the same foe for bonus damage: Conduction, Fusion, Shatter, Thermal Shock and Arcane Detonation. Every number is in `config/grimoria.json`.

## Rituals and cores

Place four Arcane Pedestals two blocks from the altar, lay an offering on each and touch the altar with your wand.

- **Sky Ritual:** Calls the rain, or clears it.
- **Dawn Ritual:** Skips the night.
- **Calling Ritual:** Draws wisps to the altar.
- **Harvest Ritual:** Grows the crops around you.
- **Weaving Ritual:** Upgrades a piece of your mage robes.

Wand cores change how a wand plays. Swap them at the altar whenever you like.

- **Ember Core:** More power, higher mana cost.
- **Crystal Core:** Cheaper spells, a little weaker.
- **Wind Core:** Longer range and wider areas, slower to recover.
- **Time Core:** Faster cooldowns, higher mana cost.

## Buried library

Deep underground lies a buried library, marked by a small sign on the surface. A shaft with a staircase leads down to a hall guarded by Ink Golems and Wandering Tomes, and four chests hold tomes and relics. At its heart sleeps the Archivist.

- **The Archivist:** Wakes when you come close. His elemental Aegis rotates between fire, frost and arcane; spells of another school and non-spell damage deal only 20%. Three phases, with Censorship that silences your selected spell.
- **Relics:** Held in the off hand. Archivist's Quill (faster casting), Lens of Truth (shows frozen and marked enemies), Silver Bookmark (combos refund mana) and Bottomless Inkwell (faster mana regeneration).

## Familiars

Bond a Wisp, Tome or small Golem through a ritual at the Arcane Altar. You can bond all three, with one active at a time. The Wisp attacks foes, the Tome boosts mana regeneration, and the Golem defends you. Wandering Tomes and Ink Golems drop the Living Page and Living Ink needed for the Tome and Golem rituals.

Press H to summon or dismiss your familiar. Sneak and press H to switch between bonded familiars. They earn points while fighting beside you, reach level 2 at 40 points and level 3 at 150, and return 60 seconds after falling. Progress survives death and logout. The HUD shows the active familiar, its level and its return timer. The Grimoire has a new chapter for them.

## Features

- **Illustrated Grimoire:** An in-game guide book with recipes, spells and creatures. You get it the first time you join.
- **Ruined towers:** Each one holds an altar, a chest of tomes and a mana obelisk.
- **Mage robes:** More maximum mana and faster regeneration. The full set makes spells cheaper.
- **Alchemy:** Grow moonbloom and brew mana elixirs.
- **Building blocks:** Arcane bricks, ether lamp, ether block and mana obelisk.
- **Safe for your builds:** No spell breaks blocks or leaves permanent fire, and damage to players is off by default.
- **Configurable:** Tune mana, tome loot, every spell, ritual, core and familiar in `config/grimoria.json`, then apply it with `/grimoria reload`.
- **Languages:** English and Spanish.

## Installation

1. Download the file for your Minecraft version and loader (Fabric, NeoForge or Forge) from the Files tab.
2. On Fabric, also install Fabric API.
3. Drop the jar into the mods folder of your game and of your server. Grimoria must be installed on both.

Available for 26.4, 26.3, 26.1.2, 1.21.11 and 1.21.1 on Fabric, Forge and NeoForge, and for 1.20.1, 1.18.2 and 1.16.5 on Fabric and Forge.

## Community

Questions, bug reports and ideas are welcome in the SSF Studio Discord: https://discord.gg/CNpTU9Nbgm

## Contribute

Grimoria is free. If you enjoy it and want to help me keep adding spells, supporting more Minecraft versions and improving the art, you can [support me on Ko-fi](https://ko-fi.com/santofimio).

Sharing the mod, reporting bugs and suggesting spells on Discord helps just as much.

## Español

Grimoria trae magia a tu mundo: dieciséis hechizos, tres escuelas de magia, combos, cuatro varitas, un altar arcano, rituales, tres familiares, cuatro núcleos de varita, un grimorio ilustrado, criaturas, torres en ruinas, una biblioteca enterrada, cuatro reliquias y dos jefes. El mod se ve en español si tu juego está en español.

## Version 1.5.0 changelog

- Bond a Wisp, Tome or small Golem with three new rituals and the Binding Seal, Living Page and Living Ink.
- Summon, dismiss or switch familiars with H. They level up, return after falling and appear in the HUD and a new Grimoire chapter.
- Two advancements, `/grimoria familiar` and a `familiars` config section.
- Fixed the eyes and glowing details of the Wandering Tome, Ink Golem and Archivist looking dull on Minecraft 1.21.11, 26.1.2, 26.3 and 26.4.
- Fixed loot from the library and its creatures ignoring its amounts and drop chances on Minecraft 26.3 and 26.4.
- Fixed both open Grimoire pages showing the same creature on Forge for Minecraft 1.21.11, 26.1.2, 26.3 and 26.4.
- Fixed HUD shading for unselected, unaffordable and cooling spells and the resting familiar with ImmediatelyFast on Minecraft 1.21.1.

---

- Vincula un fuego fatuo, un tomo o un gólem pequeño con tres rituales nuevos y el Sello de vínculo, la Página viva y la Tinta viva.
- Llama, guarda o cambia de familiar con H. Suben de nivel, vuelven tras caer y aparecen en el HUD y en un capítulo nuevo del Grimorio.
- Dos logros, `/grimoria familiar` y sección `familiars` en la configuración.
- Corregidos los ojos y detalles brillantes del Tomo errante, el Gólem de tinta y el Archivista, que se veían apagados en Minecraft 1.21.11, 26.1.2, 26.3 y 26.4.
- Corregido el botín de la biblioteca y sus criaturas, que ignoraba cantidades y probabilidades en Minecraft 26.3 y 26.4.
- Corregidas las dos páginas abiertas del Grimorio, que mostraban la misma criatura en Forge para Minecraft 1.21.11, 26.1.2, 26.3 y 26.4.
- Corregido el sombreado del HUD en hechizos sin elegir, sin maná o enfriándose y en el familiar en reposo, con ImmediatelyFast en Minecraft 1.21.1.

## Version 1.4.3 changelog

- Fixed Grimoria creatures appearing nearly invisible with Sodium on Minecraft 1.21.11 and 26.x.
- Fixed the game not starting with Grimoria on Fabric for Minecraft 26.4.1.

---

- Corregida la invisibilidad de las criaturas de Grimoria con Sodium en Minecraft 1.21.11 y 26.x.
- Corregido el error que impedía iniciar el juego con Grimoria en Fabric para Minecraft 26.4.1.

## Version 1.4.2 changelog

- New icons for the four relics: Archivist's Quill, Lens of Truth, Silver Bookmark and Bottomless Inkwell.

---

- Iconos nuevos para las cuatro reliquias: Pluma del archivista, Lente de la verdad, Marcapáginas de plata y Tintero sin fondo.

## Version 1.4.1 changelog

- New models and textures for the Wandering Tome, the Ink Golem and the Archivist.
- New spawn eggs for the three creatures from 1.21.11. On older versions, the Archivist's egg has new colours to match its robe.
- The Wandering Tome now fits its page in the Grimoire.
- Fixed the Archivist's boss bar not showing when it wakes up.
- The project now belongs to SSF Studio, with updated author and links.

---

- Modelos y texturas nuevos para el Tomo errante, el Gólem de tinta y el Archivista.
- Huevos de aparición nuevos para las tres criaturas desde 1.21.11. En versiones anteriores, el del Archivista cambia de color para combinar con su túnica.
- El Tomo errante ya cabe en su página del Grimorio.
- Corregida la barra del Archivista, que no aparecía al despertarlo.
- El proyecto pasa a SSF Studio, con autor y enlaces actualizados.

## Version 1.4.0 changelog

- Buried library: an underground structure with a hall, shaft and four chests.
- Wandering Tome and Ink Golem creatures, with spawn eggs.
- The Archivist, a second boss with an elemental Aegis, Censorship and three phases.
- Four relics: Archivist's Quill, Lens of Truth, Silver Bookmark and Bottomless Inkwell.
- New Grimoire pages, two advancements and `relics`, `library` and `archivist` config sections.
- Spawn eggs shaped like their mob from 1.21.11.

---

- Biblioteca enterrada: estructura subterránea con sala, pozo y cuatro cofres.
- Criaturas Tomo errante y Gólem de tinta, con huevos de aparición.
- El Archivista, segundo jefe con Égida elemental, Censura y tres fases.
- Cuatro reliquias: Pluma del archivista, Lente de la verdad, Marcapáginas de plata y Tintero sin fondo.
- Páginas nuevas en el Grimorio, dos logros y secciones `relics`, `library` y `archivist` en la configuración.
- Huevos de aparición con la forma de cada mob desde 1.21.11.

## Version 1.3.0 changelog

- Magic schools: Fire, Frost and Arcane, chosen with an emblem.
- Four new spells: Ember Burst, Ice Lance, Arcane Pulse and Hex Mark.
- Five spell combos: Conduction, Fusion, Shatter, Thermal Shock and Arcane Detonation.
- New `/grimoria school` command and new `schools` and `combos` config sections.
- Spell icons are now 32x32, with new art.
- Support for Minecraft 26.4.

---

- Escuelas de magia: fuego, escarcha y arcano, elegidas con un emblema.
- Cuatro hechizos nuevos: Estallido de brasas, Lanza de hielo, Pulso arcano y Marca arcana.
- Cinco combos: Conducción, Fusión, Astillado, Choque térmico y Detonación arcana.
- Comando `/grimoria school` y secciones `schools` y `combos` en la configuración.
- Iconos de hechizo a 32x32, con arte nuevo.
- Compatibilidad con Minecraft 26.4.

## Version 1.2.0 changelog

- Arcane Pedestal and five rituals: Sky, Dawn, Calling, Harvest and Weaving.
- Four wand cores: Ember, Crystal, Wind and Time.
- Woven mage robes.
- New core slot on the altar screen, new Grimoire pages and two advancements.
- New `rituals`, `cores` and `robes` config sections.

---

- Pedestal arcano y cinco rituales: del cielo, del alba, de llamada, de cosecha y de urdimbre.
- Cuatro núcleos de varita: brasa, cristal, viento y tiempo.
- Túnica urdida.
- Ranura de núcleo en el altar, páginas nuevas en el Grimorio y dos logros.
- Secciones `rituals`, `cores` y `robes` en la configuración.

# Compatibility
The tested development runtime resolved Minecraft 26.1.2, Loader 0.20.1, Fabric API 0.155.5+26.1.2 and Java 25. The repo contained no modpack manifest. The default Minecraft mods and Prism instances directories were absent.

All optional targets in GAME-DESIGN section 24 remain unverified. No Xaero markers, shader hooks or Mod Menu integration are included. Move or hide the HUD manually if another overlay conflicts. Existing vanilla villagers retain their emerald offers. Temporary resident bodies expose local information instead of vanilla offers. Everworld transactions use a separate stock and treasury. InfiniteTrading interactions have not been tested.

## Alpha 3 checks
No instance.cfg was found under /home/arthur or /mnt/games. The ordinary and Flatpak Prism locations and ~/.minecraft were unavailable. No installed Next Vanilla mod list, versions or launcher copy could be evaluated. Use an exported copy containing instance.cfg, mmc-pack.json and the mods directory without credentials or saves. Create a fresh test world and check mod loading, villager interactions, overlays, key conflicts, terrain, claims and server reconnects.

The [Xaero changelog](https://chocolateminecraft.com/update.php?mod_id=0) and [Minimap listing](https://modrinth.com/project/1bokaNcj) describe waypoint functionality. No supported public settlement overlay contract was verified for this target. Keep the Journal coordinates as the fallback. Do not modify private waypoint files.

## Standalone verification
Use a fresh project copy with an empty run directory and Java 25. Run `./gradlew runServer` once. The owner must personally review the [Minecraft EULA](https://aka.ms/MinecraftEULA) and, only if accepting it, change `eula=false` to `eula=true` in that copy's `run/eula.txt`. Then rerun `./gradlew runServer` and connect with matching client mods. Verify two players, stop cleanly, restart and compare project stages, cargo, deed, balances and identity. Keep the owner's decision out of source control. The Fabric GameTest server and integrated client do not demonstrate standalone startup. The client test working directory is disposable and should not be used to store acceptance.

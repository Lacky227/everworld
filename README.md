# Everworld
*The world lives beyond you.*

Experimental Fabric mod for Minecraft 26.1.2. Named villagers work near settlement centers, plan and build municipal projects, accept founder workshop commissions and travel with shipments. The Journal reports local activity. See the [requirements matrix](docs/IMPLEMENTATION-MATRIX.md). Much of the [approved design](docs/GAME-DESIGN.md) remains open. See [status](docs/IMPLEMENTATION-STATUS.md) before using a world you care about.

## Build and install
Use JDK 25 with JAVA_HOME set. Run `./gradlew clean build` in the repository. The wrapper pins Gradle 9.7.1. The first build needs internet access for Minecraft, Loom 1.18.4, Fabric and test dependencies. Minecraft uses its published names directly. No mappings dependency is needed.

Install Fabric Loader 0.20.1 on Minecraft 26.1.2. Copy Fabric API 0.155.5+26.1.2 and `build/libs/everworld-0.1.0-alpha.3.jar` into mods on both sides. Start with a disposable world. Wait one second after joining, then press J.

[Controls](docs/USER-GUIDE.md) · [Tests](docs/TESTING.md) · [Report](docs/FINAL-REPORT.md)

Build references include the [Fabric example for 26.1.2](https://github.com/FabricMC/fabric-example-mod/tree/26.1.2), [Fabric Maven](https://maven.fabricmc.net/net/fabricmc/fabric-loom/) and [Fabric automated testing guide](https://docs.fabricmc.net/26.1.2/develop/automatic-testing).

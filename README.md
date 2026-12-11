# OpenCraft

OpenCraft is an original, open-source voxel sandbox project written in Java. The desktop prototype shows one 16 × 16 × 16 chunk from above, with a three-slot hotbar for editing the surface. Edits last until you generate another chunk or close the preview.

## Build and run

Use JDK 17 or later and Maven 3.9 or later.

```sh
mvn verify
java -jar target/opencraft-0.1.0-SNAPSHOT.jar --preview
```

Use **1–3** or click a hotbar slot to select a material. Left-click a column to add a block and right-click to remove its top block. Press **T** to switch between textures and flat colors, or **N** to generate a new random seed. The current seed is shown at the top.

## Check terrain without textures

Every launch without a seed picks a random one. Pass the displayed seed to reproduce the original terrain.

```sh
# Desktop preview with flat colors and a specific seed
java -jar target/opencraft-0.1.0-SNAPSHOT.jar --preview --flat 42

# Terminal heightmap with a random seed, no desktop required
java -jar target/opencraft-0.1.0-SNAPSHOT.jar

# Reproduce a terminal heightmap
java -jar target/opencraft-0.1.0-SNAPSHOT.jar 42
```

The terminal heightmap prints one row per Z coordinate and one digit per X coordinate. Each hexadecimal digit gives the Y coordinate of the highest solid block.

## Project layout

| Path | Purpose |
| --- | --- |
| `src/main/java/org/opencraft/OpenCraft.java` | Entry point and terminal heightmap |
| `src/main/java/org/opencraft/block/` | Block materials |
| `src/main/java/org/opencraft/world/` | Chunk storage and seeded terrain generation |
| `src/main/java/org/opencraft/client/` | Desktop terrain preview and hotbar |
| `src/main/resources/textures/` | Original 16 × 16 block textures |
| `.github/workflows/build.yml` | Build and launch check on GitHub Actions |

Open an issue to discuss a change or submit a pull request. Run `mvn verify` before submitting.

## License

OpenCraft is released under the MIT License. See [LICENSE](LICENSE).

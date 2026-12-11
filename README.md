# OpenCraft

OpenCraft is an original, open-source voxel sandbox written in Java. Explore a seeded 3D world on foot, jump up hills, and place or remove blocks. Moss covers the hills, and trees grow with bark, cut wood, and leaf textures.

## Build and run

Use JDK 17 or later and Maven 3.9 or later.

```sh
mvn verify
java -jar target/opencraft-0.1.0-SNAPSHOT.jar --preview
```

Click the world or press **Enter** to start exploring.

| Control | Action |
| --- | --- |
| Mouse or arrow keys | Look around |
| W / A / S / D | Move forward, left, backward, or right |
| Space | Jump |
| Left click | Place the selected block against the face under the crosshair |
| Right click | Remove the block under the crosshair |
| 1–5 or mouse wheel | Select moss, soil, stone, log, or leaves |
| Esc | Release the mouse and pause. You can click hotbar slots while paused |
| T | Toggle textures and flat colors |
| N | Start a new world with a random seed and clear the current edits |

Terrain generates in 16 × 16 chunks as you travel in any horizontal direction. The world is 16 blocks high. Distant chunks unload, and revisiting a location restores its terrain, trees, and your edits. Edits last until you change seeds or close the game.

## Seeds and terminal heightmaps

Every launch without a seed picks a random one. Pass the displayed seed to reproduce the original terrain.

```sh
# Desktop world with flat colors and a specific seed
java -jar target/opencraft-0.1.0-SNAPSHOT.jar --preview --flat 42

# Terminal heightmap with a random seed, no desktop required
java -jar target/opencraft-0.1.0-SNAPSHOT.jar

# Reproduce a terminal heightmap
java -jar target/opencraft-0.1.0-SNAPSHOT.jar 42
```

The terminal prints the chunk at the origin, one row per Z coordinate and one digit per X coordinate. Each hexadecimal digit gives the Y coordinate of the highest solid block, including tree canopies.

## Project layout

| Path | Purpose |
| --- | --- |
| `src/main/java/org/opencraft/OpenCraft.java` | Entry point and terminal heightmap |
| `src/main/java/org/opencraft/block/` | Block materials |
| `src/main/java/org/opencraft/world/` | Chunk storage, seeded terrain, trees, and edits |
| `src/main/java/org/opencraft/client/` | Desktop renderer, first-person controls, and hotbar |
| `src/main/resources/textures/` | Original 16 × 16 block textures |
| `.github/workflows/build.yml` | Build and launch check on GitHub Actions |

Open an issue to discuss a change or submit a pull request. Run `mvn verify` before submitting.

## License

OpenCraft is released under the MIT License. See [LICENSE](LICENSE).

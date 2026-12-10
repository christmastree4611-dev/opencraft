# OpenCraft

OpenCraft is an original, open-source voxel sandbox project written in Java. This starter generates one 16 × 16 × 16 terrain chunk and prints its surface heights in the terminal. Rendering, player controls, and world persistence are future work.

## Build and run

Use JDK 17 or later and Maven 3.9 or later.

```sh
mvn verify
java -jar target/opencraft-0.1.0-SNAPSHOT.jar 42
```

The seed is optional and defaults to `42`. The preview prints one row per Z coordinate and one digit per X coordinate. Each digit is the Y coordinate of the highest solid block.

## Project layout

| Path | Purpose |
| --- | --- |
| `src/main/java/org/opencraft/OpenCraft.java` | Command-line entry point and terrain preview |
| `src/main/java/org/opencraft/block/` | Block materials |
| `src/main/java/org/opencraft/world/` | Chunk storage and seeded terrain generation |
| `src/main/resources/` | Bundled assets and configuration as the project grows |
| `.github/workflows/build.yml` | Build and launch check on GitHub Actions |

Open an issue to discuss a change or submit a pull request. Run `mvn verify` before submitting.

## License

OpenCraft is released under the MIT License. See [LICENSE](LICENSE).

# Gazyava Visuals

Client-side visual settings mod for **Minecraft Java 1.21.11 + Fabric**.

## Current prototype

- Custom dark GUI with purple accent styling.
- Categories: Interface, Visuals, Helper and Other.
- Toggle cards arranged in two columns.
- Open the menu with **Right Shift**.
- Fabric client-only mod metadata and Gradle build.
- GitHub Actions workflow builds the mod JAR.

> This is the first UI foundation. The visible switches currently change their in-menu state; individual HUD/visual modules and persistent configuration are planned next.

## Build

Requires JDK 21 and Gradle 9.2.1:

```bash
gradle build
```

The installable remapped JAR is generated in `build/libs/` (use the JAR without `-sources`).

## Target

- Minecraft: 1.21.11
- Loader: Fabric
- Fabric API: 0.141.1+1.21.11
- Java: 21

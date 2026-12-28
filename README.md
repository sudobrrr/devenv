# Frieren Staff Elytra (devenv)

A client-side Fabric mod for Minecraft: Java Edition that replaces the elytra with a Frieren-style staff.

- **Gliding (including firework boosts):** the vanilla wings are hidden and the player rides the staff through the air in a sitting pose.
- **Grounded:** the wings stay hidden and the staff is held upright in an empty hand (main hand, or off hand if the main hand is occupied).
- Works on any server or single-player world with other players who also have the mod installed.
- Purely visual and client-side: no new items, blocks, or server-side changes.

## Requirements

- Minecraft: `26.4.1`
- Fabric Loader: `0.20.1` or newer
- Fabric API: `0.170.1+26.4.1` (or compatible `26.4.1` build)
- Java: `25`

## Building

```powershell
.\gradlew.bat build
```

The mod jar is written to `build\libs\devenv-1.0.0.jar`.

Other useful Gradle tasks:

```powershell
.\gradlew.bat runClient   # launches the development client
.\gradlew.bat genSources  # decompiles Minecraft sources for the IDE
.\gradlew.bat vscode      # regenerates VS Code launch targets
```

## Installing

1. Install Fabric Loader for Minecraft `26.4.1`.
2. Put [Fabric API](https://modrinth.com/mod/fabric-api) for `26.4.1` and `devenv-1.0.0.jar` into your Minecraft `mods` folder.
3. Launch the Fabric `26.4.1` profile and equip an elytra.

## How it works

- `WingsLayerMixin` hides the vanilla elytra wings whenever a player wears a glider.
- `StaffLayer` renders the custom staff model: under the player while gliding, or in the hand while grounded.
- `AvatarRendererMixin` and `PlayerModelMixin` replace the vanilla prone flight rotation with an upright riding pose.
- `StaffModel` defines the staff (crimson shaft, gold pommel and collar, gold crescent cradling a red orb, finial, cloth wrap and ribbons).

## Notes

- The staff model and texture are simple blocky placeholders meant to be iterated on.
- First-person view still shows the vanilla empty hand; the staff is rendered in third person (F5).
- If both hands are holding items while grounded, the staff is not shown until a hand is free.

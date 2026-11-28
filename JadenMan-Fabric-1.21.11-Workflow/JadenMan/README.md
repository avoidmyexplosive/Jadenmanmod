# Jaden Man — Fabric 1.21.11

Client-side glide helper mod starter for Minecraft Fabric.

## Features
- Toggle the glide helper with **R** (default; change it in Minecraft Controls).
- `/jadenman enable`, `/jadenman disable`, `/jadenman toggle`, `/jadenman status`
- Saves enabled/disabled state in `.minecraft/config/jadenman.json`.
- GitHub Actions builds the mod on every push, pull request, or manual workflow run.

## Glide behavior
Hold **Jump** while airborne to maintain a gentle forward glide. This is client-side movement,
not a server-authoritative ability. Multiplayer servers may reject or correct the movement,
and server rules/anti-cheat apply. It is not guaranteed to work on every server.

## Build locally
Use Java 21 and Gradle:
```bash
gradle build
```
The mod JAR will be in `build/libs/`.

## Build with GitHub Workflows
1. Create a GitHub repository and upload/push the contents of this folder.
2. Open the repository's **Actions** tab.
3. Select **Build Jaden Man** from the workflow list.
4. For automatic builds, push a commit; GitHub runs the workflow.
5. Open a completed workflow run, scroll to **Artifacts**, and download `jadenman-fabric-1.21.11`.
6. Extract the artifact ZIP; copy the `.jar` into your Minecraft `mods` folder.

GitHub Actions runs on GitHub's hosted runner; it does not use your local Codespace hours for the build.

## Note
This starter does not render a back-mounted trident or implement a trident-specific ability.

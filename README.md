# AZ Morph

A Fabric mod for Minecraft (Java Edition 26.4) that lets you customize **your own** player model and skin.
Client-side only. Made by Azrael.

## Features

- Press **M** to open the **Morph** screen, with a live, slowly rotating preview of your player.
- **Body** tab: sliders for overall scale, head size, arm length, arm size, leg length and body width,
  plus an arm style switch (Auto from skin / Classic / Slim) and a "Reset body" button.
  Your feet stay on the ground when you change leg length.
- **Parts** tab: cute cosmetic parts made from simple blocks: **cat ears**, a **tail** and **wings**.
  Each one has an on/off toggle, Red/Green/Blue color sliders and quick color buttons. The tail sways and the wings flap gently.
- **Skin & Presets** tab:
  - **Load skin...** lists the 64x64 PNG files in `.minecraft/config/azmorph/skins/` and applies the one you pick as your local skin.
  - **Open skins folder** opens that folder (it is created on first run).
  - **Reset to default** goes back to your normal skin.
  - Save, load and delete named **presets**. Starter presets: Classic, Kitty, Little Angel, Tall & Slim.
- Everything is saved in `.minecraft/config/azmorph.json`.

## Good to know

- Changes are **only visible on your own screen**. Version 1.0.0 does not sync anything, so other players
  (with or without the mod) see your normal look.
- Works in singleplayer and on servers, because it never sends anything to the server.
- Skins must be 64x64 PNG files. Old 64x32 skins are not supported.

## Install

1. Install the **Fabric Loader** for Minecraft **26.4** (https://fabricmc.net/use/installer/).
2. Download **Fabric API** for 26.4 and put it in `.minecraft/mods`.
3. Put `azmorph-1.0.0.jar` in `.minecraft/mods`.
4. Start Minecraft with the Fabric profile, join a world, and press **M**.

You can change the key in Options > Controls > Key Binds > AZ Morph.

## Build from source

Needs Java 25 (for example Eclipse Temurin 25).

```
./gradlew build
```

The jar ends up in `build/libs/`.

Versions used: Minecraft 26.4, Fabric Loader 0.20.1, Fabric API 0.169.3+26.4, Loom 1.19, Gradle 9.8.2.

## License

MIT. See `LICENSE`. This project contains no Mojang code or assets; it is not affiliated with Mojang or Microsoft.

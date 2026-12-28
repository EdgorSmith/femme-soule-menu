![Femme Soule Menu](docs/banner.png)

[![Build](https://github.com/EdgorSmith/femme-soule-menu/actions/workflows/build.yml/badge.svg)](https://github.com/EdgorSmith/femme-soule-menu/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/EdgorSmith/femme-soule-menu?color=ce7a90)](https://github.com/EdgorSmith/femme-soule-menu/releases/latest)
![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-58b8a8)
![Fabric](https://img.shields.io/badge/loader-Fabric-dbb69b)
[![License: MIT](https://img.shields.io/badge/code-MIT-a070e0)](LICENSE)

[Русская версия](README.ru.md)

Client-side Fabric mod that moves Femme Soule from *Drunken Goddess Reflux* into the Minecraft main menu. She replaces the panorama, reacts to the button under your cursor and stays in the background of the other menu screens.

## What it does

- Animated character with a pose for each button: a toast for Singleplayer, a bow for Quit, a laugh for Mods, and so on
- The scene follows the mouse and changes its accent color together with the pose
- Buttons, sliders, text fields, lists and scrollbars are redrawn to match
- She slides along the button on the server connection screen
- If the textures fail to load, the vanilla panorama comes back

The strength of the motion follows the vanilla *Panorama Scroll Speed* option. At zero only the poses themselves are animated.

## Screenshots

| Singleplayer | Multiplayer |
|:---:|:---:|
| ![Singleplayer](docs/screenshots/singleplayer.jpg) | ![Multiplayer](docs/screenshots/multiplayer.jpg) |
| **Options** | **Quit Game** |
| ![Options](docs/screenshots/options.jpg) | ![Quit Game](docs/screenshots/quit.jpg) |

## Requirements

| | |
|---|---|
| Minecraft | 26.3 |
| Fabric Loader | 0.20.1 or newer |
| Java | 25 or newer |

Fabric API is not needed. Mod Menu is optional.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 26.3
2. Download `femme-soule-menu-1.6.1-mc26.3.jar` from the [latest release](https://github.com/EdgorSmith/femme-soule-menu/releases/latest)
3. Put it in the `mods` folder and start the game

## Building

You need JDK 25.

```sh
./gradlew build
```

The jar ends up in `build/libs`.

## Changing the animation

Clips live in [`clips.json`](src/main/resources/assets/femme_soule_menu/clips.json). `frames` holds the position and size of every picture, `clips` lists which frames to show and for how long, at 24 ticks per second. The button to clip mapping is the `MOODS` table in [`TitleScene`](src/main/java/dev/femmesoule/menu/TitleScene.java).

Both the clips and the textures can be overridden from a resource pack.

## Credits

- Mod: woifandspice
- Character, *Drunken Goddess Reflux*: Alliance Arts Inc.
- Art and animation: odyk

## License

The code is under the [MIT license](LICENSE). It does not cover the character or the art: all rights to them belong to Alliance Arts Inc. and odyk. Details are in [ASSETS.md](ASSETS.md).

![Femme Soule Menu](docs/banner.png)

[![Build](https://github.com/EdgorSmith/femme-soule-menu/actions/workflows/build.yml/badge.svg)](https://github.com/EdgorSmith/femme-soule-menu/actions/workflows/build.yml)
[![Release](https://img.shields.io/github/v/release/EdgorSmith/femme-soule-menu?color=ce7a90)](https://github.com/EdgorSmith/femme-soule-menu/releases/latest)
![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-58b8a8)
![Fabric](https://img.shields.io/badge/loader-Fabric-dbb69b)
[![License: MIT](https://img.shields.io/badge/code-MIT-a070e0)](LICENSE)

[English version](README.md)

Клиентский мод для Fabric: Фем Соул из *Drunken Goddess Reflux* переезжает в главное меню Minecraft. Она стоит вместо панорамы, реагирует на кнопку под курсором и остаётся на фоне в других экранах меню.

## Что умеет

- Своя поза для каждой кнопки: тост на одиночной игре, поклон на выходе, смех на списке модов и так далее
- Сцена следит за мышью и меняет цвет подсветки вместе с позой
- Кнопки, ползунки, поля ввода, списки и полосы прокрутки перерисованы в том же стиле
- На экране подключения к серверу она катится по кнопке
- Если текстуры не загрузились, возвращается обычная панорама

Сила движения зависит от ванильной настройки скорости панорамы. На нуле остаётся только анимация самих поз.

## Скриншоты

| Одиночная игра | Сетевая игра |
|:---:|:---:|
| ![Одиночная игра](docs/screenshots/singleplayer.jpg) | ![Сетевая игра](docs/screenshots/multiplayer.jpg) |
| **Настройки** | **Выход** |
| ![Настройки](docs/screenshots/options.jpg) | ![Выход](docs/screenshots/quit.jpg) |

## Что нужно

| | |
|---|---|
| Minecraft | 26.3 |
| Fabric Loader | 0.20.1 или новее |
| Java | 25 или новее |

Fabric API не нужен. Mod Menu по желанию.

## Установка

1. Поставь [Fabric Loader](https://fabricmc.net/use/installer/) для Minecraft 26.3
2. Скачай `femme-soule-menu-1.6.1-mc26.3.jar` из [последнего релиза](https://github.com/EdgorSmith/femme-soule-menu/releases/latest)
3. Положи его в папку `mods` и запусти игру

## Сборка

Понадобится JDK 25.

```sh
./gradlew build
```

Готовый jar появится в `build/libs`.

## Как поменять анимацию

Клипы лежат в [`clips.json`](src/main/resources/assets/femme_soule_menu/clips.json). В `frames` записаны положение и размер каждой картинки, в `clips` порядок кадров и их длительность, 24 тика в секунду. Какая кнопка какой клип включает, указано в таблице `MOODS` в [`TitleScene`](src/main/java/dev/femmesoule/menu/TitleScene.java).

И клипы, и текстуры можно заменить ресурспаком.

## Авторы

- Мод: woifandspice
- Персонаж, *Drunken Goddess Reflux*: Alliance Arts Inc.
- Арт и анимация: odyk

## Лицензия

Код открыт под [лицензией MIT](LICENSE). На персонажа и арт она не распространяется: все права на них принадлежат Alliance Arts Inc. и odyk. Подробнее в [ASSETS.md](ASSETS.md).

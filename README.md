<div align="center">

# Unofficial Zalith Launcher 2

**Unofficial modified version** · A Minecraft: Java Edition launcher for Android

[![Release](https://img.shields.io/github/v/release/Cipolit/UnofficialZalithlauncher2)](https://github.com/Cipolit/UnofficialZalithlauncher2/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/Cipolit/UnofficialZalithlauncher2/total)](https://github.com/Cipolit/UnofficialZalithlauncher2/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue)](LICENSE)

**[Download the latest release](https://github.com/Cipolit/UnofficialZalithlauncher2/releases/latest)** · [Report an issue](https://github.com/Cipolit/UnofficialZalithlauncher2/issues)

[繁體中文](README_ZH_TW.md)

</div>

> [!IMPORTANT]
> This project is based on [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) by MovTery and contributors (GPL-3.0). It is not affiliated with the official project. Please do not report issues with this modified version to the original author.

## Changes in this version

- Control layout export
- A separate style for each cursor template
- Colored mod pills

## About

Uses [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher/tree/v3_openjdk/app_pojavlauncher/src/main/jni) as its launch core, with a UI built on **Jetpack Compose** and **Material Design 3**. Supports Android 8.0 (API 26) and above.

## Building from source

Requirements: Android Studio, Android SDK (minimum API 26, target API 35), JDK 11

```bash
git clone https://github.com/Cipolit/UnofficialZalithlauncher2.git
# Open the project in Android Studio and build
```

## Credits

Thanks to MovTery and all upstream contributors. To support the original author, visit their [sponsor page](https://afdian.com/a/MovTery). To help with translations, see the upstream [Weblate project](https://hosted.weblate.org/projects/zalithlauncher2).

## License

The code in this project is licensed under **[GPL-3.0](LICENSE)**.

### Additional terms (under Section 7 of GPLv3)

*Translated from the Chinese text of the [upstream README](https://github.com/ZalithLauncher/ZalithLauncher2).*

1. When you distribute a modified version of this program, you must change its name or version number in a reasonable way to distinguish it from the original. ([GPLv3, 7(c)](https://github.com/ZalithLauncher/ZalithLauncher2/blob/969827b/LICENSE#L372-L374))
   - A modified version **must not include the original program name "ZalithLauncher" or its abbreviation "ZL" in its name, nor use a name similar enough to the official one to cause confusion**.
   - All modified versions **must be clearly labeled as an "unofficial modified version" on the startup screen or main interface**.
   - The application name can be changed in [gradle.properties](./ZalithLauncher/gradle.properties).
2. You must not remove the copyright notices displayed by the program. ([GPLv3, 7(b)](https://github.com/ZalithLauncher/ZalithLauncher2/blob/969827b/LICENSE#L368-L370))
3. The User Agreement and Privacy Policy are proprietary legal documents of the original project and are **not covered by GPL-3.0**. They are distributed only with official builds. Modified versions must not bundle, copy or imitate them. Builds without these files skip the agreement screen at startup.

## Open-source libraries

This software uses the following open-source libraries:

<details>
<summary><b>Open-source libraries (45)</b></summary>

| Library | Copyright | License |
|---|---|---|
| [androidx-appcompat](https://developer.android.com/jetpack/androidx/releases/appcompat) | Copyright © The Android Open Source Project | Apache 2.0 |
| [androidx-constraintlayout-compose](https://developer.android.com/develop/ui/compose/layouts/constraintlayout) | Copyright © The Android Open Source Project | Apache 2.0 |
| [androidx-webkit](https://developer.android.com/jetpack/androidx/releases/webkit) | Copyright © The Android Open Source Project | Apache 2.0 |
| [ANGLE](http://angleproject.org/) | Copyright 2018 The ANGLE Project Authors | BSD 3-Clause License |
| [Apache Commons Codec](https://commons.apache.org/proper/commons-codec) | - | Apache 2.0 |
| [Apache Commons Compress](https://commons.apache.org/proper/commons-compress) | - | Apache 2.0 |
| [Apache Commons IO](https://commons.apache.org/proper/commons-io) | - | Apache 2.0 |
| [ByteHook](https://github.com/bytedance/bhook) | Copyright © 2020-2024 ByteDance, Inc. | MIT License |
| [BuildKeys](https://github.com/MovTery/BuildKeys) | Copyright © 2026 MovTery | Apache 2.0 |
| [Coil Compose](https://github.com/coil-kt/coil) | Copyright © 2025 Coil Contributors | Apache 2.0 |
| [Coil Gifs](https://github.com/coil-kt/coil) | Copyright © 2025 Coil Contributors | Apache 2.0 |
| [Coil SVG](https://github.com/coil-kt/coil) | Copyright © 2025 Coil Contributors | Apache 2.0 |
| [Fishnet](https://github.com/Kyant0/Fishnet) | Copyright © 2025 Kyant | Apache 2.0 |
| [gl4es_extra_extra](https://github.com/PojavLauncherTeam/gl4es_extra_extra) | Copyright © 2016-2018 Sebastien Chevalier; Copyright (c) 2013-2016 Ryan Hileman | MIT License |
| [Gson](https://github.com/google/gson) | Copyright © 2008 Google Inc. | Apache 2.0 |
| [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines) | Copyright © 2000-2020 JetBrains s.r.o. | Apache 2.0 |
| [ktor-client-content-negotiation](https://ktor.io) | Copyright © 2000-2023 JetBrains s.r.o. | Apache 2.0 |
| [ktor-client-core](https://ktor.io) | Copyright © 2000-2023 JetBrains s.r.o. | Apache 2.0 |
| [ktor-client-okhttp](https://ktor.io) | Copyright © 2000-2023 JetBrains s.r.o. | Apache 2.0 |
| [ktor-http](https://ktor.io) | Copyright © 2000-2023 JetBrains s.r.o. | Apache 2.0 |
| [ktor-serialization-kotlinx-json](https://ktor.io) | Copyright © 2000-2023 JetBrains s.r.o. | Apache 2.0 |
| [LWJGL - Lightweight Java Game Library](https://github.com/LWJGL/lwjgl3) | Copyright © 2012-present Lightweight Java Game Library All rights reserved. | BSD 3-Clause License |
| [material-color-utilities](https://github.com/material-foundation/material-color-utilities) | Copyright 2021 Google LLC | Apache 2.0 |
| [Maven Artifact](https://github.com/apache/maven/tree/maven-3.9.9/maven-artifact) | Copyright © The Apache Software Foundation | Apache 2.0 |
| [Media3](https://developer.android.com/jetpack/androidx/releases/media3) | Copyright © The Android Open Source Project | Apache 2.0 |
| [Mesa](https://mesa3d.org/) | Copyright © The Mesa Authors | MIT License |
| [MobileGlues](https://github.com/MobileGL-Dev/MobileGlues) | Copyright © 2025-2026 MobileGL-Dev | LGPL-2.1 License |
| [Cursor template icon sets](https://icones.js.org) | Copyright © their respective authors | MIT / Apache 2.0 / ISC / CC BY 4.0 |
| [Material Symbols](https://github.com/google/material-design-icons) | Copyright © Google LLC | Apache License 2.0 |
| [MMKV](https://github.com/Tencent/MMKV) | Copyright © 2018 THL A29 Limited, a Tencent company. | BSD 3-Clause License |
| [Navigation 3](https://developer.android.com/jetpack/androidx/releases/navigation3) | Copyright © The Android Open Source Project | Apache 2.0 |
| [NG-GL4ES](https://github.com/BZLZHH/NG-GL4ES) | Copyright © 2016-2018 Sebastien Chevalier; Copyright © 2013-2016 Ryan Hileman; Copyright (c) 2025-2026 BZLZHH | MIT License |
| [OkHttp](https://github.com/square/okhttp) | Copyright © 2019 Square, Inc. | Apache 2.0 |
| [Okio](https://square.github.io/okio/) | Copyright © 2013 Square, Inc. | Apache 2.0 |
| [OpenNBT](https://github.com/GeyserMC/OpenNBT) | Copyright © 2013-2021 Steveice10. | MIT License |
| [Process Phoenix](https://github.com/JakeWharton/ProcessPhoenix) | Copyright © 2015 Jake Wharton | Apache 2.0 |
| [proxy-client-android](https://github.com/TouchController/TouchController) | - | LGPL-3.0 License |
| [Reorderable](https://github.com/Calvin-LL/Reorderable) | Copyright © 2023 Calvin Liang | Apache 2.0 |
| [sdl2-compat](https://github.com/libsdl-org/sdl2-compat) | Copyright (C) 2026 Sam Lantinga <slouken@libsdl.org> | Zlib License |
| [SDL3](https://github.com/libsdl-org/SDL) | Copyright (C) 1997-2026 Sam Lantinga <slouken@libsdl.org> | Zlib License |
| [SimpleFPEWrapper](https://github.com/MobileGL-Dev/SimpleFPEWrapper) | Copyright © 2026 MobileGL-Dev | LGPL-3.0 License |
| [sora-editor](https://github.com/Rosemoe/sora-editor) | Copyright (C) 2020-2026  Rosemoe | LGPL-2.1 License |
| [StringFog](https://github.com/MegatronKing/StringFog) | Copyright © 2016-2023, Megatron King | Apache 2.0 |
| [tm4e (TextMate for Eclipse)](https://github.com/eclipse-tm4e/tm4e) | Copyright © Eclipse Foundation | EPL-2.0 License |
| [XZ for Java](https://tukaani.org/xz/java.html) | Copyright © The XZ for Java authors and contributors | 0BSD License |

</details>


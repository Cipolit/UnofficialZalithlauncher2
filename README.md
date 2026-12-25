<div align="center">

<img src="ZalithLauncher/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp" width="96" alt="icon">

# Unofficial Zalith Launcher 2

**Unofficial** 修改版，与 ZalithLauncher 官方无关。

![Downloads](https://img.shields.io/github/downloads/ZalithLauncher/ZalithLauncher2/total)
[![Sponsor](https://img.shields.io/badge/sponsor-30363D?logo=GitHub-Sponsors)](https://afdian.com/a/MovTery)

[English](README_EN_US.md) · [繁體中文](README_ZH_TW.md)

</div>

> 基于 [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2)，原作者 MovTery 及其贡献者。Based on ZalithLauncher2 by MovTery and contributors (GPL-3.0).

**Zalith Launcher 2** 是一个全新设计、面向 **Android 设备** 的 [Minecraft: Java Edition](https://www.minecraft.net/) 启动器。项目使用 [PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher/tree/v3_openjdk/app_pojavlauncher/src/main/jni) 作为启动核心，采用 **Jetpack Compose** 与 **Material Design 3** 构建现代化 UI 体验。

> [!IMPORTANT]
> 该项目与 [ZalithLauncher](https://github.com/ZalithLauncher/ZalithLauncher) 属于两个完全不同的项目

> [!WARNING]
> 我们目前正在搭建自己的官方网站 [zalithlauncher.cn](https://zalithlauncher.cn)<br>
> 此外，我们已注意到有第三方使用“Zalith Launcher”名称搭建了一个看似官方的网站。请注意：**该网站并非我们创建**，其通过冒用名义并植入广告牟利。我们对此类行为**不参与、不认可、不信任**。<br>
> 请务必提高警惕，**谨防个人隐私信息泄露**！

## 🌐 语言与翻译支持

我们正在使用 Weblate 平台翻译 Zalith Launcher 2，欢迎您前往我们的 [Weblate 项目](https://hosted.weblate.org/projects/zalithlauncher2) 参与翻译！  
感谢每一位语言贡献者的支持，让 Zalith Launcher 2 更加多语、更加全球化！

## 📦 构建方式（开发者）

> 以下内容适用于希望参与开发或自行构建应用的用户。

**环境要求**

* Android Studio Bumblebee 以上
* Android SDK：
    * **最低 API**：26
    * **目标 API**：35
* JDK 11

**构建步骤**

```bash
git clone git@github.com:ZalithLauncher/ZalithLauncher2.git
# 使用 Android Studio 打开项目并进行构建
```

## 📜 License

本项目代码遵循 **[GPL-3.0 license](LICENSE)** 开源协议。

### 附加条款 (依据 GPLv3 开源协议第七条)

1. 当你分发该程序的修改版本时，你必须以合理方式修改该程序的名称或版本号，以示其与原始版本不同。(依据 [GPLv3, 7(c)](https://github.com/ZalithLauncher/ZalithLauncher2/blob/969827b/LICENSE#L372-L374))
   - 修改版本 **不得在名称中包含原程序名称 “ZalithLauncher” 或其缩写 “ZL”，也不得使用与官方名称相近、可能导致混淆的名称**。
   - 所有修改版本 **必须在程序启动页面或主界面中以明显方式标注其为“非官方修改版”**。
   - 该程序的应用名称可在 [gradle.properties](./ZalithLauncher/gradle.properties) 中修改。

2. 你不得移除该程序所显示的版权声明。(依据 [GPLv3, 7(b)](https://github.com/ZalithLauncher/ZalithLauncher2/blob/969827b/LICENSE#L368-L370))

3. 《用户协议》与《隐私政策》为本项目专有法律文件，**不属于 GPL-3.0 授权范围**：它们仅随官方构建分发，修改版本不得捆绑、复制或仿冒这些文件；未包含这些文件的构建将在启动时跳过协议同意页面。

## 引用开源项目

本软件使用以下开源库:

<details open>
<summary><b>开源库列表（45）</b></summary>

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
| [BuildKeys](https://github.com/MovTery/BuildKeys) | Copyright © 2026 MovTery | Aoache 2.0 |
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

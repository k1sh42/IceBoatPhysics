[README.md](https://github.com/user-attachments/files/36033614/README.md)
# IceBoatPhysics

![Minecraft](https://img.shields.io/badge/Minecraft-26.3-559B45) ![Fabric](https://img.shields.io/badge/Loader-Fabric-D4C3A0) ![Environment](https://img.shields.io/badge/Environment-Server--side-blue) ![Version](https://img.shields.io/badge/Version-0.1.0%20Beta-orange)

**High-speed uphill ice boat racing. No client-side mods required.**

English | [繁體中文](#繁體中文)

[Download on GitHub](https://github.com/k1sh42/IceBoatPhysics/releases) · [Report an issue](https://github.com/k1sh42/IceBoatPhysics/issues)

IceBoatPhysics is a server-side Fabric mod inspired by the boat movement mechanics of Minecraft 1.19.4-pre1. It lets designated racing boats climb one-block-high obstacles using Minecraft's native step-up collision mechanics while retaining vanilla acceleration and drifting physics.

Designed for custom ice boat tracks and multiplayer minigame servers.

## Gameplay showcase

[![Watch the IceBoatPhysics gameplay showcase](https://img.youtube.com/vi/zsHuLYXYKdc/hqdefault.jpg)](https://youtu.be/zsHuLYXYKdc)

## Features

- Native one-block step-up and continuous uphill racing.
- Vanilla boat acceleration, momentum and drifting mechanics.
- No teleport-based climbing or jumping.
- Server-side only; vanilla clients can join without installing the mod.
- Automatic invisible seat management and right-click mounting.
- Configurable center or front seat; one driver per managed boat.
- Datapack integration; ordinary boats are unaffected by default.

## Requirements

| Component | Version |
| --- | --- |
| Minecraft Java Edition | 26.3 |
| Fabric Loader | 0.19.5 or later |
| Fabric API | 0.161.0+26.3 (target version) |
| Java | 25 |

## Installation and quick start

1. Install Fabric Loader and Fabric API on your server.
2. Download the mod JAR from [Releases](https://github.com/k1sh42/IceBoatPhysics/releases).
3. Place it in the server's `mods` folder, remove older IceBoatPhysics JARs, and restart the server.
4. Join with a vanilla client. As an administrator, run:

```mcfunction
/iceboat enable
/iceboat summon
```

Right-click the racing boat, use WASD to drive, and press Shift to dismount. No manual `/ride` command is required for managed boats.

## Commands

| Command | Description |
| --- | --- |
| `/iceboat enable` | Enable driving access for the executing player. |
| `/iceboat disable` | Disable access and dismount the executing player from a designated boat or seat. |
| `/iceboat summon` | Spawn a managed oak racing boat at the command source. |
| `/iceboat reload` | Reload the configuration. |

Management commands require gamemaster permissions (permission level 2). Players with the `iceboat` tag can drive without operator permissions.

## Configuration

File: `config/iceboatphysics.properties`

- `seat=center` — Center seat (default).
- `seat=front` — Front seat.

After changing the setting, run `/iceboat reload` and summon a new boat. This setting only affects boats whose seats have not yet been created.

## Datapack integration

Grant access to tagged racers:

```mcfunction
/tag @a[tag=racer] add iceboat
```

Spawn a managed racing boat:

```mcfunction
/summon minecraft:oak_boat ~ ~ ~ {Tags:["iceboat_native","iceboat_managed"]}
```

Disable access and dismount racers (requires sufficient command permissions):

```mcfunction
/execute as @a[tag=racer] run iceboat disable
```

Remove managed oak boats in the current dimension (add a distance or other selector filter to restrict the scope):

```mcfunction
/kill @e[type=minecraft:oak_boat,tag=iceboat_managed]
```

Removing the `iceboat` player tag directly disables modified driving physics but does not force dismounting. Automatically created orphaned seats are cleaned up when loaded; legacy manual seats are not automatically removed.

## Optional player tags

| Tag | Effect |
| --- | --- |
| `iceboat_debug` | Enable diagnostics. |
| `iceboat_vanillasync` | Use vanilla entity tracking frequency. |
| `iceboat_predict` | Enable experimental steering prediction (off by default). |
| `iceboat_nostep` | Disable step-up for diagnostic comparison. |

Add a tag with `/tag @s add <tag>` and remove it with `/tag @s remove <tag>`.

## Known limitations and development status

- Server-authoritative physics introduces steering latency depending on the player's network connection and client interpolation.
- Step-up is not restricted to ice blocks.
- Each managed boat supports one driver, not two-player riding.
- Compatibility with other boat physics mods is not guaranteed. Disable Better Boat Movement during testing to isolate conflicts.
- Version 0.1.0 is a beta. Core uphill physics was tested in earlier versions; automatic mounting, dismounting and multiplayer stability still require in-game validation. The supplied JAR was built against offline API signature models, not a verified Fabric Loom integration build.

## Building from source

Use Java 25 and a Gradle version compatible with the Loom plugin in `build.gradle`, then run `gradle build`. No Gradle wrapper is included. The scripts under `offline/` are for limited offline testing, not a substitute for a real dependency build.

This project was developed with generative AI assistance. Gameplay design, racetrack construction and in-game testing were provided by the project creator.

---

## 繁體中文

**高速冰船上坡競速，玩家無須安裝任何額外模組。**

IceBoatPhysics 是一款以 Minecraft 1.19.4-pre1 船隻移動機制為靈感的 Fabric 伺服器端模組。透過 Minecraft 原生跨步碰撞演算法，讓指定賽車船直接跨越一格高的方塊，同時保留原版加速度、水平動量及漂移物理。

專為冰船競速、自訂賽道及多人小遊戲伺服器設計。

[下載模組](https://github.com/k1sh42/IceBoatPhysics/releases) · [實機展示](https://youtu.be/zsHuLYXYKdc) · [問題回報](https://github.com/k1sh42/IceBoatPhysics/issues)

### 主要特色

- 原生一格跨步及高速連續上坡。
- 保留原版冰船加速及漂移物理。
- 不依靠傳送或跳躍上坡。
- 純伺服器端運行，原版客戶端亦可遊玩。
- 自動管理隱形座位，右鍵上船。
- 支援中央座、前座及資料包整合。
- 預設不影響普通船隻。

### 安裝需求

Minecraft Java 26.3、Fabric Loader 0.19.5 或以上、Fabric API（目標版本 0.161.0+26.3）及 Java 25。

### 安裝及快速開始

1. 在伺服器安裝 Fabric Loader 及 Fabric API。
2. 從 Releases 下載 JAR，放入伺服器的 `mods` 資料夾，移除舊版 IceBoatPhysics 並重啟伺服器。
3. 使用原版客戶端加入伺服器，以管理員身分執行：

```mcfunction
/iceboat enable
/iceboat summon
```

右鍵專用冰船即可乘坐，使用 WASD 駕駛，Shift 下船。無須手動召喚盔甲座或使用 `/ride`。

### 指令列表

| 指令 | 功能 |
| --- | --- |
| `/iceboat enable` | 為執行指令的玩家啟用駕駛權限。 |
| `/iceboat disable` | 停用權限並離開專用船或座位。 |
| `/iceboat summon` | 在指令來源位置生成專用橡木船。 |
| `/iceboat reload` | 重新載入設定檔。 |

管理指令需要等級 2 的管理權限。擁有 `iceboat` Tag 的普通玩家亦可駕駛。

### 設定檔

位置：`config/iceboatphysics.properties`

- `seat=center`：中央座位（預設）。
- `seat=front`：前方座位。

修改後執行 `/iceboat reload` 並召喚新船。設定只影響尚未生成座位的船隻。

### 資料包整合

為參賽者啟用權限：

```mcfunction
/tag @a[tag=racer] add iceboat
```

召喚專用冰船：

```mcfunction
/summon minecraft:oak_boat ~ ~ ~ {Tags:["iceboat_native","iceboat_managed"]}
```

停用參賽者權限並下船（需足夠指令權限）：

```mcfunction
/execute as @a[tag=racer] run iceboat disable
```

清除目前維度的專用橡木船（可加入距離或其他選擇器限制範圍）：

```mcfunction
/kill @e[type=minecraft:oak_boat,tag=iceboat_managed]
```

直接移除 `iceboat` Tag 只會停用駕駛物理，不會強制玩家下船。自動生成的孤立座位會在實體載入後清理，舊版手動生成的座位則不會自動清除。

### 進階 Tag

| Tag | 功能 |
| --- | --- |
| `iceboat_debug` | 啟用除錯紀錄。 |
| `iceboat_vanillasync` | 使用原版實體同步頻率。 |
| `iceboat_predict` | 啟用實驗性轉向預測（預設關閉）。 |
| `iceboat_nostep` | 暫時停用跨步，用於比較測試。 |

使用 `/tag @s add <tag>` 啟用，`/tag @s remove <tag>` 關閉。

### 已知限制及開發狀態

- 伺服器主導物理，轉向反應可能受網絡延遲及客戶端插值影響。
- 跨步不限於冰面；每艘自動管理船只支援一位駕駛。
- 不保證與其他船隻物理模組相容，測試時建議暫時停用 Better Boat Movement。
- 0.1.0 為 Beta。核心上坡物理已於較早版本實機測試；新版自動上下船及多人穩定性仍需驗證。目前 JAR 使用離線 API 簽名模型編譯，尚未完成真正的 Fabric Loom 整合編譯驗證。

### 原始碼編譯

使用 Java 25 及與 `build.gradle` 中 Loom 插件相容的 Gradle 版本，執行 `gradle build`。項目未附帶 Gradle Wrapper。`offline/` 中的腳本只供有限度的離線測試，不能代替真正的依賴編譯。

本項目使用生成式 AI 輔助開發，遊戲設計、賽道建造及實機測試由項目創作者負責。歡迎提供意見及錯誤回報。

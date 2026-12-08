# IceBoatPhysics 0.1.0 — race integration candidate
Minecraft Java 26.3, Fabric Loader 0.19.5+, Java 25, Fabric API (target 0.161.0+26.3). Server only. Vanilla clients. This is a release candidate, not a verified production release.

## 安裝
移除所有舊版 IceBoatPhysics JAR，只留下 0.1.0。測試時建議停用 Better Boat Movement，以免其他船隻物理 Mod 干擾。Fabric API 已在使用者的伺服器安裝；此版需要其指令 API。

## 使用
管理員（原版 gamemaster / permission level 2）在遊戲中：
```
/iceboat enable
/iceboat summon
```
右鍵專用船開始駕駛，WASD 控制，Shift 使用原版下船流程。無須 `/ride` 或手動召喚豬。每艘自動管理船只容許一位駕駛；沒有雙人共乘。座位在第一次成功乘坐時生成，之後可重用。

- `/iceboat disable` 移除執行者的 `iceboat` Tag 並離開專用船（原本的其他載具不受影響）。
- `/iceboat summon` 在指令來源位置生成一艘帶 `iceboat_native`、`iceboat_managed` Tag 的橡木船，可用 `execute positioned` 指定座標。
- `/iceboat reload` 重新讀取 `config/iceboatphysics.properties`，只影響尚未生成座位的船。
- `seat=center` 預設中央座（一個隱形 Marker 盔甲座）。`seat=front` 前座（兩個盔甲座）。重新載入後召喚新船測試。
- 玩家需有 `iceboat` Tag 才能右鍵駕駛。預設不修改普通船。
- Datapack 批量控制：`tag @a[tag=racer] add iceboat`；`execute as @a[tag=racer] run iceboat disable`（需要足夠的指令權限）。直接移除 Tag 只停用駕駛物理，不會強制下船。
- 直接召喚：`summon minecraft:oak_boat ~ ~ ~ {Tags:["iceboat_native","iceboat_managed"]}`。
- 清除專用船：`kill @e[type=minecraft:oak_boat,tag=iceboat_managed]`（限定維度及 selector；會清除該範圍所有符合的專用橡木船）。自動生成的座位在不再乘坐有效專用船時清理，未載入的實體須等區塊載入。舊版手動盔甲座、豬不自動清理。

## Existing diagnostics / compatibility
`iceboat_debug` enables diagnostics. `iceboat_vanillasync` opts into vanilla tracker frequency; without it, existing optional fast tracker injection attempts updates each tick. `iceboat_predict` opts into experimental yaw prediction, off by default for players without that tag. Remove previously applied tags to return to defaults. `iceboat_nostep` disables native step for diagnostic comparison. Legacy pig and manual nested seats remain supported via the unchanged 0.0.6 core. Managed boat interaction attempts automatic seating only for tagged boats. Native stepping is not restricted to ice blocks. Ping-induced delay remains.

## Validation / limitations
- Previous physics classes NativeBoat, YawPrediction, AbstractBoatMixin, EntityMixin, ServerEntityMixin byte-for-byte identical to provided 0.0.6 JAR.
- 21 existing offline assertions + 27 new simulated seat-lifecycle assertions pass.
- JAR contents and Mixin annotation retention checked; compile-only stubs excluded.
- Real Fabric / Minecraft dependencies were not available locally. Java 21 bytecode compiled against signature models and intended for Java 25 runtime, not a real Loom integration build. The new command registration, Mixin hooks, private armor-stand flags and live riding/cleanup must be validated in 26.3. In particular, optional injections may not apply and the normal Shift dismount behavior is not yet game-tested. No claim of full multiplayer stability or damage-proof seats.
- New auto-created seats are invisible small markers without gravity; not guaranteed invulnerable. No artificial TP, jump or movement compensation added.
- If startup fails or interaction does not work, remove this JAR, restore working 0.0.6, and send latest.log. Manual legacy test boat remains an alternative when new interaction hook is unavailable.

## Build
Normal source build: Java 25, Gradle with the Loom plugin configured in build.gradle: `gradle build` (no Gradle wrapper bundled). `python offline/build_stubs.py` is a limited local signature-model build, not a replacement for real dependencies. To run the offline tests after that: `javac --release 21 -cp offline-build/stubclasses:offline-build/classes -d offline-build/testclasses tests/*.java`, then `java -cp offline-build/stubclasses:offline-build/classes:offline-build/testclasses OfflineTest` and `java -cp offline-build/stubclasses:offline-build/classes:offline-build/testclasses SeatManagerTest` (Windows classpath separator `;`).

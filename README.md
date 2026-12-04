# Slimefun Elemental Staves — Fabric Port

An unofficial single-player Fabric port of the five elemental staves from **Slimefun4**, for Minecraft **26.3 (Fabric)**.

> This project is **not affiliated with or endorsed by** the Slimefun team. It is a fan-made, free port. Do not sell the jar.

## About

This mod recreates Slimefun's five elemental staves as a standalone Fabric mod for single-player / LAN worlds. It keeps the original staff behaviors and the same data-component key names used by Slimefun's PDC, so item lore reads the same way.

## Features

| Item | Slimefun ID | Right-click effect | Uses |
| --- | --- | --- | --- |
| Elemental Staff (material) | `STAFF_ELEMENTAL` | Crafting material only, no active effect | — |
| Elemental Staff — Wind | `STAFF_ELEMENTAL_WIND` | Dash forward; costs 1 hunger point in Survival/Adventure | Infinite |
| Elemental Staff — Water | `STAFF_ELEMENTAL_WATER` | Extinguish fire on yourself | Infinite |
| Elemental Staff — Fire | `STAFF_ELEMENTAL_FIRE` | Melee attacks with Fire Aspect V | Infinite |
| Elemental Staff — Storm (Lightning) | `STAFF_ELEMENTAL_STORM` | Summon lightning where you look; plays a crack sound when depleted | 8 uses |

- Command `/sf guide` gives you the guide book and the acknowledgment book.
- Staves do not appear in the creative inventory; obtain them with `/give`.

## Requirements

- Minecraft **26.3**
- Fabric Loader **0.19.5+**
- Fabric API
- Java **25**

## Installation

1. Install Fabric Loader 0.19.5+ for Minecraft 26.3.
2. Install Fabric API.
3. Drop this mod's jar into `.minecraft/mods`.

## Getting the staves (Creative / Cheats)

```
/give @s staffmod:elemental_staff
/give @s staffmod:wind_staff
/give @s staffmod:water_staff
/give @s staffmod:fire_staff
/give @s staffmod:elemental_storm_staff
```

## Differences from original Slimefun

- Original Slimefun runs on Bukkit/Paper servers and uses `PersistentDataContainer`; this Fabric port uses vanilla DataComponents with the **same key names and value types**. It cannot join an original Slimefun server — the server only reads Bukkit PDC. This build is for single-player / LAN only.
- There is no research / XP-level unlock system in this standalone port.
- Textures are simple placeholders; replace the PNGs under `assets/staffmod/textures/item/` with your own.

## Building from source

Requires JDK 25 and Gradle 9.6.0:

```
gradle build
```

The jar is produced under `build/libs/`.

## License & Credits

- Original mod: **Slimefun4** by **TheBusyBiscuit**, licensed under **GPL-3.0** — https://github.com/Slimefun/Slimefun4
- This Fabric port is also licensed under **GPL-3.0** (see `LICENSE`).
- Port author: **Earthplasma**.
- This is an unofficial fan project, not sponsored by or part of the Slimefun project.

---

## 中文简介

本模组是 **Slimefun（粘液科技）五根元素法杖** 的非官方单机 Fabric 移植版，适用于 Minecraft 26.3。

- **风法杖**：朝视角方向前冲，生存/冒险模式每次消耗 1 点饥饿；
- **水法杖**：熄灭身上的火；
- **火法杖**：近战附带火焰附加 V；
- **雷法杖**：朝看向处召唤闪电，共 8 次，耗尽时播放爆裂声；
- 材料法杖仅用于合成。

输入 `/sf guide` 领取指南书与鸣谢书。法杖不进创造栏，用 `/give` 获取。

需要 Fabric Loader 0.19.5+、Fabric API、Java 25。本版仅用于单机/局域网，不能连接原版 Slimefun 服务器。

原作 Slimefun4 by TheBusyBiscuit（GPL-3.0），本移植版同样采用 GPL-3.0，作者 Earthplasma。本项目为非官方同人作品，与 Slimefun 团队无关，禁止售卖 jar。

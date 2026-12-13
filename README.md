# Gensokyo Revival

Minecraft **1.20.1 (Forge 47.4.10)** ports of classic 1.12.2 Touhou Project mods, rebuilt on top of **kekkai 2.x** (a Java 17 danmaku library replacing the 1.12.2 DanmakuCore + Mirror + kekkai stack).

> [!IMPORTANT]
> This is a **multi-license monorepo**. Each subproject retains its own upstream license and notice files—please review the per-module license table and redistribution notes below before redistributing or modifying any module.

## Modules & Licenses

| Module | Description | Original Author & Upstream | License | Legal Files |
|---|---|---|---|---|
| [`kekkai`](kekkai/) | Danmaku (bullet hell) library, Java 17 reimplementation of DanmakuCore & Mirror | Katrix / TeamNightclipse ([DanmakuCore](https://github.com/TeamNightclipse/DanmakuCore), [Mirror](https://github.com/TeamNightclipse/Mirror)); ported & rewritten by TeamGensouSpark | **LGPL-3.0-or-later** *(includes MIT-derived code from Mirror)* | [COPYING](kekkai/COPYING), [COPYING.LESSER](kekkai/COPYING.LESSER), [NOTICE](kekkai/NOTICE) |
| [`grimoireofalice`](grimoireofalice/) | Touhou items, mini-shrine altar crafting, mobs, and worldgen | ArekkuusuJerii ([Grimoire-Of-Alice](https://github.com/ArekkuusuJerii/Grimoire-Of-Alice)) | **Grimoire Of Alice License** *(custom open-source license: Attribution, Copyleft, Non-Monetary)* | [LICENSE.md](grimoireofalice/LICENSE.md), [NOTICE](grimoireofalice/NOTICE) |
| [`grimoireofpatchouli`](grimoireofpatchouli/) | Touhou spellcards and items *(optional Grimoire of Alice compat)* | H2Sxxa / TeamGensouSpark ([Grimoire-of-Patchouli](https://github.com/TeamGensouSpark/Grimoire-of-Patchouli)) | **GPL-3.0-only** | [LICENSE](grimoireofpatchouli/LICENSE), [NOTICE](grimoireofpatchouli/NOTICE) |
| [`journeytogensokyo`](journeytogensokyo/) | Touhou mobs, Rumia boss, Reimu NPC, danmaku crafting table, ores, and spellcards *(rewritten from Scala to Java)* | Katrix / TeamNightclipse ([Journey-To-Gensokyo](https://github.com/TeamNightclipse/Journey-To-Gensokyo)) | **Journey to Gensokyo License** *(custom open-source license: Attribution, Copyleft, Non-Monetary)* | [LICENSE.md](journeytogensokyo/LICENSE.md), [NOTICE](journeytogensokyo/NOTICE) |

## Licensing & Redistribution Notes

- **Attribution & Alteration Notices**: Both *Grimoire of Alice* and *Journey to Gensokyo* require credit to their original creators and an explicit indication of alterations. Each module's `NOTICE` file documents the 1.20.1 port changes and is bundled into its published JAR alongside its license.
- **Open Source (Copyleft)**: Derivative distributions of any module must remain open source under the respective module's license terms.
- **Non-Monetary Distribution**: The *Grimoire of Alice* and *Journey to Gensokyo* licenses prohibit charging for access to downloads, placing builds behind paywalls, or using ad-gated redirect links.
- **Keep Module JARs Separate**: Because *Grimoire of Alice* and *Journey to Gensokyo* include a Non-Monetary clause while *Grimoire of Patchouli* is licensed under **GPL-3.0-only**, do **not** bundle or shade `grimoireofalice` or `journeytogensokyo` into the `grimoireofpatchouli` JAR. *Grimoire of Patchouli* treats *Grimoire of Alice* strictly as an optional runtime integration.

## Building & Development

Requires **JDK 17** and Gradle (wrapper included, Gradle 8.8).

```bash
# Build all four modules
./gradlew build

# Run a dev client for a specific module
./gradlew :kekkai:runClient
./gradlew :grimoireofalice:runClient
./gradlew :journeytogensokyo:runClient

# Run Grimoire of Patchouli with optional GoA and JTG loaded together
./gradlew :grimoireofpatchouli:runClient -PwithGoA -PwithJTG

# Run GameTests
./gradlew :kekkai:runGameTestServer
./gradlew :grimoireofalice:runGameTestServer
./gradlew :grimoireofpatchouli:runGameTestServer
./gradlew :journeytogensokyo:runGameTestServer
```

Detailed porting notes and differences from 1.12.2 are documented in [docs/MIGRATION.md](docs/MIGRATION.md).

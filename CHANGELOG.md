# Changelog

## [0.9.0]

### What's Changed

* `feat(platforms)`: Added **SOOP** (`play.sooplive.co.kr`), **PopkonTV** (`popkontv.com`), and **CHZZK** (`chzzk.naver.com`) HLS live stream extractors, downloaders, DTOs, global/per-streamer configs, and Room database columns (`soopConfig`, `popkonTvConfig`, `chzzkConfig` with default `"{}"` in schema v15).
* `fix(ci)`: Resolved Kotlin 2.5 `return@withLock` compile error in `DownloadPlatformService.kt` and enabled automatic GitHub Pages setup in `pages.yml`.
* `docs`: Updated `README.md`, `docs/README_zh-TW.md`, and GitHub Pages documentation site (`docs/index.html`) for v0.9.0.

### 變更內容

* `feat(platforms)`：新增 **SOOP**（`play.sooplive.co.kr`）、**PopkonTV**（`popkontv.com`）與 **CHZZK**（`chzzk.naver.com`）的 HLS 直播解析器、下載器、DTO、全域與主播設定，並於 Room v15 新增對應欄位（`soopConfig`、`popkonTvConfig`、`chzzkConfig`）。
* `fix(ci)`：修正 `DownloadPlatformService.kt` 的 Kotlin 2.5 `return@withLock` 編譯錯誤，並於 `pages.yml` 啟用自動建立 GitHub Pages。
* `docs`：同步更新 `README.md`、`docs/README_zh-TW.md` 與 GitHub Pages 說明文件網站（`docs/index.html`）至 v0.9.0。

## [0.8.0]

### What's Changed

* **Breaking**: Removed support for Chinese streaming platforms (Douyin, Douyu, Huya, Weibo) along with their DTOs, extractors, danmu clients, tests, and platform-specific resources (`JsEngine`, `StrevExtractor`, `dy.proto`, `douyin-webmssdk.js`, `crypto-js-md5.min.js`).
* **Breaking**: Removed built-in Rclone upload support (`RcloneUploader`, `RcloneConfigDTO`, `RcloneAction`, `RcloneConfig`, `UploadPlatform.RCLONE`, and Docker `rclone` package).
* **Breaking**: Bumped Room database schema to version `15` with `Migrate14To15` auto-migration to drop `huyaConfig`, `douyinConfig`, `douyuConfig`, and `weiboConfig` columns from `app_config`.
* `build(deps)`: Updated Gradle wrapper, Kotlin, KSP, Ktor (aligned test dependency to `ktor-server-test-host-jvm`), kotlinx libraries, Dagger, Room, SQLite, Logback, Kotest, JUnit, and Mockito.
* `build(deps)`: Removed unused dependencies (`tars-core`, `protobuf`, `kotlinx-serialization-protobuf`, `nashorn-core`, and `implementation(room-compiler)` in `:stream-rec`).
* `build`: Removed `-Xno-call-assertions`, `-Xno-param-assertions`, and `-Xno-receiver-assertions` compiler flags.
* `ci`: Fixed `pr-workflow.yml` (added checkout, JDK 21/Gradle build & test, fixed Docker build tags) and updated `docker-image.yml` to publish to Docker Hub `sa0jsm/stream-rec`.
* `docker`: Updated `Dockerfile` to build with `./gradlew`, removed `strev` and `rclone`, pinned `openjdk-21-jre-headless`, defaulted `TZ=Asia/Taipei`, added `STREAMLINK_VERSION` build-arg, and added `docker-compose.yml`.
* `docs`: Rewrote English `README.md`, added Traditional Chinese `docs/README_zh-TW.md`, removed Simplified Chinese `docs/README_zh.md`, and removed all upstream URLs, sponsorship links, and external screenshot links.

### 變更內容

* **重大變更**：移除中國直播平台（抖音、斗魚、虎牙、微博直播）支援與相關程式碼、DTO、彈幕模組、測試及專用資源（`JsEngine`、`StrevExtractor`、`dy.proto`、`douyin-webmssdk.js`、`crypto-js-md5.min.js`）。
* **重大變更**：移除內建 Rclone 上傳功能（`RcloneUploader`、`RcloneConfigDTO`、`RcloneAction`、`RcloneConfig`、`UploadPlatform.RCLONE` 與 Docker 中的 `rclone` 套件）。
* **重大變更**：將 Room 資料庫版本升至 `15`，並新增 `Migrate14To15` 自動遷移以移除 `app_config` 中的 `huyaConfig`、`douyinConfig`、`douyuConfig`、`weiboConfig` 欄位。
* `build(deps)`：更新 Gradle Wrapper、Kotlin、KSP、Ktor（測試依賴統一為 `ktor-server-test-host-jvm`）、kotlinx 系列套件、Dagger、Room、SQLite、Logback、Kotest、JUnit 與 Mockito。
* `build(deps)`：移除不再使用的依賴（`tars-core`、`protobuf`、`kotlinx-serialization-protobuf`、`nashorn-core`，以及 `:stream-rec` 中的 `implementation(room-compiler)`）。
* `build`：移除 `-Xno-call-assertions`、`-Xno-param-assertions` 與 `-Xno-receiver-assertions` 編譯旗標。
* `ci`：修正 `pr-workflow.yml`（補齊 checkout、JDK 21/Gradle 建置測試與 Docker 標籤），並將 `docker-image.yml` 推送目標更新為 Docker Hub `sa0jsm/stream-rec`。
* `docker`：更新 `Dockerfile` 改用 `./gradlew` 建置、移除 `strev` 與 `rclone`、固定使用 `openjdk-21-jre-headless`、預設時區調整為 `Asia/Taipei`、新增 `STREAMLINK_VERSION` build-arg，並新增 `docker-compose.yml`。
* `docs`：重寫英文版 `README.md`、新增繁體中文版 `docs/README_zh-TW.md`、移除簡體中文版 `docs/README_zh.md`，並移除所有原作者專案網址、贊助連結與外部截圖連結。

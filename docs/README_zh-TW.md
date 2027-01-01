<h4 align="right">
  <a href="../README.md">English</a> | <strong>繁體中文</strong>
</h4>

# Stream-rec

**Stream-rec** 是一個自動化直播錄製與彈幕紀錄工具，基於 [Kotlin](https://kotlinlang.org/)、[Ktor](https://ktor.io/)、[FFmpeg](https://ffmpeg.org/) 與 [SQLite](https://www.sqlite.org/index.html) 開發。

本儲存庫（`SAOJSM/stream-rec-NEW`）為精簡後的持續維護版本，專注於國際直播平台、套件更新與容器化部署。

## 功能特色

- **自動錄製** — 自動偵測開播並錄製直播，可自訂畫質、儲存路徑、格式、並行數量與分段規則（依時間或檔案大小）。
- **智慧檔案命名** — 依據主播名稱、直播標題、平台與開播時間動態產生檔名。
- **自動彈幕錄製** — 自動錄製 XML 格式彈幕。
- **串流處理與修復** — 內建 FLV AVC 與 HLS 解析及修復機制。
- **後處理動作** — 支援錄影完成後的 `command`、`move`、`copy`、`remove` 動作（已移除內建 Rclone 上傳功能，改由外部工具處理）。
- **資料持久化** — 使用 [SQLite](https://www.sqlite.org/index.html)（透過 AndroidX Room）保存主播設定與錄製紀錄。
- **Web API 與後端** — 基於 Ktor 提供主播、全域設定、下載引擎與紀錄管理介面。
- **Docker 部署** — 支援 `amd64` 與 `arm64` 多架構映像檔，預裝 FFmpeg 與 Streamlink。

## 支援的直播平台

| 平台 | 錄製 | 彈幕 | 連結格式 |
|:----:|:----:|:----:|:---------|
| Twitch | ✅ | ✅ | `https://www.twitch.tv/{room}` |
| PandaTV | ✅ | ✅ | `https://www.pandalive.co.kr/play/{room}` |
| SOOP | ✅ | ❌ | `https://play.sooplive.co.kr/{bjId}` |
| PopkonTV | ✅ | ❌ | `https://www.popkontv.com/live/view?castId={id}` 或 `.../channel/notices?mcid={id}` |
| CHZZK | ✅ | ❌ | `https://chzzk.naver.com/live/{channelId}` |

> **v0.9.0 新增支援：** **SOOP**、**PopkonTV** 與 **CHZZK** 直播錄製（HLS）。
>
> **v0.8.0 重要變更：**
> - 移除中國直播平台（抖音、斗魚、虎牙、微博直播）支援與相關程式碼及專用依賴（`tars-core`、`protobuf`、`nashorn-core`、`strev`）。
> - 移除內建 Rclone 上傳功能（`RcloneUploader`、`RcloneAction`、`RcloneConfig` 與 Docker 中的 `rclone` 套件）。

## 快速開始

### 使用 Docker

從 Docker Hub（[`sa0jsm/stream-rec`](https://hub.docker.com/r/sa0jsm/stream-rec)）拉取映像檔：

```bash
docker run -d \
  --name stream-rec \
  -p 12555:12555 \
  -e TZ=Asia/Taipei \
  -e DB_PATH=/app/config \
  -e DOWNLOAD_PATH=/app/data \
  -e LOGIN_SECRET=your_secret_password \
  -v /path/to/config:/app/config \
  -v /path/to/data:/app/data \
  sa0jsm/stream-rec:latest
```

或使用專案內的 [docker-compose.yml](../docker-compose.yml)：

```bash
docker compose up -d
```

### 從原始碼建置

需要 **JDK 21**（可直接使用專案內附的 Gradle wrapper）：

```bash
./gradlew :stream-rec:build
```

建置完成後，可執行的 JAR 位於 `stream-rec/build/libs/stream-rec.jar`。

## 說明文件

請參閱 [說明文件網站](https://saojsm.github.io/stream-rec-NEW/)（透過 GitHub Pages 發布），取得部署指南、環境變數、檔名命名規則、後處理動作與版本遷移說明。

## 參與貢獻

歡迎至 [SAOJSM/stream-rec-NEW](https://github.com/SAOJSM/stream-rec-NEW) 提交 Issue 或 Pull Request。

## 授權條款

本專案採用 MIT 授權條款，詳情請參閱 [LICENSE](../LICENSE) 檔案。

## 致謝

- [Kotlin](https://kotlinlang.org/)
- [Ktor](https://ktor.io/)
- [FFmpeg](https://ffmpeg.org/)
- [SQLite](https://www.sqlite.org/index.html)
- [Streamlink](https://streamlink.github.io/)
- [ykdl](https://github.com/SeaHOH/ykdl)

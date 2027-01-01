<h4 align="right">
  <strong>English</strong> | <a href="docs/README_zh-TW.md">繁體中文</a>
</h4>

# Stream-rec

**Stream-rec** is an automated live stream and danmu (bullet comment) recording tool powered by [Kotlin](https://kotlinlang.org/), [Ktor](https://ktor.io/), [FFmpeg](https://ffmpeg.org/), and [SQLite](https://www.sqlite.org/index.html).

This repository (`SAOJSM/stream-rec-NEW`) maintains a streamlined fork focused on international streaming platforms, updated dependencies, and container deployment.

## Features

- **Automated Recording** — Monitors live channels and records streams with configurable quality, output path, format, concurrency limits, and segmentation (by duration or file size).
- **Smart File Naming** — Dynamically names output files using streamer name, stream title, platform, and start timestamp.
- **Danmu (Bullet Comment) Recording** — Automatically captures live chat/danmu in XML format.
- **Stream Processing & Repair** — Built-in FLV AVC and HLS parsing/repair support.
- **Post-Processing Actions** — Supports post-recording `command`, `move`, `copy`, and `remove` actions (built-in Rclone upload support has been removed in favor of external upload tools).
- **Persistent Storage** — Uses [SQLite](https://www.sqlite.org/index.html) (via AndroidX Room) to persist streamer configurations and recording records.
- **Web API & Backend** — Built with Ktor for managing streamers, global settings, engines, and logs.
- **Docker Ready** — Multi-architecture Docker images (`amd64` and `arm64`) with FFmpeg and Streamlink pre-installed.

## Supported Platforms

| Platform | Recording | Danmu | URL Format |
|:--------:|:---------:|:-----:|:-----------|
| Twitch   | ✅ | ✅ | `https://www.twitch.tv/{room}` |
| PandaTV  | ✅ | ✅ | `https://www.pandalive.co.kr/play/{room}` |
| SOOP     | ✅ | ❌ | `https://play.sooplive.co.kr/{bjId}` |
| PopkonTV | ✅ | ❌ | `https://www.popkontv.com/live/view?castId={id}` or `.../channel/notices?mcid={id}` |
| CHZZK    | ✅ | ❌ | `https://chzzk.naver.com/live/{channelId}` |

> **Changes in v0.9.0:** Added support for **SOOP**, **PopkonTV**, and **CHZZK** live stream recording (HLS).
>
> **Changes in v0.8.0:**
> - Removed support for Chinese streaming platforms (Douyin, Douyu, Huya, Weibo) and their platform-specific dependencies (`tars-core`, `protobuf`, `nashorn-core`, `strev`).
> - Removed built-in Rclone uploader support (`RcloneUploader`, `RcloneAction`, `RcloneConfig`, and Docker `rclone` package).

## Quick Start

### Docker

Pull from Docker Hub ([`sa0jsm/stream-rec`](https://hub.docker.com/r/sa0jsm/stream-rec)):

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

Or use the included [docker-compose.yml](docker-compose.yml):

```bash
docker compose up -d
```

### Build from Source

Requires **JDK 21** (uses the included Gradle wrapper):

```bash
./gradlew :stream-rec:build
```

The runnable JAR will be generated at `stream-rec/build/libs/stream-rec.jar`.

## Documentation

Please refer to the [documentation site](https://saojsm.github.io/stream-rec-NEW/) (hosted on GitHub Pages) for deployment guides, environment variables, naming rules, post-processing actions, and migration notes.

## Contributing

Issues and pull requests are welcome at [SAOJSM/stream-rec-NEW](https://github.com/SAOJSM/stream-rec-NEW).

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for details.

## Credits

- [Kotlin](https://kotlinlang.org/)
- [Ktor](https://ktor.io/)
- [FFmpeg](https://ffmpeg.org/)
- [SQLite](https://www.sqlite.org/index.html)
- [Streamlink](https://streamlink.github.io/)
- [ykdl](https://github.com/SeaHOH/ykdl)

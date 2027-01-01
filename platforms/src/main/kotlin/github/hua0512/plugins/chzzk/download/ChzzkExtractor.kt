/*
 * MIT License
 *
 * Stream-rec
 *
 * Copyright (c) 2027 SAOJSM (https://github.com/SAOJSM/stream-rec-NEW)
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package github.hua0512.plugins.chzzk.download

import com.github.michaelbull.result.*
import github.hua0512.data.media.MediaInfo
import github.hua0512.data.media.VideoFormat
import github.hua0512.data.stream.StreamInfo
import github.hua0512.plugins.base.Extractor
import github.hua0512.plugins.base.ExtractorError
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.*

/**
 * CHZZK (Naver) live stream extractor.
 */
class ChzzkExtractor(http: HttpClient, json: Json, override val url: String) : Extractor(http, json) {

  companion object {
    internal const val URL = "https://chzzk.naver.com"
    internal const val URL_REGEX = """https?://(?:www\.)?chzzk\.naver\.com/(?:live/)?([a-fA-F0-9]+)(?:[?#].*)?"""
    private const val LIVE_DETAIL_API = "https://api.chzzk.naver.com/service/v3/channels"
  }

  override val regexPattern: Regex = URL_REGEX.toRegex()

  private var channelId: String = ""
  private var liveContent: JsonObject? = null

  init {
    platformHeaders[HttpHeaders.Origin] = URL
    platformHeaders[HttpHeaders.Referrer] = "$URL/"
  }

  override fun match(): Result<String, ExtractorError> {
    channelId = ""
    return super.match().andThen {
      channelId = regexPattern.find(url)?.groupValues?.getOrNull(1) ?: ""
      if (channelId.isEmpty()) {
        Err(ExtractorError.InvalidExtractionUrl)
      } else {
        Ok(channelId)
      }
    }
  }

  override suspend fun isLive(): Result<Boolean, ExtractorError> {
    val apiResult = getResponse("$LIVE_DETAIL_API/$channelId/live-detail")
    if (apiResult.isErr) return apiResult.asErr()

    val body = kotlin.runCatching {
      json.parseToJsonElement(apiResult.unwrap().bodyAsText()).jsonObject
    }.getOrElse {
      return Err(ExtractorError.InvalidResponse("Failed to parse CHZZK live-detail response: ${it.message}"))
    }
    val content = body["content"]?.let { if (it is JsonObject) it else null } ?: return Ok(false)
    liveContent = content
    val status = content["status"]?.jsonPrimitive?.contentOrNull
    return Ok(status == "OPEN")
  }

  override suspend fun extract(): Result<MediaInfo, ExtractorError> {
    val liveResult = isLive()
    if (liveResult.isErr) return liveResult.asErr()
    val live = liveResult.unwrap()
    val mediaInfo = MediaInfo(URL, title = "", artist = "", coverUrl = "", artistImageUrl = "", live = live)
    if (!live) return Ok(mediaInfo)

    val content = liveContent ?: return Err(ExtractorError.InvalidResponse("Missing CHZZK live content"))
    val channel = content["channel"]?.jsonObject
    val artist = channel?.get("channelName")?.jsonPrimitive?.contentOrNull ?: channelId
    val artistImageUrl = channel?.get("channelImageUrl")?.jsonPrimitive?.contentOrNull ?: ""
    val title = content["liveTitle"]?.jsonPrimitive?.contentOrNull ?: ""
    val coverUrl = content["liveImageUrl"]?.jsonPrimitive?.contentOrNull?.replace("{type}", "1080") ?: ""

    val playbackRaw = content["livePlaybackJson"]?.jsonPrimitive?.contentOrNull
      ?: return Err(ExtractorError.InvalidResponse("Missing CHZZK livePlaybackJson"))
    val playback = runCatching { json.parseToJsonElement(playbackRaw).jsonObject }.getOrElse {
      return Err(ExtractorError.InvalidResponse("Failed to parse CHZZK livePlaybackJson: ${it.message}"))
    }
    val m3u8Url = playback["media"]?.jsonArray?.firstOrNull()?.jsonObject?.get("path")?.jsonPrimitive?.contentOrNull
      ?: return Err(ExtractorError.InvalidResponse("Missing CHZZK HLS stream path"))

    val hlsRes = getResponse(m3u8Url)
    if (hlsRes.isErr) return hlsRes.asErr()
    val hlsText = hlsRes.unwrap().bodyAsText()
    val prefix = m3u8Url.substringBefore('?').substringBeforeLast('/') + "/"
    val streams = parseHlsPlaylist(hlsText).map { list ->
      list.map { s -> if (s.url.startsWith("http")) s else s.copy(url = prefix + s.url) }
    }.getOrElse {
      listOf(StreamInfo(m3u8Url, format = VideoFormat.hls, quality = "source", bitrate = 0))
    }

    return Ok(
      mediaInfo.copy(
        title = title,
        artist = artist,
        coverUrl = coverUrl,
        artistImageUrl = artistImageUrl,
        streams = streams
      )
    )
  }
}

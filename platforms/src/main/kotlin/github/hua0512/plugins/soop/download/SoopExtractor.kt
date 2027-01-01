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

package github.hua0512.plugins.soop.download

import com.github.michaelbull.result.*
import github.hua0512.data.media.MediaInfo
import github.hua0512.data.media.VideoFormat
import github.hua0512.data.stream.StreamInfo
import github.hua0512.plugins.base.Extractor
import github.hua0512.plugins.base.ExtractorError
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.request.forms.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.*

/**
 * SOOP (formerly AfreecaTV) live stream extractor.
 */
class SoopExtractor(http: HttpClient, json: Json, override val url: String) : Extractor(http, json) {

  companion object {
    internal const val URL = "https://play.sooplive.com"
    internal const val URL_REGEX = """https?://(?:play|www|ch)\.sooplive\.(?:com|co\.kr)/([^/?#]+)(?:/(\d+))?(?:[?#].*)?"""
  }

  override val regexPattern: Regex = URL_REGEX.toRegex()

  private var bjId: String = ""
  private var roomPassword: String = ""
  private var domain: String = "sooplive.com"
  private var channelData: JsonObject? = null

  private val baseUrl get() = "https://play.$domain"
  private val playerLiveApi get() = "https://live.$domain/afreeca/player_live_api.php"
  private val streamAssignApi get() = "https://livestream-manager.$domain/broad_stream_assign.html"

  init {
    platformHeaders[HttpHeaders.Origin] = URL
    platformHeaders[HttpHeaders.Referrer] = "$URL/"
  }

  override fun match(): Result<String, ExtractorError> {
    bjId = ""
    return super.match().andThen {
      val match = regexPattern.find(url) ?: return@andThen Err(ExtractorError.InvalidExtractionUrl)
      bjId = match.groupValues[1]
      domain = if (url.contains("sooplive.co.kr")) "sooplive.co.kr" else "sooplive.com"
      platformHeaders[HttpHeaders.Origin] = baseUrl
      platformHeaders[HttpHeaders.Referrer] = "$baseUrl/"
      roomPassword = kotlin.runCatching { Url(url).parameters["pwd"].orEmpty() }.getOrDefault("")
      if (bjId.isEmpty()) {
        Err(ExtractorError.InvalidExtractionUrl)
      } else {
        Ok(bjId)
      }
    }
  }

  private suspend fun fetchPlayerLiveApi(type: String): Result<JsonObject, ExtractorError> {
    val apiResult = postResponse("$playerLiveApi?bjid=$bjId") {
      contentType(ContentType.Application.FormUrlEncoded)
      setBody(
        FormDataContent(
          Parameters.build {
            append("bid", bjId)
            append("bno", "")
            append("type", type)
            append("pwd", roomPassword)
            append("player_type", "html5")
            append("stream_type", "common")
            append("quality", "master")
            append("mode", "landing")
            append("from_api", "0")
            append("is_revive", "false")
          }
        )
      )
    }
    if (apiResult.isErr) return apiResult.asErr()
    return kotlin.runCatching {
      val text = apiResult.unwrap().bodyAsText()
      json.parseToJsonElement(text).jsonObject
    }.fold(
      onSuccess = { Ok(it) },
      onFailure = { Err(ExtractorError.InvalidResponse("Failed to parse SOOP player_live_api response: ${it.message}")) }
    )
  }

  override suspend fun isLive(): Result<Boolean, ExtractorError> {
    val res = fetchPlayerLiveApi("live")
    if (res.isErr) return res.asErr()
    val channel = res.unwrap()["CHANNEL"]?.jsonObject ?: return Ok(false)
    channelData = channel
    val resultCode = channel["RESULT"]?.jsonPrimitive?.intOrNull ?: 0
    return Ok(resultCode == 1)
  }

  override suspend fun extract(): Result<MediaInfo, ExtractorError> {
    val liveResult = isLive()
    if (liveResult.isErr) return liveResult.asErr()
    val live = liveResult.unwrap()
    val mediaInfo = MediaInfo(baseUrl, title = "", artist = "", coverUrl = "", artistImageUrl = "", live = live)
    if (!live) return Ok(mediaInfo)

    val channel = channelData ?: return Err(ExtractorError.InvalidResponse("Missing SOOP channel data"))
    val broadNo = channel["BNO"]?.jsonPrimitive?.contentOrNull
      ?: return Err(ExtractorError.InvalidResponse("Missing SOOP broadcast number (BNO)"))
    val bjNick = channel["BJNICK"]?.jsonPrimitive?.contentOrNull ?: bjId
    val title = channel["TITLE"]?.jsonPrimitive?.contentOrNull ?: ""
    val coverUrl = "https://liveimg.$domain/m/$broadNo"

    val aidRes = fetchPlayerLiveApi("aid")
    if (aidRes.isErr) return aidRes.asErr()
    val aidToken = aidRes.unwrap()["CHANNEL"]?.jsonObject?.get("AID")?.jsonPrimitive?.contentOrNull
      ?: return Err(ExtractorError.InvalidResponse("Missing SOOP AID token"))

    val cdnRes = getResponse(streamAssignApi) {
      parameter("return_type", "gcp_cdn")
      parameter("use_cors", "false")
      parameter("cors_origin_url", "play.$domain")
      parameter("broad_key", "$broadNo-common-master-hls")
    }
    if (cdnRes.isErr) return cdnRes.asErr()
    val cdnJson = kotlin.runCatching {
      json.parseToJsonElement(cdnRes.unwrap().bodyAsText()).jsonObject
    }.getOrElse {
      return Err(ExtractorError.InvalidResponse("Failed to parse SOOP CDN response: ${it.message}"))
    }
    val viewUrl = cdnJson["view_url"]?.jsonPrimitive?.contentOrNull
      ?: return Err(ExtractorError.InvalidResponse("Missing SOOP view_url"))

    val masterUrl = "$viewUrl?aid=$aidToken"
    val hlsRes = getResponse(masterUrl)
    if (hlsRes.isErr) return hlsRes.asErr()

    val hlsText = hlsRes.unwrap().bodyAsText()
    val prefix = viewUrl.substringBeforeLast('/') + "/"
    val streams = parseHlsPlaylist(hlsText).map { list ->
      list.map { stream ->
        if (stream.url.startsWith("http")) stream else stream.copy(url = prefix + stream.url)
      }
    }.getOrElse {
      listOf(StreamInfo(masterUrl, format = VideoFormat.hls, quality = "source", bitrate = 0))
    }

    return Ok(
      mediaInfo.copy(
        title = title,
        artist = "$bjNick-$bjId",
        coverUrl = coverUrl,
        streams = streams
      )
    )
  }
}

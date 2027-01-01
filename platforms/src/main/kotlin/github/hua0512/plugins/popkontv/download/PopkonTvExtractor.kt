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

package github.hua0512.plugins.popkontv.download

import com.github.michaelbull.result.*
import github.hua0512.data.media.MediaInfo
import github.hua0512.data.media.VideoFormat
import github.hua0512.data.stream.StreamInfo
import github.hua0512.plugins.base.Extractor
import github.hua0512.plugins.base.ExtractorError
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.*

/**
 * PopkonTV live stream extractor.
 */
class PopkonTvExtractor(http: HttpClient, json: Json, override val url: String) : Extractor(http, json) {

  companion object {
    internal const val URL = "https://www.popkontv.com"
    internal const val URL_REGEX = """https?://(?:www\.)?popkontv\.com/(?:channel/notices|live/view|channel/view|mc/)[^#]*"""
    private const val CLIENT_KEY = "Client FpAhe6mh8Qtz116OENBmRddbYVirNKasktdXQiuHfm88zRaFydTsFy63tzkdZY0u"
    private const val WATCH_API = "https://www.popkontv.com/api/proxy/broadcast/v1/castwatchonoff"
    private val NEXT_DATA_REGEX = """<script id="__NEXT_DATA__" type="application/json">(.*?)</script>""".toRegex()
    private val MC_NICK_REGEX = """"mcNickName":"([^"]+)"""".toRegex()
    private val MC_PATH_REGEX = """/mc/([^/?#]+)""".toRegex()
  }

  override val regexPattern: Regex = URL_REGEX.toRegex()

  var accessToken: String? = null
  var partnerCode: String = "P-00001"

  private var anchorId: String = ""
  private var roomPassword: String = ""
  private var roomData: JsonObject? = null
  private var anchorName: String = ""

  init {
    platformHeaders[HttpHeaders.Origin] = URL
    platformHeaders[HttpHeaders.Referrer] = "$URL/"
    platformHeaders["ClientKey"] = CLIENT_KEY
  }

  override fun match(): Result<String, ExtractorError> {
    anchorId = ""
    return super.match().andThen {
      val parsed = kotlin.runCatching { Url(url) }.getOrNull() ?: return@andThen Err(ExtractorError.InvalidExtractionUrl)
      anchorId = parsed.parameters["mcid"]
        ?: parsed.parameters["castId"]
        ?: MC_PATH_REGEX.find(url)?.groupValues?.getOrNull(1)
        ?: ""
      partnerCode = parsed.parameters["mcPartnerCode"]
        ?: parsed.parameters["partnerCode"]
        ?: partnerCode
      roomPassword = parsed.parameters["pwd"].orEmpty()
      if (anchorId.isEmpty()) {
        Err(ExtractorError.InvalidExtractionUrl)
      } else {
        Ok(anchorId)
      }
    }
  }

  override suspend fun isLive(): Result<Boolean, ExtractorError> {
    val liveUrl = "$URL/live/view?castId=$anchorId&partnerCode=$partnerCode"
    val htmlRes = getResponse(liveUrl)
    if (htmlRes.isErr) return htmlRes.asErr()
    val html = htmlRes.unwrap().bodyAsText()

    anchorName = MC_NICK_REGEX.find(html)?.groupValues?.getOrNull(1) ?: anchorId
    val nextDataRaw = NEXT_DATA_REGEX.find(html)?.groupValues?.getOrNull(1) ?: return Ok(false)
    val nextData = kotlin.runCatching { json.parseToJsonElement(nextDataRaw).jsonObject }.getOrNull() ?: return Ok(false)

    val mcData = nextData["props"]?.jsonObject
      ?.get("pageProps")?.jsonObject
      ?.get("mcData")?.jsonObject
      ?.get("data")?.jsonObject
      ?: return Ok(false)

    roomData = mcData
    val castStart = mcData["mc_castStartDate"]?.jsonPrimitive?.contentOrNull.orEmpty()
    val isPrivate = mcData["mc_isPrivate"]?.jsonPrimitive?.intOrNull ?: 0
    if (isPrivate != 0 && roomPassword.isEmpty()) {
      logger.error("$url is a password-protected private room")
      return Ok(false)
    }
    return Ok(castStart.isNotEmpty())
  }

  override suspend fun extract(): Result<MediaInfo, ExtractorError> {
    val liveResult = isLive()
    if (liveResult.isErr) return liveResult.asErr()
    val live = liveResult.unwrap()
    val mediaInfo = MediaInfo(URL, title = "", artist = anchorName, coverUrl = "", artistImageUrl = "", live = live)
    if (!live) return Ok(mediaInfo)

    val data = roomData ?: return Err(ExtractorError.InvalidResponse("Missing PopkonTV room data"))
    val castStartDate = data["mc_castStartDate"]?.jsonPrimitive?.contentOrNull.orEmpty()
    val mcSignId = data["mc_signId"]?.jsonPrimitive?.contentOrNull ?: anchorId
    val castType = data["castType"]?.jsonPrimitive?.intOrNull ?: 0
    val isPrivate = data["mc_isPrivate"]?.jsonPrimitive?.intOrNull ?: 0
    val title = data["castTitle"]?.jsonPrimitive?.contentOrNull ?: ""

    val payload = buildJsonObject {
      put("androidStore", 0)
      put("castCode", "$mcSignId-$castStartDate")
      put("castPartnerCode", partnerCode)
      put("castSignId", mcSignId)
      put("castType", castType)
      put("commandType", 0)
      put("exePath", 5)
      put("isSecret", isPrivate)
      put("partnerCode", partnerCode)
      put("password", roomPassword)
      put("signId", "")
      put("version", "4.6.2")
    }

    val watchRes = postResponse(WATCH_API) {
      contentType(ContentType.Application.Json)
      if (!accessToken.isNullOrBlank()) {
        header(HttpHeaders.Authorization, if (accessToken!!.startsWith("Bearer ")) accessToken else "Bearer $accessToken")
      }
      setBody(payload.toString())
    }
    if (watchRes.isErr) return watchRes.asErr()

    val watchJson = kotlin.runCatching {
      json.parseToJsonElement(watchRes.unwrap().bodyAsText()).jsonObject
    }.getOrElse {
      return Err(ExtractorError.InvalidResponse("Failed to parse PopkonTV watch response: ${it.message}"))
    }
    val statusCd = watchJson["statusCd"]?.jsonPrimitive?.contentOrNull
    if (statusCd != "L0000" && statusCd != "L0001") {
      val msg = watchJson["statusMsg"]?.jsonPrimitive?.contentOrNull ?: "statusCd=$statusCd"
      return Err(ExtractorError.InvalidResponse("PopkonTV stream request failed: $msg"))
    }

    val hlsUrl = watchJson["data"]?.jsonObject?.get("castHlsUrl")?.jsonPrimitive?.contentOrNull
      ?: return Err(ExtractorError.InvalidResponse("Missing PopkonTV castHlsUrl"))

    val streams = getResponse(hlsUrl).andThen { resp ->
      val text = resp.bodyAsText()
      val prefix = hlsUrl.substringBefore('?').substringBeforeLast('/') + "/"
      parseHlsPlaylist(text).map { list ->
        list.map { s -> if (s.url.startsWith("http")) s else s.copy(url = prefix + s.url) }
      }
    }.getOrElse {
      listOf(StreamInfo(hlsUrl, format = VideoFormat.hls, quality = "source", bitrate = 0))
    }

    return Ok(
      mediaInfo.copy(
        title = title,
        artist = "$anchorName-$anchorId",
        streams = streams
      )
    )
  }
}

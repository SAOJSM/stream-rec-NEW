/*
 * MIT License
 *
 * Stream-rec
 *
 * Copyright (c) 2025 hua0512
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

package github.hua0512.services

import github.hua0512.app.App
import github.hua0512.plugins.base.Extractor
import github.hua0512.plugins.base.IExtractorFactory
import github.hua0512.plugins.chzzk.download.ChzzkExtractor
import github.hua0512.plugins.pandatv.download.PandaTvExtractor
import github.hua0512.plugins.popkontv.download.PopkonTvExtractor
import github.hua0512.plugins.soop.download.SoopExtractor
import github.hua0512.plugins.twitch.download.TwitchExtractor
import github.hua0512.utils.mainLogger
import io.ktor.client.*
import io.ktor.http.*
import kotlinx.serialization.json.Json
import kotlin.reflect.KClass
import kotlin.reflect.full.primaryConstructor

class ExtractorFactory(val app: App, val client: HttpClient, val json: Json) : IExtractorFactory {


  val extractors = mapOf<String, KClass<*>>(
    "www.pandalive.co" to PandaTvExtractor::class,
    "www.pandalive.co.kr" to PandaTvExtractor::class,
    "www.twitch.tv" to TwitchExtractor::class,
    "play.sooplive.com" to SoopExtractor::class,
    "www.sooplive.com" to SoopExtractor::class,
    "ch.sooplive.com" to SoopExtractor::class,
    "play.sooplive.co.kr" to SoopExtractor::class,
    "www.sooplive.co.kr" to SoopExtractor::class,
    "ch.sooplive.co.kr" to SoopExtractor::class,
    "www.popkontv.com" to PopkonTvExtractor::class,
    "popkontv.com" to PopkonTvExtractor::class,
    "chzzk.naver.com" to ChzzkExtractor::class,
    "www.chzzk.naver.com" to ChzzkExtractor::class,
  )


  override fun getExtractorFromUrl(url: String, params: Map<String, List<String>>?): Extractor? {
    // for example www.twitch.tv
    val host = Url(url).host

    mainLogger.debug("host : $host")

    val extractor = extractors[host] ?: return null

    // TODO: Should migrate to use Ksp to generate the code instead of reflection, I hate it so much

    val extractorInstance = extractor.primaryConstructor?.let {
      it.call(client, json, url) as Extractor
    }
    return extractorInstance?.populateExtractorParams()
  }

  /**
   * Populates the extractor parameters based on the app configuration.
   */
  private fun Extractor.populateExtractorParams(): Extractor {
    when (this) {
      is TwitchExtractor -> {
        this.authToken = app.config.twitchConfig.authToken
      }
      is PopkonTvExtractor -> {
        this.accessToken = app.config.popkonTvConfig.accessToken
        this.partnerCode = app.config.popkonTvConfig.partnerCode ?: "P-00001"
      }
    }
    return this
  }


}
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
import github.hua0512.data.stream.StreamingPlatform
import github.hua0512.plugins.chzzk.download.Chzzk
import github.hua0512.plugins.chzzk.download.ChzzkExtractor
import github.hua0512.plugins.danmu.base.NoDanmu
import github.hua0512.plugins.download.base.IPlatformDownloaderFactory
import github.hua0512.plugins.pandatv.danmu.PandaTvDanmu
import github.hua0512.plugins.pandatv.download.PandaTv
import github.hua0512.plugins.pandatv.download.PandaTvExtractor
import github.hua0512.plugins.popkontv.download.PopkonTv
import github.hua0512.plugins.popkontv.download.PopkonTvExtractor
import github.hua0512.plugins.soop.download.Soop
import github.hua0512.plugins.soop.download.SoopExtractor
import github.hua0512.plugins.twitch.danmu.TwitchDanmu
import github.hua0512.plugins.twitch.download.Twitch
import github.hua0512.plugins.twitch.download.TwitchExtractor

/**
 * Platform downloader factory
 * TODO: Use KSP to generate this class
 * @author hua0512
 * @date : 2024/5/17 11:58
 */
object PlatformDownloaderFactory : IPlatformDownloaderFactory {

  override fun createDownloader(app: App, platform: StreamingPlatform, url: String) = when (platform) {
    StreamingPlatform.TWITCH -> Twitch(app, TwitchDanmu(app), TwitchExtractor(app.client, app.json, url))
    StreamingPlatform.PANDATV -> PandaTv(app, PandaTvDanmu(app), PandaTvExtractor(app.client, app.json, url))
    StreamingPlatform.SOOP -> Soop(app, NoDanmu(app), SoopExtractor(app.client, app.json, url))
    StreamingPlatform.POPKONTV -> PopkonTv(
      app,
      NoDanmu(app),
      PopkonTvExtractor(app.client, app.json, url).apply {
        accessToken = app.config.popkonTvConfig.accessToken
        partnerCode = app.config.popkonTvConfig.partnerCode ?: "P-00001"
      }
    )
    StreamingPlatform.CHZZK -> Chzzk(app, NoDanmu(app), ChzzkExtractor(app.client, app.json, url))
    else -> throw IllegalArgumentException("Platform not supported")
  }
}
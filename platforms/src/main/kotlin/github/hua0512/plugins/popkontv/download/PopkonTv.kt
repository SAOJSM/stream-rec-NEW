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

import github.hua0512.app.App
import github.hua0512.data.config.DownloadConfig.PopkonTvDownloadConfig
import github.hua0512.plugins.danmu.base.NoDanmu
import github.hua0512.plugins.download.base.HlsPlatformDownloader

/**
 * PopkonTV live stream downloader.
 */
class PopkonTv(
  app: App,
  override val danmu: NoDanmu,
  override val extractor: PopkonTvExtractor,
) : HlsPlatformDownloader<PopkonTvDownloadConfig>(app, danmu, extractor) {

  override fun getPlatformHeaders(): Map<String, String> = extractor.getRequestHeaders()

  override fun getProgramArgs(): List<String> = emptyList()
}

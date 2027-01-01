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

package github.hua0512.data.config

import github.hua0512.data.dto.GlobalPlatformConfig
import github.hua0512.data.dto.platform.*
import github.hua0512.data.platform.HlsQuality
import kotlinx.serialization.Serializable

/**
 * Global configuration classes for different platforms
 * @author hua0512
 * @date : 2024/5/4 14:45
 */

@Serializable
data class TwitchConfigGlobal(
  override val authToken: String = "",
  override val quality: HlsQuality = HlsQuality.Source,
  override val partedDownloadRetry: Int? = 10,
  override val cookies: String? = null,
  override val fetchDelay: Long? = 30,
  val skipAds: Boolean = false,
  val twitchProxyPlaylist: String? = null,
  val twitchProxyPlaylistExclude: String? = null,
  val twitchProxyPlaylistFallback: Boolean = true,
  override val downloadCheckInterval: Long? = null,
) : GlobalPlatformConfig, TwitchConfigDTO

@Serializable
data class PandaTvConfigGlobal(
  override val partedDownloadRetry: Int? = 10,
  override val cookies: String? = null,
  override val quality: HlsQuality = HlsQuality.Source,
  override val fetchDelay: Long? = 30,
  override val downloadCheckInterval: Long? = null,
) : GlobalPlatformConfig, PandaTvConfigDTO

@Serializable
data class SoopConfigGlobal(
  override val partedDownloadRetry: Int? = 10,
  override val cookies: String? = null,
  override val quality: HlsQuality = HlsQuality.Source,
  override val fetchDelay: Long? = 30,
  override val downloadCheckInterval: Long? = null,
) : GlobalPlatformConfig, SoopConfigDTO

@Serializable
data class PopkonTvConfigGlobal(
  override val partedDownloadRetry: Int? = 10,
  override val cookies: String? = null,
  override val accessToken: String? = null,
  override val partnerCode: String? = "P-00001",
  override val quality: HlsQuality = HlsQuality.Source,
  override val fetchDelay: Long? = 30,
  override val downloadCheckInterval: Long? = null,
) : GlobalPlatformConfig, PopkonTvConfigDTO

@Serializable
data class ChzzkConfigGlobal(
  override val partedDownloadRetry: Int? = 10,
  override val cookies: String? = null,
  override val quality: HlsQuality = HlsQuality.Source,
  override val fetchDelay: Long? = 30,
  override val downloadCheckInterval: Long? = null,
) : GlobalPlatformConfig, ChzzkConfigDTO
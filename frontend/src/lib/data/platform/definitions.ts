import { z } from "zod"
import { twitchRegex } from "@/src/lib/data/platform/twitch/constants"
import { pandatvRegex } from "@/src/lib/data/platform/pandatv/constants"
import { soopRegex } from "@/src/lib/data/platform/soop/constants"
import { popkontvRegex } from "@/src/lib/data/platform/popkontv/constants"
import { chzzkRegex } from "@/src/lib/data/platform/chzzk/constants"

export const globalPlatformConfig = z.object({
	cookies: z.string().nullish(),
	partedDownloadRetry: z.number().min(0).nullish(),
	fetchDelay: z.number().min(0).nullish(),
	downloadCheckInterval: z.number().min(0).nullish(),
})

export type GlobalPlatformConfig = z.infer<typeof globalPlatformConfig>

export enum PlatformType {
	TWITCH = "twitch",
	PANDATV = "pandatv",
	SOOP = "soop",
	POPKONTV = "popkontv",
	CHZZK = "chzzk",
	TEMPLATE = "template",
}

export const platformRegexes = [
	{ platformType: PlatformType.TWITCH, regex: twitchRegex },
	{ platformType: PlatformType.PANDATV, regex: pandatvRegex },
	{ platformType: PlatformType.SOOP, regex: soopRegex },
	{ platformType: PlatformType.POPKONTV, regex: popkontvRegex },
	{ platformType: PlatformType.CHZZK, regex: chzzkRegex },
]

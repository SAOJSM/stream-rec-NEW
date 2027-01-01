import { globalPlatformConfig } from "@/src/lib/data/platform/definitions"
import { z } from "zod"
import { baseDownloadConfig } from "@/src/lib/data/streams/definitions"
import { PandaTvQuality } from "@/src/lib/data/platform/pandatv/definitions"

export const popkonTvGlobalConfig = globalPlatformConfig.extend({
	quality: z.nativeEnum(PandaTvQuality).nullish(),
	accessToken: z.string().nullish(),
	partnerCode: z.string().nullish(),
})

export const popkonTvDownloadConfig = popkonTvGlobalConfig.merge(baseDownloadConfig)

export type PopkonTvGlobalConfig = z.infer<typeof popkonTvGlobalConfig>
export type PopkonTvDownloadConfig = z.infer<typeof popkonTvDownloadConfig>

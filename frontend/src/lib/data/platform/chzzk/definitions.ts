import { globalPlatformConfig } from "@/src/lib/data/platform/definitions"
import { z } from "zod"
import { baseDownloadConfig } from "@/src/lib/data/streams/definitions"
import { PandaTvQuality } from "@/src/lib/data/platform/pandatv/definitions"

export const chzzkGlobalConfig = globalPlatformConfig.extend({
	quality: z.nativeEnum(PandaTvQuality).nullish(),
})

export const chzzkDownloadConfig = chzzkGlobalConfig.merge(baseDownloadConfig)

export type ChzzkGlobalConfig = z.infer<typeof chzzkGlobalConfig>
export type ChzzkDownloadConfig = z.infer<typeof chzzkDownloadConfig>

import { globalPlatformConfig } from "@/src/lib/data/platform/definitions"
import { z } from "zod"
import { baseDownloadConfig } from "@/src/lib/data/streams/definitions"
import { PandaTvQuality } from "@/src/lib/data/platform/pandatv/definitions"

export const soopGlobalConfig = globalPlatformConfig.extend({
	quality: z.nativeEnum(PandaTvQuality).nullish(),
})

export const soopDownloadConfig = soopGlobalConfig.merge(baseDownloadConfig)

export type SoopGlobalConfig = z.infer<typeof soopGlobalConfig>
export type SoopDownloadConfig = z.infer<typeof soopDownloadConfig>

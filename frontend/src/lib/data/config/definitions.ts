import { z } from "zod"
import { twitchGlobalConfig } from "@/src/lib/data/platform/twitch/definitions"
import { pandaTvGlobalConfig } from "@/src/lib/data/platform/pandatv/definitions"
import { soopGlobalConfig } from "@/src/lib/data/platform/soop/definitions"
import { popkonTvGlobalConfig } from "@/src/lib/data/platform/popkontv/definitions"
import { chzzkGlobalConfig } from "@/src/lib/data/platform/chzzk/definitions"
import { engineConfigSchema } from "../engines/definitions"

export const globalConfigSchema = z.object({
	id: z.number(),
	engine: z.string({
		required_error: "Please select a download engine.",
	}),
	engineConfig: engineConfigSchema.optional(),
	danmu: z.boolean().default(true),
	deleteFilesAfterUpload: z.boolean().default(true),
	outputFolder: z
		.string({
			required_error: "Please enter a valid output folder.",
		})
		.optional(),
	outputFileName: z
		.string({
			required_error: "Please enter a valid output file name.",
		})
		.optional(),
	outputFileFormat: z
		.string({
			required_error: "Please select a output video extension.",
		})
		.optional(),
	minPartSize: z.number().nonnegative(),
	maxPartSize: z.number().nonnegative(),
	maxPartDuration: z.number().min(0).nullish(),
	maxConcurrentDownloads: z.number().min(1).optional(),
	maxConcurrentUploads: z.number().min(1).optional(),
	maxDownloadRetries: z.number().min(1).optional(),
	downloadRetryDelay: z.number().min(1).optional(),
	downloadCheckInterval: z.number().min(1).optional(),
	twitchConfig: twitchGlobalConfig.optional(),
	pandaTvConfig: pandaTvGlobalConfig.optional(),
	soopConfig: soopGlobalConfig.optional(),
	popkonTvConfig: popkonTvGlobalConfig.optional(),
	chzzkConfig: chzzkGlobalConfig.optional(),
	tlsVerification: z.boolean().default(true),
})

export type GlobalConfig = z.infer<typeof globalConfigSchema>

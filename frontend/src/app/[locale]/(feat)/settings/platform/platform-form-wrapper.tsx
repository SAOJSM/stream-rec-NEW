import PlatformForm from "@/src/app/[locale]/(feat)/settings/platform/platform-form"
import { GlobalConfig } from "@/src/lib/data/config/definitions"
import { useTranslations } from "next-intl"
import React from "react"
import { useTwitchQualityTranslations, useTwitchTranslations } from "@/src/app/hooks/translations/twitch-translations"
import {
	usePandaTvQualityTranslations,
	usePandaTvTranslations,
} from "@/src/app/hooks/translations/pandatv-translations"
import {
	useChzzkTranslations,
	usePopkonTvTranslations,
	useSoopTranslations,
} from "@/src/app/hooks/translations/intl-platform-translations"

type PlatformFormSuspenseProps = {
	configPromise: Promise<GlobalConfig>
}

export function PlatformFormWrapper({ configPromise }: PlatformFormSuspenseProps) {
	const config = React.use(configPromise)

	const twitchT = useTwitchTranslations()
	const twitchQualityOptions = useTwitchQualityTranslations()

	const pandaT = usePandaTvTranslations()
	const pandaQualityOptions = usePandaTvQualityTranslations()

	const soopT = useSoopTranslations()
	const popkonTvT = usePopkonTvTranslations()
	const chzzkT = useChzzkTranslations()

	const settingsT = useTranslations("SettingsPage")
	return (
		<PlatformForm
			defaultValues={config}
			twitchStrings={twitchT}
			twitchQualityOptions={twitchQualityOptions}
			pandaStrings={pandaT}
			pandaQualityOptions={pandaQualityOptions}
			soopStrings={soopT}
			popkonTvStrings={popkonTvT}
			chzzkStrings={chzzkT}
			save={settingsT("save")}
		/>
	)
}

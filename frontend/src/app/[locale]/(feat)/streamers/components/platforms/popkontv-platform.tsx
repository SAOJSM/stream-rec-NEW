import { useFormContext } from "react-hook-form"
import React from "react"
import { PopkonTvTabContent } from "@/src/app/[locale]/(feat)/settings/platform/tabs/popkontv-tab"
import { PandaTvQualityItem } from "@/src/app/hooks/translations/pandatv-translations"
import { PopkonTvTabString } from "@/src/app/hooks/translations/intl-platform-translations"

type PopkonTvPlatformFormProps = {
	allowNone?: boolean
	strings: PopkonTvTabString
	qualities: PandaTvQualityItem[]
}

export const PopkonTvPlatformForm = ({ allowNone, strings, qualities }: PopkonTvPlatformFormProps) => {
	const form = useFormContext()

	return (
		<PopkonTvTabContent
			controlPrefix={"downloadConfig"}
			control={form.control}
			strings={strings}
			qualityOptions={qualities}
			allowNone={allowNone}
		/>
	)
}

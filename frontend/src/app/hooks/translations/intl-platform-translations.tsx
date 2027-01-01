import { useTranslations } from "next-intl"
import { useMemo } from "react"
import { PlatformTabContentStrings } from "@/src/app/[locale]/(feat)/settings/platform/tabs/common-platform-tab"
import { useBaseGlobalPlatformTranslations } from "@/src/app/hooks/translations/base-global-platform-translation"
import { PandaTvTabString } from "@/src/app/hooks/translations/pandatv-translations"

export const useSoopTranslations = () => {
	const t = useTranslations("Soop")
	const baseTranslations = useBaseGlobalPlatformTranslations()
	return useMemo<PandaTvTabString>(
		() => ({
			...baseTranslations,
			platform: t("platform"),
			quality: t("quality"),
			qualityDescription: t("qualityDescription"),
			qualityPlaceholder: t("qualityPlaceholder"),
		}),
		[t, baseTranslations]
	)
}

export type PopkonTvTabString = {
	quality: string
	qualityPlaceholder: string
	qualityDescription: string
	accessToken: string
	accessTokenDescription: string
	partnerCode: string
	partnerCodeDescription: string
} & PlatformTabContentStrings

export const usePopkonTvTranslations = () => {
	const t = useTranslations("PopkonTv")
	const baseTranslations = useBaseGlobalPlatformTranslations()
	return useMemo<PopkonTvTabString>(
		() => ({
			...baseTranslations,
			platform: t("platform"),
			quality: t("quality"),
			qualityDescription: t("qualityDescription"),
			qualityPlaceholder: t("qualityPlaceholder"),
			accessToken: t("accessToken"),
			accessTokenDescription: t("accessTokenDescription"),
			partnerCode: t("partnerCode"),
			partnerCodeDescription: t("partnerCodeDescription"),
		}),
		[t, baseTranslations]
	)
}

export const useChzzkTranslations = () => {
	const t = useTranslations("Chzzk")
	const baseTranslations = useBaseGlobalPlatformTranslations()
	return useMemo<PandaTvTabString>(
		() => ({
			...baseTranslations,
			platform: t("platform"),
			quality: t("quality"),
			qualityDescription: t("qualityDescription"),
			qualityPlaceholder: t("qualityPlaceholder"),
		}),
		[t, baseTranslations]
	)
}

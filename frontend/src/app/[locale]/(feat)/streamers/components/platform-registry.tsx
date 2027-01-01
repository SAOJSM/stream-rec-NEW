import React, { lazy, Suspense } from "react"
import { PlatformType } from "@/src/lib/data/platform/definitions"
import { LoadingSkeleton } from "@/src/components/new-york/ui/loading-skeleton"
import { useStreamerFormTranslations } from "../hooks/use-streamer-form-translations"

const TwitchPlatformForm = lazy(() =>
	import("@/src/app/[locale]/(feat)/streamers/components/platforms/twitch-platform").then(mod => ({
		default: mod.TwitchPlatformForm,
	}))
)

const PandaTvPlatformForm = lazy(() =>
	import("@/src/app/[locale]/(feat)/streamers/components/platforms/pandalive-platform").then(mod => ({
		default: mod.PandaTvPlatformForm,
	}))
)

const PopkonTvPlatformForm = lazy(() =>
	import("@/src/app/[locale]/(feat)/streamers/components/platforms/popkontv-platform").then(mod => ({
		default: mod.PopkonTvPlatformForm,
	}))
)

const PlatformLoading = () => <LoadingSkeleton />

type PlatformComponentProps = {
	strings: ReturnType<typeof useStreamerFormTranslations>["platform"]
	allowNone?: boolean
}

export type PlatformRegistryItem = {
	component: React.ComponentType<any>
	getProps: (props: PlatformComponentProps) => any
}

export const platformRegistry: Record<string, PlatformRegistryItem> = {
	[PlatformType.TWITCH]: {
		component: TwitchPlatformForm,
		getProps: props => ({
			strings: props.strings.twitch,
			allowNone: props.allowNone,
			qualities: props.strings.twitchQuality,
		}),
	},
	[PlatformType.PANDATV]: {
		component: PandaTvPlatformForm,
		getProps: props => ({
			strings: props.strings.pandatv,
			allowNone: props.allowNone,
			qualities: props.strings.pandatvQuality,
		}),
	},
	[PlatformType.SOOP]: {
		component: PandaTvPlatformForm,
		getProps: props => ({
			strings: props.strings.soop,
			allowNone: props.allowNone,
			qualities: props.strings.pandatvQuality,
		}),
	},
	[PlatformType.POPKONTV]: {
		component: PopkonTvPlatformForm,
		getProps: props => ({
			strings: props.strings.popkontv,
			allowNone: props.allowNone,
			qualities: props.strings.pandatvQuality,
		}),
	},
	[PlatformType.CHZZK]: {
		component: PandaTvPlatformForm,
		getProps: props => ({
			strings: props.strings.chzzk,
			allowNone: props.allowNone,
			qualities: props.strings.pandatvQuality,
		}),
	},
}

export const PlatformForm = React.memo(
	({
		platform,
		strings,
		allowNone = true,
	}: {
		platform: PlatformType | string
		strings: ReturnType<typeof useStreamerFormTranslations>["platform"]
		allowNone?: boolean
	}) => {
		const platformKey = platform as PlatformType
		const platformConfig = platformRegistry[platformKey]

		if (!platformConfig) return null

		const { component: Component, getProps } = platformConfig
		const componentProps = getProps({ strings, allowNone })

		return (
			<Suspense fallback={<PlatformLoading />}>
				<Component {...componentProps} />
			</Suspense>
		)
	}
)

PlatformForm.displayName = "PlatformForm"

"use client"
import { Form } from "@/src/components/new-york/ui/form"
import { useForm, useFormState } from "react-hook-form"
import { zodResolver } from "@hookform/resolvers/zod"
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/src/components/new-york/ui/tabs"
import { PlatformType } from "@/src/lib/data/platform/definitions"
import { GlobalConfig, globalConfigSchema } from "@/src/lib/data/config/definitions"
import { toast } from "sonner"
import { updateConfig } from "@/src/lib/data/config/apis"
import { useRouter } from "@/src/i18n/routing"
import { LoadingButton } from "@/src/components/new-york/ui/loading-button"
import { TwitchTabContent } from "@/src/app/[locale]/(feat)/settings/platform/tabs/twitch-tab"
import { PandaTvTabContent } from "@/src/app/[locale]/(feat)/settings/platform/tabs/pandatv-tab"
import { PopkonTvTabContent } from "@/src/app/[locale]/(feat)/settings/platform/tabs/popkontv-tab"
import { TwitchQualityItem, TwitchTabString } from "@/src/app/hooks/translations/twitch-translations"
import { PandaTvQualityItem, PandaTvTabString } from "@/src/app/hooks/translations/pandatv-translations"
import { PopkonTvTabString } from "@/src/app/hooks/translations/intl-platform-translations"

export type PlatformFormValues = {
	defaultValues: GlobalConfig
	save: string
	twitchStrings: TwitchTabString
	twitchQualityOptions: TwitchQualityItem[]
	pandaStrings: PandaTvTabString
	pandaQualityOptions: PandaTvQualityItem[]
	soopStrings: PandaTvTabString
	popkonTvStrings: PopkonTvTabString
	chzzkStrings: PandaTvTabString
}

export default function PlatformForm({
	defaultValues,
	save,
	twitchStrings,
	twitchQualityOptions,
	pandaStrings,
	pandaQualityOptions,
	soopStrings,
	popkonTvStrings,
	chzzkStrings,
}: PlatformFormValues) {
	const form = useForm<GlobalConfig>({
		resolver: zodResolver(globalConfigSchema),
		defaultValues: defaultValues,
		mode: "onChange",
	})

	const router = useRouter()

	const { isSubmitting, isValid } = useFormState({ control: form.control })

	async function onSubmit(data: GlobalConfig) {
		toast.promise(updateConfig(data), {
			loading: "Updating config...",
			success: () => {
				router.refresh()
				return "Config updated"
			},
			error: error => toast.error(error.message),
		})
	}

	return (
		<Form {...form}>
			<form onSubmit={form.handleSubmit(onSubmit)} className='space-y-8'>
				<Tabs defaultValue={PlatformType.TWITCH}>
					<TabsList className='ml-auto'>
						<TabsTrigger value={PlatformType.TWITCH} className='text-zinc-600 dark:text-zinc-200'>
							{twitchStrings.platform}
						</TabsTrigger>
						<TabsTrigger value={PlatformType.PANDATV} className='text-zinc-600 dark:text-zinc-200'>
							{pandaStrings.platform}
						</TabsTrigger>
						<TabsTrigger value={PlatformType.SOOP} className='text-zinc-600 dark:text-zinc-200'>
							{soopStrings.platform}
						</TabsTrigger>
						<TabsTrigger value={PlatformType.POPKONTV} className='text-zinc-600 dark:text-zinc-200'>
							{popkonTvStrings.platform}
						</TabsTrigger>
						<TabsTrigger value={PlatformType.CHZZK} className='text-zinc-600 dark:text-zinc-200'>
							{chzzkStrings.platform}
						</TabsTrigger>
					</TabsList>

					<div>
						<TabsContent value={PlatformType.TWITCH}>
							<TwitchTabContent
								controlPrefix={"twitchConfig"}
								control={form.control}
								showCookies
								showTtvProxyRelated
								showPartedDownloadRetry
								showFetchDelay
								showSkipAds
								showDownloadCheckInterval={true}
								strings={twitchStrings}
								qualityOptions={twitchQualityOptions}
							/>
						</TabsContent>
						<TabsContent value={PlatformType.PANDATV}>
							<PandaTvTabContent
								controlPrefix={"pandaTvConfig"}
								control={form.control}
								showCookies
								showPartedDownloadRetry
								showFetchDelay
								showDownloadCheckInterval={true}
								qualityOptions={pandaQualityOptions}
								strings={pandaStrings}
							/>
						</TabsContent>
						<TabsContent value={PlatformType.SOOP}>
							<PandaTvTabContent
								controlPrefix={"soopConfig"}
								control={form.control}
								showCookies
								showPartedDownloadRetry
								showFetchDelay
								showDownloadCheckInterval={true}
								qualityOptions={pandaQualityOptions}
								strings={soopStrings}
							/>
						</TabsContent>
						<TabsContent value={PlatformType.POPKONTV}>
							<PopkonTvTabContent
								controlPrefix={"popkonTvConfig"}
								control={form.control}
								showCookies
								showPartedDownloadRetry
								showFetchDelay
								showDownloadCheckInterval={true}
								qualityOptions={pandaQualityOptions}
								strings={popkonTvStrings}
							/>
						</TabsContent>
						<TabsContent value={PlatformType.CHZZK}>
							<PandaTvTabContent
								controlPrefix={"chzzkConfig"}
								control={form.control}
								showCookies
								showPartedDownloadRetry
								showFetchDelay
								showDownloadCheckInterval={true}
								qualityOptions={pandaQualityOptions}
								strings={chzzkStrings}
							/>
						</TabsContent>
					</div>
				</Tabs>
				<LoadingButton loading={isSubmitting} disabled={!isValid} type='submit'>
					{save}
				</LoadingButton>
			</form>
		</Form>
	)
}

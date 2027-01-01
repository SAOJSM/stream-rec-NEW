import { FormControl, FormDescription, FormField, FormItem, FormLabel, FormMessage } from "@/src/components/new-york/ui/form"
import { Input } from "@/src/components/new-york/ui/input"
import Select from "@/src/app/components/empty-select"
import { SelectItem } from "@/src/components/new-york/ui/select"
import React from "react"
import {
	PlatformTabContent,
	PlatformTabContentProps,
} from "@/src/app/[locale]/(feat)/settings/platform/tabs/common-platform-tab"
import { PandaTvQualityItem } from "@/src/app/hooks/translations/pandatv-translations"
import { PopkonTvTabString } from "@/src/app/hooks/translations/intl-platform-translations"

type PopkonTvConfigProps = {
	allowNone?: boolean
	qualityOptions: PandaTvQualityItem[]
} & PlatformTabContentProps<PopkonTvTabString>

export const PopkonTvTabContent = ({
	controlPrefix,
	control,
	showFetchDelay,
	showCookies,
	showPartedDownloadRetry,
	showDownloadCheckInterval,
	qualityOptions,
	allowNone = false,
	strings,
}: PopkonTvConfigProps) => (
	<PlatformTabContent
		control={control}
		controlPrefix={controlPrefix}
		showCookies={showCookies}
		showPartedDownloadRetry={showPartedDownloadRetry}
		strings={strings}
		showFetchDelay={showFetchDelay}
		showDownloadCheckInterval={showDownloadCheckInterval}
	>
		<FormField
			control={control}
			name={controlPrefix ? `${controlPrefix}.quality` : "quality"}
			render={({ field }) => (
				<FormItem>
					<FormLabel>{strings.quality}</FormLabel>
					<Select
						defaultValue={field.value}
						onValueChange={field.onChange}
						placeholder={strings.qualityPlaceholder}
						allowNone={allowNone}
						options={qualityOptions.map(quality => (
							<SelectItem key={quality.quality} value={quality.quality}>
								{quality.description}
							</SelectItem>
						))}
					/>
					<FormDescription>{strings.qualityDescription}</FormDescription>
					<FormMessage />
				</FormItem>
			)}
		/>
		<FormField
			control={control}
			name={controlPrefix ? `${controlPrefix}.accessToken` : "accessToken"}
			render={({ field }) => (
				<FormItem>
					<FormLabel>{strings.accessToken}</FormLabel>
					<FormControl>
						<Input {...field} value={field.value ?? ""} />
					</FormControl>
					<FormDescription>{strings.accessTokenDescription}</FormDescription>
					<FormMessage />
				</FormItem>
			)}
		/>
		<FormField
			control={control}
			name={controlPrefix ? `${controlPrefix}.partnerCode` : "partnerCode"}
			render={({ field }) => (
				<FormItem>
					<FormLabel>{strings.partnerCode}</FormLabel>
					<FormControl>
						<Input {...field} value={field.value ?? ""} placeholder='P-00001' />
					</FormControl>
					<FormDescription>{strings.partnerCodeDescription}</FormDescription>
					<FormMessage />
				</FormItem>
			)}
		/>
	</PlatformTabContent>
)

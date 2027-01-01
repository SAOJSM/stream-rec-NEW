"use client"

import * as React from "react"
import { useTransition } from "react"
import { Globe, Check } from "lucide-react"
import { useLocale } from "next-intl"
import { usePathname, useRouter } from "@/src/i18n/routing"
import { Button } from "@/src/components/new-york/ui/button"
import {
	DropdownMenu,
	DropdownMenuContent,
	DropdownMenuItem,
	DropdownMenuTrigger,
} from "@/src/components/new-york/ui/dropdown-menu"
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from "@/src/components/new-york/ui/tooltip"

const LOCALE_OPTIONS = [
	{ id: "zh", label: "繁體中文" },
	{ id: "en", label: "English" },
] as const

export function LocaleToggle() {
	const currentLocale = useLocale()
	const router = useRouter()
	const pathname = usePathname()
	const [isPending, startTransition] = useTransition()

	const handleSelect = (locale: string) => {
		if (locale === currentLocale) return
		startTransition(() => {
			router.replace(pathname, { locale })
		})
	}

	return (
		<DropdownMenu>
			<TooltipProvider disableHoverableContent>
				<Tooltip delayDuration={100}>
					<TooltipTrigger asChild>
						<DropdownMenuTrigger asChild>
							<Button
								className='h-8 w-8 rounded-full bg-background'
								variant='outline'
								size='icon'
								disabled={isPending}
							>
								<Globe className='h-[1.1rem] w-[1.1rem]' />
								<span className='sr-only'>Switch Language</span>
							</Button>
						</DropdownMenuTrigger>
					</TooltipTrigger>
					<TooltipContent side='bottom'>
						{currentLocale === "zh" ? "切換語言" : "Switch Language"}
					</TooltipContent>
				</Tooltip>
			</TooltipProvider>
			<DropdownMenuContent align='end'>
				{LOCALE_OPTIONS.map(option => (
					<DropdownMenuItem
						key={option.id}
						onClick={() => handleSelect(option.id)}
						className='flex cursor-pointer items-center justify-between gap-3'
					>
						<span>{option.label}</span>
						{currentLocale === option.id && <Check className='h-4 w-4' />}
					</DropdownMenuItem>
				))}
			</DropdownMenuContent>
		</DropdownMenu>
	)
}

import {
    Menu,
    Circle,
    ChevronRight,
} from 'lucide-react'

import { useLocation } from 'react-router'

import { useBackendHealth } from '../../hooks/useHealth'

import {
    workspaceNavigation,
    systemNavigation,
} from '../../config/navigation'

interface HeaderProps {
    onMenuClick: () => void
    menuOpen: boolean
}

export default function Header({
                                   onMenuClick,
                                   menuOpen,
                               }: HeaderProps) {

    const location = useLocation()

    const backend = useBackendHealth()

    const allNavigation = [
        ...workspaceNavigation,
        ...systemNavigation,
    ]

    const dynamicPages = [

        {
            pattern:
                /^\/analyses\/\d+\/global-importance$/,
            label: 'Global SHAP Explainability',
        },

        {
            pattern:
                /^\/analyses\/\d+\/rankings$/,
            label: 'Risk Prioritization',
        },

        {
            pattern:
                /^\/analyses\/\d+$/,
            label: 'Analysis Details',
        },

        {
            pattern:
                /^\/datasets\/\d+$/,
            label: 'Dataset Details',
        },

        {
            pattern:
                /^\/models\/\d+$/,
            label: 'Model Details',
        },

    ]

    const currentPage =

        allNavigation.find(
            (item) => item.path === location.pathname,
        )?.label ??

        dynamicPages.find(
            (item) => item.pattern.test(location.pathname),
        )?.label ??

        'Workspace'

    const online =
        !backend.isError &&
        backend.data?.status === 'UP'

    const statusLabel = backend.isPending
        ? 'Checking backend'
        : online
            ? 'Backend online'
            : 'Backend unavailable'

    const statusColor = backend.isPending
        ? 'text-amber-500'
        : online
            ? 'text-emerald-500'
            : 'text-red-500'

    return (

        <header className="sticky top-0 z-30 flex h-16 items-center justify-between border-b border-slate-200 bg-white px-4 sm:px-6">

            <div className="flex min-w-0 items-center gap-3">

                <button
                    type="button"
                    onClick={onMenuClick}
                    aria-label="Open navigation menu"
                    aria-expanded={menuOpen}
                    aria-controls="application-sidebar"
                    className="rounded-lg p-2 text-slate-600 hover:bg-slate-100 lg:hidden"
                >

                    <Menu className="h-6 w-6" />

                </button>

                <div className="flex min-w-0 items-center gap-2 text-sm">

          <span className="hidden text-slate-400 sm:inline">
            Workspace
          </span>

                    <ChevronRight className="hidden h-4 w-4 text-slate-400 sm:block" />

                    <span className="truncate font-medium text-slate-700">
            {currentPage}
          </span>

                </div>

            </div>

            <div
                className="ml-3 flex shrink-0 items-center gap-2"
                role="status"
            >

                <Circle
                    className={`h-3 w-3 fill-current ${statusColor}`}
                />

                <span className="text-xs font-medium text-slate-600 sm:text-sm">
          {statusLabel}
        </span>

            </div>

        </header>
    )
}
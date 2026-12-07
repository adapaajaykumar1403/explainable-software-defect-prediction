import {
    LayoutDashboard,
    FolderOpen,
    Database,
    Brain,
    PlayCircle,
    History,
    Info,
} from 'lucide-react'

import type { LucideIcon } from 'lucide-react'

export interface NavigationItem {
    label: string
    path: string
    icon: LucideIcon
}

export const workspaceNavigation: NavigationItem[] = [
    {
        label: 'Overview',
        path: '/',
        icon: LayoutDashboard,
    },
    {
        label: 'Projects',
        path: '/projects',
        icon: FolderOpen,
    },
    {
        label: 'Datasets',
        path: '/datasets',
        icon: Database,
    },
    {
        label: 'Model Registry',
        path: '/models',
        icon: Brain,
    },
    {
        label: 'New Analysis',
        path: '/analyses/new',
        icon: PlayCircle,
    },
    {
        label: 'Analysis History',
        path: '/analyses',
        icon: History,
    },
]

export const systemNavigation: NavigationItem[] = [
    {
        label: 'About Framework',
        path: '/about',
        icon: Info,
    },
]
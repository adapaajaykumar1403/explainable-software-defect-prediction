import { Brain, X } from 'lucide-react'

import { Link, NavLink } from 'react-router'

import {
    workspaceNavigation,
    systemNavigation,
} from '../../config/navigation'

import type {
    NavigationItem,
} from '../../config/navigation'

interface SidebarProps {
    open: boolean
    onClose: () => void
}

interface NavigationGroupProps {
    title: string
    items: NavigationItem[]
    onNavigate: () => void
}

function NavigationGroup({
                             title,
                             items,
                             onNavigate,
                         }: NavigationGroupProps) {

    return (
        <div className="mb-7">

            <p className="mb-3 px-3 text-xs font-semibold uppercase tracking-wider text-slate-500">
                {title}
            </p>

            <nav className="space-y-1">

                {items.map((item) => {

                    const Icon = item.icon

                    return (
                        <NavLink
                            key={item.path}
                            to={item.path}
                            end
                            onClick={onNavigate}
                            className={({ isActive }) =>
                                [
                                    'flex items-center gap-3 rounded-lg px-3 py-3',
                                    'text-sm font-medium transition-colors',
                                    isActive
                                        ? 'bg-blue-600 text-white'
                                        : 'text-slate-300 hover:bg-slate-800 hover:text-white',
                                ].join(' ')
                            }
                        >

                            <Icon className="h-5 w-5 shrink-0" />

                            <span>{item.label}</span>

                        </NavLink>
                    )
                })}

            </nav>

        </div>
    )
}

export default function Sidebar({
                                    open,
                                    onClose,
                                }: SidebarProps) {

    return (
        <>

            {/* Mobile backdrop */}

            {open && (
                <button
                    type="button"
                    aria-label="Close navigation"
                    onClick={onClose}
                    className="fixed inset-0 z-40 bg-slate-950/50 lg:hidden"
                />
            )}

            {/* Sidebar */}

            <aside
                id="application-sidebar"
                className={[
                    'fixed inset-y-0 left-0 z-50',
                    'flex w-64 flex-col bg-slate-900 text-white',
                    'transition-transform duration-200',
                    'lg:translate-x-0',
                    open
                        ? 'translate-x-0'
                        : 'invisible -translate-x-full lg:visible',
                ].join(' ')}
            >

                <div className="flex items-center justify-between border-b border-slate-800 p-5">

                    <Link
                        to="/"
                        onClick={onClose}
                        className="flex items-center gap-3"
                    >

                        <div className="rounded-xl bg-blue-600 p-2.5">

                            <Brain className="h-6 w-6 text-white" />

                        </div>

                        <div>

                            <h1 className="text-xl font-bold">
                                DefectLens
                            </h1>

                            <p className="text-xs text-slate-400">
                                Explainable ML Platform
                            </p>

                        </div>

                    </Link>

                    <button
                        type="button"
                        aria-label="Close menu"
                        onClick={onClose}
                        className="rounded-md p-1 text-slate-400 hover:text-white lg:hidden"
                    >
                        <X className="h-5 w-5" />
                    </button>

                </div>

                <div className="flex-1 overflow-y-auto px-3 py-6">

                    <NavigationGroup
                        title="Workspace"
                        items={workspaceNavigation}
                        onNavigate={onClose}
                    />

                    <NavigationGroup
                        title="System"
                        items={systemNavigation}
                        onNavigate={onClose}
                    />

                </div>

                <footer className="border-t border-slate-800 p-5">

                    <p className="text-sm font-medium text-slate-300">
                        M.Tech Research Project
                    </p>

                    <p className="mt-1 text-xs text-slate-500">
                        Software Engineering
                    </p>

                    <p className="mt-1 text-xs text-slate-500">
                        JNTUH Hyderabad
                    </p>

                </footer>

            </aside>

        </>
    )
}
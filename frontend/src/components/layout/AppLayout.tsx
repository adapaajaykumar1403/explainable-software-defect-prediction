import { useEffect, useState } from 'react'

import { Outlet } from 'react-router'

import Sidebar from './Sidebar'

import Header from './Header'

export default function AppLayout() {

    const [sidebarOpen, setSidebarOpen] = useState(false)

    useEffect(() => {

        if (!sidebarOpen) {
            return
        }

        function handleEscape(event: KeyboardEvent) {

            if (event.key === 'Escape') {
                setSidebarOpen(false)
            }
        }

        window.addEventListener('keydown', handleEscape)

        return () => {
            window.removeEventListener(
                'keydown',
                handleEscape,
            )
        }

    }, [sidebarOpen])

    return (

        <div className="min-h-screen bg-slate-50">

            <Sidebar
                open={sidebarOpen}
                onClose={() => setSidebarOpen(false)}
            />

            <div className="min-w-0 lg:pl-64">

                <Header
                    menuOpen={sidebarOpen}
                    onMenuClick={() => setSidebarOpen(true)}
                />

                <main
                    id="main-content"
                    className="mx-auto max-w-400 p-4 sm:p-6 lg:p-8"
                >

                    <Outlet />

                </main>

            </div>

        </div>
    )
}
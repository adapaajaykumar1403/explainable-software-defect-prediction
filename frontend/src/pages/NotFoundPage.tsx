import { ArrowLeft } from 'lucide-react'

import { Link } from 'react-router'

export default function NotFoundPage() {

    return (

        <div className="flex min-h-[65vh] flex-col items-center justify-center text-center">

            <p className="text-7xl font-bold text-blue-600">
                404
            </p>

            <h1 className="mt-5 text-2xl font-bold text-slate-900">
                Page Not Found
            </h1>

            <p className="mt-3 max-w-md text-slate-500">

                The page you are looking for does not exist
                or may have been moved.

            </p>

            <Link
                to="/"
                className="mt-7 inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-sm font-medium text-white hover:bg-blue-700"
            >

                <ArrowLeft className="h-4 w-4" />

                Return to Overview

            </Link>

        </div>
    )
}
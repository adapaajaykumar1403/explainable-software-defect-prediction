import { Routes, Route } from 'react-router'

import AppLayout from '../components/layout/AppLayout'

import DashboardPage from '../pages/DashboardPage'

import PlaceholderPage from '../pages/PlaceholderPage'

import AboutPage from '../pages/AboutPage'

import NotFoundPage from '../pages/NotFoundPage'

export default function AppRoutes() {

    return (

        <Routes>

            <Route element={<AppLayout />}>

                <Route
                    index
                    element={<DashboardPage />}
                />

                <Route
                    path="projects"
                    element={
                        <PlaceholderPage
                            title="Projects"
                            description="Create and manage software projects."
                            phase="6.4"
                        />
                    }
                />

                <Route
                    path="datasets"
                    element={
                        <PlaceholderPage
                            title="Datasets"
                            description="Upload and manage software metric datasets."
                            phase="6.4"
                        />
                    }
                />

                <Route
                    path="models"
                    element={
                        <PlaceholderPage
                            title="Model Registry"
                            description="Explore available trained machine learning models."
                            phase="6.5"
                        />
                    }
                />

                <Route
                    path="analyses/new"
                    element={
                        <PlaceholderPage
                            title="New Analysis"
                            description="Execute defect prediction using a selected dataset and model."
                            phase="6.5"
                        />
                    }
                />

                <Route
                    path="analyses"
                    element={
                        <PlaceholderPage
                            title="Analysis History"
                            description="Explore previously executed software defect analyses."
                            phase="6.6"
                        />
                    }
                />

                <Route
                    path="about"
                    element={<AboutPage />}
                />

                <Route
                    path="*"
                    element={<NotFoundPage />}
                />

            </Route>

        </Routes>
    )
}
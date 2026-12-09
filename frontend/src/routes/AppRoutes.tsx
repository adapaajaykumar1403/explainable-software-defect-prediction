import {
    Routes,
    Route,
} from 'react-router'

import AppLayout from '../components/layout/AppLayout'

import DashboardPage from '../pages/DashboardPage'

import ProjectsPage from '../pages/ProjectsPage'

import DatasetsPage from '../pages/DatasetsPage'

import DatasetDetailsPage from '../pages/DatasetDetailsPage'

import ModelsPage from '../pages/ModelsPage'

import ModelDetailsPage from '../pages/ModelDetailsPage'

import NewAnalysisPage from '../pages/NewAnalysisPage'

import AnalysisDetailsPage from '../pages/AnalysisDetailsPage'

import AboutPage from '../pages/AboutPage'

import NotFoundPage from '../pages/NotFoundPage'

import AnalysisHistoryPage from '../pages/AnalysisHistoryPage'
import RiskRankingPage from '../pages/RiskRankingPage'
import GlobalImportancePage from '../pages/GlobalImportancePage'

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
                    element={<ProjectsPage />}
                />

                <Route
                    path="datasets"
                    element={<DatasetsPage />}
                />

                <Route
                    path="datasets/:datasetId"
                    element={<DatasetDetailsPage />}
                />

                <Route
                    path="models"
                    element={<ModelsPage />}
                />

                <Route
                    path="models/:modelId"
                    element={<ModelDetailsPage />}
                />

                <Route
                    path="analyses/new"
                    element={<NewAnalysisPage />}
                />

                <Route
                    path="analyses/:analysisId"
                    element={<AnalysisDetailsPage />}
                />

                <Route
                    path="analyses/:analysisId/rankings"
                    element={<RiskRankingPage />}
                />

                <Route
                    path="analyses/:analysisId/global-importance"
                    element={<GlobalImportancePage />}
                />

                <Route
                    path="analyses"
                    element={<AnalysisHistoryPage />}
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
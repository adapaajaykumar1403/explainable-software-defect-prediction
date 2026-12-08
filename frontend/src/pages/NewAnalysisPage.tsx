import PageHeader from '../components/common/PageHeader'

import AnalysisForm from '../components/analyses/AnalysisForm'

export default function NewAnalysisPage() {

    return (

        <div>

            <PageHeader
                title="New Analysis"
                description="Configure and execute an explainable software defect prediction analysis."
            />

            <AnalysisForm />

        </div>
    )
}
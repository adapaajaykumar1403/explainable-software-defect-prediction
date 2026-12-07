import { useState } from 'react'

import {
    Upload,
    FileSpreadsheet,
    X,
    LoaderCircle,
    Save,
    CheckCircle,
    Info,
} from 'lucide-react'

import { Link } from 'react-router'

import ErrorState from '../common/ErrorState'

import DatasetPreview from './DatasetPreview'

import {
    useDatasetPreview,
    useUploadDataset,
} from '../../hooks/useDatasets'

interface DatasetUploadFormProps {
    projectId: number
}

export default function DatasetUploadForm({
                                              projectId,
                                          }: DatasetUploadFormProps) {

    // File selection state

    const [file, setFile] = useState<File | null>(null)

    const [fileError, setFileError] = useState('')

    // Dataset metadata state

    const [datasetName, setDatasetName] = useState('')

    const [projectVersion, setProjectVersion] = useState('')

    const [saveError, setSaveError] = useState('')

    // React Query mutations

    const previewMutation = useDatasetPreview()

    const uploadMutation = useUploadDataset()

    // Combined loading state

    const busy =
        previewMutation.isPending ||
        uploadMutation.isPending

    // Extract the actual stored dataset
    // from the backend upload response wrapper.

    const uploadResult = uploadMutation.data

    const storedDataset = uploadResult?.dataset

    const isDuplicate = uploadResult?.duplicate === true

    // File selection and client-side validation

    function selectFile(selected: File | undefined) {

        if (busy) {
            return
        }

        previewMutation.reset()

        uploadMutation.reset()

        setFileError('')

        setSaveError('')

        setFile(null)

        setDatasetName('')

        setProjectVersion('')

        if (!selected) {
            return
        }

        if (!selected.name.toLowerCase().endsWith('.csv')) {

            setFileError('Please select a CSV file.')

            return
        }

        if (selected.size === 0) {

            setFileError('The selected file is empty.')

            return
        }

        setFile(selected)

        // Automatically suggest a dataset name
        // using the selected filename.

        setDatasetName(
            selected.name.replace(/\.csv$/i, ''),
        )
    }

    // Reset the complete upload workflow

    function clearFile() {

        if (busy) {
            return
        }

        setFile(null)

        setFileError('')

        setSaveError('')

        setDatasetName('')

        setProjectVersion('')

        previewMutation.reset()

        uploadMutation.reset()
    }

    // Validate and preview the selected dataset

    function validateDataset() {

        if (
            !file ||
            busy ||
            uploadMutation.isSuccess
        ) {
            return
        }

        uploadMutation.reset()

        setSaveError('')

        previewMutation.mutate(file)
    }

    // Persist the validated dataset

    function saveDataset() {

        if (
            !file ||
            !previewMutation.isSuccess ||
            busy ||
            uploadMutation.isSuccess
        ) {
            return
        }

        setSaveError('')

        if (
            !Number.isSafeInteger(projectId) ||
            projectId <= 0
        ) {

            setSaveError('Please select a valid project.')

            return
        }

        if (!datasetName.trim()) {

            setSaveError('Dataset name is required.')

            return
        }

        if (!projectVersion.trim()) {

            setSaveError('Project version is required.')

            return
        }

        uploadMutation.mutate({

            projectId,

            datasetName: datasetName.trim(),

            projectVersion: projectVersion.trim(),

            file,

        })
    }

    return (

        <div>

            {/* ==========================================
          SECTION 1: CSV FILE SELECTION
          ========================================== */}

            <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                <h2 className="text-lg font-semibold text-slate-800">
                    Upload Software Metrics
                </h2>

                <p className="mt-2 text-sm text-slate-500">

                    Select a CSV file containing the required
                    20 software engineering metrics.

                </p>

                {/* File selection area */}

                <label
                    className={[
                        'mt-5 flex flex-col items-center rounded-xl',
                        'border-2 border-dashed border-slate-300',
                        'bg-slate-50 p-8 text-center',
                        busy
                            ? 'cursor-not-allowed opacity-60'
                            : 'cursor-pointer hover:border-blue-400 hover:bg-blue-50',
                    ].join(' ')}
                >

                    <Upload className="mb-3 h-9 w-9 text-blue-600" />

                    <span className="text-sm font-semibold text-slate-700">

            Select CSV File

          </span>

                    <span className="mt-2 text-xs text-slate-500">

            Software metric datasets (.csv)

          </span>

                    <input
                        type="file"
                        accept=".csv,text/csv"
                        disabled={busy}
                        className="sr-only"
                        onChange={(event) => {

                            selectFile(event.target.files?.[0])

                            event.currentTarget.value = ''

                        }}
                    />

                </label>

                {/* Client-side file validation error */}

                {fileError && (

                    <p
                        role="alert"
                        className="mt-3 text-sm text-red-600"
                    >

                        {fileError}

                    </p>

                )}

                {/* Selected file information */}

                {file && (

                    <div className="mt-4 flex items-center gap-3 rounded-lg border border-slate-200 p-4">

                        <FileSpreadsheet className="h-7 w-7 shrink-0 text-emerald-600" />

                        <div className="min-w-0 flex-1">

                            <p className="break-all text-sm font-semibold text-slate-700">

                                {file.name}

                            </p>

                            <p className="mt-1 text-xs text-slate-500">

                                {(file.size / 1024).toFixed(2)} KB

                            </p>

                        </div>

                        <button
                            type="button"
                            onClick={clearFile}
                            disabled={busy}
                            aria-label="Remove selected file"
                            className="rounded-lg p-2 text-slate-400 hover:bg-slate-100 hover:text-red-600 disabled:cursor-not-allowed disabled:opacity-50"
                        >

                            <X className="h-5 w-5" />

                        </button>

                    </div>

                )}

                {/* Preview button */}

                <button
                    type="button"
                    onClick={validateDataset}
                    disabled={
                        !file ||
                        busy ||
                        uploadMutation.isSuccess
                    }
                    className="mt-5 inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-sm font-medium text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
                >

                    {previewMutation.isPending && (

                        <LoaderCircle className="h-4 w-4 animate-spin" />

                    )}

                    {previewMutation.isPending
                        ? 'Validating Dataset...'
                        : 'Validate and Preview'}

                </button>

                <p className="mt-3 text-xs text-slate-400">

                    Previewing a dataset does not create
                    a persistent dataset record.

                </p>

            </section>

            {/* ==========================================
          SECTION 2: PREVIEW API ERROR
          ========================================== */}

            {previewMutation.isError && (

                <div className="mt-6">

                    <ErrorState
                        error={previewMutation.error}
                        onRetry={validateDataset}
                    />

                </div>

            )}

            {/* ==========================================
          SECTION 3: VALIDATED DATASET PREVIEW
          ========================================== */}

            {previewMutation.isSuccess && (

                <div className="mt-6 space-y-6">

                    <DatasetPreview
                        preview={previewMutation.data}
                    />

                    {/* ======================================
              SECTION 4: SAVE DATASET FORM
              ====================================== */}

                    {!uploadMutation.isSuccess && (

                        <section className="rounded-xl border border-slate-200 bg-white p-6 shadow-sm">

                            <div className="flex items-center gap-3">

                                <Save className="h-6 w-6 text-blue-600" />

                                <h2 className="text-lg font-semibold text-slate-900">

                                    Save Validated Dataset

                                </h2>

                            </div>

                            <p className="mt-2 text-sm text-slate-500">

                                Save the validated software metrics
                                under the selected project.

                            </p>

                            <div className="mt-5 grid grid-cols-1 gap-5 md:grid-cols-2">

                                {/* Dataset name */}

                                <div>

                                    <label
                                        htmlFor="dataset-name"
                                        className="mb-2 block text-sm font-medium text-slate-700"
                                    >

                                        Dataset Name *

                                    </label>

                                    <input
                                        id="dataset-name"
                                        type="text"
                                        value={datasetName}
                                        disabled={busy}
                                        onChange={(event) =>
                                            setDatasetName(event.target.value)
                                        }
                                        placeholder="Apache Ant 1.7"
                                        className="w-full rounded-lg border border-slate-300 px-4 py-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100"
                                    />

                                </div>

                                {/* Project version */}

                                <div>

                                    <label
                                        htmlFor="project-version"
                                        className="mb-2 block text-sm font-medium text-slate-700"
                                    >

                                        Project Version *

                                    </label>

                                    <input
                                        id="project-version"
                                        type="text"
                                        value={projectVersion}
                                        disabled={busy}
                                        onChange={(event) =>
                                            setProjectVersion(event.target.value)
                                        }
                                        placeholder="1.7"
                                        className="w-full rounded-lg border border-slate-300 px-4 py-3 text-sm outline-none focus:border-blue-500 focus:ring-2 focus:ring-blue-100 disabled:bg-slate-100"
                                    />

                                </div>

                            </div>

                            {/* Client-side save validation error */}

                            {saveError && (

                                <p
                                    role="alert"
                                    className="mt-4 text-sm text-red-600"
                                >

                                    {saveError}

                                </p>

                            )}

                            {/* Backend upload error */}

                            {uploadMutation.isError && (

                                <div className="mt-4">

                                    <ErrorState
                                        error={uploadMutation.error}
                                    />

                                    <p className="mt-3 text-xs text-slate-500">

                                        If the request timed out or returned
                                        an unexpected response, check the
                                        stored dataset list before submitting
                                        again.

                                    </p>

                                </div>

                            )}

                            {/* Save button */}

                            <button
                                type="button"
                                onClick={saveDataset}
                                disabled={
                                    busy ||
                                    !datasetName.trim() ||
                                    !projectVersion.trim()
                                }
                                className="mt-5 inline-flex items-center gap-2 rounded-lg bg-blue-600 px-5 py-3 text-sm font-medium text-white hover:bg-blue-700 disabled:cursor-not-allowed disabled:opacity-50"
                            >

                                {uploadMutation.isPending ? (

                                    <LoaderCircle className="h-4 w-4 animate-spin" />

                                ) : (

                                    <Save className="h-4 w-4" />

                                )}

                                {uploadMutation.isPending
                                    ? 'Saving Dataset...'
                                    : 'Save Dataset'}

                            </button>

                            <p className="mt-3 text-xs text-slate-400">

                                The backend validates the CSV again
                                before storing the dataset and its
                                software components.

                            </p>

                        </section>

                    )}

                    {/* ======================================
              SECTION 5: UPLOAD RESULT
              NEW DATASET OR EXISTING DUPLICATE
              ====================================== */}

                    {uploadMutation.isSuccess &&
                        uploadResult &&
                        storedDataset && (

                            <section
                                role="status"
                                className={
                                    isDuplicate

                                        ? 'rounded-xl border border-amber-200 bg-amber-50 p-6'

                                        : 'rounded-xl border border-emerald-200 bg-emerald-50 p-6'
                                }
                            >

                                {/* Result heading */}

                                <div className="flex items-center gap-3">

                                    {isDuplicate ? (

                                        <Info className="h-6 w-6 shrink-0 text-amber-600" />

                                    ) : (

                                        <CheckCircle className="h-6 w-6 shrink-0 text-emerald-600" />

                                    )}

                                    <h3
                                        className={
                                            isDuplicate

                                                ? 'text-lg font-semibold text-amber-800'

                                                : 'text-lg font-semibold text-emerald-800'
                                        }
                                    >

                                        {isDuplicate
                                            ? 'Dataset Already Exists'
                                            : 'Dataset Saved Successfully'}

                                    </h3>

                                </div>

                                {/* Actual backend response message */}

                                <p
                                    className={
                                        isDuplicate

                                            ? 'mt-3 text-sm text-amber-700'

                                            : 'mt-3 text-sm text-emerald-700'
                                    }
                                >

                                    {uploadResult.message}

                                </p>

                                {/* Stored dataset metadata */}

                                <div className="mt-5 grid grid-cols-1 gap-5 rounded-lg border border-slate-200 bg-white p-5 sm:grid-cols-2">

                                    <div>

                                        <p className="text-xs text-slate-500">

                                            Dataset Name

                                        </p>

                                        <p className="mt-1 break-words font-semibold text-slate-800">

                                            {storedDataset.dataset_name}

                                        </p>

                                    </div>

                                    <div>

                                        <p className="text-xs text-slate-500">

                                            {isDuplicate
                                                ? 'Existing Dataset ID'
                                                : 'Dataset ID'}

                                        </p>

                                        <p className="mt-1 font-semibold text-slate-800">

                                            {storedDataset.id}

                                        </p>

                                    </div>

                                    <div>

                                        <p className="text-xs text-slate-500">

                                            Total Components

                                        </p>

                                        <p className="mt-1 font-semibold text-slate-800">

                                            {storedDataset.total_components}

                                        </p>

                                    </div>

                                    <div>

                                        <p className="text-xs text-slate-500">

                                            Project Version

                                        </p>

                                        <p className="mt-1 break-words font-semibold text-slate-800">

                                            {storedDataset.project_version}

                                        </p>

                                    </div>

                                    <div>

                                        <p className="text-xs text-slate-500">

                                            Actual Defective

                                        </p>

                                        <p className="mt-1 font-semibold text-red-600">

                                            {storedDataset.actual_defective ?? 'Unknown'}

                                        </p>

                                    </div>

                                    <div>

                                        <p className="text-xs text-slate-500">

                                            Actual Non-defective

                                        </p>

                                        <p className="mt-1 font-semibold text-emerald-600">

                                            {storedDataset.actual_non_defective ?? 'Unknown'}

                                        </p>

                                    </div>

                                    <div>

                                        <p className="text-xs text-slate-500">

                                            Ground-truth Labels

                                        </p>

                                        <p className="mt-1 font-semibold text-slate-800">

                                            {storedDataset.actual_labels_available
                                                ? 'Available'
                                                : 'Not Available'}

                                        </p>

                                    </div>

                                    <div>

                                        <p className="text-xs text-slate-500">

                                            Metric Schema

                                        </p>

                                        <p className="mt-1 break-words font-semibold text-slate-800">

                                            {storedDataset.metric_schema_version}

                                        </p>

                                    </div>

                                </div>

                                {/* Duplicate information */}

                                {isDuplicate && (

                                    <div className="mt-4 rounded-lg border border-amber-200 bg-white/60 p-4">

                                        <p className="text-sm leading-relaxed text-amber-800">

                                            An identical dataset already exists
                                            in this project. The existing dataset
                                            has been returned.

                                            No new dataset or software component
                                            records were created.

                                        </p>

                                    </div>

                                )}

                                {/* New dataset information */}

                                {!isDuplicate && (

                                    <p className="mt-4 text-sm text-emerald-700">

                                        The dataset and its software components
                                        have been stored successfully and are
                                        ready for defect prediction.

                                    </p>

                                )}

                                {/* Result actions */}

                                <div className="mt-5 flex flex-wrap gap-3">

                                    <Link
                                        to={`/datasets/${storedDataset.id}`}
                                        className="rounded-lg bg-blue-600 px-4 py-2.5 text-sm font-medium text-white hover:bg-blue-700"
                                    >

                                        {isDuplicate
                                            ? 'View Existing Dataset'
                                            : 'View Stored Dataset'}

                                    </Link>

                                    <button
                                        type="button"
                                        onClick={clearFile}
                                        className="rounded-lg border border-slate-300 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 hover:bg-slate-100"
                                    >

                                        Upload Another Dataset

                                    </button>

                                </div>

                            </section>

                        )}

                </div>

            )}

        </div>
    )
}
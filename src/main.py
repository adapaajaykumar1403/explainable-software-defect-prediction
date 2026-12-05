from matplotlib.pylab import identity
import pandas as pd
import shap

from fastapi import HTTPException

from schemas import (
    PredictionRequest,
    PredictionResponse,
    PredictionResult,
    PrioritizationResult,
    PrioritizationResponse,
    ExplanationRequest,
    ExplanationResponse,
    FeatureContribution,
    GlobalFeatureImportance,
    GlobalImportanceResponse
)

from model_identity import (
    read_artifact_fingerprints,
    build_model_identity
)

from contextlib import asynccontextmanager

from fastapi import FastAPI, Request

from fastapi.responses import JSONResponse

from predictor import DefectPredictor
from explainer import DefectExplainer


@asynccontextmanager
async def lifespan(app: FastAPI):

    # Initialize ML modules during application startup
    print("Initializing ML service...")

    fingerprints_before = read_artifact_fingerprints()

    predictor = DefectPredictor()
    explainer = DefectExplainer(predictor)

    # Store objects in application state
    app.state.predictor = predictor
    app.state.explainer = explainer

    print("Random Forest model loaded successfully!")
    print("SHAP explainer initialized successfully!")
    print("ML service is ready!")

    identity = build_model_identity(
        fingerprints_before
    )

    fingerprints_after = read_artifact_fingerprints()

    if fingerprints_before != fingerprints_after:

        raise RuntimeError(
            "Model artifacts changed during startup"
        )

    app.state.model_identity = identity

    app.state.explanation_identity = {
    "explainer_method": "TreeExplainer",
    "explainer_version": shap.__version__,
    "output_space": "PROBABILITY",
    "explanation_schema_version": "shap-probability-v1"
}

    yield

    # Application shutdown
    print("Shutting down ML service...")


# Create FastAPI application
app = FastAPI(
    title="Software Defect Prediction API",
    description=(
        "Explainable Machine Learning API for "
        "software defect prediction and prioritization"
    ),
    version="1.0.0",
    lifespan=lifespan
)



@app.middleware("http")
async def verify_model_identity(
        request: Request,
        call_next
):

    protected_paths = {
        "/prioritize",
        "/explain",
        "/global-importance"
    }

    if (
        request.url.path not in protected_paths
        or request.method != "POST"
    ):
        return await call_next(request)

    identity = request.app.state.model_identity

    identity_headers = {
        "X-Model-Key": identity["model_key"],
        "X-Model-Version": identity["model_version"],
        "X-Artifact-SHA256": identity["artifact_sha256"],
        "X-Config-SHA256": identity["config_sha256"]
    }

    identity_requested = any(
        request.headers.get(header) is not None
        for header in identity_headers
    )

    if identity_requested:

        for header, expected in identity_headers.items():

            supplied = request.headers.get(header)

            if supplied != expected:

                return JSONResponse(
                    status_code=409,
                    content={
                        "detail": (
                            "Requested model identity does "
                            "not match the deployed model"
                        )
                    }
                )

    is_explanation_request = (
        request.url.path in {
            "/explain",
            "/global-importance"
        }
    )

    explanation_headers = {}

    if is_explanation_request:

        explanation_identity = (
            request.app.state.explanation_identity
        )

        explanation_headers = {
            "X-Explainer-Method":
                explanation_identity["explainer_method"],

            "X-Explainer-Version":
                explanation_identity["explainer_version"],

            "X-Explanation-Output-Space":
                explanation_identity["output_space"],

            "X-Explanation-Schema-Version":
                explanation_identity[
                    "explanation_schema_version"
                ]
        }

    response = await call_next(request)

    if 200 <= response.status_code < 300:

        for header, value in identity_headers.items():

            response.headers[header] = value

        for header, value in explanation_headers.items():

            response.headers[header] = value

    return response


@app.get("/")
def root():

    return {
        "message": "Software Defect Prediction ML Service",
        "version": "1.0.0",
        "documentation": "/docs"
    }


@app.get("/health")
def health(request: Request):

    return {
        "status": "UP",
        "service": "Software Defect Prediction ML Service",
        "model_loaded": hasattr(
            request.app.state, "predictor"
        ),
        "explainer_loaded": hasattr(
            request.app.state, "explainer"
        )
    }


@app.get("/model-info")
def model_info(request: Request):

    predictor = request.app.state.predictor

    existing_model_info = {
        "model_name": predictor.config["model_name"],
        "training_dataset": (
            predictor.config["training_dataset"]
        ),
        "number_of_features": len(predictor.features),
        "features": predictor.features,
        "classification_threshold": predictor.threshold,
        "class_labels": predictor.config["class_labels"],
    }

    return {
        **existing_model_info,
        **request.app.state.model_identity,
    }


def components_to_dataframe(components):

    rows = []

    for component in components:

        row = {
            "name.1": component.component,
            **component.metrics.model_dump()
        }

        rows.append(row)

    return pd.DataFrame(rows)



@app.post(
    "/predict",
    response_model=PredictionResponse
)
def predict_defects(
    payload: PredictionRequest,
    request: Request
):

    predictor = request.app.state.predictor

    try:

        # Convert JSON input into a DataFrame
        data = components_to_dataframe(
            payload.components
        )

        # Generate predictions
        predictions = predictor.predict(data)

        # Convert prediction rows into response objects
        results = []

        for row in predictions.to_dict(
            orient="records"
        ):

            results.append(
                PredictionResult(
                    component=str(row["Component"]),
                    defect_probability=float(
                        row["Defect_Probability"]
                    ),
                    predicted_defect=int(
                        row["Predicted_Defect"]
                    ),
                    prediction_label=str(
                        row["Prediction_Label"]
                    )
                )
            )

        defective_count = sum(
            result.predicted_defect
            for result in results
        )

        return PredictionResponse(
            model_name=predictor.config["model_name"],
            classification_threshold=predictor.threshold,
            total_components=len(results),
            predicted_defective=defective_count,
            predicted_non_defective=(
                len(results) - defective_count
            ),
            predictions=results
        )

    except (ValueError, TypeError) as error:

        raise HTTPException(
            status_code=400,
            detail=str(error)
        ) from error



@app.post(
    "/prioritize",
    response_model=PrioritizationResponse
)
def prioritize_defects(
    payload: PredictionRequest,
    request: Request
):

    predictor = request.app.state.predictor

    try:

        # Convert request into a DataFrame
        data = components_to_dataframe(
            payload.components
        )

        # Generate ranked predictions
        ranked_data = predictor.prioritize(data)

        results = []

        # Convert DataFrame rows into response objects
        for row in ranked_data.to_dict(
            orient="records"
        ):

            results.append(
                PrioritizationResult(
                    risk_rank=int(
                        row["Risk_Rank"]
                    ),
                    component=str(
                        row["Component"]
                    ),
                    defect_probability=float(
                        row["Defect_Probability"]
                    ),
                    predicted_defect=int(
                        row["Predicted_Defect"]
                    ),
                    prediction_label=str(
                        row["Prediction_Label"]
                    )
                )
            )

        defective_count = sum(
            result.predicted_defect
            for result in results
        )

        return PrioritizationResponse(
            model_name=predictor.config["model_name"],
            classification_threshold=predictor.threshold,
            total_components=len(results),
            predicted_defective=defective_count,
            predicted_non_defective=(
                len(results) - defective_count
            ),
            rankings=results
        )

    except (ValueError, TypeError) as error:

        raise HTTPException(
            status_code=400,
            detail=str(error)
        ) from error



@app.post(
    "/explain",
    response_model=ExplanationResponse
)
def explain_defect(
    payload: ExplanationRequest,
    request: Request
):

    predictor = request.app.state.predictor
    explainer = request.app.state.explainer

    # Convert single component into a DataFrame
    data = components_to_dataframe(
        [payload.component]
    )

    # Generate prediction and SHAP explanation
    result = explainer.explain_component(data)

    # Convert contributions into response objects
    contributions = [
        FeatureContribution(**contribution)
        for contribution in result["feature_contributions"]
    ]

    return ExplanationResponse(
        component=result["component"],

        model_name=predictor.config["model_name"],

        classification_threshold=predictor.threshold,

        defect_probability=result["defect_probability"],

        predicted_defect=result["predicted_defect"],

        prediction_label=result["prediction_label"],

        base_value=result["base_value"],

        reconstructed_probability=(
            result["reconstructed_probability"]
        ),

        explanation_valid=result["explanation_valid"],

        feature_contributions=contributions
    )



@app.post(
    "/global-importance",
    response_model=GlobalImportanceResponse
)
def global_importance(
    payload: PredictionRequest,
    request: Request
):

    predictor = request.app.state.predictor
    explainer = request.app.state.explainer

    # Convert incoming components into a DataFrame
    data = components_to_dataframe(
        payload.components
    )

    # Calculate global SHAP feature importance
    importance_df = explainer.global_feature_importance(
        data
    )

    # Convert importance values into response objects
    results = []

    for rank, row in enumerate(
        importance_df.to_dict(orient="records"),
        start=1
    ):

        results.append(
            GlobalFeatureImportance(
                rank=rank,

                feature=str(
                    row["Feature"]
                ),

                mean_absolute_shap=float(
                    row["Mean_Absolute_SHAP"]
                )
            )
        )

    return GlobalImportanceResponse(
        model_name=predictor.config["model_name"],

        training_dataset=(
            predictor.config["training_dataset"]
        ),

        total_components=len(data),

        number_of_features=len(predictor.features),

        importance_method="Mean Absolute SHAP",

        feature_importance=results
    )

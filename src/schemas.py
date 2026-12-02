
from pydantic import BaseModel, ConfigDict, Field, FiniteFloat


class SoftwareMetrics(BaseModel):

    # Reject unexpected fields
    model_config = ConfigDict(extra="forbid")

    wmc: FiniteFloat
    dit: FiniteFloat
    noc: FiniteFloat
    cbo: FiniteFloat
    rfc: FiniteFloat
    lcom: FiniteFloat
    ca: FiniteFloat
    ce: FiniteFloat
    npm: FiniteFloat
    lcom3: FiniteFloat
    loc: FiniteFloat
    dam: FiniteFloat
    moa: FiniteFloat
    mfa: FiniteFloat
    cam: FiniteFloat
    ic: FiniteFloat
    cbm: FiniteFloat
    amc: FiniteFloat
    max_cc: FiniteFloat
    avg_cc: FiniteFloat


class ComponentInput(BaseModel):

    model_config = ConfigDict(extra="forbid")

    component: str = Field(
        min_length=1,
        max_length=500
    )

    metrics: SoftwareMetrics


class PredictionRequest(BaseModel):

    model_config = ConfigDict(extra="forbid")

    components: list[ComponentInput] = Field(
        min_length=1,
        max_length=1000
    )


class PredictionResult(BaseModel):

    component: str

    defect_probability: float = Field(
        ge=0,
        le=1
    )

    predicted_defect: int = Field(
        ge=0,
        le=1
    )

    prediction_label: str


class PredictionResponse(BaseModel):

    model_name: str

    classification_threshold: float

    total_components: int

    predicted_defective: int

    predicted_non_defective: int

    predictions: list[PredictionResult]



class PrioritizationResult(PredictionResult):

    risk_rank: int = Field(ge=1)


class PrioritizationResponse(BaseModel):

    model_name: str

    classification_threshold: float

    total_components: int

    predicted_defective: int

    predicted_non_defective: int

    rankings: list[PrioritizationResult]



class ExplanationRequest(BaseModel):

    model_config = ConfigDict(extra="forbid")

    component: ComponentInput


class FeatureContribution(BaseModel):

    feature: str

    feature_value: FiniteFloat

    shap_value: FiniteFloat

    absolute_shap: FiniteFloat = Field(ge=0)

    impact: str


class ExplanationResponse(PredictionResult):

    model_name: str

    classification_threshold: float

    base_value: FiniteFloat

    reconstructed_probability: FiniteFloat

    explanation_valid: bool

    feature_contributions: list[FeatureContribution]



class GlobalFeatureImportance(BaseModel):

    rank: int = Field(ge=1)

    feature: str

    mean_absolute_shap: FiniteFloat = Field(ge=0)


class GlobalImportanceResponse(BaseModel):

    model_name: str

    training_dataset: str

    total_components: int

    number_of_features: int

    importance_method: str

    feature_importance: list[GlobalFeatureImportance]

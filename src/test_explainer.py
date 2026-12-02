
from pathlib import Path

import pandas as pd

from predictor import DefectPredictor
from explainer import DefectExplainer


# Locate project directory
project_dir = Path(__file__).resolve().parent.parent

# Load dataset
dataset_path = (
    project_dir / "dataset" / "raw" / "ant-1.7.csv"
)

df = pd.read_csv(dataset_path)

# Initialize predictor and explainer
predictor = DefectPredictor()

explainer = DefectExplainer(predictor)

print("Predictor loaded successfully!")
print("SHAP explainer initialized successfully!")

# Select our previously analyzed component
component_name = (
    "org.apache.tools.ant.types.RedirectorElement"
)

sample = df[
    df["name.1"] == component_name
]

# Generate explanation
result = explainer.explain_component(sample)

print("\nINDIVIDUAL COMPONENT EXPLANATION\n")

print("Component:", result["component"])

print(
    "Defect probability:",
    result["defect_probability"]
)

print(
    "Predicted class:",
    result["predicted_defect"]
)

print(
    "Prediction label:",
    result["prediction_label"]
)

print("Base value:", result["base_value"])

print(
    "Reconstructed probability:",
    result["reconstructed_probability"]
)

print(
    "Explanation valid:",
    result["explanation_valid"]
)

# Display top 10 feature contributions
contributions = pd.DataFrame(
    result["feature_contributions"]
)

print("\nTOP 10 FEATURE CONTRIBUTIONS:\n")

print(
    contributions.head(10).to_string(index=False)
)

# Global feature importance
print("\nGLOBAL FEATURE IMPORTANCE:\n")

importance = explainer.global_feature_importance(df)

print(importance.to_string(index=False))

print("\nSHAP testing completed successfully!")

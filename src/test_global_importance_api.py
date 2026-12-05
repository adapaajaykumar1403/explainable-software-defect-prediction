
from pathlib import Path

import json
import requests
import pandas as pd
import numpy as np
import sys


# Locate project directory
project_dir = Path(__file__).resolve().parent.parent

# Load original dataset
df = pd.read_csv(
    project_dir / "dataset" / "raw" / "ant-1.7.csv"
)

# Load saved notebook SHAP results
original_shap = pd.read_csv(
    project_dir / "results" /
    "individual_shap_explanations.csv"
)

original_importance = pd.read_csv(
    project_dir / "results" /
    "shap_feature_importance.csv"
)

# Load feature configuration
with open(
    project_dir / "models" / "model_config.json",
    "r"
) as file:

    config = json.load(file)

features = config["features"]


# Recover original held-out test components
indexed_df = df.set_index("name.1")

if not indexed_df.index.is_unique:
    raise ValueError("Duplicate component names found")

test_data = indexed_df.loc[
    original_shap["Component"].tolist()
].reset_index()


# Generate API request
components = []

for _, row in test_data.iterrows():

    components.append({
        "component": str(row["name.1"]),

        "metrics": {
            feature: float(row[feature])
            for feature in features
        }
    })

payload = {
    "components": components
}

print("GLOBAL SHAP API VERIFICATION")
print("=" * 60)

print("Components sent:", len(components))


API_URL = (
    sys.argv[1]
    if len(sys.argv) > 1
    else "http://127.0.0.1:8000/global-importance"
)

print("API endpoint:", API_URL)

# Send HTTP request to FastAPI
response = requests.post(
    API_URL,
    json=payload,
    timeout=200
)

print("HTTP status:", response.status_code)

# Raise error for unsuccessful responses
response.raise_for_status()

result = response.json()

print("Model:", result["model_name"])
print("Components analyzed:", result["total_components"])
print("Number of features:", result["number_of_features"])
print("Importance method:", result["importance_method"])


# Convert API results into a DataFrame
api_importance = pd.DataFrame(
    result["feature_importance"]
)

print("\nAPI FEATURE IMPORTANCE:\n")

print(api_importance.to_string(index=False))


# Align original notebook results with API results
comparison = api_importance.merge(
    original_importance,
    left_on="feature",
    right_on="Feature",
    validate="one_to_one"
)

comparison = comparison.rename(columns={
    "mean_absolute_shap": "API_SHAP",
    "Mean_Absolute_SHAP": "Notebook_SHAP"
})

comparison["Absolute_Difference"] = np.abs(
    comparison["API_SHAP"]
    - comparison["Notebook_SHAP"]
)


print("\nNOTEBOOK VS API COMPARISON:\n")

print(
    comparison[
        [
            "feature",
            "Notebook_SHAP",
            "API_SHAP",
            "Absolute_Difference"
        ]
    ].to_string(index=False)
)


# Verify response
values_match = np.allclose(
    comparison["Notebook_SHAP"].to_numpy(),
    comparison["API_SHAP"].to_numpy(),
    rtol=1e-8,
    atol=1e-10
)

descending_order = (
    api_importance["mean_absolute_shap"]
    .is_monotonic_decreasing
)

feature_count_valid = (
    len(api_importance)
    == len(comparison)
    == len(features)
    and set(api_importance["feature"]) == set(features)
)

component_count_valid = (
    result["total_components"] == len(test_data) == 149
)

ranks_valid = (
    api_importance["rank"].tolist()
    == list(range(1, len(features) + 1))
)

nonnegative_values = (
    api_importance["mean_absolute_shap"] >= 0
).all()

print("\n" + "=" * 60)
print("VERIFICATION SUMMARY")
print("=" * 60)

print("SHAP values match:", values_match)

print(
    "Maximum absolute difference:",
    comparison["Absolute_Difference"].max()
)

print("Descending order:", descending_order)
print("Feature count valid:", feature_count_valid)
print("Component count valid:", component_count_valid)
print("Risk ranks valid:", ranks_valid)
print("Non-negative importance:", nonnegative_values)


if all([
    values_match,
    descending_order,
    feature_count_valid,
    component_count_valid,
    ranks_valid,
    nonnegative_values
]):

    print("\nGLOBAL SHAP API VERIFIED SUCCESSFULLY!")

else:

    print("\nGLOBAL SHAP API VERIFICATION FAILED!")

    raise SystemExit(1)

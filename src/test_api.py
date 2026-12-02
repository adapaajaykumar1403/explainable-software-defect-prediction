import json
import copy
from pathlib import Path

import requests
import pandas as pd
import numpy as np


BASE_URL = "http://127.0.0.1:8000"

TIMEOUT = 180

project_dir = Path(__file__).resolve().parent.parent

# Load original dataset
df = pd.read_csv(
    project_dir / "dataset" / "raw" / "ant-1.7.csv"
)

# Load original experimental results
original_shap = pd.read_csv(
    project_dir / "results" /
    "individual_shap_explanations.csv"
)

original_rankings = pd.read_csv(
    project_dir / "results" /
    "defect_risk_rankings.csv"
)

original_importance = pd.read_csv(
    project_dir / "results" /
    "shap_feature_importance.csv"
)

# Load model configuration
with open(
    project_dir / "models" / "model_config.json",
    "r"
) as file:

    config = json.load(file)

features = config["features"]

threshold = config["classification_threshold"]

# Index dataset by component name
indexed_df = df.set_index("name.1")

if not indexed_df.index.is_unique:
    raise ValueError("Duplicate component names found")

test_results = {}

def record_test(name, passed):

    test_results[name] = bool(passed)

    status = "PASS" if passed else "FAIL"

    print(f"{name:55s} : {status}")


def get_component(component_name):

    row = indexed_df.loc[component_name]

    return {
        "component": component_name,

        "metrics": {
            feature: float(row[feature])
            for feature in features
        }
    }


def send_get(endpoint):

    response = requests.get(
        BASE_URL + endpoint,
        timeout=TIMEOUT
    )

    response.raise_for_status()

    return response.json()


def send_post(endpoint, payload):

    response = requests.post(
        BASE_URL + endpoint,
        json=payload,
        timeout=TIMEOUT
    )

    response.raise_for_status()

    return response.json()


def check_invalid_request(endpoint, payload):

    response = requests.post(
        BASE_URL + endpoint,
        json=payload,
        timeout=TIMEOUT
    )

    return response.status_code == 422

# Recover all original held-out components
test_components = [
    get_component(name)
    for name in original_shap["Component"]
]

test_payload = {
    "components": test_components
}

print("\nSOFTWARE DEFECT PREDICTION API TEST")
print("=" * 75)

print("Test components:", len(test_components))
print("Software metrics:", len(features))
print("Classification threshold:", threshold)
print()

# TEST 1: Root endpoint

root = send_get("/")

record_test(
    "Root endpoint",
    root.get("version") == "1.0.0"
)


# TEST 2: Health endpoint

health = send_get("/health")

record_test(
    "Health endpoint",
    health["status"] == "UP"
    and health["model_loaded"]
    and health["explainer_loaded"]
)


# TEST 3: Model configuration

model_info = send_get("/model-info")

record_test(
    "Model configuration",
    model_info["model_name"] == config["model_name"]
    and model_info["training_dataset"]
        == config["training_dataset"]
    and model_info["number_of_features"] == len(features)
    and model_info["features"] == features
    and model_info["classification_threshold"] == threshold
    and model_info["class_labels"] == config["class_labels"]
)

prediction_response = send_post(
    "/predict",
    test_payload
)

api_predictions = pd.DataFrame(
    prediction_response["predictions"]
)

expected_predictions = (
    original_shap["Defect_Probability"] >= threshold
).astype(int)


# TEST 4: Number of predictions

record_test(
    "Prediction component count",
    len(api_predictions)
    == prediction_response["total_components"]
    == len(test_components)
    == 149
)


# TEST 5: Component order

record_test(
    "Prediction component order",
    api_predictions["component"].tolist()
    == original_shap["Component"].tolist()
)


# TEST 6: Predicted probabilities

record_test(
    "All 149 defect probabilities match",
    np.allclose(
        api_predictions["defect_probability"],
        original_shap["Defect_Probability"],
        rtol=1e-8,
        atol=1e-10
    )
)


# TEST 7: Predicted classes and summary

record_test(
    "Predicted classes and counts match",

    np.array_equal(
        api_predictions["predicted_defect"],
        expected_predictions
    )

    and prediction_response["predicted_defective"]
        == int(expected_predictions.sum())

    and prediction_response["predicted_non_defective"]
        == int((expected_predictions == 0).sum())

    and api_predictions["prediction_label"].tolist()
        == np.where(
            expected_predictions == 1,
            "Defective",
            "Non-defective"
        ).tolist()
)
# Reverse the input order to test sorting
unordered_payload = {
    "components": list(reversed(test_components))
}

ranking_response = send_post(
    "/prioritize",
    unordered_payload
)

api_rankings = pd.DataFrame(
    ranking_response["rankings"]
)


# TEST 8: Ranking count and sequential ranks

record_test(
    "Prioritization count and ranks",

    len(api_rankings)
    == ranking_response["total_components"]
    == 149

    and api_rankings["risk_rank"].tolist()
        == list(range(1, 150))

    and api_rankings["component"].is_unique

    and set(api_rankings["component"])
        == set(original_rankings["Component"])
)


# TEST 9: Descending probability order

record_test(
    "Prioritization descending order",
    api_rankings["defect_probability"]
    .is_monotonic_decreasing
)


# TEST 10: Compare component risk scores

aligned_rankings = (
    api_rankings
    .set_index("component")
    .loc[original_rankings["Component"]]
)

record_test(
    "Prioritization scores and labels match",

    np.allclose(
        aligned_rankings["defect_probability"],
        original_rankings["Defect_Probability"],
        rtol=1e-8,
        atol=1e-10
    )

    and np.array_equal(
        aligned_rankings["predicted_defect"],
        original_rankings["Predicted_Defect"]
    )
)

explanation_components = [
    "org.apache.tools.ant.types.RedirectorElement",
    "org.apache.tools.ant.taskdefs.ExecuteOn",
    "org.apache.tools.ant.taskdefs.condition.Or"
]

for component_name in explanation_components:

    payload = {
        "component": get_component(component_name)
    }

    explanation = send_post(
        "/explain",
        payload
    )

    expected = original_shap[
        original_shap["Component"] == component_name
    ].iloc[0]

    contributions = pd.DataFrame(
        explanation["feature_contributions"]
    )

    feature_set_valid = (
        len(contributions) == len(features)
        and contributions["feature"].is_unique
        and set(contributions["feature"]) == set(features)
    )

    values_match = False

    if feature_set_valid:

        aligned_contributions = (
            contributions
            .set_index("feature")
            .loc[features]
        )

        values_match = np.allclose(
            aligned_contributions["shap_value"],
            expected[features].to_numpy(dtype=float),
            rtol=1e-8,
            atol=1e-10
        )

    reconstructed_probability = (
        explanation["base_value"]
        + contributions["shap_value"].sum()
    )

    additivity_valid = np.isclose(
        reconstructed_probability,
        explanation["defect_probability"],
        rtol=1e-5,
        atol=1e-8
    )

    probability_match = np.isclose(
        explanation["defect_probability"],
        expected["Defect_Probability"],
        rtol=1e-8,
        atol=1e-10
    )

    base_value_match = np.isclose(
        explanation["base_value"],
        expected["Base_Value"]
    )

    reconstruction_match = np.isclose(
        explanation["reconstructed_probability"],
        reconstructed_probability,
        atol=1e-8
    )

    magnitude_order_valid = (
        contributions["absolute_shap"]
        .is_monotonic_decreasing
    )

    magnitudes_valid = np.allclose(
        contributions["absolute_shap"],
        contributions["shap_value"].abs()
    )

    short_name = component_name.split(".")[-1]

    record_test(
        f"SHAP explanation - {short_name}",

        explanation["component"] == component_name
        and explanation["explanation_valid"]
        and feature_set_valid
        and values_match
        and additivity_valid
        and probability_match
        and base_value_match
        and reconstruction_match
        and magnitude_order_valid
        and magnitudes_valid
    )

global_response = send_post(
    "/global-importance",
    test_payload
)

api_importance = pd.DataFrame(
    global_response["feature_importance"]
)

comparison = api_importance.merge(
    original_importance,
    left_on="feature",
    right_on="Feature",
    validate="one_to_one"
)

record_test(
    "Global SHAP feature importance",

    global_response["total_components"] == 149

    and global_response["number_of_features"] == 20

    and len(api_importance) == len(comparison) == 20

    and set(api_importance["feature"]) == set(features)

    and api_importance["rank"].tolist()
        == list(range(1, 21))

    and api_importance["mean_absolute_shap"]
        .is_monotonic_decreasing

    and (api_importance["mean_absolute_shap"] >= 0).all()

    and np.allclose(
        comparison["mean_absolute_shap"],
        comparison["Mean_Absolute_SHAP"],
        rtol=1e-8,
        atol=1e-10
    )
)
# TEST 15: Empty prediction request

record_test(
    "Predict - empty components",
    check_invalid_request(
        "/predict",
        {"components": []}
    )
)


# TEST 16: Empty prioritization request

record_test(
    "Prioritize - empty components",
    check_invalid_request(
        "/prioritize",
        {"components": []}
    )
)


# TEST 17: Empty global importance request

record_test(
    "Global importance - empty components",
    check_invalid_request(
        "/global-importance",
        {"components": []}
    )
)


# TEST 18: Missing required software metric

missing_metric = copy.deepcopy(
    test_components[0]
)

del missing_metric["metrics"]["loc"]

record_test(
    "Predict - missing required metric",
    check_invalid_request(
        "/predict",
        {"components": [missing_metric]}
    )
)


# TEST 19: Invalid numeric value

invalid_numeric = copy.deepcopy(
    test_components[0]
)

invalid_numeric["metrics"]["loc"] = "invalid_value"

record_test(
    "Predict - invalid numeric value",
    check_invalid_request(
        "/predict",
        {"components": [invalid_numeric]}
    )
)


# TEST 20: Unexpected software metric

unexpected_metric = copy.deepcopy(
    test_components[0]
)

unexpected_metric["metrics"]["unknown_metric"] = 100

record_test(
    "Predict - unexpected metric",
    check_invalid_request(
        "/predict",
        {"components": [unexpected_metric]}
    )
)


# TEST 21: Invalid explanation request

record_test(
    "Explain - missing required metric",
    check_invalid_request(
        "/explain",
        {"component": missing_metric}
    )
)
# Final test summary

passed = sum(test_results.values())

total = len(test_results)

failed = total - passed

print("\n" + "=" * 75)
print("API INTEGRATION TEST SUMMARY")
print("=" * 75)

print("Total tests:", total)
print("Passed:", passed)
print("Failed:", failed)

print(
    "Test pass rate:",
    f"{passed / total * 100:.2f}%"
)

if failed == 0:

    print(
        "\nCOMPLETE API INTEGRATION TEST "
        "PASSED SUCCESSFULLY!"
    )

else:

    print("\nFAILED TESTS:")

    for name, status in test_results.items():

        if not status:

            print("-", name)

    raise SystemExit(1)
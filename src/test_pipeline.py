
from pathlib import Path

import numpy as np
import pandas as pd

from predictor import DefectPredictor
from explainer import DefectExplainer


# Locate project directory
project_dir = Path(__file__).resolve().parent.parent

# Load original dataset
df = pd.read_csv(
    project_dir / "dataset" / "raw" / "ant-1.7.csv"
)

# Load previously saved notebook results
original_rankings = pd.read_csv(
    project_dir / "results" / "defect_risk_rankings.csv"
)

original_shap = pd.read_csv(
    project_dir / "results" / "individual_shap_explanations.csv"
)

original_importance = pd.read_csv(
    project_dir / "results" / "shap_feature_importance.csv"
)

# Initialize modules
predictor = DefectPredictor()
explainer = DefectExplainer(predictor)

print("ML PIPELINE VERIFICATION")
print("=" * 60)

test_results = {}


def record_test(name, passed):
    test_results[name] = bool(passed)

    status = "PASS" if passed else "FAIL"

    print(f"{name:45s} : {status}")


# Reconstruct the original held-out test dataset
# in the same order as the saved SHAP results

indexed_df = df.set_index("name.1")

# Ensure component names are unique
if not indexed_df.index.is_unique:
    raise ValueError(
        "Dataset contains duplicate component names"
    )

test_data = (
    indexed_df
    .loc[original_shap["Component"].tolist()]
    .reset_index()
)

print("\nRecovered test components:", len(test_data))
print()


# TEST 1: Verify test dataset size

record_test(
    "Original test dataset size",
    len(test_data) == 149
)


# TEST 2: Verify predicted probabilities

new_predictions = predictor.predict(test_data)

probabilities_match = np.allclose(
    new_predictions["Defect_Probability"].to_numpy(),
    original_shap["Defect_Probability"].to_numpy(),
    rtol=1e-8,
    atol=1e-10
)

record_test(
    "Defect probabilities match",
    probabilities_match
)


# TEST 3: Verify predicted classes

expected_classes = (
    original_shap["Defect_Probability"]
    >= predictor.threshold
).astype(int).to_numpy()

classes_match = np.array_equal(
    new_predictions["Predicted_Defect"].to_numpy(),
    expected_classes
)

record_test(
    "Predicted classes match",
    classes_match
)


# TEST 4: Verify individual SHAP values

new_shap_values = explainer.calculate_shap_values(
    test_data
)

expected_shap_values = original_shap[
    predictor.features
].to_numpy()

shap_match = np.allclose(
    new_shap_values,
    expected_shap_values,
    rtol=1e-8,
    atol=1e-10
)

record_test(
    "Individual SHAP values match",
    shap_match
)


# TEST 5: Verify SHAP additivity for all samples

reconstructed_probabilities = (
    explainer.base_value
    + new_shap_values.sum(axis=1)
)

additivity_match = np.allclose(
    reconstructed_probabilities,
    new_predictions["Defect_Probability"].to_numpy(),
    rtol=1e-5,
    atol=1e-8
)

record_test(
    "SHAP additivity for all test components",
    additivity_match
)


# TEST 6: Verify global feature importance

new_importance = explainer.global_feature_importance(
    test_data
)

expected_importance = (
    original_importance
    .set_index("Feature")
    .loc[new_importance["Feature"]]
    ["Mean_Absolute_SHAP"]
    .to_numpy()
)

importance_match = np.allclose(
    new_importance["Mean_Absolute_SHAP"].to_numpy(),
    expected_importance,
    rtol=1e-8,
    atol=1e-10
)

record_test(
    "Global SHAP importance matches",
    importance_match
)


# TEST 7: Verify prioritization
# Compare component scores rather than exact ordering
# because equal probabilities may produce tied ranks.

new_rankings = predictor.prioritize(test_data)

aligned_rankings = (
    new_rankings.set_index("Component")
    .loc[original_rankings["Component"]]
)

ranking_scores_match = np.allclose(
    aligned_rankings["Defect_Probability"].to_numpy(),
    original_rankings["Defect_Probability"].to_numpy(),
    rtol=1e-8,
    atol=1e-10
)

ranking_labels_match = np.array_equal(
    aligned_rankings["Predicted_Defect"].to_numpy(),
    original_rankings["Predicted_Defect"].to_numpy()
)

descending_order = (
    new_rankings["Defect_Probability"]
    .is_monotonic_decreasing
)

record_test(
    "Defect risk prioritization matches",
    ranking_scores_match
    and ranking_labels_match
    and descending_order
)


# TEST 8: Verify missing feature validation

try:
    invalid_data = test_data.head(1).drop(
        columns=["loc"]
    )

    predictor.predict(invalid_data)

    record_test("Missing feature validation", False)

except ValueError as error:

    record_test(
        "Missing feature validation",
        "Missing required features" in str(error)
    )


# TEST 9: Verify missing value validation

try:
    invalid_data = test_data.head(1).copy()

    invalid_data["loc"] = np.nan

    predictor.predict(invalid_data)

    record_test("Missing value validation", False)

except ValueError:
    record_test("Missing value validation", True)


# TEST 10: Verify empty input validation

try:
    predictor.predict(test_data.head(0))

    record_test("Empty input validation", False)

except ValueError:
    record_test("Empty input validation", True)


# TEST 11: Verify feature order independence

reordered_data = test_data[
    predictor.features[::-1]
]

reordered_predictions = predictor.predict(
    reordered_data
)

record_test(
    "Feature order independence",
    np.allclose(
        reordered_predictions[
            "Defect_Probability"
        ].to_numpy(),
        new_predictions[
            "Defect_Probability"
        ].to_numpy()
    )
)


# Final verification summary

passed = sum(test_results.values())
total = len(test_results)

print("\n" + "=" * 60)
print("VERIFICATION SUMMARY")
print("=" * 60)

print("Total tests:", total)
print("Passed:", passed)
print("Failed:", total - passed)

if passed == total:
    print("\nML PIPELINE VERIFIED SUCCESSFULLY!")

else:
    print("\nSOME PIPELINE TESTS FAILED!")

    for name, status in test_results.items():
        if not status:
            print("Failed test:", name)

    raise SystemExit(1)

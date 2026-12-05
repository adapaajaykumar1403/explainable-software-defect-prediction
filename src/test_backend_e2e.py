
from pathlib import Path
import math
import sys
import traceback

import pandas as pd
import requests


PROJECT_DIR = Path(__file__).resolve().parent.parent

JAVA_URL = "http://localhost:8080"
PYTHON_URL = "http://127.0.0.1:8000"

DATASET_PATH = (
    PROJECT_DIR / "dataset" / "raw" / "ant-1.7.csv"
)

TEST_UPLOADS = (
    PROJECT_DIR / "dataset" / "test_uploads"
)

RESULTS_DIR = PROJECT_DIR / "results"

TIMEOUT = 200
TOLERANCE = 1e-8

FEATURES = [
    "wmc", "dit", "noc", "cbo", "rfc",
    "lcom", "ca", "ce", "npm", "lcom3",
    "loc", "dam", "moa", "mfa", "cam",
    "ic", "cbm", "amc", "max_cc", "avg_cc"
]

TEST_COMPONENTS = [
    "org.apache.tools.ant.taskdefs.condition.Or",
    "org.apache.tools.ant.taskdefs.ExecuteOn",
    "org.apache.tools.ant.types.RedirectorElement"
]

EXPECTED_PROBABILITIES = {
    TEST_COMPONENTS[0]: 0.0,
    TEST_COMPONENTS[1]: 0.9266666666666666,
    TEST_COMPONENTS[2]: 0.9633333333333334
}

EXPECTED_CLASSES = {
    TEST_COMPONENTS[0]: 0,
    TEST_COMPONENTS[1]: 1,
    TEST_COMPONENTS[2]: 1
}

TEST_RESULTS = []
CACHE = {}
REFERENCE_ANALYSIS_ID = 1
EXPECTED_TOTAL_TESTS = 40

session = requests.Session()

def assert_close(actual, expected):

    assert math.isclose(
        actual,
        expected,
        rel_tol=0.0,
        abs_tol=TOLERANCE
    ), f"Expected {expected}, received {actual}"


def get_json(url):

    response = session.get(
        url,
        timeout=TIMEOUT
    )

    assert response.status_code == 200, (
        f"HTTP {response.status_code}: "
        f"{response.text}"
    )

    return response.json()


def post_json(url, payload):

    response = session.post(
        url,
        json=payload,
        timeout=TIMEOUT
    )

    assert response.status_code == 200, (
        f"HTTP {response.status_code}: "
        f"{response.text}"
    )

    return response.json()


def upload_csv(endpoint, file_path):

    with open(file_path, "rb") as file:

        response = session.post(
            JAVA_URL + endpoint,
            files={
                "file": (
                    file_path.name,
                    file,
                    "text/csv"
                )
            },
            timeout=TIMEOUT
        )

    return response


def successful_upload(endpoint, file_path):

    response = upload_csv(endpoint, file_path)

    assert response.status_code == 200, (
        f"HTTP {response.status_code}: "
        f"{response.text}"
    )

    return response.json()


def assert_error(
        response,
        expected_status,
        expected_code,
        expected_path
):

    assert response.status_code == expected_status

    body = response.json()

    assert body["status"] == expected_status

    assert body["error"] == expected_code

    assert body["path"] == expected_path

    assert isinstance(body["message"], str)

    assert body["message"].strip()

    assert isinstance(body["field_errors"], dict)

    return body

def load_test_components():

    df = pd.read_csv(DATASET_PATH)

    components = []

    for component_name in TEST_COMPONENTS:

        matching_rows = df[
            df["name.1"] == component_name
        ]

        assert len(matching_rows) == 1, (
            f"Expected one row for {component_name}"
        )

        row = matching_rows.iloc[0]

        metrics = {
            feature: float(row[feature])
            for feature in FEATURES
        }

        components.append({
            "component": component_name,
            "metrics": metrics
        })

    return components


def get_payload():

    if "payload" not in CACHE:

        CACHE["payload"] = {
            "components": load_test_components()
        }

    return CACHE["payload"]

def test_java_health():

    result = get_json(
        JAVA_URL + "/api/health"
    )

    assert result["status"] == "UP"


def test_ml_health():

    result = get_json(
        JAVA_URL + "/api/ml/health"
    )

    assert result["status"] == "UP"

    assert result["model_loaded"] is True

    assert result["explainer_loaded"] is True


def test_model_information():

    result = get_json(
        JAVA_URL + "/api/ml/model-info"
    )

    assert result["model_name"] == "Random Forest"

    assert result["training_dataset"] == "ant-1.7"

    assert result["number_of_features"] == 20

    assert result["features"] == FEATURES

    assert_close(
        result["classification_threshold"],
        0.4
    )

def get_java_predictions():

    if "java_predictions" not in CACHE:

        CACHE["java_predictions"] = post_json(
            JAVA_URL + "/api/ml/predict",
            get_payload()
        )

    return CACHE["java_predictions"]


def get_java_rankings():

    if "java_rankings" not in CACHE:

        CACHE["java_rankings"] = post_json(
            JAVA_URL + "/api/ml/prioritize",
            get_payload()
        )

    return CACHE["java_rankings"]


def test_prediction_values():

    result = get_java_predictions()

    assert result["total_components"] == 3

    assert result["predicted_defective"] == 2

    assert result["predicted_non_defective"] == 1

    assert len(result["predictions"]) == 3

    assert [
        item["component"]
        for item in result["predictions"]
    ] == TEST_COMPONENTS

    for prediction in result["predictions"]:

        name = prediction["component"]

        assert_close(
            prediction["defect_probability"],
            EXPECTED_PROBABILITIES[name]
        )

        assert prediction["predicted_defect"] == (
            EXPECTED_CLASSES[name]
        )


def test_prediction_java_python_consistency():

    java_result = get_java_predictions()

    python_result = post_json(
        PYTHON_URL + "/predict",
        get_payload()
    )

    assert java_result.keys() == python_result.keys()

    assert java_result["total_components"] == (
        python_result["total_components"]
    )

    for java_item, python_item in zip(
            java_result["predictions"],
            python_result["predictions"]
    ):

        assert java_item["component"] == (
            python_item["component"]
        )

        assert_close(
            java_item["defect_probability"],
            python_item["defect_probability"]
        )

        assert java_item["predicted_defect"] == (
            python_item["predicted_defect"]
        )

        assert java_item["prediction_label"] == (
            python_item["prediction_label"]
        )


def test_prioritization_order():

    result = get_java_rankings()

    rankings = result["rankings"]

    assert len(rankings) == 3

    assert [
        item["component"]
        for item in rankings
    ] == [
        TEST_COMPONENTS[2],
        TEST_COMPONENTS[1],
        TEST_COMPONENTS[0]
    ]

    assert [
        item["risk_rank"]
        for item in rankings
    ] == [1, 2, 3]

    probabilities = [
        item["defect_probability"]
        for item in rankings
    ]

    assert probabilities == sorted(
        probabilities,
        reverse=True
    )


def test_prediction_ranking_consistency():

    predictions = get_java_predictions()

    rankings = get_java_rankings()

    prediction_map = {
        item["component"]: item
        for item in predictions["predictions"]
    }

    assert len(rankings["rankings"]) == len(
        prediction_map
    )

    for ranking in rankings["rankings"]:

        original = prediction_map[
            ranking["component"]
        ]

        assert_close(
            ranking["defect_probability"],
            original["defect_probability"]
        )

        assert ranking["predicted_defect"] == (
            original["predicted_defect"]
        )

def verify_explanation(component_name):

    component = next(
        item
        for item in get_payload()["components"]
        if item["component"] == component_name
    )

    result = post_json(
        JAVA_URL + "/api/ml/explain",
        {"component": component}
    )

    assert result["component"] == component_name

    assert result["explanation_valid"] is True

    assert_close(
        result["defect_probability"],
        EXPECTED_PROBABILITIES[component_name]
    )

    assert result["predicted_defect"] == (
        EXPECTED_CLASSES[component_name]
    )

    contributions = result["feature_contributions"]

    assert len(contributions) == 20

    assert {
        item["feature"]
        for item in contributions
    } == set(FEATURES)

    reconstructed = (
        result["base_value"]
        + sum(
            item["shap_value"]
            for item in contributions
        )
    )

    assert_close(
        reconstructed,
        result["defect_probability"]
    )

    assert_close(
        reconstructed,
        result["reconstructed_probability"]
    )

    magnitudes = [
        item["absolute_shap"]
        for item in contributions
    ]

    assert magnitudes == sorted(
        magnitudes,
        reverse=True
    )

    for item in contributions:

        assert_close(
            item["absolute_shap"],
            abs(item["shap_value"])
        )

        assert_close(
            item["feature_value"],
            component["metrics"][item["feature"]]
        )

    return result


def test_explain_redirector():

    result = verify_explanation(
        TEST_COMPONENTS[2]
    )

    first = result["feature_contributions"][0]

    assert first["feature"] == "max_cc"

    assert_close(
        first["shap_value"],
        0.18655941811946797
    )


def test_explain_execute_on():

    result = verify_explanation(
        TEST_COMPONENTS[1]
    )

    first = result["feature_contributions"][0]

    assert first["feature"] == "max_cc"

    assert_close(
        first["shap_value"],
        0.15149826564015467
    )


def test_explain_or():

    result = verify_explanation(
        TEST_COMPONENTS[0]
    )

    first = result["feature_contributions"][0]

    assert first["feature"] == "loc"

    assert_close(
        first["shap_value"],
        -0.03923995256428719
    )

    assert first["shap_value"] < 0

def get_global_importance():

    if "global_importance" not in CACHE:

        CACHE["global_importance"] = post_json(
            JAVA_URL + "/api/ml/global-importance",
            get_payload()
        )

    return CACHE["global_importance"]


def verify_global_structure(result, component_count):

    assert result["total_components"] == component_count

    assert result["number_of_features"] == 20

    assert result["importance_method"] == (
        "Mean Absolute SHAP"
    )

    importance = result["feature_importance"]

    assert len(importance) == 20

    assert {
        item["feature"]
        for item in importance
    } == set(FEATURES)

    assert [
        item["rank"]
        for item in importance
    ] == list(range(1, 21))

    values = [
        item["mean_absolute_shap"]
        for item in importance
    ]

    assert all(
        math.isfinite(value) and value >= 0
        for value in values
    )

    assert values == sorted(
        values,
        reverse=True
    )


def test_global_importance_structure():

    result = get_global_importance()

    verify_global_structure(result, 3)


def test_global_importance_java_python_consistency():

    java_result = get_global_importance()

    python_result = post_json(
        PYTHON_URL + "/global-importance",
        get_payload()
    )

    python_map = {
        item["feature"]: item
        for item in python_result["feature_importance"]
    }

    for item in java_result["feature_importance"]:

        reference = python_map[item["feature"]]

        assert_close(
            item["mean_absolute_shap"],
            reference["mean_absolute_shap"]
        )

        assert item["rank"] == reference["rank"]

def test_csv_labeled_preview():

    result = successful_upload(
        "/api/datasets/preview",
        DATASET_PATH
    )

    assert result["file_name"] == "ant-1.7.csv"

    assert result["total_components"] == 745

    assert result["number_of_features"] == 20

    assert result["actual_labels_available"] is True

    assert result["actual_defective"] == 166

    assert result["actual_non_defective"] == 579

    assert len(result["sample_components"]) == 5

    first = result["sample_components"][0]

    assert first["component"] == (
        "org.apache.tools.ant.taskdefs."
        "rmic.RmicAdapterFactory"
    )

    assert_close(first["metrics"]["loc"], 106.0)


def test_csv_full_prediction():

    result = successful_upload(
        "/api/datasets/predict",
        DATASET_PATH
    )

    assert result["total_components"] == 745

    assert result["predicted_defective"] == 169

    assert result["predicted_non_defective"] == 576

    assert len(result["predictions"]) == 745

    CACHE["csv_predictions"] = result


def test_csv_full_prioritization():

    result = successful_upload(
        "/api/datasets/prioritize",
        DATASET_PATH
    )

    rankings = result["rankings"]

    assert len(rankings) == 745

    assert [
        item["risk_rank"]
        for item in rankings
    ] == list(range(1, 746))

    probabilities = [
        item["defect_probability"]
        for item in rankings
    ]

    assert probabilities == sorted(
        probabilities,
        reverse=True
    )

    assert rankings[0]["component"] == (
        "org.apache.tools.ant.taskdefs."
        "optional.junit.JUnitTask"
    )

    assert_close(
        rankings[0]["defect_probability"],
        0.98
    )

    if "csv_predictions" not in CACHE:
        test_csv_full_prediction()

    prediction_map = {
        item["component"]: item
        for item in CACHE["csv_predictions"]["predictions"]
    }

    for ranking in rankings:

        original = prediction_map[
            ranking["component"]
        ]

        assert_close(
            ranking["defect_probability"],
            original["defect_probability"]
        )

        assert ranking["predicted_defect"] == (
            original["predicted_defect"]
        )


def test_csv_full_global_importance():

    result = successful_upload(
        "/api/datasets/global-importance",
        DATASET_PATH
    )

    verify_global_structure(result, 745)

    first = result["feature_importance"][0]

    assert first["feature"] == "loc"

    assert_close(
        first["mean_absolute_shap"],
        0.056041722053226835
    )


def test_csv_unlabeled_preview():

    result = successful_upload(
        "/api/datasets/preview",
        TEST_UPLOADS / "valid_unlabeled.csv"
    )

    assert result["total_components"] == 3

    assert result["actual_labels_available"] is False

    assert result["actual_defective"] is None

    assert result["actual_non_defective"] is None


def test_csv_unlabeled_prediction():

    result = successful_upload(
        "/api/datasets/predict",
        TEST_UPLOADS / "valid_unlabeled.csv"
    )

    assert result["total_components"] == 3

    assert result["predicted_defective"] == 0

    assert result["predicted_non_defective"] == 3

    assert len(result["predictions"]) == 3


def test_csv_reordered_columns():

    reordered = successful_upload(
        "/api/datasets/preview",
        TEST_UPLOADS / "valid_reordered.csv"
    )

    original = successful_upload(
        "/api/datasets/preview",
        TEST_UPLOADS / "valid_unlabeled.csv"
    )

    assert reordered["total_components"] == 3

    assert reordered["sample_components"] == (
        original["sample_components"]
    )

def test_invalid_csv(file_name, expected_message):

    endpoint = "/api/datasets/preview"

    response = upload_csv(
        endpoint,
        TEST_UPLOADS / file_name
    )

    result = assert_error(
        response,
        400,
        "INVALID_DATASET",
        endpoint
    )

    assert expected_message in result["message"], (
        f"Unexpected error message: "
        f"{result['message']}"
    )

def test_empty_component_list():

    endpoint = "/api/ml/predict"

    response = session.post(
        JAVA_URL + endpoint,
        json={"components": []},
        timeout=TIMEOUT
    )

    result = assert_error(
        response,
        400,
        "VALIDATION_FAILED",
        endpoint
    )

    assert "components" in result["field_errors"]


def test_missing_nested_metrics():

    endpoint = "/api/ml/explain"

    response = session.post(
        JAVA_URL + endpoint,
        json={
            "component": {
                "component": "TestClass",
                "metrics": {"loc": 500}
            }
        },
        timeout=TIMEOUT
    )

    result = assert_error(
        response,
        400,
        "VALIDATION_FAILED",
        endpoint
    )

    expected_fields = {
        f"component.metrics.{feature}"
        for feature in FEATURES
        if feature != "loc"
    }

    assert set(result["field_errors"]) == (
        expected_fields
    )


def test_malformed_json():

    endpoint = "/api/ml/predict"

    response = session.post(
        JAVA_URL + endpoint,
        data='{"components":',
        headers={
            "Content-Type": "application/json"
        },
        timeout=TIMEOUT
    )

    assert_error(
        response,
        400,
        "INVALID_JSON",
        endpoint
    )


def test_missing_uploaded_file():

    endpoint = "/api/datasets/preview"

    response = session.post(
        JAVA_URL + endpoint,
        files={
            "other": (None, "value")
        },
        timeout=TIMEOUT
    )

    assert_error(
        response,
        400,
        "MISSING_FILE",
        endpoint
    )


def test_oversized_file():

    endpoint = "/api/datasets/preview"

    oversized_content = b"a" * (7 * 1024 * 1024)

    response = session.post(
        JAVA_URL + endpoint,
        files={
            "file": (
                "oversized.csv",
                oversized_content,
                "text/csv"
            )
        },
        timeout=TIMEOUT
    )

    assert_error(
        response,
        413,
        "FILE_TOO_LARGE",
        endpoint
    )

def prepare_persistence_baseline():

    if "persistence_baseline" in CACHE:

        return CACHE["persistence_baseline"]

    endpoint = persistent_analysis_endpoint()

    predictions = get_json(
        JAVA_URL + endpoint + "/predictions"
    )

    rankings = get_json(
        JAVA_URL + endpoint + "/rankings"
    )

    assert len(predictions) == 745

    assert len(rankings) == 745

    # Select a known component from our earlier SHAP tests.

    prediction = next(
        item
        for item in predictions
        if item["component"] == TEST_COMPONENTS[1]
    )

    prediction_id = prediction["id"]

    # Generate one local explanation before global SHAP.

    local_endpoint = (
        endpoint
        + f"/predictions/{prediction_id}/explanation"
    )

    local_response = post_persistent(
        local_endpoint,
        201
    )

    assert local_response["newly_generated"] is True

    local_explanations = get_json(
        JAVA_URL + endpoint + "/explanations"
    )

    assert len(local_explanations) == 1

    CACHE["persistence_baseline"] = {

        "analysis": get_json(
            JAVA_URL + endpoint
        ),

        "predictions": predictions,

        "rankings": rankings,

        "local_explanations": local_explanations,

        "local_endpoint": local_endpoint,

        "local_explanation": get_json(
            JAVA_URL + local_endpoint
        )
    }

    return CACHE["persistence_baseline"]


def get_generated_global_importance():

    if "persistent_global_importance" not in CACHE:

        # Capture historical state before global generation.

        prepare_persistence_baseline()

        result = post_persistent(
            persistent_global_endpoint(),
            201
        )

        assert result["newly_generated"] is True

        CACHE["persistent_global_importance"] = (
            result["global_importance"]
        )

    return CACHE["persistent_global_importance"]

def post_persistent(endpoint, expected_status, payload=None):

    kwargs = {
        "timeout": TIMEOUT
    }

    if payload is not None:
        kwargs["json"] = payload

    response = session.post(
        JAVA_URL + endpoint,
        **kwargs
    )

    assert response.status_code == expected_status, (
        f"Expected HTTP {expected_status}, "
        f"received HTTP {response.status_code}: "
        f"{response.text}"
    )

    return response.json()


def get_persistent_analysis():

    if "persistent_analysis" not in CACHE:

        reference = get_json(
            JAVA_URL
            + f"/api/analyses/{REFERENCE_ANALYSIS_ID}"
        )

        assert reference["status"] == "COMPLETED"

        assert reference["total_components"] == 745

        dataset_id = reference["dataset_id"]

        model_id = reference["model_id"]

        analysis = post_persistent(
            f"/api/datasets/{dataset_id}/analyses",
            201,
            {"model_id": model_id}
        )

        assert analysis["status"] == "COMPLETED"

        assert analysis["id"] != REFERENCE_ANALYSIS_ID

        assert analysis["total_components"] == 745

        assert analysis["model_id"] == model_id

        assert analysis["dataset_id"] == dataset_id

        CACHE["persistent_analysis"] = analysis

        print(
            "       Created E2E analysis ID:",
            analysis["id"]
        )

    return CACHE["persistent_analysis"]


def persistent_analysis_id():

    return get_persistent_analysis()["id"]


def persistent_analysis_endpoint():

    analysis_id = persistent_analysis_id()

    return f"/api/analyses/{analysis_id}"


def persistent_global_endpoint():

    return (
        persistent_analysis_endpoint()
        + "/global-importance"
    )

def test_persistent_global_missing_cache():

    endpoint = persistent_global_endpoint()

    response = session.get(
        JAVA_URL + endpoint,
        timeout=TIMEOUT
    )

    assert response.status_code == 404, (
        f"Expected missing cache, received "
        f"{response.status_code}: {response.text}"
    )

def test_persistent_global_generation():

    result = get_generated_global_importance()

    assert result["analysis_id"] == (
        persistent_analysis_id()
    )

    assert result["total_components"] == 745

    assert result["number_of_features"] == 20

    assert len(result["feature_importance"]) == 20

def test_persistent_global_feature_coverage():

    result = get_generated_global_importance()

    verify_global_structure(result, 745)

    records = result["feature_importance"]

    importance_ids = [
        item["importance_id"]
        for item in records
    ]

    assert len(set(importance_ids)) == 20

    assert all(
        isinstance(item_id, int) and item_id > 0
        for item_id in importance_ids
    )

    assert all(
        item["created_at"]
        for item in records
    )

def test_persistent_global_metadata():

    analysis = get_persistent_analysis()

    result = get_generated_global_importance()

    assert result["analysis_id"] == analysis["id"]

    assert result["dataset_id"] == analysis["dataset_id"]

    assert result["model_id"] == analysis["model_id"]

    assert result["model_name"] == "Random Forest"

    assert result["model_version"] == "1.0.0"

    assert result["training_dataset"] == "ant-1.7"

    assert_close(
        result["classification_threshold"],
        0.40
    )

    assert result["importance_method"] == (
        "Mean Absolute SHAP"
    )

    assert result["output_space"] == "PROBABILITY"

    assert result["explainer_method"] == (
        "TreeExplainer"
    )

    assert result["explanation_schema_version"] == (
        "shap-probability-v1"
    )

    assert isinstance(
        result["explainer_version"],
        str
    )

    assert result["explainer_version"].strip()

# def test_persistent_global_retrieval():

#     generated = get_generated_global_importance()

#     retrieved = get_json(
#         JAVA_URL + persistent_global_endpoint()
#     )

#     verify_global_structure(
#         retrieved,
#         745
#     )

#     assert retrieved == generated

def test_persistent_global_cache_reuse():

    generated = get_generated_global_importance()

    repeated = post_persistent(
        persistent_global_endpoint(),
        200
    )

    assert repeated["newly_generated"] is False

    assert repeated["global_importance"] == generated

def test_persistent_global_cache_immutability():

    before = get_json(
        JAVA_URL + persistent_global_endpoint()
    )

    for _ in range(3):

        repeated = post_persistent(
            persistent_global_endpoint(),
            200
        )

        assert repeated["newly_generated"] is False

        assert repeated["global_importance"] == before

    after = get_json(
        JAVA_URL + persistent_global_endpoint()
    )

    # Compare IDs, timestamps, metadata,
    # ranks and importance values.

    assert before == after

    assert after == get_generated_global_importance()

    # Compare against our existing stateless
    # full-dataset global SHAP endpoint.

    reference = successful_upload(
        "/api/datasets/global-importance",
        DATASET_PATH
    )

    verify_global_structure(reference, 745)

    reference_map = {
        item["feature"]: item
        for item in reference["feature_importance"]
    }

    for item in after["feature_importance"]:

        expected = reference_map[item["feature"]]

        assert_close(
            item["mean_absolute_shap"],
            expected["mean_absolute_shap"]
        )

def test_persistent_global_retrieval():

    generated = get_generated_global_importance()

    retrieved = get_json(
        JAVA_URL + persistent_global_endpoint()
    )

    verify_global_structure(
        retrieved,
        745
    )

    if retrieved != generated:

        print("\nGLOBAL IMPORTANCE RESPONSE DIFFERENCES")

        print_response_differences(
            generated,
            retrieved
        )

    assert retrieved == generated

def test_persistent_global_missing_analysis():

    missing_id = 9223372036854775807

    endpoint = (
        f"/api/analyses/{missing_id}"
        "/global-importance"
    )

    get_response = session.get(
        JAVA_URL + endpoint,
        timeout=TIMEOUT
    )

    assert get_response.status_code == 404

    post_response = session.post(
        JAVA_URL + endpoint,
        timeout=TIMEOUT
    )

    assert post_response.status_code == 404

def test_persistent_global_prediction_isolation():

    baseline = prepare_persistence_baseline()

    get_generated_global_importance()

    endpoint = persistent_analysis_endpoint()

    current_predictions = get_json(
        JAVA_URL + endpoint + "/predictions"
    )

    current_rankings = get_json(
        JAVA_URL + endpoint + "/rankings"
    )

    current_analysis = get_json(
        JAVA_URL + endpoint
    )

    assert len(current_predictions) == 745

    assert len(current_rankings) == 745

    assert current_predictions == (
        baseline["predictions"]
    )

    assert current_rankings == (
        baseline["rankings"]
    )

    assert current_analysis == baseline["analysis"]

    assert current_analysis["status"] == "COMPLETED"

def test_persistent_global_local_explanation_isolation():

    baseline = prepare_persistence_baseline()

    get_generated_global_importance()

    endpoint = persistent_analysis_endpoint()

    current_explanations = get_json(
        JAVA_URL + endpoint + "/explanations"
    )

    assert len(current_explanations) == 1

    assert current_explanations == (
        baseline["local_explanations"]
    )

    current_local = get_json(
        JAVA_URL + baseline["local_endpoint"]
    )

    assert current_local == (
        baseline["local_explanation"]
    )

    repeated = post_persistent(
        baseline["local_endpoint"],
        200
    )

    assert repeated["newly_generated"] is False


def print_response_differences(expected, actual, path="root"):

    if isinstance(expected, dict) and isinstance(actual, dict):

        all_keys = expected.keys() | actual.keys()

        for key in sorted(all_keys):

            current_path = f"{path}.{key}"

            if key not in expected:

                print(f"Extra field: {current_path}")

            elif key not in actual:

                print(f"Missing field: {current_path}")

            else:

                print_response_differences(
                    expected[key],
                    actual[key],
                    current_path
                )

    elif isinstance(expected, list) and isinstance(actual, list):

        if len(expected) != len(actual):

            print(
                f"{path}: list length mismatch "
                f"{len(expected)} != {len(actual)}"
            )

        for index, (left, right) in enumerate(
                zip(expected, actual)
        ):

            print_response_differences(
                left,
                right,
                f"{path}[{index}]"
            )

    elif expected != actual:

        print(f"\nDifference at: {path}")
        print(f"Generated : {expected!r}")
        print(f"Retrieved : {actual!r}")

def run_test(name, test_function):

    try:

        test_function()

        TEST_RESULTS.append({
            "test": name,
            "status": "PASS",
            "error": ""
        })

        print(f"[PASS] {name}")

    except Exception as error:

        error_message = (
            str(error) or type(error).__name__
        )

        TEST_RESULTS.append({
            "test": name,
            "status": "FAIL",
            "error": error_message
        })

        print(f"[FAIL] {name}")
        print(f"       {error_message}")

        traceback.print_exc()

def main():

    print("=" * 70)
    print("SOFTWARE DEFECT PREDICTION")
    print("END-TO-END BACKEND REGRESSION TEST")
    print("=" * 70)

    print("Java backend:", JAVA_URL)
    print("Python service:", PYTHON_URL)
    print()

    if not DATASET_PATH.exists():

        print("Original dataset not found.")
        return 1

    if not TEST_UPLOADS.exists():

        print("CSV test files not found.")
        print("Run src/generate_csv_test_files.py")
        return 1

    try:

        session.get(
            JAVA_URL + "/api/health",
            timeout=5
        ).raise_for_status()

        session.get(
            PYTHON_URL + "/health",
            timeout=5
        ).raise_for_status()

    except requests.RequestException as error:

        print("Backend services are not ready.")
        print(error)
        return 1

    print("\n1. SERVICE HEALTH AND MODEL INFO")
    print("-" * 70)

    run_test("Java backend health", test_java_health)

    run_test("Python ML health", test_ml_health)

    run_test(
        "Model information",
        test_model_information
    )

    print("\n2. PREDICTION AND PRIORITIZATION")
    print("-" * 70)

    run_test(
        "Prediction reference values",
        test_prediction_values
    )

    run_test(
        "Java-Python prediction consistency",
        test_prediction_java_python_consistency
    )

    run_test(
        "Prioritization order and ranks",
        test_prioritization_order
    )

    run_test(
        "Prediction-ranking consistency",
        test_prediction_ranking_consistency
    )

    print("\n3. INDIVIDUAL SHAP")
    print("-" * 70)

    run_test(
        "RedirectorElement explanation",
        test_explain_redirector
    )

    run_test(
        "ExecuteOn explanation",
        test_explain_execute_on
    )

    run_test(
        "Or explanation",
        test_explain_or
    )

    print("\n4. GLOBAL SHAP")
    print("-" * 70)

    run_test(
        "Global SHAP structure",
        test_global_importance_structure
    )

    run_test(
        "Java-Python global SHAP consistency",
        test_global_importance_java_python_consistency
    )

    print("\n5. CSV UPLOAD AND PROCESSING")
    print("-" * 70)

    run_test(
        "Full labeled dataset preview",
        test_csv_labeled_preview
    )

    run_test(
        "Full dataset prediction",
        test_csv_full_prediction
    )

    run_test(
        "Full dataset prioritization",
        test_csv_full_prioritization
    )

    run_test(
        "Full dataset global SHAP",
        test_csv_full_global_importance
    )

    run_test(
        "Unlabeled dataset preview",
        test_csv_unlabeled_preview
    )

    run_test(
        "Unlabeled dataset prediction",
        test_csv_unlabeled_prediction
    )

    run_test(
        "Reordered CSV columns",
        test_csv_reordered_columns
    )

    print("\n6. CSV VALIDATION")
    print("-" * 70)

    invalid_files = [
        (
            "duplicate_component.csv",
            "Duplicate component identifier"
        ),
        (
            "empty_dataset.csv",
            "CSV contains no software components"
        ),
        (
            "invalid_label.csv",
            "Bug count must be a non-negative integer"
        ),
        (
            "invalid_numeric.csv",
            "Invalid numerical value"
        ),
        (
            "missing_feature.csv",
            "Missing required software metrics"
        ),
        (
            "missing_value.csv",
            "Missing value for metric"
        )
    ]

    for file_name, message in invalid_files:

        run_test(
            f"Reject {file_name}",
            lambda f=file_name, m=message:
                test_invalid_csv(f, m)
        )

    print("\n7. JSON AND MULTIPART VALIDATION")
    print("-" * 70)

    run_test(
        "Empty component list",
        test_empty_component_list
    )

    run_test(
        "Missing nested metrics",
        test_missing_nested_metrics
    )

    run_test(
        "Malformed JSON",
        test_malformed_json
    )

    run_test(
        "Missing uploaded file",
        test_missing_uploaded_file
    )

    run_test(
        "Oversized uploaded file",
        test_oversized_file
    )

    print("\n8. PERSISTENT GLOBAL SHAP IMPORTANCE")
    print("-" * 70)

    run_test(
        "Persistent global SHAP - missing cache",
        test_persistent_global_missing_cache
    )

    run_test(
        "Persistent global SHAP - initial generation",
        test_persistent_global_generation
    )

    run_test(
        "Persistent global SHAP - complete feature coverage",
        test_persistent_global_feature_coverage
    )

    run_test(
        "Persistent global SHAP - historical metadata",
        test_persistent_global_metadata
    )

    run_test(
        "Persistent global SHAP - retrieval",
        test_persistent_global_retrieval
    )

    run_test(
        "Persistent global SHAP - cache reuse",
        test_persistent_global_cache_reuse
    )

    run_test(
        "Persistent global SHAP - cache immutability",
        test_persistent_global_cache_immutability
    )

    run_test(
        "Persistent global SHAP - missing analysis",
        test_persistent_global_missing_analysis
    )

    run_test(
        "Persistent global SHAP - prediction isolation",
        test_persistent_global_prediction_isolation
    )

    run_test(
        "Persistent global SHAP - local explanation isolation",
        test_persistent_global_local_explanation_isolation
    )

    return generate_report()

def generate_report():

    total = len(TEST_RESULTS)

    passed = sum(
        item["status"] == "PASS"
        for item in TEST_RESULTS
    )

    failed = total - passed

    print("\n" + "=" * 70)
    print("END-TO-END REGRESSION SUMMARY")
    print("=" * 70)

    print("Total tests:", total)
    print("Passed:", passed)
    print("Failed:", failed)

    success_rate = (
        passed / total * 100
        if total > 0
        else 0
    )

    print(f"Success rate: {success_rate:.2f}%")

    RESULTS_DIR.mkdir(
        parents=True,
        exist_ok=True
    )

    report_path = (
        RESULTS_DIR / "backend_e2e_test_report.csv"
    )

    pd.DataFrame(TEST_RESULTS).to_csv(
        report_path,
        index=False
    )

    print("\nReport saved to:", report_path)

    if failed == 0 and total == EXPECTED_TOTAL_TESTS:

        print(
            "\nALL END-TO-END BACKEND TESTS PASSED!"
        )

        return 0

    print("\nBACKEND REGRESSION TESTS FAILED")

    return 1


if __name__ == "__main__":

    try:

        sys.exit(main())

    finally:

        session.close()


import requests
import json

BASE_URL = "http://localhost:8080"

test_cases = [
    {
        "name": "Empty component list",
        "endpoint": "/api/ml/predict",
        "body": '{"components":[]}',
        "expected_status": 400,
        "expected_error": "VALIDATION_FAILED",
        "expected_field_count": 1
    },
    {
        "name": "Missing nested metrics",
        "endpoint": "/api/ml/explain",
        "body": (
            '{"component":{'
            '"component":"TestClass",'
            '"metrics":{"loc":500}}}'
        ),
        "expected_status": 400,
        "expected_error": "VALIDATION_FAILED",
        "expected_field_count": 19
    },
    {
        "name": "Malformed JSON",
        "endpoint": "/api/ml/predict",
        "body": '{"components":',
        "expected_status": 400,
        "expected_error": "INVALID_JSON",
        "expected_field_count": 0
    }
]

passed = 0

print("JAVA VALIDATION ERROR VERIFICATION")
print("=" * 65)

for test in test_cases:

    print("\nTEST:", test["name"])

    response = requests.post(
        BASE_URL + test["endpoint"],
        data=test["body"],
        headers={
            "Content-Type": "application/json"
        },
        timeout=30
    )

    print("HTTP status:", response.status_code)

    try:
        result = response.json()

    except ValueError:

        print("Response is not valid JSON")
        print("Raw response:", repr(response.text))
        print("RESULT: FAIL")

        continue

    print("Response body:")
    print(json.dumps(result, indent=4))

    if not isinstance(result, dict):
        print("RESULT: FAIL - Expected JSON object")
        continue

    field_errors = result.get("field_errors")

    status_valid = (
        response.status_code == test["expected_status"]
        and result.get("status") == test["expected_status"]
    )

    error_valid = (
        result.get("error") == test["expected_error"]
    )

    message_valid = (
        isinstance(result.get("message"), str)
        and bool(result["message"].strip())
    )

    fields_valid = (
        isinstance(field_errors, dict)
        and len(field_errors) == test["expected_field_count"]
    )

    path_valid = (
        result.get("path") == test["endpoint"]
    )

    print("\nStatus valid:", status_valid)
    print("Error code valid:", error_valid)
    print("Message available:", message_valid)
    print("Field errors valid:", fields_valid)
    print("Path valid:", path_valid)

    if all([
        status_valid,
        error_valid,
        message_valid,
        fields_valid,
        path_valid
    ]):

        print("RESULT: PASS")
        passed += 1

    else:
        print("RESULT: FAIL")

    print("-" * 65)

print("\nVERIFICATION SUMMARY")
print("=" * 65)
print("Total tests:", len(test_cases))
print("Passed:", passed)
print("Failed:", len(test_cases) - passed)

if passed == len(test_cases):

    print("\nALL JAVA VALIDATION TESTS PASSED!")

else:

    print("\nSOME VALIDATION TESTS FAILED")
    raise SystemExit(1)

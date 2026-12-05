
from pathlib import Path
import hashlib
import json


PROJECT_DIR = Path(__file__).resolve().parent.parent

MODEL_PATH = (
    PROJECT_DIR / "models" / "random_forest_model.pkl"
)

CONFIG_PATH = (
    PROJECT_DIR / "models" / "model_config.json"
)


def calculate_sha256(file_path: Path) -> str:

    digest = hashlib.sha256()

    with file_path.open("rb") as file:

        for chunk in iter(
            lambda: file.read(8192),
            b""
        ):
            digest.update(chunk)

    return digest.hexdigest()


def read_artifact_fingerprints() -> dict:

    return {
        "artifact_sha256": calculate_sha256(
            MODEL_PATH
        ),
        "config_sha256": calculate_sha256(
            CONFIG_PATH
        )
    }



def build_model_identity(
        fingerprints: dict
) -> dict:

    with CONFIG_PATH.open(
        "r",
        encoding="utf-8"
    ) as file:

        config = json.load(file)

    required_fields = [
        "model_key",
        "algorithm",
        "model_version",
        "metric_schema_version",
        "artifact_reference"
    ]

    missing_fields = [
        field
        for field in required_fields
        if field not in config
    ]

    if missing_fields:

        raise RuntimeError(
            "Missing required model configuration fields: "
            + ", ".join(missing_fields)
        )

    artifact_reference = (
        MODEL_PATH
        .relative_to(PROJECT_DIR)
        .as_posix()
    )

    if config["artifact_reference"] != artifact_reference:

        raise RuntimeError(
            "Model artifact reference mismatch"
        )

    return {
        "model_key": config["model_key"],
        "algorithm": config["algorithm"],
        "model_version": config["model_version"],
        "metric_schema_version": (
            config["metric_schema_version"]
        ),
        "artifact_reference": artifact_reference,
        **fingerprints
    }

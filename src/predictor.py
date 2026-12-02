
import json
from pathlib import Path

import joblib
import pandas as pd
import numpy as np


class DefectPredictor:

    def __init__(self):

        # Locate the project directory
        self.project_dir = Path(__file__).resolve().parent.parent

        # Locate model and configuration files
        self.model_path = (
            self.project_dir / "models" / "random_forest_model.pkl"
        )

        self.config_path = (
            self.project_dir / "models" / "model_config.json"
        )

        # Load trained model
        self.model = joblib.load(self.model_path)

        # Load model configuration
        with open(self.config_path, "r") as file:
            self.config = json.load(file)

        self.features = self.config["features"]

        self.threshold = self.config["classification_threshold"]

        # Find the probability column for defective class
        self.positive_class_index = list(
            self.model.classes_
        ).index(1)

    def validate_input(self, data):

        # Ensure input is a DataFrame
        if not isinstance(data, pd.DataFrame):
            raise TypeError("Input must be a pandas DataFrame")

        if data.empty:
            raise ValueError("Input data is empty")

        # Check for missing features
        missing_features = [
            feature for feature in self.features
            if feature not in data.columns
        ]

        if missing_features:
            raise ValueError(
                f"Missing required features: {missing_features}"
            )

        # Select features in the correct order
        feature_data = data[self.features].copy()

        # Ensure all features contain numeric values
        feature_data = feature_data.apply(
            pd.to_numeric, errors="raise"
        )

        # Check for missing or infinite values
        if not np.isfinite(
            feature_data.to_numpy(dtype=float)
        ).all():
            raise ValueError(
                "Input contains missing or infinite values"
            )

        return feature_data

    def predict(self, data):

        # Validate and prepare features
        X = self.validate_input(data)

        # Calculate defect probabilities
        probabilities = self.model.predict_proba(X)[
            :, self.positive_class_index
        ]

        # Apply selected classification threshold
        predictions = (
            probabilities >= self.threshold
        ).astype(int)

        # Prepare prediction results
        results = pd.DataFrame({
            "Defect_Probability": probabilities,
            "Predicted_Defect": predictions
        })

        results["Prediction_Label"] = np.where(
            predictions == 1,
            "Defective",
            "Non-defective"
        )

        # Preserve component names when available
        if "name.1" in data.columns:

            results.insert(
                0,
                "Component",
                data["name.1"].to_numpy()
            )

        return results

    def prioritize(self, data):

        # Generate predictions
        results = self.predict(data)

        # Sort components by defect probability
        results = results.sort_values(
            by="Defect_Probability",
            ascending=False,
            kind="stable"
        ).reset_index(drop=True)

        # Assign risk ranks
        results.insert(
            0,
            "Risk_Rank",
            range(1, len(results) + 1)
        )

        return results


import numpy as np
import pandas as pd
import shap

from predictor import DefectPredictor


class DefectExplainer:

    def __init__(self, predictor=None):

        # Reuse an existing predictor if provided
        self.predictor = (
            predictor if predictor is not None
            else DefectPredictor()
        )

        self.model = self.predictor.model

        self.features = self.predictor.features

        self.positive_class_index = (
            self.predictor.positive_class_index
        )

        # Initialize SHAP TreeExplainer
        self.explainer = shap.TreeExplainer(self.model)

        # Get baseline output for defective class
        self.base_value = float(
            self.explainer.expected_value[
                self.positive_class_index
            ]
        )

    def calculate_shap_values(self, data):

        # Validate input using existing predictor
        X = self.predictor.validate_input(data)

        # Calculate SHAP values
        shap_values = self.explainer.shap_values(X)

        # Support older and newer SHAP output formats
        if isinstance(shap_values, list):

            shap_class1 = shap_values[
                self.positive_class_index
            ]

        elif isinstance(shap_values, np.ndarray):

            if shap_values.ndim != 3:
                raise ValueError(
                    "Unexpected SHAP output dimensions"
                )

            shap_class1 = shap_values[
                :, :, self.positive_class_index
            ]

        else:
            raise ValueError(
                "Unsupported SHAP output format"
            )

        if shap_class1.shape != X.shape:
            raise ValueError("SHAP output shape mismatch")

        return shap_class1

    def explain_component(self, data):

        # Validate input
        X = self.predictor.validate_input(data)

        # Accept exactly one component
        if len(X) != 1:
            raise ValueError(
                "Provide exactly one component"
            )

        # Get prediction
        prediction = self.predictor.predict(data).iloc[0]

        probability = float(
            prediction["Defect_Probability"]
        )

        # Get individual SHAP contributions
        shap_values = self.calculate_shap_values(X)[0]

        # Prepare feature explanations
        contributions = []

        for feature, value, shap_value in zip(
            self.features,
            X.iloc[0].values,
            shap_values
        ):

            contribution = {
                "feature": feature,
                "feature_value": float(value),
                "shap_value": float(shap_value),
                "absolute_shap": float(abs(shap_value)),
                "impact": (
                    "Increases defect score"
                    if shap_value > 0
                    else "Decreases defect score"
                    if shap_value < 0
                    else "No impact"
                )
            }

            contributions.append(contribution)

        # Sort by contribution magnitude
        contributions.sort(
            key=lambda item: item["absolute_shap"],
            reverse=True
        )

        # Reconstruct model output
        reconstructed_probability = float(
            self.base_value + np.sum(shap_values)
        )

        # Verify SHAP additivity
        explanation_valid = bool(
            np.isclose(
                probability,
                reconstructed_probability,
                rtol=1e-5,
                atol=1e-8
            )
        )

        if not explanation_valid:
            raise ValueError(
                "SHAP output does not match model probability"
            )

        result = {
            "component": (
                str(data["name.1"].iloc[0])
                if "name.1" in data.columns
                else None
            ),
            "defect_probability": probability,
            "predicted_defect": int(
                prediction["Predicted_Defect"]
            ),
            "prediction_label": str(
                prediction["Prediction_Label"]
            ),
            "base_value": self.base_value,
            "reconstructed_probability": (
                reconstructed_probability
            ),
            "explanation_valid": explanation_valid,
            "feature_contributions": contributions
        }

        return result

    def global_feature_importance(self, data):

        # Calculate SHAP contributions
        shap_values = self.calculate_shap_values(data)

        # Calculate mean absolute SHAP values
        importance_values = np.abs(
            shap_values
        ).mean(axis=0)

        importance = pd.DataFrame({
            "Feature": self.features,
            "Mean_Absolute_SHAP": importance_values
        })

        importance = importance.sort_values(
            by="Mean_Absolute_SHAP",
            ascending=False
        ).reset_index(drop=True)

        return importance


from pathlib import Path

import pandas as pd

from predictor import DefectPredictor


# Locate project directory
project_dir = Path(__file__).resolve().parent.parent

# Locate dataset
dataset_path = (
    project_dir / "dataset" / "raw" / "ant-1.7.csv"
)

# Load dataset
df = pd.read_csv(dataset_path)

# Initialize predictor
predictor = DefectPredictor()

print("Model loaded successfully!")
print("Model:", predictor.config["model_name"])
print("Threshold:", predictor.threshold)
print("Required features:", len(predictor.features))

# Test the first five components
sample_data = df.head(5)

predictions = predictor.predict(sample_data)

print("\nSAMPLE PREDICTIONS:\n")

print(predictions.to_string(index=False))

# Rank all components
ranked_results = predictor.prioritize(df)

print("\nTOP 10 HIGH-RISK COMPONENTS:\n")

print(ranked_results.head(10).to_string(index=False))

print("\nTotal components:", len(ranked_results))

print(
    "Predicted defective:",
    (ranked_results["Predicted_Defect"] == 1).sum()
)

print(
    "Predicted non-defective:",
    (ranked_results["Predicted_Defect"] == 0).sum()
)

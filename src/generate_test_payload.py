
import json
from pathlib import Path

import sys
import pandas as pd


project_dir = Path(__file__).resolve().parent.parent

df = pd.read_csv(
    project_dir / "dataset" / "raw" / "ant-1.7.csv"
)

with open(
    project_dir / "models" / "model_config.json",
    "r"
) as file:

    config = json.load(file)

features = config["features"]

# Select three known Java components
selected_components = [
    "org.apache.tools.ant.taskdefs.condition.Or",
    "org.apache.tools.ant.taskdefs.ExecuteOn",
    "org.apache.tools.ant.types.RedirectorElement"
]

components = []

for component_name in selected_components:

    matches = df[
        df["name.1"] == component_name
    ]

    if len(matches) != 1:

        raise ValueError(
            f"Expected one matching component: "
            f"{component_name}"
        )

    row = matches.iloc[0]

    metrics = {
        feature: float(row[feature])
        for feature in features
    }

    components.append({
        "component": component_name,
        "metrics": metrics
    })

if len(sys.argv) > 1 and sys.argv[1] == "explain":

    target_name = (
        sys.argv[2]
        if len(sys.argv) > 2
        else "org.apache.tools.ant.types.RedirectorElement"
    )

    matches = df[df["name.1"] == target_name]

    if len(matches) != 1:
        raise ValueError(
            f"Expected one matching component: {target_name}"
        )

    row = matches.iloc[0]

    payload = {
        "component": {
            "component": target_name,
            "metrics": {
                feature: float(row[feature])
                for feature in features
            }
        }
    }

else:

    payload = {
        "components": components
    }

print(json.dumps(payload, indent=4, allow_nan=False))
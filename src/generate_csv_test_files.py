
from pathlib import Path

import pandas as pd


project_dir = Path(__file__).resolve().parent.parent

dataset_path = (
    project_dir / "dataset" / "raw" / "ant-1.7.csv"
)

output_dir = project_dir / "dataset" / "test_uploads"

output_dir.mkdir(parents=True, exist_ok=True)

df = pd.read_csv(dataset_path)

sample = df.head(3).copy()


# 1. Valid unlabeled dataset
unlabeled = sample.drop(
    columns=["bug", "defective"],
    errors="ignore"
)

unlabeled = unlabeled.rename(
    columns={"name.1": "component"}
)

unlabeled.to_csv(
    output_dir / "valid_unlabeled.csv",
    index=False
)


# 2. Missing required feature
missing_feature = sample.drop(columns=["loc"])

missing_feature.to_csv(
    output_dir / "missing_feature.csv",
    index=False
)


# 3. Invalid numerical metric
invalid_numeric = sample.copy()

invalid_numeric["loc"] = (
    invalid_numeric["loc"].astype(object)
)

invalid_numeric.loc[
    invalid_numeric.index[0], "loc"
] = "invalid_value"

invalid_numeric.to_csv(
    output_dir / "invalid_numeric.csv",
    index=False
)


# 4. Duplicate component
duplicate_component = pd.concat(
    [sample, sample.iloc[[0]]],
    ignore_index=True
)

duplicate_component.to_csv(
    output_dir / "duplicate_component.csv",
    index=False
)


# 5. Missing metric value
missing_value = sample.copy()

missing_value.loc[
    missing_value.index[0], "loc"
] = float("nan")

missing_value.to_csv(
    output_dir / "missing_value.csv",
    index=False
)


# 6. Header only
sample.head(0).to_csv(
    output_dir / "empty_dataset.csv",
    index=False
)


# 7. Invalid defect label
invalid_label = sample.copy()

invalid_label.loc[
    invalid_label.index[0], "bug"
] = -1

invalid_label.to_csv(
    output_dir / "invalid_label.csv",
    index=False
)


# 8. Valid reordered columns
reordered = unlabeled[
    list(reversed(unlabeled.columns))
]

reordered.to_csv(
    output_dir / "valid_reordered.csv",
    index=False
)


print("CSV TEST FILES GENERATED")
print("=" * 50)

for file in sorted(output_dir.glob("*.csv")):

    print(file.name)

print("\nOutput directory:", output_dir)

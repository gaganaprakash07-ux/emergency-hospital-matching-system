"""
CareRoute Machine Learning Acceptance Model Trainer
Trains a Random Forest classifier using scikit-learn to predict the
probability of a hospital accepting and successfully intaking an emergency referral.
Exports trained pipeline to models/acceptance_model.joblib
"""
import os
import joblib
import numpy as np
import pandas as pd
from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, roc_auc_score
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler


def generate_synthetic_training_data(n_samples: int = 1200, random_state: int = 42):
    """
    Generates realistic emergency admission training data based on real-world triage criteria.
    Features:
    - urgency_weight: 1 (Low), 2 (Moderate), 3 (High), 4 (Critical)
    - specialty_match: 1 (Matched), 0 (Lacks specialist)
    - icu_ratio: available_icu / max(1, total_icu)
    - doctor_on_duty: 1 (Yes), 0 (No)
    - equipment_operational: 1 (Yes), 0 (No)
    - distance_km: continuous (0.5 to 30.0 km)
    - travel_time_mins: continuous (3 to 60 mins)
    """
    np.random.seed(random_state)

    urgency = np.random.choice([1, 2, 3, 4], size=n_samples, p=[0.1, 0.25, 0.45, 0.2])
    spec_match = np.random.choice([1, 0], size=n_samples, p=[0.75, 0.25])
    doctor_duty = np.random.choice([1, 0], size=n_samples, p=[0.85, 0.15])
    equip_op = np.random.choice([1, 0], size=n_samples, p=[0.80, 0.20])
    icu_ratio = np.clip(np.random.beta(2, 5, size=n_samples) * 1.5, 0.0, 1.0)
    distance = np.random.exponential(scale=6.5, size=n_samples) + 0.8
    distance = np.clip(distance, 0.5, 35.0)
    travel_time = distance * 2.2 + np.random.uniform(2, 6, size=n_samples)

    # Acceptance probability formula
    logits = (
        + 1.8 * spec_match
        + 1.5 * doctor_duty
        + 1.2 * equip_op
        + 2.0 * icu_ratio
        - 0.08 * travel_time
        - 0.4 * (urgency >= 3) * (icu_ratio < 0.1)  # Penalize high urgency with low ICU
        - 1.5 * (urgency == 4) * (spec_match == 0)   # Critical without specialist
    )
    prob = 1.0 / (1.0 + np.exp(-logits))
    accepted = (prob > 0.55).astype(int)

    df = pd.DataFrame({
        "urgency": urgency,
        "specialty_match": spec_match,
        "doctor_on_duty": doctor_duty,
        "equipment_operational": equip_op,
        "icu_ratio": icu_ratio,
        "distance_km": distance,
        "travel_time_mins": travel_time,
        "accepted": accepted
    })
    return df


def train_and_export_model():
    print("Generating training dataset from referral clinical features...")
    df = generate_synthetic_training_data(1500)

    feature_cols = [
        "urgency", "specialty_match", "doctor_on_duty",
        "equipment_operational", "icu_ratio", "distance_km", "travel_time_mins"
    ]
    X = df[feature_cols]
    y = df["accepted"]

    X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)

    pipeline = Pipeline([
        ("scaler", StandardScaler()),
        ("classifier", RandomForestClassifier(
            n_estimators=100,
            max_depth=6,
            random_state=42
        ))
    ])

    print("Training scikit-learn Random Forest Classifier...")
    pipeline.fit(X_train, y_train)

    preds = pipeline.predict(X_test)
    probs = pipeline.predict_proba(X_test)[:, 1]

    acc = accuracy_score(y_test, preds)
    auc = roc_auc_score(y_test, probs)

    print(f"✓ Model Training Completed!")
    print(f"  Accuracy: {acc * 100:.2f}%")
    print(f"  ROC-AUC Score: {auc:.4f}")

    models_dir = os.path.join(os.path.dirname(__file__), "models")
    os.makedirs(models_dir, exist_ok=True)
    model_path = os.path.join(models_dir, "acceptance_model.joblib")

    joblib.dump({
        "pipeline": pipeline,
        "features": feature_cols,
        "metrics": {"accuracy": acc, "roc_auc": auc}
    }, model_path)

    print(f"✓ Trained model successfully exported to: {model_path}")
    return model_path


if __name__ == "__main__":
    train_and_export_model()

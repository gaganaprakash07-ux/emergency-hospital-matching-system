"""
Emergency Hospital Matching and Multi-Criteria Ranking Algorithm
Implements MCDA (Multi-Criteria Decision Analysis) combining clinical capability,
resource availability, and geographic travel time, boosted by scikit-learn ML model.
"""
import os
import math
from typing import List, Optional, Tuple
import joblib
import pandas as pd
from models import (
    PatientInput,
    HospitalBase,
    HospitalMatch,
    ScoreBreakdown,
    TriageAssessment,
    Coordinates
)

_ml_artifact = None


def get_ml_pipeline():
    global _ml_artifact
    if _ml_artifact is None:
        model_path = os.path.join(os.path.dirname(__file__), "models", "acceptance_model.joblib")
        if os.path.exists(model_path):
            try:
                _ml_artifact = joblib.load(model_path)
            except Exception:
                _ml_artifact = False
        else:
            _ml_artifact = False
    return _ml_artifact if _ml_artifact is not False else None


def predict_ml_acceptance(
    hospital: HospitalBase,
    patient: PatientInput,
    triage: TriageAssessment,
    distance_km: Optional[float],
    eta: Optional[int]
) -> Optional[float]:
    artifact = get_ml_pipeline()
    if not artifact:
        return None
    try:
        urgency_map = {"Low": 1, "Moderate": 2, "High": 3, "Critical": 4}
        u_val = urgency_map.get(patient.urgency, 3)

        req_spec = (patient.specialist or "").strip().lower()
        h_specs = [s.strip().lower() for s in hospital.specialties]
        spec_match = 1 if (req_spec in h_specs or req_spec == "not sure") else 0

        doc_duty = 1 if hospital.doctorAvailable else 0
        equip_op = 1 if hospital.equipment else 0
        icu_rat = min(1.0, max(0.0, hospital.beds / 10.0))
        dist = distance_km if distance_km is not None else 8.0
        travel = eta if eta is not None else int(dist * 2.2 + 3)

        df = pd.DataFrame([{
            "urgency": u_val,
            "specialty_match": spec_match,
            "doctor_on_duty": doc_duty,
            "equipment_operational": equip_op,
            "icu_ratio": icu_rat,
            "distance_km": dist,
            "travel_time_mins": travel
        }])

        prob = artifact["pipeline"].predict_proba(df)[0, 1]
        return round(float(prob) * 100, 1)
    except Exception:
        return None


def haversine_distance(coord1: Coordinates, coord2: Coordinates) -> float:
    """Calculate the great-circle distance between two geographic coordinates in kilometers."""
    r = 6371.0  # Earth radius in kilometers

    lat1 = math.radians(coord1.lat)
    lon1 = math.radians(coord1.lng)
    lat2 = math.radians(coord2.lat)
    lon2 = math.radians(coord2.lng)

    dlat = lat2 - lat1
    dlon = lon2 - lon1

    a = math.sin(dlat / 2.0) ** 2 + math.cos(lat1) * math.cos(lat2) * math.sin(dlon / 2.0) ** 2
    c = 2.0 * math.atan2(math.sqrt(a), math.sqrt(1.0 - a))

    return round(r * c, 2)


def estimate_eta_minutes(distance_km: float) -> int:
    """
    Estimate ambulance travel time in urban traffic.
    Average emergency vehicle speed ~32 km/h plus 2-3 mins dispatch buffer.
    """
    if distance_km <= 0:
        return 2
    avg_speed_kmh = 32.0
    travel_time = (distance_km / avg_speed_kmh) * 60.0
    return max(3, round(travel_time + 2.5))


def compute_proximity_score(distance_km: Optional[float]) -> float:
    """
    Computes a proximity score (0-100) using an exponential decay model:
    Score = 100 * exp(-distance / 10.0)
    """
    if distance_km is None:
        return 50.0  # Neutral fallback when distance is unknown
    if distance_km <= 0.8:
        return 100.0
    # Exponential decay over distance
    score = 100.0 * math.exp(-distance_km / 10.0)
    return max(5.0, min(100.0, score))


def compute_capability_score(
    hospital: HospitalBase,
    patient: PatientInput,
    triage: TriageAssessment
) -> Tuple[float, List[str], List[str]]:
    """
    Evaluates clinical match between patient needs and hospital facilities.
    Returns (capability_score, positive_reasons, warnings).
    """
    score = 0.0
    reasons = []
    warnings = []

    # 1. Primary Specialty Match
    req_spec = patient.specialist
    hospital_specialties = [s.strip().lower() for s in hospital.specialties]
    primary_matched = False

    if req_spec and req_spec != "Not sure":
        if req_spec.strip().lower() in hospital_specialties:
            score += 45.0
            reasons.append(f"✓ Dedicated specialist in {req_spec} present")
            primary_matched = True
        else:
            score -= 25.0
            warnings.append(f"❌ Requested specialty '{req_spec}' not listed at this hospital")
    else:
        # Check against triage recommended specialties
        for spec in triage.recommended_specialties:
            if spec.strip().lower() in hospital_specialties:
                score += 40.0
                reasons.append(f"✓ Meets clinical need for {spec}")
                primary_matched = True
                break

    # 2. Critical Care / Emergency Medicine support
    if any(s in hospital_specialties for s in ["emergency medicine", "critical care"]):
        score += 20.0
        reasons.append("✓ Emergency & critical care department active")

    # 3. Doctor Availability
    if hospital.doctorAvailable:
        score += 20.0
        reasons.append("✓ On-duty medical doctor immediately available")
    else:
        score -= 15.0
        warnings.append("⚠ No on-duty doctor currently confirmed")

    # 4. Equipment Availability
    if hospital.equipment:
        score += 15.0
        reasons.append("✓ Emergency diagnostics and life-support equipment operational")
    else:
        if patient.equipment == "Required":
            score -= 30.0
            warnings.append("❌ Lacks required emergency equipment")
        else:
            score -= 10.0
            warnings.append("⚠ Specialized equipment not listed")

    clamped_score = max(0.0, min(100.0, score))
    return clamped_score, reasons, warnings


def compute_resource_score(
    hospital: HospitalBase,
    patient: PatientInput
) -> Tuple[float, List[str], List[str]]:
    """
    Evaluates ICU beds and operational capacity.
    Returns (resource_score, positive_reasons, warnings).
    """
    score = 0.0
    reasons = []
    warnings = []

    beds = hospital.beds
    icu_needed = patient.icu == "Yes"

    if icu_needed:
        if beds >= 4:
            score += 60.0
            reasons.append(f"✓ High ICU availability ({beds} beds open)")
        elif beds in [2, 3]:
            score += 45.0
            reasons.append(f"✓ ICU beds available ({beds} beds open)")
        elif beds == 1:
            score += 25.0
            warnings.append("⚠ Critical bed constraint: only 1 ICU bed remaining")
        else:
            score -= 40.0
            warnings.append("❌ Zero ICU beds available (Patient requires ICU)")
    else:
        if beds > 0:
            score += 50.0
            reasons.append(f"✓ Bed capacity open ({beds} ICU beds)")
        else:
            score += 30.0

    # Operational status factor
    status = (hospital.status or "Available").strip().capitalize()
    if status == "Available":
        score += 40.0
        reasons.append("✓ Hospital status: Full operating readiness")
    elif status == "Limited":
        score += 15.0
        warnings.append("⚠ Hospital status: Operating under limited emergency capacity")
    else:
        score += 5.0
        warnings.append(f"⚠ Hospital operating status: {status}")

    clamped_score = max(0.0, min(100.0, score))
    return clamped_score, reasons, warnings


def rank_hospitals(
    patient: PatientInput,
    hospitals: List[HospitalBase],
    triage: TriageAssessment
) -> List[HospitalMatch]:
    """
    Evaluates every candidate hospital, computes multi-criteria score breakdown,
    applies urgency-weighted aggregation, and ranks the results.
    """
    weights = triage.weights
    w_travel = weights["w_travel"]
    w_capability = weights["w_capability"]
    w_resource = weights["w_resource"]

    patient_coords = patient.patientLocation

    results: List[HospitalMatch] = []

    for hospital in hospitals:
        # Distance calculation
        distance_km = None
        eta = None
        if patient_coords and patient_coords.lat and patient_coords.lng:
            h_coords = Coordinates(lat=hospital.lat, lng=hospital.lng)
            distance_km = haversine_distance(patient_coords, h_coords)
            eta = estimate_eta_minutes(distance_km)

        # Sub-scores
        proximity_score = compute_proximity_score(distance_km)
        capability_score, cap_reasons, cap_warns = compute_capability_score(hospital, patient, triage)
        resource_score, res_reasons, res_warns = compute_resource_score(hospital, patient)

        # Composite score
        raw_composite = (
            (w_travel * proximity_score) +
            (w_capability * capability_score) +
            (w_resource * resource_score)
        )

        # Critical constraints penalties
        if patient.icu == "Yes" and hospital.beds == 0:
            raw_composite = min(raw_composite, 38.0)

        if patient.equipment == "Required" and not hospital.equipment:
            raw_composite = min(raw_composite, 42.0)

        # Final score bounded to [0, 99]
        final_score = int(round(max(0.0, min(99.0, raw_composite))))

        # Machine Learning Scikit-Learn Acceptance Predictor
        ml_prob = predict_ml_acceptance(hospital, patient, triage, distance_km, eta)
        if ml_prob is not None:
            blended_score = int(round(0.70 * final_score + 0.30 * ml_prob))
            final_score = max(0, min(99, blended_score))
            cap_reasons.append(f"🤖 Scikit-Learn Model Acceptance Confidence: {ml_prob:.0f}%")

        # Strict Clinical Safety Constraints (override any statistical score)
        if patient.icu == "Yes" and hospital.beds == 0:
            final_score = min(final_score, 38)

        if patient.equipment == "Required" and not hospital.equipment:
            final_score = min(final_score, 42)

        # Distance reason
        if distance_km is not None and eta is not None:
            if distance_km <= 4.0:
                cap_reasons.insert(0, f"✓ Close proximity: {distance_km:.1f} km away (~{eta} min ETA)")
            else:
                cap_warns.append(f"Distance: {distance_km:.1f} km (~{eta} min ETA)")

        score_breakdown = ScoreBreakdown(
            capability_score=round(capability_score, 1),
            resource_score=round(resource_score, 1),
            proximity_score=round(proximity_score, 1),
            weights_used=weights
        )

        match_entry = HospitalMatch(
            id=hospital.id,
            name=hospital.name,
            address=hospital.address,
            lat=hospital.lat,
            lng=hospital.lng,
            phone=hospital.phone,
            beds=hospital.beds,
            specialties=hospital.specialties,
            doctorAvailable=hospital.doctorAvailable,
            equipment=hospital.equipment,
            status=hospital.status,
            score=final_score,
            distance=distance_km,
            eta_minutes=eta,
            match_reasons=cap_reasons + res_reasons,
            warnings=cap_warns + res_warns,
            score_breakdown=score_breakdown
        )
        results.append(match_entry)

    # Sort primarily by composite score (highest first), then by distance (nearest first)
    results.sort(
        key=lambda h: (
            -h.score,
            h.distance if h.distance is not None else 9999
        )
    )

    return results

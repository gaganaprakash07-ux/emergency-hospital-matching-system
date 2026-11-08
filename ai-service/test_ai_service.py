"""
Direct Unit & Integration Tests for CareRoute AI Matching Engine
"""
from models import PatientInput, Coordinates, JavaRankRequest
from triage_engine import assess_patient_triage
from matching_engine import rank_hospitals, haversine_distance
from hospital_registry import get_default_hospitals
from main import (
    health_check,
    triage_patient,
    match_hospitals_frontend,
    rank_hospitals_backend
)


def test_health_check():
    res = health_check()
    assert res["status"] == "healthy"
    print("✓ Health check test passed")


def test_triage_critical_condition():
    patient = PatientInput(
        patientName="John Doe",
        age=58,
        condition="Chest pain",
        urgency="Critical",
        specialist="Cardiology",
        icu="Yes",
        equipment="Required"
    )
    triage = assess_patient_triage(patient)
    assert triage.urgency_category == "CRITICAL"
    assert triage.weights["w_travel"] == 0.45  # Travel time prioritized
    assert "Cardiology" in triage.recommended_specialties
    print("✓ Triage critical condition test passed")


def test_haversine_distance():
    c1 = Coordinates(lat=12.9719, lng=77.6011)
    c2 = Coordinates(lat=12.9668, lng=77.6068)
    dist = haversine_distance(c1, c2)
    assert 0.5 < dist < 2.0  # Around 0.84 km
    print(f"✓ Haversine distance test passed ({dist} km)")


def test_matching_endpoint_chest_pain():
    patient = PatientInput(
        patientName="Ramesh Kumar",
        age=62,
        gender="Male",
        phone="9876543210",
        condition="Chest pain",
        urgency="Critical",
        specialist="Cardiology",
        icu="Yes",
        equipment="Required",
        location="12.9716, 77.5946",
        patientLocation=Coordinates(lat=12.9716, lng=77.5946)
    )
    results = match_hospitals_frontend(patient)
    assert len(results) > 0

    top = results[0]
    print(f"✓ Top ranked hospital: {top.name} with score {top.score}% (distance: {top.distance} km, ETA: {top.eta_minutes} mins)")
    assert "Cardiology" in top.specialties
    assert top.score >= 70
    assert top.distance is not None
    assert top.doctorAvailable is True
    assert len(top.match_reasons) > 0


def test_zero_icu_bed_penalty():
    patient = PatientInput(
        condition="Severe bleeding",
        urgency="Critical",
        specialist="General Surgery",
        icu="Yes",
        equipment="Required",
        patientLocation=Coordinates(lat=12.9716, lng=77.5946)
    )
    triage = assess_patient_triage(patient)
    hospitals = get_default_hospitals()
    ranked = rank_hospitals(patient, hospitals, triage)

    # GreenCross has 0 ICU beds
    greencross = next(h for h in ranked if h.id == 3)
    assert greencross.beds == 0
    assert any("Zero ICU beds" in w for w in greencross.warnings)
    assert greencross.score <= 40
    print(f"✓ Zero ICU bed penalty test passed: GreenCross score capped at {greencross.score}%")


def test_java_backend_endpoint():
    req = JavaRankRequest(
        patient=PatientInput(
            patientName="Anita Roy",
            age=34,
            gender="Female",
            phone="9123456789",
            condition="Road traffic injury",
            urgency="High",
            specialist="Orthopedics",
            icu="No",
            equipment="Not required",
            patientLocation=Coordinates(lat=12.9600, lng=77.6000)
        )
    )
    res = rank_hospitals_backend(req)
    assert res.total_evaluated > 0
    assert res.triage_assessment is not None
    assert len(res.recommendations) > 0
    print(f"✓ Java backend integration test passed: evaluated {res.total_evaluated} hospitals")


if __name__ == "__main__":
    print("\n=== RUNNING AI SERVICE TESTS ===")
    test_health_check()
    test_triage_critical_condition()
    test_haversine_distance()
    test_matching_endpoint_chest_pain()
    test_zero_icu_bed_penalty()
    test_java_backend_endpoint()
    print("=== ALL TESTS PASSED SUCCESSFULLY! ===\n")

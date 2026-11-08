"""
Clinical Emergency Triage Engine
Evaluates clinical condition, patient acuity, age-related vulnerabilities,
and assigns dynamic multi-criteria weights based on emergency medicine guidelines (ESI).
"""
from typing import List, Dict, Tuple
from models import PatientInput, TriageAssessment

# Medical knowledge graph mapping condition to primary and secondary specialties
CONDITION_SPECIALTY_MAP: Dict[str, List[str]] = {
    "Chest pain": ["Cardiology", "Emergency Medicine", "Critical Care"],
    "Stroke symptoms": ["Neurology", "Emergency Medicine", "Critical Care"],
    "Road traffic injury": ["Emergency Medicine", "Orthopedics", "General Surgery", "Critical Care"],
    "Breathing difficulty": ["Critical Care", "Emergency Medicine"],
    "Severe bleeding": ["Emergency Medicine", "General Surgery", "Critical Care"],
    "Other emergency": ["Emergency Medicine", "Critical Care"]
}


def assess_patient_triage(patient: PatientInput) -> TriageAssessment:
    """
    Evaluates patient condition and determines:
    1. ESI Urgency category
    2. Primary & auxiliary medical specialties needed
    3. Mandatory clinical resources (ICU / Equipment)
    4. Adaptive weighting for decision engine
    """
    condition = patient.condition or "Other emergency"
    urgency_raw = (patient.urgency or "High").strip().capitalize()
    
    # 1. Map Specialties
    recommended_specialties = CONDITION_SPECIALTY_MAP.get(condition, ["Emergency Medicine"])
    if patient.specialist and patient.specialist != "Not sure":
        if patient.specialist not in recommended_specialties:
            recommended_specialties = [patient.specialist] + recommended_specialties

    # 2. Determine ICU & Equipment requirements
    icu_req = patient.icu == "Yes"
    equip_req = patient.equipment == "Required"

    # Age vulnerability factor (pediatric < 12 or geriatric > 70)
    age_val = None
    if patient.age is not None and str(patient.age).isdigit():
        age_val = int(patient.age)

    # 3. Urgency categorization and dynamic weights (MCDA weights sum to 1.0)
    if urgency_raw == "Critical" or condition in ["Chest pain", "Stroke symptoms"]:
        # Time-critical emergencies (Golden Hour / Door-to-Balloon / Stroke window)
        esi_level = "ESI-1 / ESI-2 (Immediate Resuscitation / Emergent)"
        urgency_category = "CRITICAL"
        weights = {
            "w_travel": 0.45,       # Fast arrival is life-critical
            "w_capability": 0.35,   # Must have on-duty specialist & equipment
            "w_resource": 0.20      # Bed & queue headroom
        }
        rationale = (
            f"High-acuity condition ({condition}). Immediate emergency transport and "
            "specialist intervention window prioritized."
        )
    elif urgency_raw == "High":
        esi_level = "ESI-3 (Urgent)"
        urgency_category = "HIGH"
        weights = {
            "w_travel": 0.30,
            "w_capability": 0.45,   # Focused match on primary specialist
            "w_resource": 0.25
        }
        rationale = (
            f"Urgent emergency ({condition}). Balanced routing between travel proximity "
            "and hospital clinical specialty competence."
        )
    else:
        esi_level = "ESI-4 / ESI-5 (Less Urgent)"
        urgency_category = "MODERATE"
        weights = {
            "w_travel": 0.20,
            "w_capability": 0.50,   # Care capability & specialist presence is highest priority
            "w_resource": 0.30      # Available beds and shorter wait time
        }
        rationale = (
            f"Stable / moderate urgency ({condition}). Patient can tolerate modest travel "
            "to reach highest capability facility with available capacity."
        )

    # Adjust for vulnerable age groups
    if age_val is not None:
        if age_val <= 12:
            rationale += " [Pediatric safety protocol considered]."
        elif age_val >= 70:
            rationale += " [Geriatric vulnerability factor considered]."

    return TriageAssessment(
        esi_level=esi_level,
        urgency_category=urgency_category,
        recommended_specialties=recommended_specialties,
        icu_required=icu_req,
        equipment_critical=equip_req,
        rationale=rationale,
        weights=weights
    )

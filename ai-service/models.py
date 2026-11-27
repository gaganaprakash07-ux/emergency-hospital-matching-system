from typing import List, Optional, Dict, Any, Union
from pydantic import BaseModel, Field, ConfigDict


class Coordinates(BaseModel):
    lat: float
    lng: float


class PatientInput(BaseModel):
    patientName: Optional[str] = Field(default="", description="Name of the patient")
    age: Optional[Union[int, str]] = Field(default=None, description="Age of the patient")
    gender: Optional[str] = Field(default="", description="Gender of the patient")
    phone: Optional[str] = Field(default="", description="Contact phone number")
    condition: str = Field(default="Chest pain", description="Reported medical condition")
    urgency: str = Field(default="High", description="Emergency urgency: Critical, High, Moderate")
    specialist: str = Field(default="Cardiology", description="Requested specialist")
    icu: str = Field(default="Yes", description="ICU bed required: Yes, No, Unknown")
    equipment: str = Field(default="Required", description="Special equipment: Required, Not required, Unknown")
    location: Optional[str] = Field(default="", description="Address string or coordinates text")
    patientLocation: Optional[Coordinates] = Field(default=None, description="GPS coordinates of patient")


class HospitalBase(BaseModel):
    id: Union[int, str]
    name: str
    address: Optional[str] = Field(default="Bengaluru", description="Hospital street address")
    lat: Optional[float] = Field(default=12.9719, description="Latitude")
    lng: Optional[float] = Field(default=77.6011, description="Longitude")
    phone: Optional[str] = "0800000000"
    beds: int = Field(default=0, description="Available ICU beds")
    specialties: List[str] = Field(default_factory=list, description="Medical specialties available")
    doctorAvailable: bool = Field(default=True, description="Doctor listed / on-duty")
    equipment: bool = Field(default=True, description="Required medical equipment operational")
    status: str = Field(default="Available", description="Operational status: Available, Limited, Full")


class ScoreBreakdown(BaseModel):
    capability_score: float = Field(..., description="Capability match score (0-100)")
    resource_score: float = Field(..., description="Resource & bed availability score (0-100)")
    proximity_score: float = Field(..., description="Proximity & travel time score (0-100)")
    weights_used: Dict[str, float] = Field(..., description="Dynamic weights applied based on urgency")


class HospitalMatch(HospitalBase):
    score: int = Field(..., description="Final composite AI match score (0-99)")
    distance: Optional[float] = Field(default=None, description="Distance in kilometers")
    eta_minutes: Optional[int] = Field(default=None, description="Estimated ambulance travel time in minutes")
    match_reasons: List[str] = Field(default_factory=list, description="Explainable AI key justification factors")
    warnings: List[str] = Field(default_factory=list, description="Clinical or resource cautions")
    score_breakdown: Optional[ScoreBreakdown] = Field(default=None, description="Sub-scores breakdown")


class TriageAssessment(BaseModel):
    esi_level: str
    urgency_category: str
    recommended_specialties: List[str]
    icu_required: bool
    equipment_critical: bool
    rationale: str
    weights: Dict[str, float]


class MatchResponse(BaseModel):
    total_evaluated: int
    triage_assessment: TriageAssessment
    recommendations: List[HospitalMatch]


class JavaRankRequest(BaseModel):
    model_config = ConfigDict(populate_by_name=True)

    patient: PatientInput
    candidate_hospitals: Optional[List[HospitalBase]] = Field(
        default=None,
        alias="candidateHospitals"
    )

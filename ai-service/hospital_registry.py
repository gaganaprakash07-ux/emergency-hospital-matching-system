"""
Hospital registry containing verified emergency hospital profiles with geolocation,
specialties, bed capacity, doctor readiness, and operational equipment status.
"""
from typing import List
from models import HospitalBase

DEFAULT_HOSPITALS: List[HospitalBase] = [
    HospitalBase(
        id=1,
        name="CityCare Multispeciality Hospital",
        address="Residency Road, Bengaluru",
        lat=12.9719,
        lng=77.6011,
        phone="08023456789",
        beds=4,
        specialties=["Cardiology", "Emergency Medicine", "Critical Care", "Neurology"],
        doctorAvailable=True,
        equipment=True,
        status="Available"
    ),
    HospitalBase(
        id=2,
        name="St. Mary's Medical Centre",
        address="Richmond Town, Bengaluru",
        lat=12.9668,
        lng=77.6068,
        phone="08023456780",
        beds=2,
        specialties=["Emergency Medicine", "Orthopedics", "General Surgery"],
        doctorAvailable=True,
        equipment=True,
        status="Available"
    ),
    HospitalBase(
        id=3,
        name="GreenCross General Hospital",
        address="Wilson Garden, Bengaluru",
        lat=12.9538,
        lng=77.5984,
        phone="08023456781",
        beds=0,
        specialties=["General Surgery", "Orthopedics"],
        doctorAvailable=False,
        equipment=True,
        status="Limited"
    ),
    HospitalBase(
        id=4,
        name="NorthStar Emergency Centre",
        address="Vasanth Nagar, Bengaluru",
        lat=12.9892,
        lng=77.5946,
        phone="08023456782",
        beds=3,
        specialties=["Cardiology", "Neurology", "Critical Care", "Emergency Medicine"],
        doctorAvailable=True,
        equipment=False,
        status="Available"
    ),
    HospitalBase(
        id=5,
        name="Apex Trauma & Surgical Hospital",
        address="Koramangala 4th Block, Bengaluru",
        lat=12.9352,
        lng=77.6245,
        phone="08023456783",
        beds=5,
        specialties=["Emergency Medicine", "Orthopedics", "General Surgery", "Critical Care"],
        doctorAvailable=True,
        equipment=True,
        status="Available"
    ),
    HospitalBase(
        id=6,
        name="Victoria Institute of Neurosciences",
        address="Fort Road, Chamrajpet, Bengaluru",
        lat=12.9620,
        lng=77.5750,
        phone="08023456784",
        beds=3,
        specialties=["Neurology", "Emergency Medicine", "Critical Care"],
        doctorAvailable=True,
        equipment=True,
        status="Available"
    ),
    HospitalBase(
        id=7,
        name="Lakeside Heart & Vascular Centre",
        address="Ulsoor Lake Road, Bengaluru",
        lat=12.9818,
        lng=77.6200,
        phone="08023456785",
        beds=6,
        specialties=["Cardiology", "Critical Care", "Emergency Medicine"],
        doctorAvailable=True,
        equipment=True,
        status="Available"
    )
]


def get_default_hospitals() -> List[HospitalBase]:
    """Return a fresh copy of the default hospitals registry."""
    return [HospitalBase(**h.model_dump()) for h in DEFAULT_HOSPITALS]

-- ==========================================
-- CAREROUTE - EMERGENCY HOSPITAL REFERRAL SYSTEM
-- FRESH DATABASE SETUP
-- ==========================================

-- 1. HOSPITALS TABLE

CREATE TABLE hospitals (
    hospital_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    hospital_name VARCHAR(150) NOT NULL UNIQUE,
    address TEXT NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pincode VARCHAR(10),
    phone VARCHAR(20),

    latitude NUMERIC(9,6),
    longitude NUMERIC(9,6),

    total_icu_beds INTEGER DEFAULT 0,
    available_icu_beds INTEGER DEFAULT 0,

    doctor_status VARCHAR(20) DEFAULT 'Not Listed',
    equipment_status VARCHAR(20) DEFAULT 'Not Listed',

    hospital_status VARCHAR(20) DEFAULT 'Available',

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CHECK (total_icu_beds >= 0),
    CHECK (available_icu_beds >= 0),
    CHECK (available_icu_beds <= total_icu_beds),

    CHECK (doctor_status IN ('Listed', 'Not Listed')),
    CHECK (equipment_status IN ('Listed', 'Not Listed')),
    CHECK (hospital_status IN ('Available', 'Limited', 'Unavailable'))
);


-- 2. HOSPITAL SPECIALITIES TABLE

CREATE TABLE hospital_specialities (
    speciality_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    hospital_id INTEGER NOT NULL,

    speciality_name VARCHAR(100) NOT NULL,

    is_available BOOLEAN DEFAULT TRUE,

    FOREIGN KEY (hospital_id)
        REFERENCES hospitals(hospital_id)
        ON DELETE CASCADE,

    UNIQUE (hospital_id, speciality_name)
);


-- 3. DOCTORS TABLE

CREATE TABLE doctors (
    doctor_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    hospital_id INTEGER NOT NULL,

    doctor_name VARCHAR(150) NOT NULL,

    speciality_name VARCHAR(100) NOT NULL,

    availability_status VARCHAR(20) DEFAULT 'Available',

    FOREIGN KEY (hospital_id)
        REFERENCES hospitals(hospital_id)
        ON DELETE CASCADE,

    CHECK (availability_status IN ('Available', 'Unavailable'))
);


-- 4. HOSPITAL EQUIPMENT TABLE

CREATE TABLE hospital_equipment (
    equipment_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    hospital_id INTEGER NOT NULL,

    equipment_name VARCHAR(150) NOT NULL,

    is_available BOOLEAN DEFAULT TRUE,

    FOREIGN KEY (hospital_id)
        REFERENCES hospitals(hospital_id)
        ON DELETE CASCADE,

    UNIQUE (hospital_id, equipment_name)
);


-- 5. EMERGENCY REFERRALS TABLE

CREATE TABLE emergency_referrals (
    referral_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    medical_condition VARCHAR(150) NOT NULL,

    emergency_urgency VARCHAR(30) NOT NULL,

    required_specialist VARCHAR(100) NOT NULL,

    icu_required BOOLEAN DEFAULT FALSE,

    special_equipment_required BOOLEAN DEFAULT FALSE,

    patient_location TEXT NOT NULL,

    ambulance_eta_minutes INTEGER,

    hospital_id INTEGER,

    referral_status VARCHAR(50) DEFAULT 'Pending',

    rejection_reason TEXT,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (hospital_id)
        REFERENCES hospitals(hospital_id)
        ON DELETE SET NULL,

    CHECK (emergency_urgency IN ('Low', 'Moderate', 'High', 'Critical')),

    CHECK (
        referral_status IN
        ('Pending', 'Pending confirmation', 'Accepted', 'Accepted (demo)', 'Rejected', 'Rejected (demo)', 'Completed', 'Alternative hospital being contacted')
    ),

    CHECK (
        ambulance_eta_minutes IS NULL
        OR ambulance_eta_minutes >= 0
    )
);


-- 6. HOSPITAL MATCHING TABLE

CREATE TABLE referral_matches (
    match_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    referral_id INTEGER NOT NULL,

    hospital_id INTEGER NOT NULL,

    match_percentage INTEGER NOT NULL,

    match_rank INTEGER,

    distance_km NUMERIC(8,2),

    travel_time_minutes INTEGER,

    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (referral_id)
        REFERENCES emergency_referrals(referral_id)
        ON DELETE CASCADE,

    FOREIGN KEY (hospital_id)
        REFERENCES hospitals(hospital_id)
        ON DELETE CASCADE,

    CHECK (match_percentage BETWEEN 0 AND 100),

    UNIQUE (referral_id, hospital_id)
);


-- ==========================================
-- 7. INSERT DEMO HOSPITALS
-- ==========================================

INSERT INTO hospitals
(
    hospital_name,
    address,
    city,
    state,
    pincode,
    phone,
    total_icu_beds,
    available_icu_beds,
    doctor_status,
    equipment_status,
    hospital_status
)
VALUES
(
    'CityCare Multispeciality Hospital',
    'Residency Road',
    'Bengaluru',
    'Karnataka',
    '560025',
    '08012345678',
    20, 4,
    'Listed',
    'Listed',
    'Available'
),
(
    'St. Mary''s Medical Centre',
    'Richmond Town',
    'Bengaluru',
    'Karnataka',
    '560025',
    '08012345679',
    15, 2,
    'Listed',
    'Listed',
    'Available'
),
(
    'NorthStar Emergency Centre',
    'Vasanth Nagar',
    'Bengaluru',
    'Karnataka',
    '560052',
    '08012345680',
    12, 3,
    'Listed',
    'Not Listed',
    'Available'
),
(
    'GreenCross General Hospital',
    'Wilson Garden',
    'Bengaluru',
    'Karnataka',
    '560027',
    '08012345681',
    10, 0,
    'Not Listed',
    'Listed',
    'Limited'
);


-- ==========================================
-- 8. INSERT HOSPITAL SPECIALITIES
-- ==========================================

INSERT INTO hospital_specialities
(hospital_id, speciality_name)
VALUES
(1, 'Cardiology'),
(1, 'Emergency Medicine'),
(1, 'Critical Care'),

(2, 'Emergency Medicine'),
(2, 'Orthopaedics'),

(3, 'Cardiology'),
(3, 'Neurology'),
(3, 'Critical Care'),

(4, 'General Surgery');


-- ==========================================
-- 9. INSERT DEMO DOCTORS
-- ==========================================

INSERT INTO doctors
(hospital_id, doctor_name, speciality_name, availability_status)
VALUES
(1, 'Demo Doctor 1', 'Cardiology', 'Available'),
(1, 'Demo Doctor 2', 'Emergency Medicine', 'Available'),
(2, 'Demo Doctor 3', 'Orthopaedics', 'Available'),
(2, 'Demo Doctor 4', 'Emergency Medicine', 'Available'),
(3, 'Demo Doctor 5', 'Neurology', 'Available');


-- ==========================================
-- 10. INSERT DEMO EQUIPMENT
-- ==========================================

INSERT INTO hospital_equipment
(hospital_id, equipment_name, is_available)
VALUES
(1, 'Ventilator', TRUE),
(1, 'ECG Machine', TRUE),
(1, 'Defibrillator', TRUE),

(2, 'Ventilator', TRUE),
(2, 'Patient Monitor', TRUE),

(4, 'Ventilator', TRUE),
(4, 'ECG Machine', TRUE);


-- ==========================================
-- 11. CREATE INDEXES
-- ==========================================

CREATE INDEX idx_hospitals_city
ON hospitals(city);

CREATE INDEX idx_specialities_name
ON hospital_specialities(speciality_name);

CREATE INDEX idx_referrals_status
ON emergency_referrals(referral_status);

CREATE INDEX idx_matches_referral
ON referral_matches(referral_id);


-- ==========================================
-- 12. VERIFY HOSPITAL RECORDS
-- ==========================================

SELECT *
FROM hospitals
ORDER BY hospital_id;


-- 13. VERIFY SPECIALITIES

SELECT
    h.hospital_name,
    hs.speciality_name
FROM hospitals h
JOIN hospital_specialities hs
ON h.hospital_id = hs.hospital_id
ORDER BY h.hospital_name;


-- 14. VERIFY DOCTORS AND EQUIPMENT

SELECT
    h.hospital_name,
    h.doctor_status,
    h.equipment_status,
    h.hospital_status,
    h.available_icu_beds
FROM hospitals h
ORDER BY h.hospital_id;
-- ==========================================
-- PATIENTS TABLE
-- ==========================================

CREATE TABLE IF NOT EXISTS public.patients (
    patient_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    patient_name VARCHAR(150) NOT NULL,
    age INTEGER,
    gender VARCHAR(20),
    phone VARCHAR(20),
    patient_location TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CHECK (age IS NULL OR age BETWEEN 0 AND 120)
);

-- Connect patients with emergency referrals

ALTER TABLE public.emergency_referrals
ADD COLUMN IF NOT EXISTS patient_id INTEGER;

ALTER TABLE public.emergency_referrals
ADD CONSTRAINT emergency_referrals_patient_id_fkey
FOREIGN KEY (patient_id)
REFERENCES public.patients(patient_id)
ON DELETE SET NULL;

-- ==========================================
-- REFERRAL STATUS HISTORY (AUDIT TRAIL)
-- ==========================================

CREATE TABLE IF NOT EXISTS public.referral_status_history (
    history_id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    referral_id INTEGER NOT NULL,
    previous_status VARCHAR(50),
    new_status VARCHAR(50) NOT NULL,
    notes TEXT,
    changed_by VARCHAR(100) DEFAULT 'SYSTEM',
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (referral_id)
        REFERENCES public.emergency_referrals(referral_id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_history_referral
ON public.referral_status_history(referral_id);

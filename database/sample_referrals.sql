
-- ==========================================
-- CAREROUTE: SAMPLE EMERGENCY REFERRALS
-- ==========================================

-- 1. Insert sample emergency referrals

INSERT INTO public.emergency_referrals
(
    medical_condition,
    emergency_urgency,
    required_specialist,
    icu_required,
    special_equipment_required,
    patient_location,
    ambulance_eta_minutes,
    referral_status
)
VALUES
(
    'Heart Attack',
    'Critical',
    'Cardiology',
    TRUE,
    TRUE,
    'Silk Board, Bengaluru',
    15,
    'Pending'
),
(
    'Road Accident',
    'High',
    'Orthopedics',
    TRUE,
    TRUE,
    'KR Puram, Bengaluru',
    20,
    'Pending'
),
(
    'Stroke',
    'Critical',
    'Neurology',
    TRUE,
    FALSE,
    'Hebbal, Bengaluru',
    10,
    'Pending'
);


-- ==========================================
-- 2. HOSPITAL MATCHING LOGIC
-- ==========================================

WITH eligible_hospitals AS (
    SELECT
        er.referral_id,
        h.hospital_id,

        CASE
            WHEN h.equipment_status = 'Listed' THEN 95
            ELSE 90
        END AS match_percentage

    FROM public.emergency_referrals er

    JOIN public.hospital_specialities hs
        ON LOWER(hs.speciality_name) =
           LOWER(er.required_specialist)
       AND hs.is_available = TRUE

    JOIN public.hospitals h
        ON h.hospital_id = hs.hospital_id

        WHERE
        h.hospital_status IN ('Available', 'Limited')

        AND EXISTS (
            SELECT 1
            FROM public.doctors d
            WHERE d.hospital_id = h.hospital_id
              AND LOWER(d.speciality_name) = LOWER(er.required_specialist)
              AND d.availability_status = 'Available'
        )

        AND (
            COALESCE(er.icu_required, FALSE) = FALSE
            OR h.available_icu_beds > 0
        )

        AND (
            COALESCE(er.special_equipment_required, FALSE) = FALSE
            OR (
                h.equipment_status = 'Listed'
                AND EXISTS (
                    SELECT 1
                    FROM public.hospital_equipment he
                    WHERE he.hospital_id = h.hospital_id
                      AND he.is_available = TRUE
                )
            )
        )

),

ranked_matches AS (
    SELECT
        referral_id,
        hospital_id,
        match_percentage,

        ROW_NUMBER() OVER (
            PARTITION BY referral_id
            ORDER BY match_percentage DESC, hospital_id
        ) AS match_rank

    FROM eligible_hospitals
)

INSERT INTO public.referral_matches
(
    referral_id,
    hospital_id,
    match_percentage,
    match_rank
)
SELECT
    referral_id,
    hospital_id,
    match_percentage,
    match_rank
FROM ranked_matches;

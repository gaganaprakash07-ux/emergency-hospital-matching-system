
-- CareRoute: Frontend and Database Alignment Updates
-- These updates have already been applied in Neon.
-- This file documents those changes for the team.

-- 1. Standardize speciality spelling
UPDATE public.hospital_specialities
SET speciality_name = 'Orthopedics'
WHERE speciality_name = 'Orthopaedics';

UPDATE public.doctors
SET speciality_name = 'Orthopedics'
WHERE speciality_name = 'Orthopaedics';

UPDATE public.emergency_referrals
SET required_specialist = 'Orthopedics'
WHERE required_specialist = 'Orthopaedics';


-- 2. Add hospital GPS coordinates
UPDATE public.hospitals
SET latitude = 12.9719, longitude = 77.6011
WHERE hospital_name = 'CityCare Multispeciality Hospital';

UPDATE public.hospitals
SET latitude = 12.9668, longitude = 77.6068
WHERE hospital_name = 'St. Mary''s Medical Centre';

UPDATE public.hospitals
SET latitude = 12.9892, longitude = 77.5946
WHERE hospital_name = 'NorthStar Emergency Centre';

UPDATE public.hospitals
SET latitude = 12.9538, longitude = 77.5984
WHERE hospital_name = 'GreenCross General Hospital';


-- 3. Align hospital phone numbers with frontend demo data
UPDATE public.hospitals
SET phone = '08023456789'
WHERE hospital_name = 'CityCare Multispeciality Hospital';

UPDATE public.hospitals
SET phone = '08023456780'
WHERE hospital_name = 'St. Mary''s Medical Centre';

UPDATE public.hospitals
SET phone = '08023456782'
WHERE hospital_name = 'NorthStar Emergency Centre';

UPDATE public.hospitals
SET phone = '08023456781'
WHERE hospital_name = 'GreenCross General Hospital';


-- 4. Add patient GPS coordinate columns to referrals
ALTER TABLE public.emergency_referrals
ADD COLUMN IF NOT EXISTS patient_latitude NUMERIC(9,6),
ADD COLUMN IF NOT EXISTS patient_longitude NUMERIC(9,6);

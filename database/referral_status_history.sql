-- ==========================================
-- CAREROUTE: REFERRAL STATUS HISTORY
-- ==========================================

CREATE TABLE IF NOT EXISTS public.referral_status_history (
    history_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    referral_id INTEGER NOT NULL,
    previous_status VARCHAR(255),
    new_status VARCHAR(255) NOT NULL,
    notes VARCHAR(255),
    changed_by VARCHAR(255),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_referral_status_history_referral
        FOREIGN KEY (referral_id)
        REFERENCES public.emergency_referrals(referral_id)
        ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_referral_status_history_referral
    ON public.referral_status_history(referral_id);
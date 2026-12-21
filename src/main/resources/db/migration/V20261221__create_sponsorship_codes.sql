CREATE TABLE sponsorship_codes
(
    id          UUID PRIMARY KEY     DEFAULT gen_random_uuid(),
    code        VARCHAR(64) NOT NULL UNIQUE,
    user_id     UUID UNIQUE REFERENCES users (id) ON DELETE SET NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    redeemed_at TIMESTAMPTZ,
    CHECK (user_id IS NULL OR redeemed_at IS NOT NULL),
    CHECK (code = upper(code))
);
CREATE TABLE IF NOT EXISTS availability_slots (
                                                  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    restaurant_id UUID NOT NULL,
    date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    capacity INTEGER NOT NULL DEFAULT 0,
    seats_available INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT fk_restaurant_slots
    FOREIGN KEY (restaurant_id)
    REFERENCES restaurants(id)
    ON DELETE CASCADE
    );

-- Requested composite index for querying schedule availability
CREATE INDEX IF NOT EXISTS idx_availability_slots_lookup
    ON availability_slots(restaurant_id, date, start_time);
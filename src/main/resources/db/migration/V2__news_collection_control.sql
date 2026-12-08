CREATE TABLE provider_daily_usage (
    provider_code VARCHAR(50) NOT NULL,
    usage_date DATE NOT NULL,
    request_reserved INT NOT NULL DEFAULT 0,
    PRIMARY KEY (provider_code, usage_date),
    CHECK (request_reserved>= 0)

);

CREATE TABLE news_collection (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    topic_slug VARCHAR(80) NOT NULL,
    slot_start TIMESTAMPZ NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CLAIMED',
    created_at TIMESTAMPZ NOT NULL DEFAULT NOW(),

    UNIQUE (topic_slug, slot_start)
);
CREATE TABLE provenance_activity_types (
    uri   VARCHAR(500) PRIMARY KEY,
    code  VARCHAR(255),
    label JSONB
);
CREATE INDEX idx_provenance_activity_types_code ON provenance_activity_types (code);

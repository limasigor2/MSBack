CREATE TABLE persons (
    id BIGSERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    email VARCHAR(254) NOT NULL,
    phone TEXT NOT NULL,
    password_hash VARCHAR(100),
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'EMPLOYEE', 'MANAGER')),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT uk_persons_email UNIQUE (email),
    CONSTRAINT ck_persons_email_lowercase CHECK (email = LOWER(email))
);

CREATE TABLE teams (
    id BIGSERIAL PRIMARY KEY,
    name TEXT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE team_memberships (
    id BIGSERIAL PRIMARY KEY,
    person_id BIGINT NOT NULL REFERENCES persons(id),
    team_id BIGINT NOT NULL REFERENCES teams(id),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    removed_by_person_deletion BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uk_team_memberships_person_team UNIQUE (person_id, team_id)
);

CREATE INDEX ix_team_memberships_person_active
    ON team_memberships (person_id, active);

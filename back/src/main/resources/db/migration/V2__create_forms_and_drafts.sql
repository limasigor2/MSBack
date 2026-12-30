CREATE TABLE forms (
    id UUID PRIMARY KEY,
    team_id BIGINT NOT NULL REFERENCES teams(id)
);

CREATE INDEX ix_forms_team_id ON forms(team_id);

CREATE TABLE form_drafts (
    form_id UUID PRIMARY KEY REFERENCES forms(id),
    document TEXT NOT NULL,
    revision BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS word_types (
    id SMALLSERIAL PRIMARY KEY,
    word_type VARCHAR(64) UNIQUE NOT NULL
);

-- user_id references identity.user_id in the IAM database. Cross-database
-- foreign keys are not possible, so IAM owns the identity and this table only
-- stores the sequential id carried by the access token.
CREATE TABLE IF NOT EXISTS dictionary (
    id BIGSERIAL PRIMARY KEY,
    word TEXT NOT NULL,
    translation TEXT NOT NULL,
    word_type_id SMALLINT NOT NULL,
    user_id BIGINT NOT NULL,

    FOREIGN KEY (word_type_id) REFERENCES word_types(id)
);

CREATE INDEX IF NOT EXISTS idx_dictionary_user_id
ON dictionary(user_id);

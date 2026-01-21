CREATE TABLE user_daily_upload (
    id BIGSERIAL PRIMARY KEY,

    run_id BIGINT NOT NULL REFERENCES batch_run(run_id),

    username VARCHAR(50) NOT NULL,

    files_uploaded BIGINT NOT NULL,
    bytes_uploaded BIGINT NOT NULL,

    files_sorted BIGINT NOT NULL,
    files_failed BIGINT NOT NULL,

    UNIQUE (run_id, username)
);

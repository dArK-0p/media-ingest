CREATE TABLE file_failure (
    id BIGSERIAL PRIMARY KEY,

    run_id BIGINT NOT NULL
        REFERENCES batch_run(run_id)
        ON DELETE CASCADE,

    username VARCHAR(50) NOT NULL,

    file_path TEXT NOT NULL,
    file_size_bytes BIGINT NOT NULL,

    failure_type VARCHAR(50) NOT NULL,
    failure_stage VARCHAR(50) NOT NULL,
    action_taken VARCHAR(50) NOT NULL,

    recorded_at TIMESTAMP NOT NULL
);

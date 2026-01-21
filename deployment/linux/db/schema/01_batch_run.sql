CREATE TABLE batch_run (
    run_id BIGSERIAL PRIMARY KEY,

    run_date DATE NOT NULL,

    start_time TIMESTAMP NOT NULL,
    end_time TIMESTAMP NOT NULL,

    total_users_seen INTEGER NOT NULL,

    total_files_seen BIGINT NOT NULL,
    total_bytes_seen BIGINT NOT NULL,

    total_files_sorted BIGINT NOT NULL,
    total_files_failed BIGINT NOT NULL,

    status VARCHAR(20) NOT NULL,

    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

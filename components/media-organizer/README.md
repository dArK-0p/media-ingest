# media-organizer

A **batch-oriented media ingestion and organization component** for a self-hosted media platform.

This project is responsible for **scanning user uploads, organizing media into a canonical layout, and persisting audit data**.  
It is designed to run as a **deterministic, one-shot batch job**, typically triggered by `cron`.

> ⚠️ This repository represents **one logical component**, not the full system.

---

## What this component does

`media-organizer` performs the following tasks in a single batch run:

1. Scans user upload directories to compute per-user upload statistics

2. Moves media files into a canonical, time-based media layout

3. Quarantines files that cannot be processed safely

4. Persists batch-level, user-level, and file-level audit data to PostgreSQL

The batch job is designed to be:

- **Deterministic** – same inputs produce the same results

- **Failure-tolerant** – individual file/user failures do not abort the batch

- **Auditable** – all outcomes are persisted for inspection

- **Cron-safe** – no background threads, no long-running processes

---

## What this component is NOT

This project intentionally does **not** provide:

- A web UI

- An API or server

- User authentication or authorization

- Media serving or streaming

- Real-time ingestion

- File synchronization

- NAS protocols (SMB, NFS, etc.)

Those concerns belong to **other components** of the system.

---

## Execution model

- **One-shot batch job**

- Executes once per invocation

- Safe to run periodically via `cron`

- Produces one immutable batch record per run

Exit codes:

| Code | Meaning                                           |
| ---- | ------------------------------------------------- |
| `0`  | Batch completed successfully                      |
| `2`  | Batch completed with failures (results persisted) |
| `3`  | Fatal startup error (no persistence possible)     |

---

## High-level flow

```
UploadScanner
    ↓
FileSorter
    ↓
PersistenceService
```

- `UploadScanner` scans uploads (read-only)

- `FileSorter` moves files and handles quarantine

- `PersistenceService` persists all results atomically

---

## Filesystem assumptions

Paths are configurable, but the logical structure is expected to be:

```
uploads/
└── <username>/
    └── incoming/          # recursive user uploads

media/
└── <year>/<month>/        # canonical media store

quarantine/
└── <username>/            # failed files per user
```

Important assumptions:

- This component **owns the media layout**

- It is the **only writer** to the media directory

- Other components should treat the media directory as **read-only**

---

## Configuration

Configuration is externalized via `application.properties`.

Example:

```properties
db.url=jdbc:postgresql://localhost:5432/media_ingest
db.username=media_app
db.password=secret

uploads.root=/srv/uploads
media.root=/srv/media
quarantine.root=/srv/quarantine
```

The configuration file is loaded using:

```
-Dnas.config=/path/to/application.properties
```

> Note: The `nas.config` property name is historical.  
> This component does **not** implement NAS functionality.

---

## Database interaction

This batch job writes to PostgreSQL using plain JDBC.

### Tables written

- `batch_run` – one row per batch execution

- `user_daily_upload` – per-user summary per batch

- `file_failure` – per-file failure records

The database user:

- Must have `INSERT` and `SELECT` privileges

- Does **not** require schema-altering permissions

All persistence occurs within a single transaction.

---

## Failure handling philosophy

This component follows a **fail-soft** model:

- Individual file failures do not abort the batch

- Per-user scan failures are isolated

- All failures are logged and persisted

- Media files that cannot be processed are quarantined

Only fatal startup errors (e.g. database unavailable) prevent persistence.

---

## Logging (v1)

Version 1 uses standard output and error streams for batch-level messages.

Structured logging (e.g. SLF4J / Logback) is intentionally deferred to a future version to keep the initial implementation minimal and focused.

---

## Versioning and scope

**Current version:** v1

This version is intentionally limited to **batch ingestion and organization**.  
Future versions may integrate with additional components (e.g. media servers, web UIs), but this repository will remain a **headless ingestion engine**.

---

## Relationship to the larger system

In the broader system, this component is expected to run **before** any media access layer.

Other components (e.g. a web-based media server) should:

- Read from the canonical media directory

- Trust the layout produced by this batch job

- Maintain their own metadata and access control

---

## Status

This component is considered **stable for its intended scope** and has been tested against a real Linux filesystem and PostgreSQL database.

---
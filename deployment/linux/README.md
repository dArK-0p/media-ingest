# Linux Deployment Guide

This document describes how to deploy and operate the **media-ingest** system on a Linux server.

It ties together:

- filesystem layout

- database schema

- execution scripts

This is **operational documentation**, not application design.

---

## Scope

This guide covers **v1 deployment** of the media-ingest system:

- A batch-oriented Java ingestion component

- Executed periodically via `cron`

- Running on a single Linux host

It intentionally does **not** cover:

- Docker or containerization

- High availability

- Horizontal scaling

- Web services or APIs

---

## Components Involved

On Linux, media-ingest consists of:

1. **media-organizer** (Java batch application)

2. **PostgreSQL database** (audit and tracking)

3. **Filesystem contract** (uploads, media, quarantine)

4. **Execution scripts** (cron-driven)

Each concern is isolated and documented separately.

---

## Filesystem Prerequisites

Before deploying the batch job, the filesystem **must** conform to the contract defined in:

```
deployment/linux/filesystem/README.md
```

At minimum, the following must exist:

- `/srv/uploads`

- `/srv/media`

- `/srv/quarantine`

With correct ownership, permissions, and bind mounts already configured.

The ingestion batch **assumes these paths exist** and will fail fast if they do not.

---

## Database Setup

### Database role

Create a dedicated database and user for ingestion logging.

Responsibilities:

- Insert-only access to ingestion tables

- No schema-altering permissions required at runtime

### Schema

Schema definitions are located in:

```
deployment/linux/db/schema/
```

Apply them in order:

1. `01_batch_run.sql`

2. `02_user_daily_upload.sql`

3. `03_file_failure.sql`

These tables are append-only and designed for auditability.

---

## Application Configuration

The ingestion batch is configured via an external properties file:

```
application.properties
```

Typical contents:

```properties
db.url=jdbc:postgresql://localhost:5432/media_ingest
db.username=media_app
db.password=secret

uploads.root=/srv/uploads
media.root=/srv/media
quarantine.root=/srv/quarantine
```

The configuration file is supplied at runtime using a JVM system property:

```
-Dingest.config=/path/to/application.properties
```

> Note: The exact system property name is defined by the ingestion component.

---

## Installation Layout

A typical installation on the server uses the following layout:

```
/opt/media-ingest-app/
├── bin/        # compiled JAR
├── conf/       # application.properties
├── logs/       # batch logs
└── scripts/    # execution wrappers
```

This layout keeps:

- binaries immutable

- configuration external

- logs centralized

---

## Execution

### Script-based execution

The batch job is executed via a wrapper script located in:

```
deployment/linux/scripts/
```

The script is responsible for:

- Selecting JVM options

- Supplying the configuration file

- Redirecting output to log files

Example execution flow:

1. Ensure log directory exists

2. Invoke `java -jar` with configuration

3. Append stdout/stderr to a dated log file

---

### Cron scheduling

The ingestion batch is designed to be run periodically via `cron`.

Typical characteristics:

- Runs as a dedicated service user (e.g. `automator`)

- No concurrent executions

- One batch run per schedule

Concurrency control should be enforced at the scheduler level.

---

## Failure Semantics

The batch job follows a **fail-soft** model:

- Individual file or user failures do not abort the batch

- All failures are persisted to the database

- Exit codes communicate batch-level status

Exit codes:

| Code | Meaning                       |
| ---- | ----------------------------- |
| 0    | Batch completed successfully  |
| 2    | Batch completed with failures |
| 3    | Fatal startup error           |

Log files and database records should be consulted together when diagnosing issues.

---

## Operational Responsibilities

This deployment assumes:

- Filesystem correctness is enforced by system administrators

- Database availability is monitored externally

- Batch logs are rotated or archived as needed

The ingestion component does not manage infrastructure concerns.

---

## Versioning Notes

This deployment guide reflects **v1** of the media-ingest system.

Future versions may introduce:

- Structured logging

- Container-based execution

- Upload services replacing OS users

Such changes will require updates to this document.

---

## Summary

On Linux, media-ingest is deployed as:

- A scheduled batch job

- With strict filesystem contracts

- Using externalized configuration

- Persisting all outcomes for auditability

This separation keeps ingestion logic simple, predictable, and secure.

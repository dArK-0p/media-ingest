# System Architecture

This document describes the **conceptual architecture** of the `media-ingest` system.

It focuses on **responsibilities and boundaries**, not implementation details.

---

## Architectural goal

The primary architectural goal of media-ingest is:

> **To safely transform untrusted user uploads into a trusted, canonical media store.**

The system is deliberately simple and batch-oriented to make this transformation predictable and auditable.

---

## High-level architecture

At a high level, the system consists of three layers:

```
+---------------------+
|   Upload Mechanism  |
|  (SFTP / OS users)  |
+----------+----------+
           |
           v
+---------------------+
|   Ingestion Batch   |
|  (media-organizer) |
+----------+----------+
           |
           v
+---------------------+
|  Canonical Media    |
|     Store           |
+---------------------+
```

Each layer has a **single responsibility** and communicates with the next through a well-defined contract.

---

## Layer 1: Upload mechanism

**Responsibility**

- Accept files from users

- Isolate users from one another

- Prevent direct access to the canonical media store

**Implementation (v1)**

- OS-level users

- SFTP-only access

- Chrooted directories

**Trust level**

- Untrusted

This layer is intentionally minimal and dumb. It performs no validation beyond basic filesystem constraints.

---

## Layer 2: Ingestion batch (`media-organizer`)

**Responsibility**

- Scan user uploads

- Validate and organize media

- Move files into a canonical layout

- Quarantine failures

- Persist audit data

**Characteristics**

- One-shot execution

- Deterministic behavior

- Fail-soft semantics

- No long-running state

**Trust boundary**

The ingestion batch is the **trust boundary** of the system.

It is the *only* component allowed to:

- Write to the canonical media store

- Decide the final location of a file

---

## Layer 3: Canonical media store

**Responsibility**

- Store trusted, processed media

- Serve as the single source of truth

**Characteristics**

- Write-once (by ingestion only)

- Read-only for all other actors

- Organized by time-based layout

No user or external component is allowed to modify this layer directly.

---

## Supporting components

### Database

The database supports ingestion by:

- Recording batch runs

- Tracking per-user activity

- Logging file-level failures

It is **not** a source of truth for media content.

---

### Deployment layer

The deployment layer enforces architectural boundaries through:

- Filesystem permissions

- User isolation

- Scheduled execution

It exists to support the ingestion batch, not to add business logic.

---

## Data flow summary

1. User uploads files into `incoming/`

2. Ingestion batch scans uploads

3. Valid files are moved to the canonical store

4. Failures are quarantined

5. All outcomes are persisted

This flow is strictly one-directional.

---

## Failure model

The system is designed to tolerate partial failure:

- Individual file failures do not stop ingestion

- User-level failures are isolated

- Fatal infrastructure failures stop execution early

Audit data allows reconstruction of every batch run.

---

## Architectural constraints

The following constraints are intentional:

- Only one writer to the media store

- No concurrent batch executions

- No direct user access to canonical media

- No background services

Relaxing any of these constraints would require architectural changes.

---

## Evolution path

The architecture is expected to evolve gradually:

- Upload mechanism may move from OS users to a service

- Ingestion may be containerized

- Read-only access layers may be added

However, the core trust boundary and batch model are expected to remain stable.

---

## Summary

media-ingest uses a **layered, batch-oriented architecture** to keep media ingestion:

- predictable

- auditable

- secure

By enforcing strict boundaries, the system remains easy to reason about and operate.

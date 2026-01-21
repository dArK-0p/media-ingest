# Filesystem Layout (Linux)

This document defines the **filesystem contract** required by the `media-ingest` system on a Linux host.

It reflects the **current v1 deployment**, including manually provisioned OS users, bind mounts, and group-based access control. Nothing in this document describes application logic; it describes **infrastructure expectations**.

---

## Overview

The media-ingest system operates on three primary filesystem roots:

```
/srv/uploads
/srv/media
/srv/quarantine
```

The system deliberately separates:

- **Human upload access** (via SFTP, OS users)

- **Automated ingestion** (via a batch job run by a service user)

---

## Directory Layout

### `/srv/uploads`

```
/srv/uploads/
└── <username>/
    ├── incoming/
    └── media/        (bind-mounted view of /srv/media)
```

**Purpose**

- Entry point for user-uploaded media

- Only `incoming/` is consumed by the ingestion batch

**How it is used**

- Each uploader has a dedicated OS user

- Users connect via **SFTP only**

- Users upload files into `incoming/`

- Subdirectories inside `incoming/` are allowed

**Bind mount behavior**

- `/srv/media` is **bind-mounted** into each user directory as `media/`

- This gives users a **read-only view** of the canonical media store

- Users can browse processed media without being able to modify it

**Important**

- The batch job never writes to `/srv/uploads/<user>/media`

- This directory exists purely for user visibility

---

### `/srv/media`

```
/srv/media/
└── <year>/<month>/
```

**Purpose**

- Canonical, system-owned media store

- Final destination for successfully ingested files

**Ownership and access**

- Written **only** by the ingestion batch

- Group-readable by `media_users`

- Read-only for all upload users

**Contract**

- This directory is authoritative

- No user uploads should ever target this path directly

- All writes must originate from the batch component

---

### `/srv/quarantine`

```
/srv/quarantine/
└── <username>/
```

**Purpose**

- Isolation of files that could not be safely processed

- Supports inspection and manual remediation

**Behavior**

- Files are moved here when ingestion fails

- Quarantined files are never retried automatically

- Upload users have no access to this path

---

## Ownership and Permission Model (v1)

### Groups

- `media_users` – shared group for upload users and automation

---

### Upload users

- One OS user per uploader (e.g. `sambit`, `geeta`, `pratap`, `sneha`)

- Access method: **SFTP only**

- No shell access

- Chrooted to `/srv/uploads/<username>`

- Member of group `media_users`

**Effective permissions**

- `incoming/` → read/write

- `media/` (bind mount) → read/execute only

- Cannot access `/srv/media` or `/srv/quarantine` directly

These users exist **only to provide secure upload isolation**.

---

### Automator user

- OS user: `automator`

- Purpose: execute the ingestion batch via `cron`

- Member of group: `media_users`

**Access**

- Read/write access to:
  
  - `/srv/uploads`
  
  - `/srv/media`
  
  - `/srv/quarantine`

The `automator` user:

- Is not a human user

- Owns no media

- Exists solely to run automated ingestion

---

## Access Rules Summary

| Actor        | uploads (incoming) | media      | quarantine |
| ------------ | ------------------ | ---------- | ---------- |
| Upload users | write              | read       | ❌          |
| Automator    | read/write         | read/write | read/write |
| Others       | ❌                  | ❌          | ❌          |

---

## Security Notes

- OS-level users are used **only for upload isolation**

- All trust boundaries are enforced at the filesystem level

- The ingestion batch assumes **exclusive write ownership** of `/srv/media`

- Bind mounts provide visibility without expanding write privileges

This design prioritizes:

- Minimal attack surface

- Clear ownership boundaries

- Auditability

---

## Versioning Notes

This filesystem contract reflects **v1** of the media-ingest system.

Future versions may:

- Replace OS users with an application-level upload service

- Remove bind mounts in favor of UI-based browsing

- Introduce containerized execution

Such changes will require updates to this document.

---

## Summary

The filesystem is treated as **shared infrastructure**, not application logic.

The ingestion batch:

- Reads from `/srv/uploads`

- Writes to `/srv/media`

- Quarantines to `/srv/quarantine`

All other access patterns are considered invalid.

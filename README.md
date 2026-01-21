# media-ingest

`media-ingest` is a **self-hosted media ingestion system** designed to safely transform user uploads into an organized, trusted media store.

It is intentionally **batch-oriented**, **headless**, and **infrastructure-focused**.

---

## What this system is

media-ingest exists to solve one problem well:

> **Safely ingest untrusted user uploads and turn them into canonical media.**

The system prioritizes:

- correctness over features

- clear ownership boundaries

- auditability

- operational simplicity

---

## What this system is not

media-ingest is **not**:

- a NAS implementation

- a media streaming server

- a cloud storage platform

- a synchronization service

- a user-facing application

Those concerns are intentionally out of scope.

---

## Repository structure

```
media-ingest/
├── components/     # application components
├── deployment/     # OS-level deployment and operations
├── docs/           # system design and rationale
└── README.md       # this file
```

Each directory answers a different question:

| Directory   | Answers                      |
| ----------- | ---------------------------- |
| components/ | What does the software do?   |
| deployment/ | How does it run on a server? |
| docs/       | Why is it designed this way? |

---

## Core components

### media-organizer

Located in:

```
components/media-organizer/
```

This is a Java-based **batch ingestion engine** that:

- scans user uploads

- organizes media into a canonical layout

- quarantines failures

- records audit data

It has no UI, no API, and no long-running state.

See:

- `components/media-organizer/README.md`

---

## Deployment

Linux deployment is documented in:

```
deployment/linux/
```

Key documents:

- Filesystem contract: `deployment/linux/filesystem/README.md`

- Deployment guide: `deployment/linux/README.md`

Deployment uses:

- OS-level users and permissions

- Externalized configuration

- Scheduled batch execution via `cron`

---

## System documentation

High-level design and rationale are documented in:

- `docs/overview.md` — system purpose and scope

- `docs/architecture.md` — conceptual architecture

These documents should be read before making changes.

---

## Versioning

This repository represents **v1** of the media-ingest system.

Version 1 focuses on:

- batch ingestion

- filesystem-enforced security

- auditability

Future versions may extend the system, but v1 behavior is intentionally conservative.

---

## Status

media-ingest is considered **stable for its defined scope**.

It has been deployed on a real Linux system and is designed to be operated by a single administrator.

---

## Summary

media-ingest is a **focused, disciplined system**:

- it does one job

- it does it predictably

- it documents its assumptions

This makes it easy to operate today and evolve tomorrow.

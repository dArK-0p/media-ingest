# media-ingest — System Overview

`media-ingest` is a **self-hosted media ingestion system** designed to safely accept user uploads, organize them into a canonical layout, and record all outcomes for audit and inspection.

It is intentionally **not** a media server, cloud platform, or synchronization service.

---

## Purpose

The primary purpose of media-ingest is to solve a narrow but critical problem:

> **How do we reliably move untrusted user uploads into a trusted, organized media store?**

The system focuses on:

- controlled ingestion

- deterministic behavior

- clear ownership boundaries

- auditability

Everything else is considered out of scope.

---

## What media-ingest does

At a high level, media-ingest:

1. Accepts media uploads from users via a restricted mechanism

2. Scans uploads in a controlled batch process

3. Moves valid media into a canonical directory structure

4. Isolates failures without stopping the system

5. Persists detailed records of every batch run

This process repeats periodically and produces **immutable, auditable results**.

---

## What media-ingest is not

media-ingest deliberately does **not** provide:

- Media streaming or playback

- User interfaces

- Authentication or authorization logic

- File synchronization

- Real-time ingestion

- Network storage protocols (e.g. SMB, NFS)

These concerns are intentionally excluded to keep the system simple and predictable.

---

## System boundaries

media-ingest is composed of **three distinct layers**, each with a single responsibility.

### 1. Ingestion component

The ingestion component (`media-organizer`) is a Java-based batch application that:

- scans upload directories

- organizes media files

- quarantines failures

- writes audit data to a database

It has **no UI, no API, and no long-running state**.

---

### 2. Deployment layer

The deployment layer defines:

- filesystem layout and permissions

- database schema and roles

- execution scripts and scheduling

This layer enforces security boundaries using OS-level primitives.

---

### 3. Documentation

Documentation captures:

- system intent

- architectural decisions

- operational contracts

It ensures the system remains understandable as it evolves.

---

## Design principles

media-ingest is guided by the following principles:

- **Determinism**: given the same inputs, the system behaves the same way

- **Fail-soft behavior**: partial failures do not halt ingestion

- **Clear ownership**: exactly one component writes to the media store

- **Least privilege**: users and processes have minimal required access

- **Auditability**: every outcome is recorded

These principles shape both code and deployment.

---

## Trust model

The system explicitly distinguishes between:

- **Untrusted inputs** (user uploads)

- **Trusted outputs** (canonical media store)

The ingestion batch is the **trust boundary** between the two.

No other component is allowed to modify the canonical media store.

---

## Evolution

Version 1 of media-ingest prioritizes correctness and clarity over features.

Future versions may introduce:

- structured logging

- containerized execution

- application-level upload services

- read-only media access interfaces

Such changes will be additive and will not invalidate the core ingestion model.

---

## Summary

media-ingest is a **focused system** with a narrow mission:

> Safely turn uploads into organized media, without ambiguity.

By keeping responsibilities small and boundaries explicit, the system remains easy to reason about, operate, and extend.

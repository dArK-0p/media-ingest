# Architectural Decisions

This document records **key decisions** made during the design of the `media-ingest` system.

It focuses on **why choices were made**, not on implementation details.

---

## Batch ingestion (not a daemon)

**Decision**  
Use a cron-driven batch job instead of a continuously running service.

**Why**  
- Deterministic execution
- Simpler failure handling
- Easier deployment and recovery

**Trade-off**  
- Ingestion is periodic, not real-time

---

## Filesystem as the primary trust boundary

**Decision**  
Enforce security and isolation at the filesystem level.

**Why**  
- Leverages mature OS primitives
- Minimizes custom security code
- Clear ownership and access rules

**Trade-off**  
- Requires careful server provisioning

---

## OS users for uploads (v1)

**Decision**  
Use OS-level users with SFTP-only, chrooted access for uploads.

**Why**  
- Strong isolation by default
- No authentication logic in application code
- Small attack surface

**Trade-off**  
- Manual user provisioning
- Not suited for large-scale user counts

---

## Single writer to canonical media store

**Decision**  
Only the ingestion batch may write to `/srv/media`.

**Why**  
- Prevents corruption and race conditions
- Simplifies reasoning about state
- Makes auditing straightforward

**Trade-off**  
- All modifications must go through ingestion

---

## Bind-mounted read-only media view

**Decision**  
Expose processed media to users via read-only bind mounts.

**Why**  
- Allows visibility without write access
- Avoids duplicate storage
- Preserves filesystem-level enforcement

**Trade-off**  
- Ties deployment closely to Linux filesystem semantics

---

## Database used for audit, not control

**Decision**  
Use the database only for logging and audit data.

**Why**  
- Media remains filesystem-authoritative
- Database failures do not corrupt media
- Clear separation of concerns

**Trade-off**  
- Database is not a source of truth for content

---

## Conservative v1 scope

**Decision**  
Limit v1 strictly to ingestion and organization.

**Why**  
- Reduces complexity
- Ensures correctness first
- Leaves room for future extensions

**Trade-off**  
- No UI, APIs, or real-time features in v1

---

## Summary

These decisions intentionally favor:
- simplicity
- explicit boundaries
- operational clarity

Future versions may revisit individual choices, but **v1 prioritizes correctness over convenience**.


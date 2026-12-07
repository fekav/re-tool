# Issue tracker: None

This repo deliberately has no issue tracker.

## Rules

- Do not create GitHub issues, GitLab issues, `.scratch/` files, or any other tracker entries.
- Do not wait for a ticket. The user describes the work directly in the session.
- Do not create triage labels or a `docs/agents/triage-labels.md`; there is nowhere to apply them.

## When a skill says "publish to the issue tracker"

Skip that step and report the result back in the conversation instead. If the result needs to persist, write a spec or plan under `docs/plans/` (create the directory on first use).

## When a skill says "fetch the relevant ticket"

There are no tickets. Use the task text the user gave you; if they reference a file, read that file.

## Wayfinding

`/wayfinder` has no map or child tickets here. Treat an effort as an inline plan under `docs/plans/` and track progress in the conversation.

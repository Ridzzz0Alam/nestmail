# Session Handoff

> Update this file before ending a long or multi-session task. Start the next session by reading this file instead of replaying a long conversation history.

## Goal and Constraints

- **Goal:** Scaffold repository context layout for `nestmail`.
- **Constraints:** Keep `AGENTS.md` short and link deeper docs; maintain a single source of truth in Git.

## Changes Made

- Created `AGENTS.md` with project rules and links to deeper docs.
- Created `.agents/skills/review-pr/SKILL.md` as the initial reusable workflow skill.
- Created `docs/architecture.md` starter document.
- Created `docs/decisions/README.md` and `docs/decisions/0000-template.md` for ADRs.
- Created `docs/handoff.md` (this file).

## Tests Run

- N/A (documentation and repo scaffolding only).

## Unresolved Issues

- Project tech stack, build/test commands, and core invariants are not yet defined (`TODO` placeholders in `AGENTS.md` and `docs/architecture.md`).

## Next Step

1. Define what `nestmail` does and choose the tech stack.
2. Fill in the `TODO` sections in `AGENTS.md` and `docs/architecture.md`.
3. Initialize Git and the application scaffold.

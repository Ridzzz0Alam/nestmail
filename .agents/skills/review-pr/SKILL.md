---
name: review-pr
description: Review a pull request or git diff for correctness, maintainability, invariants, and test coverage.
---

# PR Review Skill

## When to Use

Use this skill when reviewing a pull request, branch diff, or staged changes before merging.

## What to Inspect

1. **Problem alignment** — Does this change solve the stated goal without unnecessary scope creep?
2. **Invariants & risk** — Check against the "What Must Never Break" rules in `AGENTS.md` and design constraints in `docs/architecture.md`.
3. **Correctness & edge cases** — Look for logic bugs, error handling gaps, race conditions, security issues, and regressions.
4. **Verification** — Confirm tests were added or updated and that verification commands actually ran and passed.
5. **Maintainability** — Check naming, readability, and whether significant design choices should be recorded in `docs/decisions/`.

## How to Report Findings

Organize feedback by severity and include file paths and line numbers:

- **Blocking (Must Fix)** — Bugs, broken invariants, security/data-loss risks, or missing critical tests.
- **Suggestions (Should Consider)** — Design improvements, edge-case hardening, or clarity cleanups.
- **Nits (Optional)** — Minor style or wording tweaks.
- **Verification Summary** — What checks/tests were verified and any gaps remaining.

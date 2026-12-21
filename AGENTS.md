# AGENTS.md — NestMail

> Keep this file short and high-signal. Link deeper docs when needed—an agent shouldn't read 500 lines to fix a typo.

## What This Project Does

NestMail (`nestmail`) — *[TODO: Add a 1–2 sentence summary of what NestMail does and who it serves.]*

## Where Things Live

- `AGENTS.md` — Project rules and quick orientation (this file); `CLAUDE.md` imports it for Claude Code
- `.agents/skills/` — Reusable AI workflows (e.g., [PR review](.agents/skills/review-pr/SKILL.md))
- `docs/architecture.md` — System design and component boundaries
- `docs/decisions/` — Architecture Decision Records (why decisions were made)
- `docs/handoff.md` — Active task state for resuming long sessions

## How to Run and Test

*[TODO: Fill in once the stack is initialized.]*

```bash
# Build
# <command>

# Run
# <command>

# Test
# <command>
```

## What Must Never Break

- *[TODO: List critical invariants, contracts, and user flows (e.g., auth, data integrity, onboarding).]*
- All automated tests must pass before marking a task complete.

## Working Rules

1. **Solve the right problem first** — Validate user impact before adding features; fix core bottlenecks (like onboarding or reliability) first.
2. **Centralize context in Git** — Update `docs/architecture.md`, `docs/decisions/`, or `.agents/skills/` when conventions or designs change.
3. **Use handoffs for long tasks** — Before ending an unfinished session, update [`docs/handoff.md`](docs/handoff.md) and resume from it next session.
4. **Match model to task** — Use stronger models for architecture, tricky bugs, and hard trade-offs; use faster/cheaper models for docs, boilerplate, file searches, and straightforward tests.
5. **Delegate bounded tasks & verify** — Give clear inputs and acceptance criteria, review risky changes carefully, and always verify outputs.

## Commit Attribution

- The commit **author and committer** is always the repo owner, `Ridzzz0Alam`, taken from the git config. Never pass `--author`, never set `GIT_AUTHOR_*` / `GIT_COMMITTER_*`, and never change `user.name` / `user.email`.
- **No AI credit of any kind.** Never add a `Co-Authored-By:` line for Claude or any other AI tool, whatever the email. GitHub shows every co-author's name on the commit itself, and links real addresses (e.g. `noreply@anthropic.com`) to accounts in the Contributors list.
- No "Generated with …" lines or other tool signatures in commit messages or PR bodies.

## Operating Rule

- Give the model context.
- Give it a way to verify.
- Keep the engineering decisions yours.
- Measure **useful work shipped** and **corrections needed**.

## References

- `pstack` (`@poteto`) — Engineering playbooks for planning, debugging, and verification.
- `tstack` (`@theo`) — Repeatable practices for reviews, PRs, and CI.

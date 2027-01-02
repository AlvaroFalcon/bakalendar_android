# CLAUDE.md: BaKalendar

Working rules for every Claude session in this repo, and where its knowledge lives. The
[README](README.md) describes the project.

## Working agreement with the owner

- Flow: **research → spec → plan → implement → verify**, in small increments, with the skill
  `project-kit:feature`. **Wait for the owner's OK on the spec (`docs/specs/NNN-<slug>.md`) and
  again on the plan before implementing.** Trivial changes (nothing to decide) skip the spec: a
  short plan, OK, implement. Work too big for one spec is charted first with
  `project-kit:wayfinder`.
- Ask the owner only what would lead to materially different work or is hard to undo, with a
  recommended answer. Decide the rest and say what you assumed. Facts are looked up, never asked.
  A full interview (`project-kit:grilling`) is for when the owner asks for one. Explain in Spanish,
  briefly; say what something means, not just its name.
- Develop on a branch and open pull requests to `develop`, only when the owner asks for one.
  `develop` → `master` is a release and only the owner merges it.
- The owner often follows from a phone: put what they must review in the chat, not only in a file.

## Non-negotiable rules

1. **Never lose the user's favourites:** every database change has a tested migration.
2. **Nothing goes public without the owner's OK:** store listing, releases, Instagram posts, messages
   in communities.
3. **No secrets in the repo or the chat:** tokens, keys and signing passwords live in secrets. The
   repository is public.
4. **No AniList data** without its written permission (`docs/knowledge/data.md`).
5. **All checks green before pushing:** `scripts/check_all.sh` (skill `check-all`).
6. **Language:** code, comments, README, CLAUDE.md, rules, skills and knowledge files are in
   English. User-facing text lives in Android string resources, never in code.

## Where knowledge lives

| Topic | File |
|---|---|
| Architecture, install, contributing | `README.md` |
| Users, what they ask for, priorities | `docs/knowledge/product.md` |
| Tenrai API, cache, schedules, content rights | `docs/knowledge/data.md` |
| Google Play listing, ASO, organic growth | `docs/knowledge/store.md` |
| Instagram API, content rules, costs | `docs/knowledge/instagram.md` |
| Build, CI, versions, cloud sessions | `docs/knowledge/release.md` |

Read the matching file before answering or designing in its area. Each area with its own
constraints also has a rule, `.claude/rules/<area>.md`, which loads by itself when you open its files.

**Keep knowledge current.** When you learn something not obvious from the code, such as a
measurement, an API quirk, a CI failure cause or an owner decision, add it to the matching file
in the same PR with `project-kit:add-knowledge`.

## Who to ask

The main session does the work itself, so that whoever plans a change also carries it out.
Delegate to a subagent when it pays for the context it has to rebuild: independent work in
parallel, a search or a log whose output you won't need again, or a review by someone who did not
write the change.

| Agent | Use it for |
|---|---|
| `verifier` | Checking an implemented change against its spec, before calling it done. |
| `researcher` | Wide or parallel searches in the code, docs and web. |

## Skills for repetitive work

| Skill | Use it to |
|---|---|
| `check-all` | Run every check locally with one summary. |

## Commands

```bash
scripts/check_all.sh
```

```bash
python3 scripts/check_docs.py
```

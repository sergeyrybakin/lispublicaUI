---
name: connect-services
description: "Connects service credentials: fills the local config, verifies access per service and exports the env contract. Use when asked to set up contour access, credentials or service tokens."
---

# connect-services

Follow [AGENTS.md](../../../AGENTS.md) throughout.

1. Read [knowledge/access/contour.md](../../../knowledge/access/contour.md) — the service → credential map.
2. Copy [config/credentials.example.yaml](../../../config/credentials.example.yaml) to `config/credentials.yaml`, fill it and `chmod 600`. `config/.gitignore` already covers the real file — verify with `git check-ignore config/credentials.yaml`.
3. Prefer per-service tokens over the SSO password. For the browser farm, set the `selenoidToken` attribute in the account console first (>=20 chars, no spaces); the `handle:token` pair is not the SSO password.
4. Run `sh tools/check-access.sh` until every configured service reports PASS; each FAIL names the service and the place its credential is issued.
5. `. config/env.sh` exports the env contract (`JENKINS_*`, `GITLAB_*`, `ALLURE_*`, `GH_TOKEN`, `SELENOID_REMOTE_URL`, `SELENOID_WS_URL`) consumed by tools, generated test code and CI runs.
6. Never print, commit or paste secret values; report masked PASS/FAIL status only.

## Completion
Report per-service PASS/FAIL with evidence (HTTP code or API login), never the credential.
A missing credential is BLOCKED with the issuing location, not a guessed value.

Example request: Connect this project to the contour and verify access to every service.

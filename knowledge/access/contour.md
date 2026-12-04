# Contour access - services and credentials

Local store: `config/credentials.yaml` - copy [config/credentials.example.yaml](../../config/credentials.example.yaml), fill it, `chmod 600`. `config/.gitignore` already covers it: this is the only permitted file
for secrets. Never commit it, print it, or paste its values into reports, code or chat.

| Service | Endpoint | Credential | Issued at |
|---|---|---|---|
| SSO | https://auth.qa.guru (realm `qaguru`) | handle + password | contour provisioning; profile in the account console |
| Selenoid | https://selenoid.qa.guru/wd/hub | handle + `selenoidToken` | the attribute in the auth.qa.guru account console |
| Jenkins | https://jenkins.qa.guru | handle + API token | {url}/me/configure |
| GitLab | https://gitlab.qa.guru | PAT (`api` scope) | {url}/-/user_settings/personal_access_tokens |
| TestOps | https://allure.qa.guru | API token + project id | profile - API tokens |
| GitHub | https://github.com | PAT or `gh auth` | developer settings |

## Farm personal token

The farm accepts the `handle:token` pair, verified live against the IdP - it is deliberately
not the SSO password. Set the `selenoidToken` attribute once in the auth.qa.guru account console (>=20 chars, no spaces);
removing it revokes access without any hub change.
The remote URL embeds the pair (`https://` + `<handle>:<selenoidToken>` + `@selenoid.qa.guru/wd/hub`); pass it through
`SELENOID_REMOTE_URL` (WebDriver) and `SELENOID_WS_URL` (Playwright) from [config/env.sh](../../config/env.sh), not through committed properties.

## Verify

`tools/check-access.sh` probes each configured service and prints
`PASS|FAIL|SKIP <service>` with the issuing place of the credential - a FAIL names the service,
never the secret. `sh tools/check-access.sh --export` prints the env contract
(`JENKINS_*`, `GITLAB_*`, `ALLURE_*`, `GH_TOKEN`, `SELENOID_REMOTE_URL`, `SELENOID_WS_URL`).

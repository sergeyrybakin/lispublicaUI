# GitHub Actions — runs, logs, rerun/dispatch

`gh` CLI over `gh run`/`gh workflow`; auth via env — no interactive
`gh auth login` inside an agent shell.

```bash
export GH_TOKEN='<token>'                  # CI secret — never committed
export GITHUB_REPOSITORY='<owner>/<repo>'

sh tools/gh.sh runs              # gh run list --limit 10
sh tools/gh.sh view 123          # run summary
sh tools/gh.sh view-log 123      # full log
sh tools/gh.sh --allow-ci-write rerun 123    # gh run rerun
sh tools/gh.sh --allow-ci-write dispatch     # workflow_dispatch tests.yml
```

## Do
- `view-log` the failing run before classifying a CI-only failure.
- `rerun` only after evidence points to flake — it re-executes the whole run.

## Don't
- Never print `$GH_TOKEN` or place it on a command line.
- `dispatch` starts a real workflow run — it is gated, not a diagnostic step.


# Evals — samples for the agent harness

Each row of `samples.jsonl` is a task for the agent harness
(AGENTS.md + skills): create a test, heal a broken one, extend a suite.
The eval grades the agent's *work product*, not the SUT — the diff,
the touched files and the test run afterwards.

Row fields follow the usual eval-framework conventions
(Inspect / SWE-bench): `id`, `input`, `target`, `setup`; `checks` are
the deterministic graders, `rubric` is for the LLM judge.

## Row schema
- `id` / `input` / `target` — sample id, the agent's task, the
  canonical expected outcome
- `rubric` — judge criteria for the fuzzy part (style, intent)
- `setup` (optional) — fault injection: `find` → `replace` inside `file`
  before the run, so a broken suite is reproducible
- `checks` — deterministic graders, mirrored flat in `checks/<id>.checks`
  for the shell runner; the judge sees their results, not raw access

## Loop
1. `sh tools/run-evals.sh prepare` — one workdir per row under
   `evals/runs/<id>/`: project copy + baseline commit + fault applied
2. run the agent inside that workdir on the printed task
3. `sh tools/run-evals.sh check <id> --allow-sut` — deterministic
   graders + suite run (skipped without `--allow-sut`)
4. `sh tools/run-evals.sh judge-input <id>` — build judge.input.md
   (input + rubric + grader results + diff + run log)
5. send `judge.prompt.md` + the input to the judge model → aggregate
   pass@1 per row and the pass-rate per skill area
   (create-test / fix-broken-test / extend-case)

`evals/` grades the harness, not the product — it never runs through
`tools/run-tests.sh` on this checkout.

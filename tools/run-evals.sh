#!/bin/sh
set -eu

cd "$(CDPATH= cd "$(dirname "$0")/.." && pwd)"

DS=evals/samples.jsonl
RUNS=evals/runs

usage() {
  printf "%s\n" "Usage: sh tools/run-evals.sh list | prepare | check NAME [--allow-sut] | judge-input NAME" >&2
  exit 64
}

command -v git >/dev/null 2>&1 || { printf "BLOCKED: git required\n" >&2; exit 69; }
[ -f "$DS" ] || { printf "BLOCKED: %s not found\n" "$DS" >&2; exit 69; }

row_of() { grep "\"id\": *\"$1\"" "$DS" || { printf 'BLOCKED: no eval row %s\n' "$1" >&2; exit 69; }; }
field() { printf '%s' "$1" | sed -n "s/.*\"$2\": *\"\([^\"]*\)\".*/\1/p"; }
sfield() { printf '%s' "$1" | sed -n "s/.*\"setup\": *{[^}]*\"$2\": *\"\([^\"]*\)\".*/\1/p"; }

case "${1-}" in
  list)
    [ "$#" -eq 1 ] || usage
    while IFS= read -r row; do printf "%s\t%s\n" "$(field "$row" id)" "$(field "$row" input)"; done < "$DS"
    ;;
  prepare)
    [ "$#" -eq 1 ] || usage
    mkdir -p "$RUNS"
    while IFS= read -r row; do
      name=$(field "$row" id)
      case "$name" in *[!A-Za-z0-9_-]*) printf "BLOCKED: bad row id %s\n" "$name" >&2; exit 64 ;; esac
      dst=$RUNS/$name
      rm -rf "$dst" && mkdir -p "$dst"
      tar --exclude='./evals/runs' --exclude='./.git' -cf - . | tar -xf - -C "$dst"
      sf=$(sfield "$row" file)
      if [ -n "$sf" ] && [ -f "$dst/$sf" ]; then
        fv=$(sfield "$row" find); rv=$(sfield "$row" replace)
        sed -i.bak "s|$fv|$rv|g" "$dst/$sf" && rm -f "$dst/$sf.bak"
      elif [ -n "$sf" ]; then
        printf "note: setup file %s absent — fault skipped\n" "$sf"
      fi
      (cd "$dst" && git init -q && git add -A && git -c user.email=eval@harness.local -c user.name="eval harness" commit -qm baseline)
      printf "%s\n" "prepared $dst — agent input: $(field "$row" input)"
    done < "$DS"
    ;;
  check)
    [ -n "${2-}" ] || usage
    name=$2; allow=${3-}
    row=$(row_of "$name"); dir=$RUNS/$name
    [ -d "$dir" ] || { printf "BLOCKED: %s not prepared — run prepare first\n" "$dir" >&2; exit 69; }
    [ -f "evals/checks/$name.checks" ] || { printf "BLOCKED: evals/checks/%s.checks not found\n" "$name" >&2; exit 69; }
    log=$RUNS/$name.checks.log; : > "$log"; fails=0
    while IFS="$(printf '\t')" read -r type a b _; do
      [ -n "${type:-}" ] || continue
      case $type in
        file_exists) [ -f "$dir/$a" ] && verdict=pass || verdict=fail ;;
        file_added) git -C "$dir" status --porcelain 2>/dev/null | grep "^?? $a/" | grep -qF -- "$b" && verdict=pass || verdict=fail ;;
        file_contains) grep -qF -- "$b" "$dir/$a" 2>/dev/null && verdict=pass || verdict=fail ;;
        file_lacks) ! grep -qF -- "$b" "$dir/$a" 2>/dev/null && verdict=pass || verdict=fail ;;
        diff_contains) git -C "$dir" diff HEAD -- "$a" 2>/dev/null | grep "^+" | grep -qF -- "$b" && verdict=pass || verdict=fail ;;
        files_touched_max) n=$(git -C "$dir" status --porcelain 2>/dev/null | wc -l | tr -d " "); [ "$n" -le "$a" ] && verdict=pass || verdict=fail ;;
        suite_green)
          if [ "$allow" = "--allow-sut" ] && [ -f "$dir/tools/run-tests.sh" ]; then
            (cd "$dir" && sh tools/run-tests.sh --allow-sut all) >"$RUNS/$name.run.log" 2>&1 && verdict=pass || verdict=fail
          else verdict=skip; fi ;;
        *) verdict="fail(unknown)" ;;
      esac
      case $verdict in fail*) fails=$((fails + 1)) ;; esac
      printf "%s\t%s\n" "$verdict" "$type ${a:-} ${b:-}" | tee -a "$log"
    done < "evals/checks/$name.checks"
    [ "$fails" -eq 0 ]
    ;;
  judge-input)
    [ -n "${2-}" ] || usage
    name=$2
    row=$(row_of "$name"); dir=$RUNS/$name; out=$RUNS/$name.judge.input.md
    [ -d "$dir" ] || { printf "BLOCKED: %s not prepared\n" "$dir" >&2; exit 69; }
    {
      printf "## INPUT\n%s\n\n" "$(field "$row" input)"
      printf "## RUBRIC\n%s\n\n" "$(field "$row" rubric)"
      printf "## DETERMINISTIC CHECKS\n%s\n\n" "$(cat "$RUNS/$name.checks.log" 2>/dev/null || echo "not run")"
      printf '## DIFF\n```diff\n%s\n```\n\n' "$(git -C "$dir" add -A 2>/dev/null; git -C "$dir" diff --cached HEAD 2>/dev/null)"
      printf '## RUN RESULT\n```\n%s\n```\n' "$(tail -40 "$RUNS/$name.run.log" 2>/dev/null || echo "suite not run — check without --allow-sut")"
    } > "$out"
    printf "%s\n" "wrote $out — send it with evals/judge.prompt.md to the judge model"
    ;;
  *) usage ;;
esac

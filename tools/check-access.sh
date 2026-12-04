#!/bin/sh
set -eu

cd "$(CDPATH= cd "$(dirname "$0")/.." && pwd)"

case "$#:${1-}" in 0:|1:--export) ;; *) printf "%s\n" "Usage: sh tools/check-access.sh [--export]" >&2; exit 64 ;; esac

cfg="config/credentials.yaml"
[ -f "$cfg" ] || { printf "%s\n" "BLOCKED: $cfg missing - copy config/credentials.example.yaml and fill it (see knowledge/access/contour.md)." >&2; exit 69; }
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  git check-ignore -q "$cfg" || { printf "%s\n" "BLOCKED: $cfg is not ignored by git - add credentials.yaml to config/.gitignore, then run: git check-ignore $cfg" >&2; exit 69; }
fi
command -v awk >/dev/null 2>&1 || { printf "%s\n" "BLOCKED: missing awk." >&2; exit 69; }

# val SECTION KEY - restricted YAML subset: top-level sections, one level of
# `key: value`. CRLF tolerated; quoted values keep their #, inline comments
# and surrounding single/double quotes are stripped. A <placeholder> value
# from credentials.example.yaml means unset.
val() {
  awk -v s="$1" -v k="$2" '
    { sub(/\r$/, "") }
    /^[^ \t#]/ { on = ($0 ~ "^" s ":[ \t]*(#.*)?$"); next }
    on && $0 ~ "^[ \t]+" k "[ \t]*:" {
      sub("^[ \t]+" k "[ \t]*:[ \t]*", "")
      sub(/[ \t]+$/, "")
      q = sprintf("%c", 39)
      fc = substr($0, 1, 1)
      if (fc == "\"" || fc == q) {
        sub(fc, "")
        e = index($0, fc)
        if (e) $0 = substr($0, 1, e - 1)
      } else {
        sub(/[ \t]+#.*$/, "")
        sub(/[ \t]+$/, "")
      }
      if ($0 !~ /^<.*>$/) print
      exit
    }
  ' "$cfg"
}

exp() {
  v=$(val "$1" "$2")
  [ -n "$v" ] || return 0
  v=$(printf "%s" "$v" | sed 's/["\\$`]/\\&/g')
  printf 'export %s="%s"\n' "$3" "$v"
}

# enc VALUE - percent-encode every ASCII special in a credential part;
# unreserved [A-Za-z0-9._~-] stays literal, the rest cannot corrupt an
# embedded-credentials URL.
enc() {
  printf '%s' "$1" | sed -e 's/%/%25/g' -e 's/ /%20/g' -e 's/!/%21/g' -e 's/"/%22/g' -e "s/'/%27/g" -e 's/(/%28/g' -e 's/)/%29/g' -e 's/\*/%2A/g' -e 's/+/%2B/g' -e 's/,/%2C/g' -e 's/:/%3A/g' -e 's/;/%3B/g' -e 's/</%3C/g' -e 's/=/%3D/g' -e 's/>/%3E/g' -e 's/?/%3F/g' -e 's/@/%40/g' -e 's/\[/%5B/g' -e 's/\\/%5C/g' -e 's/]/%5D/g' -e 's/\^/%5E/g' -e 's/`/%60/g' -e 's/{/%7B/g' -e 's/|/%7C/g' -e 's/}/%7D/g' -e 's/#/%23/g' -e 's/&/%26/g' -e 's,/,%2F,g'
}

if [ "${1-}" = "--export" ]; then
  exp jenkins url JENKINS_URL
  exp jenkins username JENKINS_USER
  exp jenkins api_token JENKINS_TOKEN
  exp jenkins job JENKINS_JOB
  exp gitlab url GITLAB_URL
  exp gitlab token GITLAB_TOKEN
  exp gitlab project GITLAB_PROJECT
  exp testops url ALLURE_ENDPOINT
  exp testops api_token ALLURE_TOKEN
  exp testops project_id ALLURE_PROJECT_ID
  exp github token GH_TOKEN
  hub=$(val selenoid hub_url); su=$(val selenoid username); st=$(val selenoid token)
  if [ -n "$hub" ] && [ -n "$su" ] && [ -n "$st" ]; then
    case "$hub" in
      *://*)
        printf 'export SELENOID_REMOTE_URL="%s://%s:%s@%s"\n' "${hub%%://*}" "$(enc "$su")" "$(enc "$st")" "${hub#*://}"
        wsh=${hub#*://}; wsh=${wsh%%/*}
        case "${hub%%://*}" in http|ws) wssch=ws ;; *) wssch=wss ;; esac
        printf 'export SELENOID_WS_URL="%s://%s:%s@%s/playwright/chrome"\n' "$wssch" "$(enc "$su")" "$(enc "$st")" "$wsh" ;;
      *) printf "%s\n" "NOTE selenoid - selenoid.hub_url needs a scheme (https://...); SELENOID_* not exported" >&2 ;;
    esac
  elif [ -n "$hub$su$st" ]; then
    printf "%s\n" "NOTE selenoid - incomplete selenoid.* in $cfg; SELENOID_* not exported" >&2
  fi
  exit 0
fi

command -v curl >/dev/null 2>&1 || { printf "%s\n" "BLOCKED: missing curl." >&2; exit 69; }

pass=0; fail=0; skip=0
ok() { pass=$((pass + 1)); printf "PASS %s\n" "$1"; }
bad() { fail=$((fail + 1)); printf "FAIL %s - %s\n" "$1" "$2"; }
off() { skip=$((skip + 1)); printf "SKIP %s - %s\n" "$1" "$2"; }

# hcode URL... - HTTP status through curl; credentialed calls take their
# config on stdin, so secrets never reach argv, files or stdout.
hcode() { curl -sS -m 10 -o /dev/null -w '%{http_code}' "$@" || true; }

aurl=$(val auth url); realm=$(val auth realm)
if [ -n "$aurl" ]; then
  code=$(hcode "${aurl%/}/realms/$realm/.well-known/openid-configuration")
  [ "$code" = 200 ] && ok sso || bad sso "HTTP $code - check auth.url / auth.realm"
fi

jurl=$(val jenkins url); ju=$(val jenkins username); jt=$(val jenkins api_token)
if [ -n "$jurl" ] && [ -n "$ju" ] && [ -n "$jt" ]; then
  code=$(printf 'user = "%s:%s"\n' "$ju" "$jt" | hcode -K - "${jurl%/}/api/json")
  [ "$code" = 200 ] && ok jenkins || bad jenkins "HTTP $code - API token from ${jurl%/}/me/configure"
elif [ -n "$jurl$ju$jt" ]; then bad jenkins "incomplete jenkins.* in $cfg"; fi

hub=$(val selenoid hub_url); su=$(val selenoid username); st=$(val selenoid token)
if [ -n "$hub" ] && [ -n "$su" ] && [ -n "$st" ]; then
  anon=$(hcode "${hub%/}/status")
  auth=$(printf 'user = "%s:%s"\n' "$su" "$st" | hcode -K - "${hub%/}/status")
  case "$anon:$auth" in
    *:200)
      ok selenoid
      if [ "$anon" = 200 ]; then
        printf "%s\n" "NOTE selenoid - /status is not gated; token acceptance NOT_VERIFIED"
      fi ;;
    *:401|*:403) bad selenoid "HTTP $auth - set selenoidToken in the SSO account console" ;;
    *) bad selenoid "HTTP $auth - hub unreachable or misconfigured" ;;
  esac
elif [ -n "$hub$su$st" ]; then bad selenoid "incomplete selenoid.* in $cfg"; fi

gurl=$(val gitlab url); gt=$(val gitlab token)
if [ -n "$gurl" ] && [ -n "$gt" ]; then
  body=$(printf 'header = "PRIVATE-TOKEN: %s"\n' "$gt" | curl -sS -m 10 -K - "${gurl%/}/api/v4/user" || true)
  login=$(printf "%s" "$body" | sed -n 's/.*"username": *"\([^"]*\)".*/\1/p')
  [ -n "$login" ] && ok "gitlab ($login)" || bad gitlab "token rejected - PAT needs api scope"
elif [ -n "$gurl$gt" ]; then bad gitlab "incomplete gitlab.* in $cfg"; fi

turl=$(val testops url); tt=$(val testops api_token); tp=$(val testops project_id)
if [ -n "$turl" ] && [ -n "$tt" ]; then
  body=$(printf 'url = "%s"\ndata = "grant_type=apitoken&scope=openid&token=%s"\n' "${turl%/}/api/uaa/oauth/token" "$(enc "$tt")" | curl -sS -m 10 -K - || true)
  jwt=$(printf "%s" "$body" | sed -n 's/.*"access_token": *"\([^"]*\)".*/\1/p')
  if [ -n "$jwt" ]; then
    code=$(printf 'header = "Authorization: Bearer %s"\n' "$jwt" | hcode -K - "${turl%/}/api/rs/launch?projectId=${tp:-0}&size=1")
    [ "$code" = 200 ] && ok testops || bad testops "token ok, launch API HTTP $code - check testops.project_id"
  else
    bad testops "no access_token - API token from profile - API tokens"
  fi
elif [ -n "$turl$tt$tp" ]; then bad testops "incomplete testops.* in $cfg"; fi

ght=$(val github token)
if command -v gh >/dev/null 2>&1 && gh auth status >/dev/null 2>&1; then
  ok "github (gh)"
elif [ -n "$ght" ]; then
  body=$(printf 'header = "Authorization: Bearer %s"\n' "$ght" | curl -sS -m 10 -K - https://api.github.com/user || true)
  login=$(printf "%s" "$body" | sed -n 's/.*"login": *"\([^"]*\)".*/\1/p')
  [ -n "$login" ] && ok "github ($login)" || bad github "token rejected - check PAT"
else
  off github "no gh session and no github.token - gh auth login or PAT"
fi

if [ $((pass + fail + skip)) -eq 0 ]; then
  printf "%s\n" "BLOCKED: no configured services in $cfg - fill at least one section." >&2
  exit 69
fi
printf "done: PASS %s, FAIL %s, SKIP %s\n" "$pass" "$fail" "$skip"
[ "$fail" -eq 0 ]

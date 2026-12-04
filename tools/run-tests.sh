#!/bin/sh
set -eu

cd "$(CDPATH= cd "$(dirname "$0")/.." && pwd)"

usage() {
  printf "%s\n" "Usage: sh tools/run-tests.sh list | --allow-sut one CASE | --allow-sut group AREA | --allow-sut all" >&2
  exit 64
}
allow_sut=false
if [ "${1-}" = "--allow-sut" ]; then allow_sut=true; shift; fi
case "${1-}" in
  list)
    [ "$#" -eq 1 ] || usage
    printf '%s\n' 'login-success [login] Логин валидной парой' 'login-wrong-password [login] Неверный пароль' 'login-missing-password [login] Пароль не заполнен' 'login-wrong-username [login] Логин не существует' 'login-empty-username [login] Логин не заполнен' 'login-both-empty [login] Логин и пароль не заполнены' 'login-short-username [login] Логин короче минимума' 'login-short-password [login] Пароль короче минимума' 'register [register] Регистрация нового пользователя' 'register-duplicate [register] Регистрация существующего логина' 'register-mismatch-confirm [register] Пароли не совпадают' 'register-missing-password [register] Регистрация без пароля' 'register-empty-username [register] Регистрация без логина' 'register-short-username [register] Логин короче минимума при регистрации' 'register-short-password [register] Пароль короче минимума при регистрации' 'register-all-empty [register] Форма регистрации пустая' 'logout [logout] Выход из сессии' 'home-after-login [home] Главная после логина — каркас и приветствие'
    exit 0 ;;
  one|group) [ "$#" -eq 2 ] || usage ;;
  all) [ "$#" -eq 1 ] || usage ;;
  *) usage ;;
esac

require_sut() {
  [ "$allow_sut" = true ] || {
    printf "%s\n" "BLOCKED: approve external SUT access and any selected registration writes before using --allow-sut." >&2
    exit 77
  }
}

case "$1:${2-}" in
  'one:login-success')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LoginTest.successfulLoginTest'\'''
    exec gradle --offline test --tests 'tests.LoginTest.successfulLoginTest'
    ;;
  'one:login-wrong-password')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LoginTest.wrongPasswordTest'\'''
    exec gradle --offline test --tests 'tests.LoginTest.wrongPasswordTest'
    ;;
  'one:login-missing-password')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LoginTest.missingPasswordTest'\'''
    exec gradle --offline test --tests 'tests.LoginTest.missingPasswordTest'
    ;;
  'one:login-wrong-username')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LoginTest.wrongUsernameTest'\'''
    exec gradle --offline test --tests 'tests.LoginTest.wrongUsernameTest'
    ;;
  'one:login-empty-username')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LoginTest.emptyUsernameTest'\'''
    exec gradle --offline test --tests 'tests.LoginTest.emptyUsernameTest'
    ;;
  'one:login-both-empty')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LoginTest.emptyFormTest'\'''
    exec gradle --offline test --tests 'tests.LoginTest.emptyFormTest'
    ;;
  'one:login-short-username')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LoginTest.shortUsernameTest'\'''
    exec gradle --offline test --tests 'tests.LoginTest.shortUsernameTest'
    ;;
  'one:login-short-password')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LoginTest.shortPasswordTest'\'''
    exec gradle --offline test --tests 'tests.LoginTest.shortPasswordTest'
    ;;
  'one:register')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.RegistrationTest.successfulRegistrationTest'\'''
    exec gradle --offline test --tests 'tests.RegistrationTest.successfulRegistrationTest'
    ;;
  'one:register-duplicate')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.RegistrationTest.duplicateRegistrationTest'\'''
    exec gradle --offline test --tests 'tests.RegistrationTest.duplicateRegistrationTest'
    ;;
  'one:register-mismatch-confirm')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.RegistrationTest.passwordMismatchTest'\'''
    exec gradle --offline test --tests 'tests.RegistrationTest.passwordMismatchTest'
    ;;
  'one:register-missing-password')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.RegistrationTest.missingPasswordTest'\'''
    exec gradle --offline test --tests 'tests.RegistrationTest.missingPasswordTest'
    ;;
  'one:register-empty-username')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.RegistrationTest.emptyUsernameTest'\'''
    exec gradle --offline test --tests 'tests.RegistrationTest.emptyUsernameTest'
    ;;
  'one:register-short-username')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.RegistrationTest.shortUsernameTest'\'''
    exec gradle --offline test --tests 'tests.RegistrationTest.shortUsernameTest'
    ;;
  'one:register-short-password')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.RegistrationTest.shortPasswordTest'\'''
    exec gradle --offline test --tests 'tests.RegistrationTest.shortPasswordTest'
    ;;
  'one:register-all-empty')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.RegistrationTest.emptyFormTest'\'''
    exec gradle --offline test --tests 'tests.RegistrationTest.emptyFormTest'
    ;;
  'one:logout')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LogoutTest.successfulLogoutTest'\'''
    exec gradle --offline test --tests 'tests.LogoutTest.successfulLogoutTest'
    ;;
  'one:home-after-login')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.HomeTest.homeLayoutAfterLoginTest'\'''
    exec gradle --offline test --tests 'tests.HomeTest.homeLayoutAfterLoginTest'
    ;;
  'group:login')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LoginTest'\'''
    exec gradle --offline test --tests 'tests.LoginTest'
    ;;
  'group:register')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.RegistrationTest'\'''
    exec gradle --offline test --tests 'tests.RegistrationTest'
    ;;
  'group:logout')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.LogoutTest'\'''
    exec gradle --offline test --tests 'tests.LogoutTest'
    ;;
  'group:home')
    require_sut
    printf '%s\n' '+ gradle --offline test --tests '\''tests.HomeTest'\'''
    exec gradle --offline test --tests 'tests.HomeTest'
    ;;
  'all:')
    require_sut
    printf '%s\n' '+ gradle --offline test'
    exec gradle --offline test
    ;;
  *) usage ;;
esac

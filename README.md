# lispublicaUI

Blackbox UI autotests for [lispublica.ru](https://lispublica.ru)
Test stand is [https://runeheim.ru](https://runeheim.ru)

Based on **QA.GURU** generator [start.qa.guru](https://start.qa.guru)

Create environment variables USERNAME and PASSWORD **before first run**.

See lispublicaUI/src/test/resources/config/credentials.properties

# Still unverified:

1. The expected messages have not been checked against the live site.
2. A run needs the same things as before:
- your approval for https://runeheim.ru/ and the Selenoid farm,
- a real account in the USERNAME and PASSWORD environment variables, and farm access.
  
Once those are in place, the commands are:
- All eight login tests: sh tools/run-tests.sh --allow-sut group 'login'
- One case: sh tools/run-tests.sh --allow-sut one 'login-both-empty'

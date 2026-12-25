#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ATM_TEST_USER:=root}"
: "${ATM_TEST_PASSWORD:=root123}"
export ATM_TEST_USER ATM_TEST_PASSWORD
# Starts only the local MySQL service defined by this repository.
docker compose up -d mysql
# Wait for MySQL readiness (up to 60 seconds).
for i in $(seq 1 30); do
  if docker compose exec -T mysql mysqladmin ping -h localhost -uroot -p"$ATM_TEST_PASSWORD" --silent >/dev/null 2>&1; then break; fi
  sleep 2
done
mvn -DskipTests=false -Datm.test.user="$ATM_TEST_USER" -Datm.test.password="$ATM_TEST_PASSWORD" test

#!/bin/sh
# Roda dentro da imagem maven:3.9-eclipse-temurin-25 com o repositório montado em /repo
# (ver Makefile e run-in-container.sh): gera o relatório Allure em arquivo único a partir
# dos resultados da última execução da suíte (tests/target/allure-results).
set -e
cd /repo
ALLURE_VERSION=2.46.2
RESULTS=tests/target/allure-results
REPORT=tests/evidence/allure-report

if [ ! -d "$RESULTS" ] || [ -z "$(ls -A "$RESULTS")" ]; then
    echo "No test results in $RESULTS. Run the tests first: make test"
    exit 1
fi

echo "== Generating the Allure report"
mkdir -p tests/evidence
mvn -N -B -q dependency:copy -Dartifact=io.qameta.allure:allure-commandline:$ALLURE_VERSION:zip \
    -DoutputDirectory=/tmp/allure
(cd /tmp/allure && jar xf allure-commandline-$ALLURE_VERSION.zip)
sh /tmp/allure/allure-$ALLURE_VERSION/bin/allure generate "$RESULTS" -o "$REPORT" --clean --single-file
echo "Allure report: $REPORT/index.html"

#!/bin/sh
# Roda dentro da imagem maven:3.9-eclipse-temurin-25 com o repositório montado em /repo
# (ver Makefile e run-tests.ps1): executa a suíte inteira e guarda as evidências e o
# relatório Allure em tests/evidence.
set -e
cd /repo
ALLURE_VERSION=2.46.2
EVIDENCE=tests/evidence

rm -rf tests/target
# A pasta de evidências não é versionada: num clone novo ela ainda não existe.
mkdir -p $EVIDENCE
echo "== Compiling the application and the tests"
mvn -B -q -pl tests -am test-compile dependency:build-classpath \
    -Dmdep.outputFile=/tmp/cp.txt -Dmdep.includeScope=test
echo "== Installing Chromium for Playwright"
java -cp "$(cat /tmp/cp.txt)" com.microsoft.playwright.CLI install --with-deps chromium > /dev/null

# Os testes E2E precisam da aplicação no ar; espera até 2 minutos por ela.
: "${PETCLINIC_URL:=http://host.docker.internal:8080}"
echo "== Waiting for the application at $PETCLINIC_URL"
tries=0
until curl -sf -o /dev/null "$PETCLINIC_URL"; do
    tries=$((tries + 1))
    if [ "$tries" -ge 60 ]; then
        echo "Application not reachable: the E2E tests will fail (start it with 'make app')."
        break
    fi
    sleep 2
done

# Falhas de teste não interrompem o script: o relatório é gerado mesmo assim,
# e o código de saída do Maven é devolvido no final.
echo "== Running the tests"
set +e
{ mvn -ntp -Dstyle.color=always test -pl tests -am '-Dtest=br/ifpb/petclinic/**/*Test' \
    -Dsurefire.failIfNoSpecifiedTests=false; echo $? > /tmp/tests-status; } | tee /tmp/maven-output.log
tests_status=$(cat /tmp/tests-status)
set -e

echo "== Generating the Allure report"
mvn -N -B -q dependency:copy -Dartifact=io.qameta.allure:allure-commandline:$ALLURE_VERSION:zip \
    -DoutputDirectory=/tmp/allure
(cd /tmp/allure && jar xf allure-commandline-$ALLURE_VERSION.zip)
sh /tmp/allure/allure-$ALLURE_VERSION/bin/allure generate tests/target/allure-results \
    -o $EVIDENCE/allure-report --clean --single-file

echo "== Storing the evidence in $EVIDENCE"
cp tests/target/execution-evidence.txt $EVIDENCE/
rm -rf $EVIDENCE/surefire-reports && mkdir -p $EVIDENCE/surefire-reports
cp tests/target/surefire-reports/*.xml $EVIDENCE/surefire-reports/
# Remove os códigos de cor do log salvo.
sed 's/\x1b\[[0-9;]*m//g' /tmp/maven-output.log > $EVIDENCE/maven-output.log

tail -1 $EVIDENCE/execution-evidence.txt
echo "Allure report: $EVIDENCE/allure-report/index.html"
exit $tests_status

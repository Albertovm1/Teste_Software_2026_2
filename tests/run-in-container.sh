#!/bin/sh
# Roda dentro da imagem maven:3.9-eclipse-temurin-25 com o repositório montado em /repo
# (ver Makefile e run-tests.ps1): executa a suíte inteira e guarda as evidências e o
# relatório Allure em tests/evidence.
set -e
cd /repo
EVIDENCE=tests/evidence

rm -rf tests/target
# A pasta de evidências não é versionada: num clone novo ela ainda não existe.
mkdir -p $EVIDENCE
echo "== Compiling the application and the tests"
mvn -B -q -pl tests -am test-compile dependency:build-classpath \
    -Dmdep.outputFile=/tmp/cp.txt -Dmdep.includeScope=test
echo "== Installing Chromium for Playwright"
java -cp "$(cat /tmp/cp.txt)" com.microsoft.playwright.CLI install --with-deps chromium > /dev/null

# Falhas de teste não interrompem o script: o relatório é gerado mesmo assim,
# e o código de saída do Maven é devolvido no final.
echo "== Running the tests"
set +e
{ mvn -ntp -Dstyle.color=always test -pl tests -am '-Dtest=br/ifpb/petclinic/**/*Test' \
    -Dsurefire.failIfNoSpecifiedTests=false; echo $? > /tmp/tests-status; } | tee /tmp/maven-output.log
tests_status=$(cat /tmp/tests-status)
set -e

sh tests/generate-report.sh

echo "== Storing the evidence in $EVIDENCE"
cp tests/target/execution-evidence.txt $EVIDENCE/
rm -rf $EVIDENCE/surefire-reports && mkdir -p $EVIDENCE/surefire-reports
cp tests/target/surefire-reports/*.xml $EVIDENCE/surefire-reports/
# Remove os códigos de cor do log salvo.
sed 's/\x1b\[[0-9;]*m//g' /tmp/maven-output.log > $EVIDENCE/maven-output.log

tail -1 $EVIDENCE/execution-evidence.txt
exit $tests_status

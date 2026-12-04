# Alternativa ao "make test" no Windows, para quem não tem make instalado.
# Roda a suíte inteira em Docker e regenera tests\evidence (com o relatório Allure).
# A aplicação precisa estar no ar: "make app" uma vez, ou "docker start petclinic".

docker start petclinic | Out-Null

docker run --rm -t `
    -e PETCLINIC_URL=http://host.docker.internal:8080 `
    -v "${PSScriptRoot}:/repo" `
    -v petclinic-m2:/root/.m2 `
    -v petclinic-pw:/root/.cache/ms-playwright `
    maven:3.9-eclipse-temurin-25 sh /repo/tests/run-in-container.sh

exit $LASTEXITCODE

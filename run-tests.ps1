# Alternativa ao "make test" no Windows, para quem não tem make instalado.
# Roda a suíte inteira em Docker e regenera tests\evidence (com o relatório Allure).
# A aplicação precisa estar no ar ("make app"): o script confere isso antes de tudo.

$app = "petclinic-app"
$url = "http://localhost:8080"

Write-Host "== Checking that PetClinic is running"
docker exec $app true 2>$null
if ($LASTEXITCODE -ne 0) {
    Write-Host "PetClinic is not running. Start it with: make app"
    exit 1
}
docker exec $app timeout 120 sh -c "until curl -sf -o /dev/null $url; do sleep 2; done"
if ($LASTEXITCODE -ne 0) {
    Write-Host "PetClinic did not answer on $url. See: docker logs $app"
    exit 1
}

docker run --rm -t --name petclinic-tests `
    -e PETCLINIC_URL=http://host.docker.internal:8080 `
    -v "${PSScriptRoot}:/repo" `
    -v petclinic-m2:/root/.m2 `
    -v petclinic-pw:/root/.cache/ms-playwright `
    maven:3.9-eclipse-temurin-25 sh /repo/tests/run-in-container.sh

exit $LASTEXITCODE

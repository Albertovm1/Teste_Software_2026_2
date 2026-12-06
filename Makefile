# Tudo roda em Docker: não precisa de Java nem Maven instalados.

MAVEN_IMAGE := maven:3.9-eclipse-temurin-25
JAVA_IMAGE  := eclipse-temurin:21-jdk
APP_JAR     := spring-petclinic-4.0.0-SNAPSHOT.jar
APP         := petclinic-app
APP_URL     := http://localhost:8080
VOLUMES     := -v "$(CURDIR):/repo" -v petclinic-m2:/root/.m2
REPORT      := tests/evidence/allure-report/index.html

# Comando que abre um arquivo no programa padrão do sistema (aqui, o navegador).
ifeq ($(OS),Windows_NT)
OPEN := powershell -NoProfile -Command "if (Test-Path '$(REPORT)') { Start-Process '$(REPORT)' } else { Write-Host 'No report yet. Run: make test (or make report)'; exit 1 }"
else ifeq ($(shell uname -s),Darwin)
OPEN := test -f $(REPORT) && open $(REPORT) || (echo "No report yet. Run: make test (or make report)" && exit 1)
else
OPEN := test -f $(REPORT) && xdg-open $(REPORT) || (echo "No report yet. Run: make test (or make report)" && exit 1)
endif

.PHONY: help app test report open-report stop clean

help:
	@echo "make app    build PetClinic and start it in the background on $(APP_URL)"
	@echo "make test   check that PetClinic is up, run all tests and refresh tests/evidence"
	@echo "make report rebuild the Allure report from the last test run (no tests are run)"
	@echo "make open-report  open the Allure report in the browser"
	@echo "make stop   stop and remove the PetClinic container"
	@echo "make clean  delete build output (target folders)"

# Gera o jar do PetClinic e sobe o container em segundo plano, a partir de uma cópia
# do jar, para que builds seguintes não interfiram na aplicação em execução.
# O comando termina assim que o container é criado: a aplicação continua no ar até "make stop".
app:
	@echo "== Building PetClinic"
	docker run --rm --name petclinic-build $(VOLUMES) -w /repo/petclinic $(MAVEN_IMAGE) mvn -B -q package -DskipTests
	-docker rm -f $(APP)
	docker run -d --name $(APP) -p 8080:8080 -v "$(CURDIR)/petclinic/target:/build:ro" $(JAVA_IMAGE) \
		sh -c "cp /build/$(APP_JAR) /tmp/app.jar && exec java -jar /tmp/app.jar"
	@echo "== PetClinic starting in the background on $(APP_URL) (logs: docker logs -f $(APP), stop: make stop)"

# Antes de tudo confirma que o PetClinic está no ar (espera até 2 minutos se ele
# ainda estiver subindo); depois roda a suíte e gera o relatório Allure.
test:
	@echo "== Checking that PetClinic is running"
	@docker exec $(APP) true || (echo PetClinic is not running. Start it with: make app && exit 1)
	@docker exec $(APP) timeout 120 sh -c "until curl -sf -o /dev/null $(APP_URL); do sleep 2; done" || (echo PetClinic did not answer on $(APP_URL). See: docker logs $(APP) && exit 1)
	docker run --rm -t --name petclinic-tests -e PETCLINIC_URL=http://host.docker.internal:8080 \
		$(VOLUMES) -v petclinic-pw:/root/.cache/ms-playwright \
		$(MAVEN_IMAGE) sh /repo/tests/run-in-container.sh

# Gera de novo o relatório Allure (tests/evidence/allure-report/index.html) a partir dos
# resultados da última execução, sem rodar os testes. O "make test" já gera o relatório.
report:
	docker run --rm --name petclinic-report $(VOLUMES) $(MAVEN_IMAGE) sh /repo/tests/generate-report.sh

# Abre o relatório Allure no navegador padrão (é um arquivo único, não precisa de servidor).
open-report:
	@$(OPEN)

stop:
	-docker rm -f $(APP)

clean:
	docker run --rm --name petclinic-clean $(VOLUMES) -w /repo $(MAVEN_IMAGE) rm -rf tests/target petclinic/target

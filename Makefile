# Tudo roda em Docker: não precisa de Java nem Maven instalados.

MAVEN_IMAGE := maven:3.9-eclipse-temurin-25
JAVA_IMAGE  := eclipse-temurin:21-jdk
APP_JAR     := spring-petclinic-4.0.0-SNAPSHOT.jar
VOLUMES     := -v "$(CURDIR):/repo" -v petclinic-m2:/root/.m2

.PHONY: help app test stop clean

help:
	@echo "make app    build PetClinic and start it on http://localhost:8080"
	@echo "make test   run unit, integration and E2E tests; refresh tests/evidence"
	@echo "make stop   stop and remove the PetClinic container"
	@echo "make clean  delete build output (target folders)"

# Gera o jar do PetClinic e sobe o container a partir de uma cópia dele,
# para que builds seguintes não interfiram na aplicação em execução.
app:
	docker run --rm $(VOLUMES) -w /repo/petclinic $(MAVEN_IMAGE) mvn -B -q package -DskipTests
	-docker rm -f petclinic
	docker run -d --name petclinic -p 8080:8080 -v "$(CURDIR)/petclinic/target:/build:ro" $(JAVA_IMAGE) \
		sh -c "cp /build/$(APP_JAR) /tmp/app.jar && exec java -jar /tmp/app.jar"

# Roda a suíte contra a aplicação no ar e gera o relatório Allure.
test:
	docker run --rm -t -e PETCLINIC_URL=http://host.docker.internal:8080 \
		$(VOLUMES) -v petclinic-pw:/root/.cache/ms-playwright \
		$(MAVEN_IMAGE) sh /repo/tests/run-in-container.sh

stop:
	-docker rm -f petclinic

clean:
	docker run --rm $(VOLUMES) -w /repo $(MAVEN_IMAGE) rm -rf tests/target petclinic/target

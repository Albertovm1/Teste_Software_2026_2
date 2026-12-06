# Testes de Software: PetClinic

Projeto final da disciplina **Testes de Software**: uma suíte de testes automatizados para o
[PetClinic](https://github.com/spring-projects/spring-petclinic), aplicação de referência do Spring
para gestão de uma clínica veterinária (donos, pets, visitas e veterinários).

Os testes implementam o documento de casos de teste elaborado na disciplina e cobrem três níveis:
unitário, integração e ponta a ponta (E2E) pelo navegador. A aplicação é testada como está, sem nenhuma
modificação. Quando o comportamento obtido difere do especificado, a divergência é registrada como defeito,
com evidências geradas automaticamente a cada execução.

## Requisitos

* [Docker](https://www.docker.com/): Java, Maven e o navegador rodam em containers.
* `make` (opcional). No Windows: `winget install ezwinports.make`, ou use `.\run-tests.ps1` no lugar de `make test`.

## Uso

```sh
make app    # compila o PetClinic e sobe em segundo plano em http://localhost:8080
make test   # confere se o PetClinic está no ar, roda a suíte e atualiza tests/evidence
make report # gera de novo o relatório Allure da última execução, sem rodar os testes
make open-report # abre o relatório Allure no navegador
make stop   # derruba a aplicação
make clean  # apaga a saída de build
```

`make app` libera o terminal assim que o container sobe; a aplicação fica no ar até `make stop`
(logs: `docker logs -f petclinic-app`). `make test` para logo no início se o PetClinic não estiver
rodando, e termina com erro quando algum teste falha (o relatório é gerado mesmo assim).

Containers criados: `petclinic-app` (aplicação), `petclinic-build` (compilação), `petclinic-tests`
(suíte), `petclinic-report` (relatório Allure) e `petclinic-clean` (limpeza). Só o `petclinic-app` permanece; os outros são removidos ao terminar.

## Estrutura

```
petclinic/              aplicação sob teste (PetClinic oficial, sem modificações)
tests/
  src/test/java/br/ifpb/petclinic/
    unit/               UT-01 a UT-05: regras isoladas, repositórios simulados (Mockito)
    integration/        IT-01 a IT-03: aplicação completa e banco real, sem simulação
    e2e/                CT001 a CT012: navegador real (Playwright) contra a aplicação no ar
  evidence/             evidências da última execução (geradas localmente, fora do Git)
```

| Camada | Execuções | Isolamento |
|---|---|---|
| Unitários | 21 | Sem banco e sem servidor; casos parametrizados conforme o documento |
| Integração | 6 | Contexto Spring completo e banco H2; cada teste é desfeito ao final (rollback) |
| E2E | 20 | Chromium headless; nenhum cenário altera dados |

## Evidências

Cada `make test` regenera `tests/evidence/`, que não é versionada (está no `.gitignore`):

* `allure-report/index.html`: relatório Allure em arquivo único, com passos (esperado e obtido), screenshots dos E2E e falhas agrupadas por defeito.
* `execution-evidence.txt`: o mesmo registro em texto, teste a teste.
* `surefire-reports/` e `maven-output.log`: saída bruta do JUnit e do Maven.
* `DEFEITOS.md`: defeitos encontrados (D-01 a D-06), com requisito, esperado e obtido. Escrito à mão, não é regenerado.

## Resultado atual

47 execuções: **38 aprovadas, 9 reprovadas**. As reprovações são divergências entre o PetClinic oficial e o
documento de casos de teste, registradas como defeitos em `tests/evidence/DEFEITOS.md`, não falhas dos testes.

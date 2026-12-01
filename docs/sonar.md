# SonarCloud / SonarQube

## CI (GitHub Actions)

O workflow [`.github/workflows/sonar.yml`](../.github/workflows/sonar.yml) roda em cada push/PR na `main`:

1. `mvn verify` com JaCoCo agregado no parent POM
2. `sonar:sonar` no SonarCloud

### Configuracao no GitHub

1. Crie o projeto em [SonarCloud](https://sonarcloud.io) com organization `andrericardofmelo` e key `andrericardofmelo_pix-ecosystem` (ou ajuste `pom.xml` / `sonar-project.properties`).
2. Gere um token em **My Account > Security**.
3. No repositorio GitHub: **Settings > Secrets and variables > Actions** → secret `SONAR_TOKEN`.

## Analise local

```bash
mvn clean verify
mvn sonar:sonar -Dsonar.token=SEU_TOKEN
```

Para SonarQube Server interno, sobrescreva:

```bash
mvn sonar:sonar \
  -Dsonar.host.url=https://sonar.suaempresa.com \
  -Dsonar.token=SEU_TOKEN \
  -Dsonar.projectKey=pix-ecosystem
```

## Cobertura

O plugin JaCoCo no parent gera relatorio agregado em `target/site/jacoco-aggregate/jacoco.xml`, referenciado por `sonar.coverage.jacoco.xmlReportPaths`.
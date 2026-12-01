# SonarCloud / SonarQube

## Erro comum: `Not authorized or organization not found`

No log da GitHub Actions isso significa quase sempre:

1. **Organization Key errada** no repositório (nao e o nome de exibicao; e a chave na URL do SonarCloud).
2. **`SONAR_TOKEN` ausente, expirado ou sem permissao** na organizacao.
3. **Projeto ainda nao criado** no SonarCloud para esse repositorio.

O build Maven (`verify`) costuma passar; apenas a etapa `sonar:sonar` falha.

## Configuracao (GitHub Actions)

### 1. SonarCloud

1. Acesse [https://sonarcloud.io](https://sonarcloud.io) e entre com **GitHub** (mesma conta `andrericardofmelo`).
2. **Create organization** (se ainda nao existir) ou abra a existente.
3. Em **Organization > Administration**, copie a **Organization Key** (ex.: pode ser `andrericardofmelo` ou outra chave).
4. **+** > **Analyze new project** > importe `andrericardofmelo/pix-ecosystem`.
5. Escolha **With GitHub Actions** e copie o **Project Key** gerado (ex.: `andrericardofmelo_pix-ecosystem`).
6. **My Account > Security** > **Generate Tokens** > tipo **Analyze** > copie o token (uma vez).

### 2. GitHub (repositorio `pix-ecosystem`)

**Secrets** (`Settings > Secrets and variables > Actions > Secrets`):

| Nome | Valor |
|------|--------|
| `SONAR_TOKEN` | Token do passo 1.6 |

**Variables** (aba **Variables**):

| Nome | Valor |
|------|--------|
| `SONAR_ORGANIZATION` | Organization Key exata do SonarCloud |
| `SONAR_PROJECT_KEY` | Project Key exata do SonarCloud |

O workflow [`.github/workflows/sonar.yml`](../.github/workflows/sonar.yml) valida esses tres valores antes de analisar.

### 3. Reexecutar

GitHub > **Actions** > workflow **SonarCloud** > **Re-run all jobs** (apos salvar secret e variables).

## Analise local

```bash
mvn clean verify
mvn sonar:sonar \
  -Dsonar.host.url=https://sonarcloud.io \
  -Dsonar.organization=SUA_ORG_KEY \
  -Dsonar.projectKey=SEU_PROJECT_KEY \
  -Dsonar.token=SEU_TOKEN
```

## Cobertura

JaCoCo agregado no parent gera `target/site/jacoco-aggregate/jacoco.xml` (`sonar.coverage.jacoco.xmlReportPaths` no `pom.xml`).

## SonarQube Server interno

Ajuste `-Dsonar.host.url` e use o mesmo token/usuario do servidor.
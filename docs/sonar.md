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

O workflow [`.github/workflows/sonar.yml`](../.github/workflows/sonar.yml) valida esses tres valores antes de analisar. As actions usam **Node 24** (`actions/checkout@v5`, `actions/setup-java@v6`, `actions/cache@v5`) para evitar avisos de depreciacao do Node 20.

### 3. Automatic Analysis vs CI (erro frequente)

Mensagem:

`You are running CI analysis while Automatic Analysis is enabled`

**Automatic Analysis** e **GitHub Actions** nao podem ficar os dois ligados.

O workflow tenta desligar via API `POST /api/autoscan/activation` (exige token com permissao de **administrar o projeto**).

Se ainda falhar:

1. Entre no SonarCloud com conta **admin do projeto** (admin da org nem sempre basta).
2. **pix-ecosystem** > **Project Settings** > **Administration** > **Analysis Method**.
3. Desligue **Automatic Analysis** e use so **CI** (GitHub Actions).

Link direto: `https://sonarcloud.io/project/analysis_method?id=andrericardofmelo_pix-ecosystem`

### 4. Disparar a analise no GitHub

**Opcao A – Run workflow (recomendado)**

1. [Actions](https://github.com/andrericardofmelo/pix-ecosystem/actions/workflows/sonar.yml)
2. Coluna direita: **Run workflow** > branch **main** > **Run workflow**.

**Opcao B – Re-run**

1. Abra uma execucao concreta (nao so a lista do workflow).
2. Canto superior direito: **Re-run all jobs**.

Se **Re-run** nao aparece: falta permissao **Write** no repo, ou voce nao e dono/colaborador com Actions habilitado. Use a **Opcao A** apos o commit `workflow_dispatch`.

**Opcao C – push**

Qualquer push na `main` dispara o workflow automaticamente.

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

- Cada modulo aplica o agente JaCoCo nos testes (`prepare-agent` + `report`).
- O modulo `coverage-report` gera relatorio agregado em `coverage-report/target/site/jacoco-aggregate/jacoco.xml`.
- O Sonar importa via `sonar.coverage.jacoco.xmlReportPaths` (CI e `pom.xml`).

Relatorio local (HTML): abra `coverage-report/target/site/jacoco-aggregate/index.html` apos `mvn verify`.

No SonarCloud, a metrica **Coverage** aparece apos a proxima analise CI com testes. Para exibir no Quality Gate: **Quality Gate** > **Conditions** > adicionar **Coverage** (ex.: minimo 60% em codigo novo).

## SonarQube Server interno

Ajuste `-Dsonar.host.url` e use o mesmo token/usuario do servidor.
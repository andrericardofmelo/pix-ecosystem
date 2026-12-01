# Sobe infra e indica ordem de start dos servicos JVM
docker compose -f "$PSScriptRoot\docker-compose.yml" up -d mongo kafka
Write-Host "Infra: mongo:27017 kafka:9092"
Write-Host "Em terminais separados, execute os Spring Boot apps (mock-icom, mock-dict, ledger, dict, spi, orchestrator, gateway...)"
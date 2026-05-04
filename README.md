# Project Finance Tracker

## Backend

Zorg dat je [Docker Desktop](https://www.docker.com/products/docker-desktop/) geïnstalleerd hebt en browser hebt die https localhost support.

### 1. Create Docker Container

- `docker compose -f docker-compose.yml down -v  --remove-orphans`
- `docker compose -f docker-compose.yml up -d`

### 2. Setup

CosmosDB kunnen we bezoeken op de URL => https://localhost:8081/\_explorer/index.html
Maar om dat te kunnen doen moeten we een SLL connectie hebben. (Omdat het niet mogelijk is om het via http te doen)
Je kan dit bereiken met het volgende commando:

```bash
curl -k https://localhost:8081/_explorer/emulator.pem > emulator.pem && keytool -importcert -file emulator.pem -keystore "%JAVA_HOME%\lib\security\cacerts" -alias cosmos-emulator -storepass changeit -noprompt
```

### 3. Database

Als je de backend opstart en je navigeerd naar die pagina waar de CosmosDB interface op draait. (localhost:8081)
Dan moeten we de container aanmaken.
De database hangt af van de naam die je geeft aan de application-local.properties file. Default gaat dat `finance-tracker` zijn.

Dus, new container =>
Database id (Naam datababse)
Container id (Naam table)
Partition key, dit gaat altijd `/id` zijn

![alt text](analyse/cosmos-container.png)

Alle tables die moeten aangemaakt worden zijn:

- users
- wallets
- transactions
- wallet_invites

Let ook op als `Quickstart Primary Key` van CosmosDB veranderd met diegene die default in de applications-local zit. Vergeet dan ook zeker niet die aan te passen.

![alt text](analyse/cosmos-prim-key.png)

### 4. Start

Als alles van de database in orde is, kan je de applicatie starten 'mvn spring-boot:run' of een andere IntelIJ manier.

Als http://localhost:8080/status een status message toont (en er geen errors gebeuren) dan is alles in orde.

## Frontend

### 1. Start

Frontend is pak makkelijker, installeer de node_modules. Er is niet direct een .env nodig we hebben een default fallback voor development.

Dus:

- 'npm ci'
- 'npm run dev'

Dan zou alles moeten in orde zijn en dan kan je naar : http://localhost:3000 gaan.

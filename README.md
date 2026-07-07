# Linkdin-Clone (Microservices)

> Comprehensive README for the Linkdin-Clone project — microservices-based social platform used for learning and demo purposes.

---

## Table of contents

- Project overview
- Architecture and components
- Services & ports
- Tech stack
- Repository layout
- Prerequisites
- Local development (Docker Compose)
- Building and running services (Maven + Docker)
- Database and data initialization
- Kubernetes deployment
- Environment variables
- Testing
- Troubleshooting & common fixes
- Contributing
- License & contacts

---

## Project overview

This repository contains a microservices reference implementation named `linkdin-clone`. It demonstrates a distributed architecture with the following concerns:

- Domain microservices (user, post, connections, notification, uploader)
- API gateway and service discovery
- Datastores: PostgreSQL (relational), Neo4j (graph)
- Asynchronous messaging: Kafka + Zookeeper
- Containerization (Docker) and local orchestration (Docker Compose)
- Kubernetes manifests for cluster deployments (statefulsets/services)
- Common shared library published locally to service builds (`common` module)

The project is intended for learning, experimenting with microservices patterns, and as a starting point for productionization.

---

## Architecture

ASCII overview:

api-gateway (HTTP) --> discovery-server (Eureka-like)
    \-> user-service (Spring Boot, PostgreSQL, Kafka, Neo4j)
    \-> post-service (Spring Boot, PostgreSQL, Kafka, Neo4j)
    \-> connections-service (Spring Boot, Neo4j)
    \-> notification-service (Spring Boot, PostgreSQL, Kafka)
    \-> uploader-service (Spring Boot)

Shared infrastructure:
- postgres (single postgres instance used by multiple services in compose)
- neo4j (graph for connections)
- kafka + zookeeper (event bus)

Kubernetes manifests under `k8s/` provide StatefulSets for DB services and basic Service objects for services. Note: manifests may contain TODO placeholders (image names) which must be updated before applying to a cluster.

---

## Services & default ports (local via docker-compose)

- discovery-server: 8761 (mapped to 8080 in Dockerfile)
- api-gateway: 8084 -> 8080 (gateway internal)
- user-service: 8081 -> 8080
- post-service: 8082 -> 8080
- connections-service: 8083 -> 8080
- notification-service: 8085 -> 8080
- uploader-service: 8086 -> 8080
- postgres: 5432
- neo4j: 7474 (HTTP), 7687 (Bolt)
- kafka: 9092
- kafka-ui: 8888 -> 8080

(Ports shown are configured in `docker-compose.yaml`)

---

## Tech stack

- Java 21 + Spring Boot (microservices)
- Maven build system
- PostgreSQL 16 (image: postgres:16-alpine)
- Neo4j 5.x (graph DB)
- Kafka (Confluent images) + Zookeeper
- Docker & Docker Compose
- Kubernetes manifests (YAML) for stateful workloads
- Maven-built fat jars packaged into minimal JRE containers

---

## Repository layout (high level)

- /api-gateway
- /discovery-server
- /user-service
- /post-service
- /connections-service
- /notification-service
- /uploader-service
- /common  (shared code used by services)
- /docker  (docker helper files and DB init scripts)
- /k8s     (Kubernetes manifests)
- docker-compose.yaml

---

## Prerequisites

For local development using Docker Compose:
- Docker Engine (20.x+), Docker Compose v2
- Java 21 and Maven (for local builds if you prefer building jars locally)

For Kubernetes deployments:
- A Kubernetes cluster (minikube, kind, or cloud provider)
- kubectl configured to the target cluster

Recommended: use Docker Compose for local development and testing; deploy to Kubernetes for multi-node, HA, or production-like testing.

---

## Local development with Docker Compose

1. Start required infrastructure and services:

   docker compose up --build -d

2. Tail logs for a service (example):

   docker compose logs -f user-service

3. Stop and remove containers (preserves volumes unless `-v` used):

   docker compose down

4. If DB initialization is required, compose mounts `./docker/postgres/init.sql` into postgres init directory. Inspect that SQL to understand default schemas/fixtures.

Notes:
- The compose file uses a single postgres container for multiple logical DBs (see POSTGRES_MULTIPLE_DATABASES environment variable in compose). The services expect database names such as `user_service_db` and `post_service_db`.
- Neo4j and Kafka are included for graph and event-driven features respectively.

---

## Building and running services locally

Each service is a Maven project producing a runnable jar. The project provides Dockerfiles which build the service using a multi-stage Maven build.

To build the jar locally (example for user-service):

  cd user-service
  mvn -DskipTests package
  java -jar target/*.jar

To build the Docker image (from repo root):

  docker build -t linkdin-clone-user-service:local ./user-service

Or rely on Docker Compose which builds images from service contexts automatically.

---

## Database initialization and schema

- The Docker Compose mounts `docker/postgres/init.sql` to `/docker-entrypoint-initdb.d/init.sql` in the postgres container to run on first init. Inspect that file to see table creation, users, and seed data.
- In Kubernetes manifests, each PostgreSQL instance is provisioned as a StatefulSet with a PersistentVolumeClaim template. Adjust `storageClassName` to match your cluster's storage class.
- Neo4j in compose uses NEO4J_AUTH=neo4j/linkedin. Kubernetes manifests also set NEO4J_ACCEPT_LICENSE_AGREEMENT=yes for image acceptance.

Recommended DB names:
- user_service_db
- post_service_db
- notification_service_db (if enabled / separated in k8s manifests)

---

## Environment variables (common)

The project uses environment variables for DB credentials, connection strings, and JVM options. Examples:

- POSTGRES_USER=linkedin
- POSTGRES_PASSWORD=linkedin
- POSTGRES_DB=postgres (compose uses multiple DBs via POSTGRES_MULTIPLE_DATABASES)
- PGDATA=/var/lib/postgresql/data/pgdata
- NEO4J_AUTH=neo4j/linkedin
- KAFKA related settings (broker, zookeeper connect) — set in compose or cluster environment

For each microservice (Spring Boot) typical envs or application properties to set:
- SPRING_DATASOURCE_URL
- SPRING_DATASOURCE_USERNAME
- SPRING_DATASOURCE_PASSWORD
- SPRING_PROFILES_ACTIVE
- EUREKA_SERVER (discovery)
- KAFKA_BOOTSTRAP_SERVERS

Create a `.env` or override environment variables via your orchestration tool for production secrets (do NOT commit secrets to the repo).

---

## Kubernetes deployment notes

The `k8s/` folder contains base manifests for several components:
- StatefulSets + Services for DBs (postgres, neo4j)
- Basic Service/Deployment manifests for services (some manifests may be placeholders)

Important notes before applying to any cluster:
- Update image fields for microservices (the `post-service` manifest contains `<<IMAGE_NAME>>` placeholder) to point to a built image in a registry (e.g., `ghcr.io/your-org/post-service:tag`).
- The StatefulSet manifests assume `clusterIP: None` for headless services used by StatefulSets.
- Ensure `storageClassName` values exist in the target cluster, or remove to use default storage class.
- Apply manifests in a safe order: infrastructure (postgres/neo4j/kafka) -> discovery -> services -> gateway

Apply example:

  kubectl apply -f k8s/user-db.yaml
  kubectl apply -f k8s/post-db.yaml
  kubectl apply -f k8s/notification-db.yaml
  kubectl apply -f k8s/connections-db.yaml
  kubectl apply -f k8s/user-service.yaml

Troubleshooting common k8s issues:
- "unknown field spec.ClusterIP" or "strict decoding error" — YAML field names are case-sensitive. Example: `clusterIP` must be lower-case. Ensure `volumeMounts` are siblings of `ports`, not nested under a port entry, and `volumeClaimTemplates` are under the StatefulSet `spec`, not inside `template.spec`.
- If pods fail with image pull errors, ensure images are accessible and credentials are configured for private registries.

---

## Healthchecks and readiness

Services include Docker healthchecks for infrastructure components (postgres, neo4j, kafka). Each microservice should expose Actuator or a health endpoint for Kubernetes readiness and liveness probes — add probe sections in deployment manifests as needed.

---

## Testing

- Unit tests: run `mvn test` inside each service module.
- Integration tests: recommend running with Testcontainers or spinning dependencies using `docker compose up` and running integration suites that depend on real DB/Kafka.

---

## Troubleshooting & common fixes

- Wrong image name `postgre:16-alpine` vs `postgres:16-alpine` — correct to `postgres:16-alpine`.
- YAML casing: `ClusterIP` incorrectly capitalized — use `clusterIP`.
- Misplaced YAML nodes: `volumeMounts` must be sibling of `ports`; `volumeClaimTemplates` must be at StatefulSet `spec` level.
- If you see StatefulSet strict decoding errors, inspect the YAML for misplaced keys using `kubectl apply --dry-run=client -f <file> -o yaml`.

---

## Contributing

Contributions are welcome. Follow these steps:

1. Fork the repository
2. Create a feature branch (git checkout -b feature/your-feature)
3. Run `mvn -DskipTests package` and ensure all services build
4. Add tests where applicable
5. Open a pull request with a clear description

Coding conventions:
- Java code style consistent with Spring Boot defaults
- Keep shared logic in `/common` and publish it as a local artifact for service builds

---

## License

This repository does not include an explicit license file. Add an appropriate license (e.g., Apache-2.0) to clarify usage and contribution terms.

---

## Contact & Maintainers

For questions about this repo, open an issue. Maintain clear PR descriptions and include runtime logs when reporting deployment issues.

---

Appendix: quick commands

- Build all services locally (example):
  mvn -T 1C -DskipTests package

- Docker Compose up:
  docker compose up --build -d

- Apply k8s manifests:
  kubectl apply -f k8s/



(End of README)

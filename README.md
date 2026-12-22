# CloudPilot

Kubernetes Deployment, CI/CD and Automated Canary Rollback Platform.

CloudPilot is a cloud-native software delivery platform demonstrating automated testing, containerization, Kubernetes deployment, GitOps, progressive delivery, monitoring and metric-based automated rollback.

## Technology Stack

- Java 21
- Spring Boot 3.5.7
- Maven
- Docker
- Kubernetes (kind)
- GitHub Actions
- GitHub Container Registry
- Helm
- Argo CD
- Argo Rollouts
- Prometheus
- Grafana
- Trivy

## Implemented Features

- REST API with application version identification
- Configurable failure simulation
- Configurable request latency
- Health, liveness and readiness endpoints
- Prometheus metrics endpoint
- Custom application version metric
- Six automated application tests
- Kubernetes deployment using Helm
- GitOps deployment using Argo CD
- Automated synchronization, pruning and verified self-healing
- Prometheus monitoring with Kubernetes pod discovery
- Grafana dashboard with automatic ConfigMap provisioning
- Request rate, HTTP 5xx error rate and P95 latency panels
- Application version and Prometheus target health monitoring

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/hello` | Returns greeting and application version |
| GET | `/api/version` | Returns running application version |
| GET | `/actuator/health` | Application health |
| GET | `/actuator/health/liveness` | Liveness probe |
| GET | `/actuator/health/readiness` | Readiness probe |
| GET | `/actuator/prometheus` | Prometheus metrics |

## Configuration

| Environment Variable | Default | Description |
|---|---|---|
| `APP_VERSION` | `v1` | Application version |
| `ERROR_RATE` | `0` | Percentage of simulated HTTP 500 responses |
| `DELAY_MS` | `0` | Artificial request delay in milliseconds |

## Run Locally

```bash
cd app
mvn clean test
mvn spring-boot:run
```

## Verification

- Six automated tests passing.
- Healthy application returns HTTP 200.
- Health, liveness and readiness endpoints return UP.
- Prometheus exposes application and HTTP request metrics.
- Failure simulation produces HTTP 500 responses when configured.

## Observability

Prometheus scrapes CloudPilot application metrics from individual
Kubernetes pods. Grafana visualizes request rate, HTTP 5xx errors,
P95 response latency, application version and target health.

The dashboard is automatically provisioned using Kubernetes ConfigMaps.

See [Observability Documentation](docs/observability.md).

## Planned Features

- Canary deployments with Argo Rollouts
- Metrics-based automated rollback
- Trivy container security scanning

## License

To be decided.

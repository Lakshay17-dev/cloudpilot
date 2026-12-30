# CloudPilot

**Kubernetes Deployment, CI/CD and Automated Canary Rollback Platform**

CloudPilot demonstrates the journey from a Git push to a monitored Kubernetes release. It combines automated testing, Docker image publishing, GitOps deployment, progressive delivery and Prometheus-based release analysis.

## Project Highlights

- Spring Boot application with configurable failure and latency simulation.
- GitHub Actions CI/CD with Docker image publishing to GHCR.
- Kubernetes deployment using kind and Helm.
- GitOps management through Argo CD.
- Canary deployments using Argo Rollouts and Traefik traffic routing.
- Prometheus metrics and Grafana dashboards.
- Metric-based canary analysis and automatic abort of unhealthy releases.

## Architecture

```mermaid
flowchart TD
    A[Developer] --> B[GitHub Repository]
    B --> C[GitHub Actions]
    C --> D[Build and Tests]
    D --> E[GHCR Docker Image]
    B --> F[Argo CD]
    F --> G[Helm Chart]
    G --> H[Argo Rollouts]
    E --> H
    H --> I[Traefik Traffic Routing]
    I --> J[Stable Pods]
    I --> K[Canary Pods]
    J --> L[Prometheus]
    K --> L
    L --> M[Canary Analysis]
    L --> N[Grafana Dashboard]
    M --> H
```
## Release Workflow

1. A change is pushed to a feature branch or submitted through a pull request.
2. GitHub Actions runs the Maven test and build workflow.
3. After changes are merged into main, the workflow builds and publishes the Docker image to GitHub Container Registry (GHCR).
4. Argo CD monitors the configured Git repository and deploys the Helm chart through manual synchronization.
5. Argo Rollouts manages the canary release and gradually shifts traffic through Traefik.

## Canary Analysis and Rollback

CloudPilot evaluates canary health using Prometheus metrics:

- HTTP 5xx error ratio must remain at or below 5%.
- The canary must receive at least 10 requests for meaningful analysis.
- Analysis runs at configured intervals during the rollout.

If the canary fails its analysis, Argo Rollouts aborts the rollout and keeps the stable version serving traffic. This behavior was verified by testing a deliberately failing release.

## Monitoring

Prometheus collects application metrics, while Grafana presents a dashboard containing:

- Request rate
- HTTP 5xx error rate
- P95 response latency
- Application version
- Prometheus target health
## Documentation

- [Installation Guide](docs/installation.md)

- [GitOps and Argo CD](docs/gitops-argocd.md)
- [Observability with Prometheus and Grafana](docs/observability.md)
- [Troubleshooting Guide](docs/troubleshooting.md)

## Technology Stack

- **Language:** Java 21
- **Framework:** Spring Boot 3.5.7
- **Build:** Maven
- **Containerization:** Docker
- **Container Registry:** GitHub Container Registry (GHCR)
- **Orchestration:** Kubernetes with kind
- **Packaging:** Helm
- **GitOps:** Argo CD
- **Progressive Delivery:** Argo Rollouts
- **Traffic Management:** Traefik
- **Metrics:** Prometheus
- **Dashboards:** Grafana
- **CI/CD:** GitHub Actions
## Prerequisites

Install the following tools before setting up CloudPilot:

- Git
- Java 21
- Maven 3.9+
- Docker Desktop with Kubernetes-compatible container support
- kubectl
- kind
- Helm
- GitHub CLI (gh)

You also need a GitHub account and permission to access the CloudPilot repository and its GHCR image.

## Getting Started

### Clone the Repository

```bash
git clone https://github.com/Lakshay17-dev/cloudpilot.git
cd cloudpilot
```

### Build and Test the Application

Run Maven verification from the repository root:

```bash
mvn -B -f app/pom.xml clean verify
```

The build runs the application tests and packages the Spring Boot application.

### Deployment Overview

CloudPilot uses a local kind Kubernetes cluster for its deployment environment. The application is packaged with Helm and managed through Argo CD. Argo Rollouts coordinates canary releases, while Traefik handles weighted traffic routing.

The Helm chart creates the Rollout, stable and canary Services, TraefikService, IngressRoute, and Prometheus-based AnalysisTemplate.

## Screenshots

### Application — Healthy v2

![CloudPilot application](docs/images/application-healthy-v2.png)

### Argo CD — GitOps Deployment

![Argo CD application](docs/images/argocd-healthy.png)

### Argo Rollouts — Successful Canary

![Argo Rollouts](docs/images/argo-rollouts-healthy.png)

### Grafana — Monitoring Dashboard

![CloudPilot Grafana dashboard](docs/images/grafana-cloudpilot-dashboard.png)

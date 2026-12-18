# CloudPilot

Kubernetes Deployment, CI/CD and Automated Canary Rollback Platform.

CloudPilot is a cloud-native software delivery platform demonstrating
automated testing, Docker containerization, Kubernetes deployment,
GitOps, progressive delivery, monitoring and automated rollback.

## Technology Stack

- Java 21
- Spring Boot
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

## Core Capabilities

- Automated application testing
- Docker image building and publishing
- Kubernetes deployment and self-healing
- GitOps-based continuous delivery
- Canary deployments
- Application performance monitoring
- Metric-based automated rollback
- Container security scanning

## Project Status

Application foundation is under development.

## Architecture

Developer → GitHub → GitHub Actions → GHCR
→ Argo CD → Kubernetes → Argo Rollouts
→ Prometheus → Automated promotion or rollback.

## License

To be decided.

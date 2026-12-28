# CloudPilot Observability

## Overview

CloudPilot uses Prometheus and Grafana to monitor application health,
HTTP traffic, request latency and application version.

## Architecture

- CloudPilot exposes metrics through `/actuator/prometheus`.
- Prometheus discovers CloudPilot pods through Kubernetes API discovery.
- Kubernetes RBAC allows Prometheus to list and watch pods.
- Prometheus scrapes each matching CloudPilot pod every 15 seconds.
- Grafana uses Prometheus as its default datasource.
- Grafana dashboards are provisioned through Kubernetes ConfigMaps.

## Metrics

The Grafana dashboard includes:

- Request rate for `/api/hello`.
- HTTP 5xx error rate.
- P95 response latency.
- Application version.
- Prometheus target health.

## Dashboard Provisioning

Dashboard JSON is stored in:

`monitoring/grafana/dashboards/cloudpilot-overview.json`

Provisioning configuration is stored in:

`monitoring/grafana/provisioning/dashboards/dashboard.yml`

The Kubernetes deployment mounts these files through ConfigMaps.
The dashboard is loaded automatically by Grafana.

## Verification

- Prometheus deployment running in the observability namespace.
- Both current CloudPilot pod targets verified UP.
- Grafana deployment verified running.
- Prometheus datasource verified in Grafana Explore.
- Dashboard provisioned successfully with five panels.
- Request rate and P95 latency returned application measurements.
- Application version displayed v2 during the final healthy-release verification.

The HTTP 5xx panel displays no data when no matching failures
have occurred during the selected time range.

## Grafana Credentials Setup

The Grafana Deployment reads its administrator credentials from the `grafana-admin` Secret in the `observability` namespace. The Secret is not stored in Git.

Create it when setting up a fresh cluster:

```bash
kubectl create secret generic grafana-admin \
  --namespace observability \
  --from-literal=admin-user='<ADMIN_USERNAME>' \
  --from-literal=admin-password='<STRONG_LOCAL_PASSWORD>'
```

Replace the placeholders with your own local credentials. Never commit these credentials to Git.

Prometheus currently uses ephemeral storage with a three-day retention period. Its metrics history can be lost when the pod is recreated.

## Fresh Cluster Installation

Create the namespace and Prometheus RBAC resources:

```bash
kubectl create namespace observability
kubectl create namespace cloudpilot
kubectl apply -f monitoring/prometheus/rbac.yaml
```

Create the four ConfigMaps from the version-controlled configuration files:

```bash
kubectl create configmap prometheus-config -n observability --from-file=prometheus.yml=monitoring/prometheus/prometheus.yml
kubectl create configmap grafana-datasource -n observability --from-file=datasource.yml=monitoring/grafana/provisioning/datasource.yml
kubectl create configmap grafana-dashboard-provisioning -n observability --from-file=dashboard.yml=monitoring/grafana/provisioning/dashboards/dashboard.yml
kubectl create configmap grafana-dashboard -n observability --from-file=cloudpilot-overview.json=monitoring/grafana/dashboards/cloudpilot-overview.json
```

Create the Grafana administrator Secret using your own credentials:

```bash
kubectl create secret generic grafana-admin -n observability --from-literal=admin-user='<ADMIN_USERNAME>' --from-literal=admin-password='<STRONG_LOCAL_PASSWORD>'
```

Apply the Prometheus and Grafana deployments:

```bash
kubectl apply -f monitoring/prometheus/deployment.yaml
kubectl apply -f monitoring/grafana/deployment.yaml
kubectl get pods -n observability
```

The commands above assume a fresh namespace. If a resource already exists, inspect it before attempting to recreate it.

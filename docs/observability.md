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
- Application version displayed v1.

The HTTP 5xx panel displays no data when no matching failures
have occurred during the selected time range.

## Local Development Notes

Prometheus uses local ephemeral storage for this demonstration.
Metrics history can be lost when its pod is recreated.

Grafana administrator credentials are supplied through a Kubernetes
Secret named `grafana-admin`; the secret is not stored in Git.

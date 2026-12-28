# CloudPilot Installation Guide

This guide explains how to create a fresh local CloudPilot environment.

## Component Versions

| Component | Version |
|---|---|
| Kubernetes node | 1.37.0 |
| kind | 0.33.0 |
| Argo CD | 3.6.7 |
| Argo Rollouts | 1.10.2 |
| Traefik | 3.8.3 |
| Traefik Helm chart | 43.4.0 |
| Prometheus | 3.5.0 |
| Grafana | 13.3.0 |

## Prerequisites

- Docker Desktop with its engine running.
- Git, Java 21, Maven, kubectl, kind and Helm.
- GitHub access to the CloudPilot repository and GHCR image.
- Ubuntu on WSL for the commands in this guide.

## Create the Kubernetes Cluster

Run from the repository root:

```bash
kind create cluster --name cloudpilot --config infrastructure/kind/cluster.yaml
kubectl cluster-info --context kind-cloudpilot
kubectl get nodes
```

## Install Argo CD

Argo CD is installed in non-HA mode for this local demonstration cluster.

```bash
kubectl create namespace argocd
kubectl apply -n argocd --server-side --force-conflicts -f https://raw.githubusercontent.com/argoproj/argo-cd/v3.6.7/manifests/install.yaml
kubectl wait --for=condition=available deployment --all -n argocd --timeout=300s
kubectl get pods -n argocd
```

## Install Argo Rollouts

Install the controller and its Custom Resource Definitions:

```bash
kubectl create namespace argo-rollouts
kubectl apply -n argo-rollouts -f https://github.com/argoproj/argo-rollouts/releases/download/v1.10.2/install.yaml
kubectl rollout status deployment/argo-rollouts -n argo-rollouts --timeout=180s
```

Install the Linux AMD64 kubectl plugin:

```bash
curl -fL -o /tmp/kubectl-argo-rollouts https://github.com/argoproj/argo-rollouts/releases/download/v1.10.2/kubectl-argo-rollouts-linux-amd64
chmod +x /tmp/kubectl-argo-rollouts
sudo install /tmp/kubectl-argo-rollouts /usr/local/bin/kubectl-argo-rollouts
kubectl argo rollouts version
```

## Install Traefik

Add the official Traefik Helm repository and install the pinned chart version using the repository values file:

```bash
helm repo add traefik https://traefik.github.io/charts
helm repo update
helm install traefik traefik/traefik --version 43.4.0 --namespace traefik --create-namespace --values infrastructure/traefik/values.yaml
kubectl rollout status deployment/traefik -n traefik --timeout=180s
helm list -n traefik
```

## Install Prometheus and Grafana

Create the observability namespace and configure Prometheus RBAC, ConfigMaps, and the Grafana administrator Secret.

Follow the Fresh Cluster Installation section in [Observability Documentation](observability.md).

That procedure installs Prometheus and Grafana using the version-controlled Kubernetes manifests and local credentials.

Verify both deployments:

```bash
kubectl rollout status deployment/prometheus -n observability --timeout=180s
kubectl rollout status deployment/grafana -n observability --timeout=180s
kubectl get pods -n observability
```

## Register the CloudPilot Application

Apply the version-controlled Argo CD Application manifest:

```bash
kubectl apply -f gitops/argocd/cloudpilot-application.yaml
kubectl get application cloudpilot -n argocd
```

## Access Argo CD

Start a local port-forward:

```bash
kubectl port-forward svc/argocd-server -n argocd 8080:443
```

Open https://localhost:8080 in your browser. The initial administrator username is `admin`.

Retrieve the initial password:

```bash
kubectl -n argocd get secret argocd-initial-admin-secret -o jsonpath="{.data.password}" | base64 -d; echo
```

Log in and manually synchronize the `cloudpilot` Application. Automatic synchronization is not enabled.

## Verify the Deployment

```bash
kubectl get application cloudpilot -n argocd
kubectl get rollouts,services -n cloudpilot
kubectl get pods -n cloudpilot
kubectl get analysisruns -n cloudpilot
```

## Access CloudPilot

Start a port-forward to the stable application Service:

```bash
kubectl port-forward -n cloudpilot svc/cloudpilot-stable 8089:80
```

Test the application from another terminal:

```bash
curl -i http://localhost:8089/api/hello
curl -i http://localhost:8089/api/version
curl -i http://localhost:8089/actuator/health
```

## Access Grafana

Start a port-forward:

```bash
kubectl port-forward -n observability svc/grafana 3000:3000
```

Open http://localhost:3000 and log in using the credentials created during monitoring setup.

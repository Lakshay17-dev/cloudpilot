# CloudPilot Troubleshooting Guide

This guide records practical issues encountered while building and validating CloudPilot.

## 1. Kubernetes Node Restart

**Symptom**

After a Kubernetes node restart, some Argo CD pods temporarily showed `0/1`, `Unknown`, or restarted.

**Diagnosis**

Kubernetes events showed that the node had rebooted and pod sandboxes had changed. Argo CD components were temporarily recovering.

**Resolution**

Allow Kubernetes to recreate and restart affected pods. Verify node readiness and Argo CD component health before making configuration changes.

**Verification**

```bash
kubectl get nodes
kubectl get pods -n argocd
kubectl get application cloudpilot -n argocd
```

## 2. Argo CD Application Health

**Symptom**

The application may show `Progressing`, `Degraded`, or a status different from the expected `Healthy`.

**Diagnosis**

Inspect the Application, Rollout, pods, and recent events before changing the deployment.

**Verification**

```bash
kubectl get application cloudpilot -n argocd
kubectl argo rollouts get rollout cloudpilot -n cloudpilot
kubectl get pods -n cloudpilot
kubectl get events -n cloudpilot --sort-by=.lastTimestamp
```

Do not delete historical AnalysisRuns simply because they contain failed results. They can provide evidence of a previous canary failure.

## 3. Canary Analysis Fails

An Argo Rollouts canary analysis can fail and abort a release. CloudPilot evaluates two Prometheus measurements:

- HTTP 5xx error ratio must be at most 5%.
- Minimum request volume must be at least 10 requests.

Insufficient traffic can prevent analysis from passing. A high error ratio can fail the canary.

Verify the result:

```bash
kubectl argo rollouts get rollout cloudpilot -n cloudpilot
kubectl get analysisruns -n cloudpilot
kubectl get pods -n cloudpilot
```

## 4. Stable Application Endpoint

The stable Service is a Kubernetes ClusterIP Service, so it is not directly accessible from the host machine.

Start a port-forward:

```bash
kubectl port-forward -n cloudpilot svc/cloudpilot-stable 8089:80
```

Keep the port-forward terminal running. Test from another terminal:

```bash
curl -i http://localhost:8089/api/hello
curl -i http://localhost:8089/api/version
curl -i http://localhost:8089/actuator/health
```

## 5. Grafana Credentials

Grafana reads its administrator username and password from the `grafana-admin` Kubernetes Secret in the `observability` namespace. The Secret is intentionally excluded from Git.

If the Secret is missing, create it with local credentials:

```bash
kubectl create secret generic grafana-admin \
  --namespace observability \
  --from-literal=admin-user='<ADMIN_USERNAME>' \
  --from-literal=admin-password='<STRONG_LOCAL_PASSWORD>'
```

Replace both placeholders before running the command. Do not commit the credentials to the repository.

Verify the Secret and Grafana pod:

```bash
kubectl get secret grafana-admin -n observability
kubectl get pods -n observability
```

## 6. Prometheus Metrics History

Prometheus uses an ephemeral `emptyDir` volume with a configured retention period of three days. Metrics history can be lost when the Prometheus pod is recreated. This is an intentional limitation of the local demonstration setup.

## General Diagnostic Commands

```bash
kubectl get nodes
kubectl get pods -A
kubectl get events -A --sort-by=.lastTimestamp
kubectl get application cloudpilot -n argocd
kubectl argo rollouts get rollout cloudpilot -n cloudpilot
kubectl get analysisruns -n cloudpilot
```

Inspect logs for the affected component:

```bash
kubectl logs -n cloudpilot <POD_NAME>
kubectl logs -n argocd <POD_NAME>
kubectl logs -n observability <POD_NAME>
```

Replace `<POD_NAME>` with the actual pod name.

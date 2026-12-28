# GitOps Deployment with Argo CD

## Overview

CloudPilot uses Argo CD to deploy and manage its Kubernetes application through GitOps.

## Architecture

GitHub main branch -> Argo CD -> Helm Chart -> Kubernetes -> CloudPilot

## Configuration

- Repository: https://github.com/Lakshay17-dev/cloudpilot.git
- Branch: main
- Helm chart: helm/cloudpilot
- Application manifest: gitops/argocd/cloudpilot-application.yaml
- Desired replicas: 2

## GitOps Features

- Manual synchronization initiated through the Argo CD interface
- Git-based desired-state management
- Ignore rules for fields managed by Argo Rollouts

## Verification Results

- Argo CD installation: successful
- GitHub repository connection: successful
- Helm chart synchronization: successful
- Application status: Synced
- Application health: Healthy
- CloudPilot replicas: 2/2 Running

## Historical Self-Healing Test

Manually scaled the CloudPilot Deployment from two replicas to one.

During the earlier automated-sync configuration, Argo CD detected the difference and restored the Deployment to two replicas.

Observed result:

- Before manual change: 2/2
- After manual scale-down: 1/2
- After Argo CD reconciliation: 2/2
- Final application health: Healthy

## Result

CloudPilot is managed through Argo CD using manual synchronization. The historical self-healing test demonstrated Argo CD reconciliation when automated synchronization was previously enabled.

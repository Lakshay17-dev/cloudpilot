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

- Automated synchronization
- Automated pruning of removed resources
- Self-healing using the desired state stored in Git

## Verification Results

- Argo CD installation: successful
- GitHub repository connection: successful
- Helm chart synchronization: successful
- Application status: Synced
- Application health: Healthy
- CloudPilot replicas: 2/2 Running

## Self-Healing Test

Manually scaled the CloudPilot Deployment from two replicas to one.

Argo CD detected the difference and restored the Deployment to two replicas.

Observed result:

- Before manual change: 2/2
- After manual scale-down: 1/2
- After Argo CD reconciliation: 2/2
- Final application health: Healthy

## Result

CloudPilot is successfully managed through Argo CD. Automated synchronization and self-healing have been verified in the local Kubernetes cluster.

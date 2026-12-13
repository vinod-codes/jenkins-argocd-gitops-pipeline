# ArgoCD setup notes

## Install ArgoCD on the cluster

```bash
kubectl create namespace argocd
kubectl apply -n argocd --server-side --force-conflicts -f https://raw.githubusercontent.com/argoproj/argo-cd/v3.6.6/manifests/install.yaml
kubectl wait --for=condition=available deployment/argocd-server -n argocd --timeout=300s
```

ArgoCD 3.6.6 is the latest stable release as of 10 December 2026 (the
3.6 line is current; 3.5 and 3.4 still receive patches, 3.3 is end of
life). There is no 3.6.5 release: it was tagged but its release build
failed, and 3.6.6 carries its changes. 3.6.6 bundles Helm 4.3.3, the
December security release that refuses external `$ref` values in chart
`values.schema.json` files — this repository's chart has no schema
file, so the change does not affect it. 3.6.4 (2 December 2026) added a
controller fix for resources filtered out by `resource.selectors`;
this repository's Application uses no `resource.selectors`, so that
fix changes nothing for this setup either. Note that 3.6.3
(24 November 2026) is a security release: it fixes seven advisories,
including an unauthenticated request that can crash the API server,
so do not install 3.6.2 or earlier. The next minor, 3.7, is scheduled
for a first release candidate on 15 December 2026 with general
availability on 2 February 2027. Pin the install to a release tag instead of the `stable` branch
so a fresh install is reproducible — check the ArgoCD releases page for
a newer patch before installing, and confirm your Kubernetes version
against the release's tested range (3.6 covers 1.34–1.37).

Get the initial admin password and open the UI:

```bash
kubectl -n argocd get secret argocd-initial-admin-secret \
  -o jsonpath="{.data.password}" | base64 -d; echo
kubectl port-forward svc/argocd-server -n argocd 8080:443
# Open https://localhost:8080 and sign in as admin with the password above.
# Change the password on first login.
```

## Register this application

```bash
kubectl apply -f argocd/application.yaml
```

ArgoCD then watches `helm/app-chart` in this repository and syncs it into
the `gitops-demo` namespace automatically (prune + self-heal enabled).

## Check sync status

```bash
kubectl get application gitops-demo -n argocd
argocd app get gitops-demo
argocd app sync gitops-demo   # manual sync, if automated sync is ever paused
```

## Using the plain manifests instead of Helm

If you prefer plain Kubernetes manifests, change `spec.source.path` in
`argocd/application.yaml` from `helm/app-chart` to `k8s` and re-apply.
Note that the Jenkins pipeline updates the image tag in
`helm/app-chart/values.yaml` only; with the `k8s` path you must update
`k8s/deployment.yaml` yourself (or adjust the Jenkinsfile).

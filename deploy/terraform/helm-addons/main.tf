terraform {
  required_version = ">= 1.6.0"

  required_providers {
    helm = {
      source  = "hashicorp/helm"
      version = "~> 2.13"
    }
  }
}

provider "helm" {
  kubernetes {
    config_path    = "~/.kube/config"
    config_context = "minikube"
  }
}

# 1. Kubernetes 상태 메트릭 수집
resource "helm_release" "kube_state_metrics" {
  name             = "kube-state-metrics"
  repository       = "https://prometheus-community.github.io/helm-charts"
  chart            = "kube-state-metrics"
  version          = "5.25.1"
  namespace        = "observability"
  create_namespace = true
  timeout          = 600

  set {
    name  = "resources.requests.cpu"
    value = "50m"
  }

  set {
    name  = "resources.requests.memory"
    value = "64Mi"
  }
}

# 2. Grafana 대시보드 설치
resource "helm_release" "grafana" {
  name             = "grafana"
  repository       = "https://grafana.github.io/helm-charts"
  chart            = "grafana"
  version          = "8.4.5"
  namespace        = "observability"
  create_namespace = true
  timeout          = 600

  set_sensitive {
    name  = "adminPassword"
    value = "grafana1234"
  }

  set {
    name  = "resources.requests.cpu"
    value = "100m"
  }

  set {
    name  = "resources.requests.memory"
    value = "128Mi"
  }

  set {
    name  = "persistence.enabled"
    value = "false"
  }
}

output "grafana_port_forward_cmd" {
  description = "Grafana 웹 대시보드 포트포워딩 명령어"
  value       = "kubectl port-forward svc/grafana 3000:80 -n observability"
}
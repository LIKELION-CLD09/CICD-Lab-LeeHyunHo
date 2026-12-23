resource "kubernetes_namespace" "this" {
  metadata { name = var.namespace }
}

resource "kubernetes_config_map" "this" {
  metadata {
    name      = "${var.app_name}-config"
    namespace = kubernetes_namespace.this.metadata[0].name
  }

  data = {
    APP_VERSION = var.app_version
    APP_ENV     = var.namespace
    TZ          = "Asia/Seoul"
    DB_URL      = "jdbc:mysql://mysql.deploy-lab.svc.cluster.local:3306/lionreserve?serverTimezone=Asia/Seoul&characterEncoding=UTF-8"
  }
}

resource "kubernetes_deployment" "this" {
  metadata {
    name      = var.app_name
    namespace = kubernetes_namespace.this.metadata[0].name
    labels    = { app = var.app_name, managed_by = "terraform-module" }
  }

  spec {
    replicas = var.replicas

    selector { match_labels = { app = var.app_name } }

    template {
      metadata { labels = { app = var.app_name } }

      spec {
        container {
          name              = var.app_name
          image             = var.image
          image_pull_policy = "IfNotPresent"

          port { container_port = 8080 }

          env_from {
            config_map_ref {
              name = kubernetes_config_map.this.metadata[0].name
            }
          }

          dynamic "env" {
            for_each = toset([
              "DB_USERNAME",
              "DB_PASSWORD",
              "SEED_ADMIN_PASSWORD",
              "SEED_USER_PASSWORD"
            ])

            content {
              name = env.value

              value_from {
                secret_key_ref {
                  name = "app-secret"
                  key  = env.value
                }
              }
            }
          }

          startup_probe {
            http_get {
              path = "/actuator/health"
              port = 8080
            }
            period_seconds    = 5
            failure_threshold = 30
          }

          readiness_probe {
            http_get {
              path = "/actuator/health"
              port = 8080
            }
            initial_delay_seconds = 10
            period_seconds        = 5
          }

          liveness_probe {
            http_get {
              path = "/actuator/health"
              port = 8080
            }
            initial_delay_seconds = 20
            period_seconds        = 10
          }
        }
      }
    }
  }
}

resource "kubernetes_service" "this" {
  metadata {
    name      = "${var.app_name}-svc"
    namespace = kubernetes_namespace.this.metadata[0].name
  }

  spec {
    type     = "ClusterIP"
    selector = { app = var.app_name }

    port {
      port        = 80
      target_port = 8080
    }
  }
}

resource "kubernetes_ingress_v1" "this" {
  metadata {
    name      = "${var.app_name}-ingress"
    namespace = kubernetes_namespace.this.metadata[0].name
  }

  spec {
    ingress_class_name = "nginx"

    rule {
      host = var.ingress_host

      http {
        path {
          path      = "/"
          path_type = "Prefix"

          backend {
            service {
              name = kubernetes_service.this.metadata[0].name
              port { number = 80 }
            }
          }
        }
      }
    }
  }
}
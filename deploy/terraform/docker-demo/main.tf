terraform {
  required_version = ">= 1.5.0"

  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 3.0.2"
    }
  }
}

provider "docker" {
  host = "npipe:////./pipe/docker_engine"
}

# 1. 전용 Docker 네트워크 생성
resource "docker_network" "lab_net" {
  name = "tf-docker-demo-net"
}

# 2. Nginx 이미지 다운로드
resource "docker_image" "nginx" {
  name         = "nginx:1.27-alpine"
  keep_locally = true
}

# 3. Nginx 컨테이너 실행
resource "docker_container" "web" {
  name  = "tf-nginx-demo"
  image = docker_image.nginx.image_id

  ports {
    internal = 80
    external = var.external_port
  }

  networks_advanced {
    name = docker_network.lab_net.name
  }
}
output "container_id" {
  description = "생성된 Nginx 컨테이너 ID"
  value       = docker_container.web.id
}

output "service_url" {
  description = "브라우저 접속 주소"
  value       = "http://localhost:${var.external_port}"
}
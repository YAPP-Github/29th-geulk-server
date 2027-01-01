output "files_bucket_name" {
  value = module.storage.bucket_name
}

output "db_url" {
  value = "jdbc:postgresql://${module.database.address}:5432/${module.database.name}"
}

output "server_ip" {
  description = "서버의 고정 공인 IP. 가비아 DNS에 등록할 값이다"
  value       = module.server.public_ip
}

# Session Manager는 IP가 아니라 서버 ID로 접속할 곳을 찾는다. 서버를 새로 만들면 바뀐다.
output "server_id" {
  value = module.server.instance_id
}

output "log_group_name" {
  value = module.monitoring.log_group_name
}

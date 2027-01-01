output "address" {
  description = "DB 서버의 도메인 이름. VPC 안에서만 접속할 수 있다"
  value       = aws_db_instance.main.address
}

output "name" {
  value = aws_db_instance.main.db_name
}

output "id" {
  value = aws_db_instance.main.identifier
}

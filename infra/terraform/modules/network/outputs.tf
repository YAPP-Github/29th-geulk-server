output "vpc_id" {
  value = aws_vpc.main.id
}

output "public_subnet_id" {
  value = aws_subnet.public.id
}

output "private_subnet_ids" {
  value = [aws_subnet.private_a.id, aws_subnet.private_c.id]
}

output "server_security_group_id" {
  value = aws_security_group.server.id
}

output "database_security_group_id" {
  value = aws_security_group.database.id
}

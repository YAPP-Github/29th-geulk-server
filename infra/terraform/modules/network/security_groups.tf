resource "aws_security_group" "server" {
  name        = "${var.name_prefix}-server"
  description = "API server"
  vpc_id      = aws_vpc.main.id

  tags = { Name = "${var.name_prefix}-server-sg" }
}

resource "aws_vpc_security_group_ingress_rule" "server_https" {
  security_group_id = aws_security_group.server.id
  description       = "HTTPS"
  cidr_ipv4         = "0.0.0.0/0"
  ip_protocol       = "tcp"
  from_port         = 443
  to_port           = 443
}

resource "aws_vpc_security_group_ingress_rule" "server_http" {
  security_group_id = aws_security_group.server.id
  description       = "HTTP redirect and certificate issue"
  cidr_ipv4         = "0.0.0.0/0"
  ip_protocol       = "tcp"
  from_port         = 80
  to_port           = 80
}

resource "aws_vpc_security_group_ingress_rule" "server_ssh" {
  for_each = var.ssh_allowed_cidrs

  security_group_id = aws_security_group.server.id
  description       = "SSH ${each.key}"
  cidr_ipv4         = each.value
  ip_protocol       = "tcp"
  from_port         = 22
  to_port           = 22
}

resource "aws_vpc_security_group_egress_rule" "server_all" {
  security_group_id = aws_security_group.server.id
  description       = "All outbound"
  cidr_ipv4         = "0.0.0.0/0"
  ip_protocol       = "-1"
}

resource "aws_security_group" "database" {
  name        = "${var.name_prefix}-database"
  description = "PostgreSQL"
  vpc_id      = aws_vpc.main.id

  tags = { Name = "${var.name_prefix}-database-sg" }
}

resource "aws_vpc_security_group_ingress_rule" "database_from_server" {
  security_group_id = aws_security_group.database.id
  description       = "PostgreSQL from API server"

  referenced_security_group_id = aws_security_group.server.id

  ip_protocol = "tcp"
  from_port   = 5432
  to_port     = 5432
}

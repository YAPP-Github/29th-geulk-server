resource "aws_db_subnet_group" "main" {
  name       = "${var.name_prefix}-db"
  subnet_ids = var.subnet_ids
}

resource "aws_db_instance" "main" {
  identifier = "${var.name_prefix}-db"

  engine = "postgres"

  engine_version             = "17"
  auto_minor_version_upgrade = true

  instance_class = var.instance_class

  storage_type      = "gp3"
  allocated_storage = 20

  storage_encrypted = true

  db_name  = "geulk"
  username = "geulk"

  password_wo         = var.password
  password_wo_version = var.password_version

  db_subnet_group_name   = aws_db_subnet_group.main.name
  vpc_security_group_ids = [var.security_group_id]

  publicly_accessible = false

  multi_az = false

  backup_retention_period = 0

  backup_window      = "18:00-19:00"         # 한국 시간 매일 03:00-04:00
  maintenance_window = "sun:19:00-sun:20:00" # 한국 시간 월요일 04:00-05:00. 업데이트로 잠깐 끊길 수 있다

  deletion_protection = false

  skip_final_snapshot       = true
  final_snapshot_identifier = "${var.name_prefix}-db-final"
}

module "network" {
  source = "../../modules/network"

  name_prefix = "geulk-dev"
  vpc_cidr    = "10.0.0.0/16"
}

module "storage" {
  source      = "../../modules/storage"
  bucket_name = "geulk-dev-files"
}

module "server" {
  source           = "../../modules/server"
  name_prefix      = "geulk-dev"
  files_bucket_arn = module.storage.bucket_arn

  instance_type     = "t4g.micro"
  subnet_id         = module.network.public_subnet_id
  security_group_id = module.network.server_security_group_id
  ssh_public_key    = var.ssh_public_key
}

module "database" {
  source = "../../modules/database"

  name_prefix       = "geulk-dev"
  instance_class    = "db.t4g.micro"
  subnet_ids        = module.network.private_subnet_ids
  security_group_id = module.network.database_security_group_id

  password = var.db_password

  password_version = 1
}

module "monitoring" {
  source = "../../modules/monitoring"

  name_prefix        = "geulk-dev"
  alert_email        = var.alert_email
  monthly_budget_usd = 50
  instance_id        = module.server.instance_id
  database_id        = module.database.id
}

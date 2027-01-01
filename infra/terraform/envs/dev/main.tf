module "network" {
  source = "../../modules/network"

  name_prefix       = "geulk-dev"
  vpc_cidr          = "10.0.0.0/16"
  ssh_allowed_cidrs = var.ssh_allowed_cidrs
}

module "storage" {
  source      = "../../modules/storage"
  bucket_name = "geulk-dev-files"
}

module "server" {
  source           = "../../modules/server"
  name_prefix      = "geulk-dev"
  files_bucket_arn = module.storage.bucket_arn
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

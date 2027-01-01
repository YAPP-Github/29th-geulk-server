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

  # [읽는 순서 2/6] 3단계에서는 권한만 만들었다. 이제 서버 자체에 필요한 값을 더 넘긴다.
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

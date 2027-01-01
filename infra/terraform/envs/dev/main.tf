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

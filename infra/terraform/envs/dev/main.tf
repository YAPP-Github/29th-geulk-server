module "network" {
  source = "../../modules/network"

  name_prefix       = "geulk-dev"
  vpc_cidr          = "10.0.0.0/16"
  ssh_allowed_cidrs = var.ssh_allowed_cidrs
}

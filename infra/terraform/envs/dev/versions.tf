terraform {
  required_version = "~> 1.15"

  required_providers {
    aws = {
      source  = "hashicorp/aws"
      version = "~> 6.75"
    }
  }

  backend "s3" {
    bucket = "geulk-server-tfstate"
    key    = "dev/terraform.tfstate"
    region = "ap-northeast-2"

    use_lockfile = true
  }
}

provider "aws" {
  region = "ap-northeast-2"

  default_tags {
    tags = {
      Project     = "geulk"
      Environment = "dev"
      ManagedBy   = "terraform"
    }
  }
}

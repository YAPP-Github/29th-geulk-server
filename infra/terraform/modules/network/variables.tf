variable "name_prefix" {
  description = "리소스 이름 앞에 붙일 말. 예: geulk-dev"
  type        = string
}

variable "vpc_cidr" {
  description = "VPC 전체가 쓸 사설 IP 범위"
  type        = string
}

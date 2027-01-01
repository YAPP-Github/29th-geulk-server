variable "name_prefix" {
  description = "리소스 이름 앞에 붙일 말. 예: geulk-dev"
  type        = string
}

variable "vpc_cidr" {
  description = "VPC 전체가 쓸 사설 IP 범위"
  type        = string
}

variable "ssh_allowed_cidrs" {
  description = "SSH를 허용할 IP 목록"
  type        = map(string)

  validation {
    condition = alltrue([
      for cidr in values(var.ssh_allowed_cidrs) : try(cidrhost(cidr, 0) != "" && tonumber(split("/", cidr)[1]) >= 24, false)
    ])
    error_message = "SSH 허용 IP는 203.0.113.10/32 같은 형식이어야 하고 /24보다 넓을 수 없습니다."
  }
}

variable "name_prefix" {
  description = "리소스 이름 앞에 붙일 말. 예: geulk-dev"
  type        = string
}

variable "files_bucket_arn" {
  description = "서버가 읽고 쓸 파일 버킷의 ARN"
  type        = string
}

variable "instance_type" {
  description = "서버 크기. 예: t4g.micro"
  type        = string
}

variable "subnet_id" {
  description = "서버를 둘 퍼블릭 서브넷"
  type        = string
}

variable "security_group_id" {
  description = "서버에 붙일 보안 그룹"
  type        = string
}

variable "ssh_public_key" {
  description = "서버에 등록할 SSH 공개 키"
  type        = string
}

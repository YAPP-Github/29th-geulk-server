variable "name_prefix" {
  description = "리소스 이름 앞에 붙일 말. 예: geulk-dev"
  type        = string
}

variable "instance_class" {
  description = "DB 서버 크기. 예: db.t4g.micro"
  type        = string
}

variable "subnet_ids" {
  description = "DB를 둘 서브넷. 서로 다른 가용 영역에 2개 이상"
  type        = list(string)
}

variable "security_group_id" {
  description = "DB에 붙일 보안 그룹"
  type        = string
}

variable "password" {
  description = "관리자 비밀번호"
  type        = string
  sensitive   = true
  ephemeral   = true
}

variable "password_version" {
  description = "비밀번호를 바꿀 때마다 1씩 올리는 번호"
  type        = number
}

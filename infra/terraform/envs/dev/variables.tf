variable "ssh_allowed_cidrs" {
  description = "서버에 SSH로 접속할 수 있는 IP 목록. { 이름 = \"IP/32\" }"
  type        = map(string)
}

variable "db_password" {
  description = "RDS 관리자 비밀번호"
  type        = string

  sensitive = true

  ephemeral = true

  validation {
    condition     = can(regex("^[A-Za-z0-9]{20,}$", var.db_password))
    error_message = "DB 비밀번호는 영문과 숫자로 20자 이상이어야 합니다. 만들기: openssl rand -hex 24"
  }
}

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

variable "ssh_public_key" {
  description = "서버에 등록할 내 SSH 공개 키 (.pub 파일의 내용)"
  type        = string

  validation {
    condition     = startswith(var.ssh_public_key, "ssh-")
    error_message = "ssh-로 시작하는 공개 키를 넣어야 합니다. 확인: cat ~/.ssh/id_ed25519.pub"
  }
}

variable "alert_email" {
  description = "알람과 예산 알림을 받을 이메일"
  type        = string
}

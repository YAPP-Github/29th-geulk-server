variable "name_prefix" {
  description = "리소스 이름 앞에 붙일 말. 예: geulk-dev"
  type        = string
}

variable "alert_email" {
  description = "알람과 예산 알림을 받을 이메일"
  type        = string
}

variable "monthly_budget_usd" {
  description = "한 달 예산(달러)"
  type        = number
}

variable "instance_id" {
  description = "지켜볼 EC2 서버 ID"
  type        = string
}

variable "database_id" {
  description = "지켜볼 RDS 이름"
  type        = string
}

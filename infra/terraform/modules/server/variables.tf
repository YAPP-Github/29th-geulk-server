variable "name_prefix" {
  description = "리소스 이름 앞에 붙일 말. 예: geulk-dev"
  type        = string
}

variable "files_bucket_arn" {
  description = "서버가 읽고 쓸 파일 버킷의 ARN"
  type        = string
}

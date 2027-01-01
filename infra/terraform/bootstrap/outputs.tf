output "state_bucket" {
  description = "Terraform 상태 파일을 보관하는 S3 버킷 이름. 2단계의 backend 설정에 적는다"
  value       = aws_s3_bucket.tfstate.bucket
}

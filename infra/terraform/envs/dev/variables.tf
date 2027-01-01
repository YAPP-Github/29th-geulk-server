variable "ssh_allowed_cidrs" {
  description = "서버에 SSH로 접속할 수 있는 IP 목록. { 이름 = \"IP/32\" }"
  type        = map(string)
}

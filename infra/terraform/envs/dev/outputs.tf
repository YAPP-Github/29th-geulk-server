output "files_bucket_name" {
  value = module.storage.bucket_name
}

output "db_url" {
  value = "jdbc:postgresql://${module.database.address}:5432/${module.database.name}"
}

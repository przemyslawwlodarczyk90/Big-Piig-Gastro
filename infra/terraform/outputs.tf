output "public_ip" {
  description = "Adres IP do rekordu A domeny"
  value       = aws_eip.app.public_ip
}

output "instance_id" {
  description = "Wartosc zmiennej repozytorium EC2_INSTANCE_ID"
  value       = aws_instance.app.id
}

output "deploy_role_arn" {
  description = "Wartosc zmiennej repozytorium AWS_DEPLOY_ROLE_ARN"
  value       = aws_iam_role.deploy.arn
}

output "backup_bucket" {
  description = "Bucket z kopiami bazy"
  value       = aws_s3_bucket.backups.bucket
}

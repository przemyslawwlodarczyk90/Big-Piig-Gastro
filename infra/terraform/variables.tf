variable "project" {
  description = "Prefiks nazw zasobow i sciezek SSM"
  type        = string
  default     = "big-piig"
}

variable "region" {
  description = "Region AWS"
  type        = string
  default     = "eu-central-1"
}

variable "instance_type" {
  description = "Typ serwera (architektura ARM)"
  type        = string
  default     = "t4g.small"
}

variable "disk_size_gb" {
  description = "Rozmiar dysku gp3"
  type        = number
  default     = 20
}

variable "backup_retention_days" {
  description = "Ile dni przechowywac kopie bazy"
  type        = number
  default     = 14
}

variable "repo_url" {
  description = "Publiczny adres repozytorium klonowanego na serwerze"
  type        = string
  default     = "https://github.com/przemyslawwlodarczyk90/Big-Piig-Gastro.git"
}

variable "github_repo" {
  description = "Repozytorium uprawnione do wdrozen (wlasciciel/nazwa)"
  type        = string
  default     = "przemyslawwlodarczyk90/Big-Piig-Gastro"
}

variable "monthly_budget_usd" {
  description = "Miesieczny budzet dla alertu kosztowego"
  type        = number
  default     = 25
}

variable "budget_alert_email" {
  description = "Adres e-mail dla alertu kosztowego"
  type        = string
}

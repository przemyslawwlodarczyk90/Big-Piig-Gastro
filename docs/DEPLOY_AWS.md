# Wdrożenie na AWS

Jeden serwer EC2 `t4g.small` z Docker Compose: Caddy (HTTPS), aplikacja i PostgreSQL.
Obraz buduje GitHub Actions, a wdrożenie odbywa się przez SSM, bez otwartego portu 22.

```text
Internet -> :443 Caddy -> app:8080 Spring Boot -> db:5432 PostgreSQL
                                                     |
                                       codzienny pg_dump -> S3
```

Ceny orientacyjne: ok. 15–20 USD miesięcznie (serwer, adres IPv4, dysk). Sprawdź je w
[AWS Pricing Calculator](https://calculator.aws/).

## Kolejność kroków

1. Wypchnij kod na `main`. CI zbuduje obraz w GHCR.
2. W ustawieniach pakietu na GitHubie ustaw widoczność obrazu na **Public**, żeby serwer mógł
   go pobrać bez logowania.
3. Utwórz parametry w SSM Parameter Store. Sekrety nie trafiają do kodu ani do stanu Terraforma:

   ```shell
   aws ssm put-parameter --type String --name /big-piig/domain --value sklep.example.com
   aws ssm put-parameter --type SecureString --name /big-piig/db-password --value "$(openssl rand -hex 24)"
   aws ssm put-parameter --type SecureString --name /big-piig/jwt-secret --value "$(openssl rand -base64 32)"
   aws ssm put-parameter --type SecureString --name /big-piig/demo-admin-password --value "$(openssl rand -hex 16)"
   aws ssm put-parameter --type SecureString --name /big-piig/openai-api-key --value "..."
   aws ssm put-parameter --type SecureString --name /big-piig/weather-api-key --value "..."
   ```

   Klucze integracji są opcjonalne, ale parametry muszą istnieć. Bez prawdziwego klucza wpisz
   wartość `disabled`: asystent i pogoda pokażą wtedy komunikat o błędzie.
4. Załóż infrastrukturę:

   ```shell
   cd infra/terraform
   terraform init
   terraform apply -var budget_alert_email=ty@example.com
   ```

5. Ustaw rekord A domeny na `public_ip` z wyniku Terraforma. Caddy pobierze certyfikat
   automatycznie, gdy domena zacznie wskazywać serwer.
6. Ustaw zmienne repozytorium na GitHubie: `AWS_REGION`, `AWS_DEPLOY_ROLE_ARN`
   i `EC2_INSTANCE_ID`. Kolejne wdrożenia uruchamiaj workflowem **Deploy**.

Wymagania konta i modelu sprawdź przed startem:

- Klucz pogody musi pochodzić z [OpenWeather](https://openweathermap.org/api).
- Model OpenAI ustawia zmienna `OPENAI_MODEL`. Ustaw ją, jeśli domyślny nie jest dostępny na koncie.
- Ustaw miesięczny limit wydatków w panelu OpenAI.

## Uwagi do publicznego demo

- Konto `user@example.com` / `user` jest publiczne i służy do oglądania sklepu. Każdy może zmienić
  jego dane, więc w razie potrzeby odtwórz bazę z kopii.
- Hasła administratora nie podawaj publicznie. Panel admina pokaż na zrzutach ekranu lub nagraniu.
- Dane demo powstają tylko w pustej bazie.
- Terraform używa domyślnego stanu lokalnego. Nie commituj plików `*.tfstate`.

## Sprawdzenie i wyłączenie

Stan kontenerów na serwerze (przez SSM Session Manager):

```shell
cd /opt/big-piig && docker compose -f compose.prod.yaml ps
```

Po zakończeniu rekrutacji usuń zasoby i koszty: `terraform destroy`. Kopie w S3 trzeba najpierw
usunąć ręcznie, bo Terraform nie skasuje niepustego bucketa.

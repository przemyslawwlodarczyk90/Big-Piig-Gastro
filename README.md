# Big Piig Gastro

**Sklep internetowy ze sprzętem dla gastronomii.** Klient przegląda katalog, dodaje produkty do koszyka i składa zamówienie. Administrator zarządza katalogiem i zmienia statusy zamówień.

[![CI](https://github.com/przemyslawwlodarczyk90/Big-Piig-Gastro/actions/workflows/ci.yml/badge.svg)](https://github.com/przemyslawwlodarczyk90/Big-Piig-Gastro/actions/workflows/ci.yml)

[Uruchom lokalnie](#uruchomienie-lokalne) · [Przejdź przez demo](#scenariusz-demo) · [Zobacz kod](#decyzje-techniczne) · [Uruchom testy](#testy)

## Uruchomienie lokalne

Potrzebujesz **JDK 25**. Maven Wrapper pobierze Mavena, a profil `local` uruchomi plikową bazę H2 i wypełni ją danymi demo. Całą ścieżkę zakupową można przejść bez Dockera, konta w AWS i kluczy do zewnętrznych API.

**Windows / PowerShell**

```powershell
.\scripts\dev.ps1
```

Przy pierwszym uruchomieniu skrypt tworzy `.env` z szablonu i uzupełnia losowy sekret JWT. Jeśli masz kilka wersji Javy, wskaż JDK 25 zmienną `JAVA25_HOME` lub parametrem `-JavaHome`.

**macOS / Linux**

```bash
# Pierwsze uruchomienie, gdy nie masz jeszcze pliku .env
cp .env.example .env
printf '\nJWT_SECRET=%s\n' "$(openssl rand -base64 32)" >> .env
sh ./mvnw org.springframework.boot:spring-boot-maven-plugin:run -Dspring-boot.run.profiles=local
```

Otwórz [localhost:8080](http://localhost:8080). Na starcie dostajesz **20 produktów w 5 kategoriach**, trzy zamówienia przykładowe i dwa konta. Seed wykonuje się raz, gdy w bazie nie ma użytkowników. Dane i zmiany w katalogu zostają po ponownym uruchomieniu.

| Rola | E-mail | Hasło lokalne z szablonu | Widok |
| --- | --- | --- | --- |
| Klient | `user@example.com` | `user` | [Historia zamówień](http://localhost:8080/account/my_orders) |
| Administrator | `admin@example.com` | `admin` | [Panel administratora](http://localhost:8080/admin/panel) |

## Scenariusz demo

1. Zaloguj się jako klient, wybierz produkt z katalogu i złóż zamówienie.
2. W historii zamówień sprawdź jego pozycje, wartość i status.
3. Zaloguj się jako administrator. W panelu wyszukaj zamówienia według statusu i zmień status nowego zamówienia.
4. Wróć do konta klienta i sprawdź aktualny status.

Asystent AI potrafi przygotować przykładową listę wyposażenia nowego lokalu. Integracja pogodowa obsługuje podane miasto lub miejscowość z adresu klienta. Obie funkcje są opcjonalne i wymagają własnych kluczy API.

## Decyzje techniczne

| Obszar | Implementacja |
| --- | --- |
| Finalizacja zamówienia | Blokada zapisu w bazie chroni ostatnią sztukę przy równoczesnym zakupie. Jeśli brakuje choć jednej pozycji, transakcja wycofuje całe zamówienie i zmiany stanów. [Kod finalizacji](src/main/java/com/example/projektsklep/service/OrderCheckoutService.java) · [Testy](src/test/java/com/example/projektsklep/service/InventoryCheckoutTest.java) |
| Logowanie i role | Spring Security, hasła haszowane przez BCrypt, JWT w ciasteczku HttpOnly i ochrona CSRF. Role są odczytywane z bazy, a sesja przechowuje koszyk. [Konfiguracja](src/main/java/com/example/projektsklep/config/SecurityConfig.java) |
| Baza danych | Spring Data JPA, H2 w lokalnym demo oraz PostgreSQL z migracjami Flyway w pozostałych profilach. [Migracje](src/main/resources/db/migration) |
| Asystent AI | Wymaga logowania i ma dzienne limity na użytkownika oraz na całą aplikację. [Limity](src/main/java/com/example/projektsklep/service/SurveyQuota.java) |

**Stos** · Java 25, Spring Boot 3.5, Spring Security, Spring Data JPA, Thymeleaf, Bootstrap, H2, PostgreSQL, Flyway.

## Testy

```bash
sh ./mvnw verify                 # testy i kontrola pokrycia JaCoCo
sh ./mvnw verify -Ppostgres-it   # dodatkowo migracje i transakcje na PostgreSQL
```

W Windows użyj `.\scripts\dev.ps1 -Verify` lub `.\mvnw.cmd verify` z aktywnym JDK 25. Profil `postgres-it` wymaga działającego Dockera do Testcontainers. Próg pokrycia linii JaCoCo wynosi 78%. Raport trafia do `target/site/jacoco/index.html` i do artefaktów GitHub Actions.

## Konfiguracja i wdrożenie

Spring Boot odczytuje ignorowany przez Git plik `.env` z katalogu projektu w formacie `KEY=VALUE`. Zmienne procesu mają pierwszeństwo.

| Zmienna | Zastosowanie |
| --- | --- |
| `JWT_SECRET` | Wymagany, minimum 32 losowe bajty zakodowane w Base64 |
| `DEMO_USER_PASSWORD`, `DEMO_ADMIN_PASSWORD` | Hasła kont demo, używane przy pierwszym seedzie. Pusta wartość oznacza losowe, nieznane hasło |
| `DEMO_DATA_ENABLED` | Dane demonstracyjne włączone domyślnie w profilu `local` |
| `DEMO_INVENTORY_ENABLED` | Opcjonalna symulacja dostaw uzupełniających stany magazynowe |
| `OPENAI_API_KEY`, `OPENAI_MODEL`, `WEATHER_API_KEY` | Opcjonalna konfiguracja integracji |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | Konfiguracja PostgreSQL. W profilu `local` działa H2 |

Hasła z szablonu są przeznaczone do lokalnego demo. Wdrożenie jest opcjonalne. Repozytorium zawiera konfigurację Docker Compose, Caddy, GitHub Actions i Terraform dla wariantu na AWS. Instrukcje znajdziesz w [dokumentacji deweloperskiej](docs/DEVELOPMENT.md) i [opisie wdrożenia](docs/DEPLOY_AWS.md).

## Licencja

[MIT](LICENSE)

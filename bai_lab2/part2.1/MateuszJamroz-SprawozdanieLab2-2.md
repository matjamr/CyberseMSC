# Sprawozdanie z LAB02 — Część 2: nmap i metasploit

## Konfiguracja środowiska

Konfiguracja została przeprowadzona za pomocą obrazu **tleemcjr/metasploitable2**.

![Konfiguracja środowiska](image-1.png)

---

## Przygotowanie narzędzi

Po skonfigurowaniu i uruchomieniu **tleemcjr/metasploitable2**, następnym etapem była konfiguracja **Metasploit** oraz bazy danych podatności.

![Konfiguracja Metasploit](image-7.png)
![Uruchomienie bazy danych](image-8.png)
![Weryfikacja konfiguracji](image-9.png)

Po pomyślnie zakończonej konfiguracji i weryfikacji, sprawdzono czy adres hosta atakowanego jest osiągalny z konsoli.

![Test połączenia](image-2.png)

---

## Skanowanie portów za pomocą nmap

Następnie przy użyciu **nmap** sprawdzono otwarte porty, które mogą zostać wykorzystane do ataku.

![Skanowanie nmap](image-5.png)

Jako podatność wybrano **port 5900** oraz usługę **VNC (VNC protocol 3.3)**.

---

## Czym jest VNC?

**VNC (Virtual Network Computing)** to protokół komunikacyjny umożliwiający zdalne sterowanie komputerem poprzez interfejs graficzny. Działa w architekturze klient-serwer, gdzie:

- **Serwer VNC** działa na maszynie, którą chcemy kontrolować i udostępnia jej pulpit
- **Klient VNC (viewer)** łączy się z serwerem i wyświetla zdalny pulpit, pozwalając na sterowanie myszą i klawiaturą

VNC przesyła informacje o ekranie oraz dane wejściowe (klawiatura, mysz) przez sieć, umożliwiając pełną kontrolę nad zdalnym systemem. Protokół ten jest często wykorzystywany do:

- zdalnej administracji serwerami
- wsparcia technicznego użytkowników
- dostępu do zasobów biurowych z domu

**Domyślnie VNC działa na porcie 5900**, co czyni go łatwym do wykrycia podczas skanowania sieci. Starsze wersje protokołu (jak VNC 3.3) są szczególnie podatne na ataki, ponieważ mogą wykorzystywać słabe mechanizmy uwierzytelniania lub nie szyfrować przesyłanych danych.

---

## Analiza podatności VNC

Przy wykorzystaniu **searchsploit** zaobserwowano dwie podatności, które można wykorzystać.

![Wyniki searchsploit](image-16.png)

Następnie przeanalizowano podatności VNC w **Metasploit**.  
Wyszukano VNC w bazie danych, aby zobaczyć dostępne exploity.

![Wyszukiwanie VNC w Metasploit](image-10.png)

---

## Atak na VNC z użyciem Metasploit

Po zapoznaniu się z listą podatności, wybrano moduł **vnc_login**.  
Aby przejść do wybranej podatności, wykorzystano komendę:

```bash
use <index>
```

W tym przypadku index wynosił **0**.

![Wybór modułu](image-11.png)

Następnym krokiem było ustawienie adresu hosta atakowanego **(172.17.0.2)** poprzez komendę:

```bash
set RHOSTS <IP>
```

![Konfiguracja RHOSTS](image-12.png)

---

## Przeprowadzenie ataku

Aby uruchomić atak, wykorzystano komendę:

```bash
run
```

![Wykonanie ataku](image-13.png)

Po pomyślnie przeprowadzonym ataku uzyskano hasło do hosta atakowanego.  
W tym przypadku hasłem było: **`password`**.

---

## Uzyskanie dostępu przez VNC

Wykorzystując **vncviewer** oraz adres IP hosta, można było wykorzystać zdobyte hasło do uzyskania zdalnego dostępu.

![Logowanie przez VNC](image-14.png)

![Pomyślne połączenie](image-15.png)

---

**Autor:** _Mateusz Jamróz CY02_  
**Data:** _25.10.2025_

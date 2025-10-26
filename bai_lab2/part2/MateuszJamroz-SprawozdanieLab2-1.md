# Sprawozdanie z LAB02 — Część 1: Developer Tools w WebGoat i wdapp

## Konfiguracja środowiska

Do ukończenia danego laboratorium wykorzystano **analogiczną konfigurację środowiska**, jak w Laboratorium 1.

![Konfiguracja środowiska](image.png)

---

## Wprowadzenie do Developer Tools

Po zapoznaniu się z pierwszymi dwiema zakładkami, przeanalizowano:

- sposoby otwarcia **konsoli deweloperskiej**,
- strukturę dokumentu **HTML**,
- oraz lokalizację plików **CSS** (źródła danych stylów).

![Struktura HTML i CSS](<Zrzut ekranu 2025-10-25 o 09.06.52.png>)

---

## Zadanie 1 — Wykorzystanie konsoli

Pierwszym zadaniem było testowe wykorzystanie **konsoli deweloperskiej**.  
Otwiera się ją poprzez przejście do zakładki **Console** w przeglądarce.

Aby rozwiązać zadanie, należało wprowadzić w konsoli polecenie:

```javascript
webgoat.customjs.phoneHome();
```

![Konsola](image-1.png)

Po analizie **JSON** znajdującego się w logach konsoli, rozwiązaniem była liczba zawarta w zwróconych danych.

![Analiza JSON](image-2.png)

---

## Zadanie 2 — Praca z zakładkami Sources i Network

Kolejne zadanie polegało na analizie zakładek **Sources** i **Network** w Developer Console.  
Celem było odnalezienie losowej liczby znajdującej się w zakładce _Network_, generowanej po kliknięciu przycisku **GO**.

Dla przejrzystości wcześniej wyczyszczono istniejące rekordy.

![Zakładka Network](image-3.png)

Odpowiedź na to zadanie znajdowała się w:

```
Network → Rekord → Request → FormData → networkNum
```

![FormData Network](image-4.png)

---

## Część 2 — Praca z bWAPP

W dalszej części laboratorium wykorzystano środowisko **bWAPP**.

Z racji, że system operacyjny to **macOS** (architektura ARM), obraz wskazany w instrukcji laboratoriów nie był kompatybilny.  
Po kilku próbach z różnymi obrazami, rozwiązaniem okazało się użycie:

```
h0ppp/bwapp
```

Repozytorium zostało sklonowane, a następnie lokalnie zbudowane.

![Uruchomienie bWAPP](image-6.png)

Tak skonfigurowane środowisko pozwoliło na **pomyślne uruchomienie kontenera**.

![Kontener uruchomiony](image-7.png)

Po przejściu na adres `/install.php` instalacja przebiegła pomyślnie.

![Instalacja bWAPP](image-8.png)

Po instalacji i przejściu na stronę logowania udało się zalogować z poziomem zabezpieczeń **low**,  
używając danych logowania podanych w instrukcji.

![Logowanie](image-9.png)

---

## Zadanie — HTTP Parameter Pollution

W tym ćwiczeniu analizowany był problem **HTTP Parameter Pollution (HPP)**.  
Problem ten występuje, gdy formularz wykorzystuje metodę **GET**, a dane przesyłane są bezpośrednio w **URL**.

W tym zadaniu przesyłane były mało wrażliwe dane (nazwa użytkownika),  
jednak w praktyce takie rozwiązanie może prowadzić do ujawnienia informacji, które powinny pozostać ukryte.

![HTTP Parameter Pollution](image-10.png)
![Widoczność danych w URL](image-11.png)

---

### Brak walidacji danych (poziom Low)

Dodatkowym problemem była **brakująca walidacja danych wejściowych**.  
W poziomie bezpieczeństwa _Low_ serwer akceptował wszystkie zapytania i przetwarzał **pierwszy parametr**,  
niezależnie od kolejności czy poprawności przesyłanych wartości.

Przykładowo, jeśli w zapytaniu występował parametr `&movie=2`,  
serwer zawsze wybierał film _IronMan_.

![Poziom Low](image-12.png)
![Przykład działania](image-13.png)
![Przykład 2](image-15.png)

---

### Poziom Medium

Na poziomie _Medium_ zmienia się sposób wysyłania oraz kodowania parametrów.  
Mimo wystąpienia zjawiska **parameter pooling**, jest ono **ignorowane**,  
a przetwarzane są wyłącznie odpowiednio zakodowane pola.

![Poziom Medium](image-16.png)

Istnieje jednak możliwość obejścia tego zabezpieczenia poprzez dostosowanie wartości wejściowych  
do sposobu kodowania parametrów.

---

### Poziom High

Na najwyższym poziomie zabezpieczeń (_High_) atak zostaje **wykryty** i **zablokowany**.

![Poziom High](image-17.png)

---

**Autor:** _Mateusz Jamróz CY02_  
**Data:** _25.10.2025_

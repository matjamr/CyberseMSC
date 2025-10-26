# Sprawozdanie z LAB01: WebGoat w Dockerze na Kali Linux

## Konfiguracja środowiska

Po skonfigurowaniu **Kali Linux** wykorzystany został **Docker** z obrazem kompatybilnym z architekturą ARM:
`webgoat/webgoat:latest`.

![Konfiguracja 1](./config1.png)
![Konfiguracja 2](./config2.png)

---

## Analiza komunikacji HTTP

Po zapoznaniu się z teorią pierwszym zadaniem było sprawdzenie komunikacji **Request / Response HTTP** w _Developer Console_,
gdzie można było zaobserwować odpowiedź od serwera.

![HTTP Request/Response](./http_tryu.png)

---

## Zadanie: Analiza sposobu wysyłania danych formularza

Następnym etapem był **Quiz** sprawdzający, w jaki sposób formularz przesyła dane — **POST** czy **GET**.
Po kliknięciu przycisku **GO**, zgodnie z zasadą działania formularzy HTTP, dane zostały wysłane metodą **POST**.

![Quiz formularza](./im2.png)

---

## Analiza żądania (Request)

Po przejściu do sekcji **Request** można było zauważyć, że **payload** w zapytaniu zawiera dane formularza (_Form Data_),
a wśród nich pole `magic_num = "25"`. Jest to odpowiedź na pytanie zawarte w zadaniu.

![Form data](./img3.png)

---

## Dodatkowa analiza

Warto zauważyć, że wartość `magic_num` można także odnaleźć bezpośrednio w kodzie HTML —
w sekcji `<script>` lub w elemencie `<input>`.

![Kod HTML](./img5.png)

---

## Wynik zadania

Po przeanalizowaniu i wykonaniu wszystkich kroków zadanie zostało **zaliczone**.

![Zaliczenie](./img4.png)

---

## Zakończenie pracy

Po zakończeniu ćwiczenia wszystkie uruchomione kontenery zostały **zakończone** i środowisko przywrócone do stanu początkowego.

![Zakończenie kontenerów](./img6.png)

---

**Autor:** _Mateusz Jamróz CY2_

**Data:** _25.10.2025_

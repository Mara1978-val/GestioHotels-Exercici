# Exercici: Gestió de Reserves d'Hotel 🏨

**Mòdul:** Programació · **Cicle:** DAM

Implementa en Java un sistema de gestió de reserves d'hotel per consola. El
programa ha de permetre reservar habitacions amb serveis addicionals,
alliberar-les, i consultar la disponibilitat i les reserves existents.

---

## 1. Requisits funcionals

### Dades del sistema

| Concepte | Detall |
|---|---|
| Habitació Estàndard | 30 unitats · 50 € per nit |
| Habitació Suite | 20 unitats · 100 € per nit |
| Habitació Deluxe | 10 unitats · 150 € per nit |
| Servei Esmorzar | 10 € |
| Servei Gimnàs | 15 € |
| Servei Spa | 20 € |
| Servei Piscina | 25 € |
| IVA | 21 % sobre el total (habitació + serveis) |
| Codi de reserva | Únic, de 3 xifres (entre 100 i 999) |

### Menú principal

En iniciar, el programa mostra un menú i es repeteix fins que l'usuari tria l'opció 6:

```
1. Reservar una habitació
2. Alliberar una habitació
3. Consultar disponibilitat
4. Consultar dades d'una reserva
5. Consultar reserves per tipus
6. Sortir
```

### Operacions

1. **Reservar una habitació** — Llista els tipus amb la seva disponibilitat i
   preu. L'usuari tria el tipus (1 = Estàndard, 2 = Suite, 3 = Deluxe). Després
   tria serveis addicionals un a un (1 = Esmorzar, 2 = Gimnàs, 3 = Spa,
   4 = Piscina, 0 = finalitzar; no es poden repetir). Es calcula el preu total
   amb IVA, es genera un codi de reserva únic, es desa la reserva i es
   decrementa la disponibilitat. Si no queden habitacions d'eixe tipus, es
   mostra un missatge i no es fa la reserva.
2. **Alliberar una habitació** — Demana el codi de reserva. Si existeix,
   elimina la reserva i incrementa la disponibilitat del tipus. Si no,
   mostra "Codi de reserva no trobat."
3. **Consultar disponibilitat** — Mostra, per a cada tipus, quantes
   habitacions hi ha lliures i quantes ocupades.
4. **Consultar dades d'una reserva** — Demana el codi i mostra tipus, preu
   total i serveis. Si no existeix, "Codi de reserva no trobat."
5. **Consultar reserves per tipus** — Demana el tipus (1/2/3) i llista totes
   les reserves d'eixe tipus amb els seus detalls.
6. **Sortir** — Acaba el programa amb codi de sortida 0.

---

## 2. Estructura obligatòria (IMPORTANT)

Les proves automàtiques requereixen exactament aquesta estructura:

```
gestiohotels_exerciciavaluable/
└── GestioReservesHotel.java      ← classe GestioReservesHotel amb main()
```

- Paquet: `gestiohotels_exerciciavaluable`
- Classe principal: `GestioReservesHotel` amb `public static void main(String[] args)`
- Pots afegir tantes classes auxiliars com vulgues **dins del mateix paquet**,
  però aquesta ha de ser la classe principal.

> ❌ No canvies el nom del paquet, del fitxer ni de la classe: les proves
> automàtiques llançaran `gestiohotels_exerciciavaluable.GestioReservesHotel`.

---

## 3. Contracte d'entrada/sortida (que comproven les proves)

Les proves alimenten el teu programa amb entrades per stdin i busquen **exactament**
aquests texts a la sortida (case-sensitive). Implementa els missatges tal com
indiqueu:

| Prova | Entrada | Ha de contindre |
|---|---|---|
| Menú | `6` | `Reservar`, `Sortir` i acaba amb codi 0 |
| Reserva Estàndard + Esmorzar | `1`, `1`, `1`, `0`, `6` | `Reserva creada`, `Codi de reserva:` + 3 dígits, `Preu total`, preu `72.60` o `72,60` |
| Reserva Suite + tots els serveis | `1`, `2`, `1`, `2`, `3`, `4`, `0`, `6` | `Reserva creada`, preu `205.70` o `205,70` |
| Reserva Deluxe sense serveis | `1`, `3`, `0`, `6` | preu `181.50` o `181,50` |
| Disponibilitat després de reserva | `1`, `1`, `0`, `3`, `6` | `29 lliures` i `0 ocupades` |
| Alliberar | crea reserva, `2` + codi, `3`, `6` | `alliberada` i després `30 lliures` |
| Consultar | crea reserva, `4` + codi, `6` | `Codi de reserva:` amb el codi i `Preu total` |
| Codi inexistent | `2`, `888`, `4`, `777`, `6` | `no trobat` dos vegades |
| Reserves per tipus | crea reserva, `5`, `1`, `6` | `Codi de reserva:` amb el codi |
| Esgotament | 30 reserves d'Estàndard i una més | `No queden habitacions disponibles` |

**Exemples de preu** (habitació + serveis, × 1,21):

- Estàndard + Esmorzar = (50 + 10) × 1,21 = **72,60 €**
- Suite + tots els serveis = (100 + 70) × 1,21 = **205,70 €**
- Deluxe sense serveis = 150 × 1,21 = **181,50 €**

---

## 4. Com es lliura l'exercici

1. Prem el botó **Fork** (a dalt a la dreta d'aquesta pàgina) → *Create fork*.
   El repositori s'crearà al teu compte com `GestioHotels-Exercici`.
2. Clona'l al teu ordinador:

   ```bash
   git clone https://github.com/<el-teu-usuari>/GestioHotels-Exercici.git
   cd GestioHotels-Exercici
   ```

3. Implementa el codi a `gestiohotels_exerciciavaluable/GestioReservesHotel.java`.
4. Prova-ho localment (vegeu la secció següent).
5. Puja el teu treball:

   ```bash
   git add -A
   git commit -m "Implementa la gestió de reserves"
   git push
   ```

6. Cada push llança les proves automàtiques automàticament. Obre la pestanya
   **Actions** del teu repositori: ✅ verd = tot correcte; ❌ vermell = mira
   quina prova falla i corregeix.

> 💡 El repositori model té una execució fallida perquè l'esquelet encara no
> implementa res: és normal. Al teu fork, les proves passaran quan el teu
> codi funcione.

---

## 5. Execució i proves locals

Requisits: JDK 11 o superior (al laboratori tens Java 21).

```bash
# Compilar i executar el teu programa
javac -encoding UTF-8 gestiohotels_exerciciavaluable/GestioReservesHotel.java
java gestiohotels_exerciciavaluable.GestioReservesHotel

# Executar TOTES les proves automàtiques (des de l'arrel del repositori)
java tests/Proves.java
```

Les proves s'executen també soles a GitHub amb cada push. Si volen tornar-les
llançar a mà: pestanya **Actions** → **Validació** → **Run workflow**.

---

## 6. Avaluació

| Component | Pes orientatiu |
|---|---|
| Proves automàtiques (funcionament) | 70 % |
| Revisió del codi: estructura, estil, comentaris, ús de col·leccions | 30 % |

*(Ajusta els pesos al teu pla d'avaluació.)*

Les proves automàtiques només avaluen el **funcionament**; el professor
revisarà personalment el teu codi al repositori.

---

## 7. Notes

- No es permet copiar el codi d'altres companys ni de fonts exteriors sense
  indicar-ho: es pot detectar revisiant l'historial de commits.
- El codi ha de compilar sense errors amb `javac -encoding UTF-8`.
- Fes commits clars i periòdics (millora l'avaluació del codi).

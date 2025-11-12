# JavaFX Web Browser - Klasės Valdymo Sistema

Ši programa skirta mokytojams valdyti mokinių internetinės naršyklės langus. Mokytojas gali matyti visų mokinių ekranus, piešti ant jų ir valdyti jų naršykles.

## Funkcionalumas

### Mokinio Aplikacija
- Internetinės naršyklės langas su WebView
- Prisijungimas prie klasės grupės
- Automatinis ekrano dalijimasis su mokytoju
- Naršymo mygtukai (atgal, pirmyn, atnaujinti)
- URL adreso įvedimo laukas
- Realaus laiko ekrano siuntimas mokytojui

### Mokytojo Aplikacija
- Visų prisijungusių mokinių thumbnail ekranai
- Paspaudus ant mokinio thumbnail - pilno ekrano peržiūra
- Piešimo/rašymo funkcionalumas ant mokinio ekrano
- Spalvų pasirinkimas ir linijos storio reguliavimas
- URL siuntimas visiems mokiniams arba konkrečiam mokiniui
- Valdymo komandos (atnaujinti, atgal, pirmyn)

### Serveris
- WebSocket serveris jungiančius mokinius ir mokytoją
- Realaus laiko pranešimų perdavimas
- Automatinis klientų valdymas

## Reikalavimai

- Java 17 arba naujesnė
- Maven 3.6+
- Interneto ryšys (jei norite naršyti interneto puslapius)

## Projekto Struktūra

```
.
├── src/main/java/com/classroom/
│   ├── ClassroomServer.java    # WebSocket serveris
│   ├── Message.java             # Pranešimų klasė
│   ├── StudentApp.java          # Mokinio aplikacija
│   └── TeacherApp.java          # Mokytojo aplikacija
├── pom.xml                      # Maven konfigūracija
├── run-server.sh/.bat          # Serverio paleidimo skriptas
├── run-teacher.sh/.bat         # Mokytojo aplikacijos skriptas
├── run-student.sh/.bat         # Mokinio aplikacijos skriptas
└── README.md                    # Šis failas
```

## ⚠️ LABAI SVARBU - PERSKAITYKITE PIRMA!

**Klaida "Connection refused" reiškia, kad SERVERIS NEVEIKIA!**

### Paleidimo Tvarka (BŪTINA!):
```
1. PIRMAS  → Serveris (palaukite kol pasileido)
2. ANTRAS  → Mokytojas
3. TREČIAS → Mokiniai
```

**📖 Išsamus vadovas:** [PALEIDIMAS.md](PALEIDIMAS.md)

---

## 🚀 Greitas Startas

### Automatinis būdas (Linux/Mac):

```bash
# Patikrinti sistemą
./check-and-start.sh

# Paleisti serverį fone
./start-server-background.sh

# Paleisti mokytoją (naujame terminale)
./run-teacher.sh

# Paleisti mokinį (naujame terminale)
./run-student.sh
```

### Windows arba Rankinis būdas:

## Paleidimas

### 1. Kompiliavimas (tik pirmą kartą)

```bash
mvn clean install
```

Jei gaunate tinklo klaidas, bandykite dar kartą:
```bash
mvn clean install -U
```

### 2. Serverio Paleidimas ⚠️ PIRMAS!

**Serveris BŪTINAI turi būti paleistas PIRMAS!**

**Linux/Mac:**
```bash
chmod +x run-server.sh
./run-server.sh
```

**Windows:**
```cmd
run-server.bat
```

**Arba rankiniu būdu:**
```bash
mvn exec:java -Dexec.mainClass="com.classroom.ClassroomServer" -Dexec.args="8887"
```

⏰ **PALAUKITE** kol pamatysite:
```
[main] INFO com.classroom.ClassroomServer - Serveris veikia porte: 8887
```

✅ Tik dabar galite paleisti mokytoją ir mokinius!

Serveris veikia porte **8887**.

### 3. Mokytojo Aplikacijos Paleidimas

**Linux/Mac:**
```bash
chmod +x run-teacher.sh
./run-teacher.sh
```

**Windows:**
```cmd
run-teacher.bat
```

**Arba rankiniu būdu:**
```bash
mvn javafx:run -Djavafx.mainClass="com.classroom.TeacherApp"
```

### 4. Mokinio Aplikacijos Paleidimas

Kiekvienam mokiniui reikia paleisti atskirą aplikacijos kopiją (atskirame kompiuteryje arba keliose terminaluose).

**Linux/Mac:**
```bash
chmod +x run-student.sh
./run-student.sh
```

**Windows:**
```cmd
run-student.bat
```

**Arba rankiniu būdu:**
```bash
mvn javafx:run -Djavafx.mainClass="com.classroom.StudentApp"
```

## Naudojimas

### Mokinys

1. Paleiskite mokinio aplikaciją
2. Įveskite savo vardą/ID (pvz., "Mokinys1")
3. Įveskite serverio adresą (pvz., "localhost:8887")
4. Paspauskite "Prisijungti"
5. Naudokite naršyklę kaip įprastą - mokytojas matys jūsų ekraną

### Mokytojas

1. Paleiskite mokytojo aplikaciją
2. Įveskite serverio adresą (pvz., "localhost:8887")
3. Paspauskite "Prisijungti"
4. Matysite visų prisijungusių mokinių thumbnail ekranus
5. **Paspaudus ant mokinio thumbnail** - pamatysite pilną ekraną
6. **Piešimo režimas:**
   - Paspauskite "✎ Piešti" mygtuką
   - Pasirinkite spalvą ir linijos storį
   - Piešite pelyte ant mokinio ekrano
   - Paspauskite "🗑 Išvalyti piešinį" norėdami išvalyti
7. **URL siuntimas:**
   - Įveskite URL adresą apatinėje juostoje
   - "Siųsti URL visiems" - siunčia visiems mokiniams
   - Arba pilno ekrano lange - siųskite konkrečiam mokiniui
8. **Valdymo komandos:**
   - "⟳ Atnaujinti visus" - atnaujina visų mokinių puslapius

## Tinklo Konfigūracija

### Vietinis Naudojimas (viename kompiuteryje)

Naudokite `localhost:8887` kaip serverio adresą.

### Vietinis Tinklas (LAN)

1. Sužinokite serverio kompiuterio IP adresą:
   - **Windows:** `ipconfig`
   - **Linux/Mac:** `ip addr` arba `ifconfig`

2. Pavyzdžiui, jei IP yra `192.168.1.100`, naudokite `192.168.1.100:8887`

3. Įsitikinkite, kad firewall leidžia ryšį per portą 8887

### Internetu

1. Nustatykite port forwarding routeryje (portas 8887)
2. Naudokite išorinį IP adresą
3. **PASTABA:** Saugumo tikslais rekomenduojama naudoti VPN arba SSL/TLS

## Technologijos

- **JavaFX** - UI framework
- **JavaFX WebView** - Internetinės naršyklės komponentas
- **Java-WebSocket** - WebSocket komunikacija
- **Gson** - JSON parsing
- **SLF4J** - Logging
- **Maven** - Build tool

## Troubleshooting

### ❌ Problema: "Connection refused" arba "Cannot connect to server"

**PRIEŽASTIS:** Serveris NEVEIKIA arba nepasileido!

**SPRENDIMAS:**

1. **Patikrinkite ar serveris paleistas:**
   - Turėtumėte matyti atskirą terminalo langą su serveriu
   - Tame lange turi būti: `Serveris veikia porte: 8887`

2. **Jei serveris neveikia - paleiskite jį:**
   ```bash
   ./run-server.sh        # Linux/Mac
   run-server.bat         # Windows
   ```

3. **Palaukite 3-5 sekundes** kol serveris visiškai pasileido

4. **Tik tada** paleiskite mokytoją/mokinius

5. **Mokinio/Mokytojo aplikacijoje:**
   - Įveskite: `localhost:8887` (jei tame pačiame kompiuteryje)
   - Spauskite "Prisijungti"

6. **Patikrinkite ar neblokuoja firewall:**
   - Linux: `sudo ufw allow 8887/tcp`
   - Windows: Windows Defender Firewall → Allow port 8887

### Problema: "JavaFX runtime components are missing"

**Sprendimas:**
- Įsitikinkite, kad naudojate Java 17+
- Paleiskite su Maven: `mvn javafx:run`

### Problema: Mokinių ekranai neatsinaujina

**Sprendimas:**
- Patikrinkite tinklo ryšį
- Perkraukite studentą ir mokytoją
- Patikrinkite serverio console log'us

### Problema: WebView nerodo puslapių

**Sprendimas:**
- Patikrinkite interneto ryšį
- Bandykite paprastą URL (pvz., https://google.com)
- Patikrinkite ar URL prasideda "http://" arba "https://"

## Žinomi Apribojimai

- Ekranų atnaujinimas vyksta kas 2 sekundes (galima keisti `StudentApp.java`)
- Piešiniai nepersiduoda mokiniams realiu laiku (galima įgyvendinti papildomai)
- WebView gali nepalaikyti kai kurių modernių web technologijų

## Galimi Patobuliniai

- [ ] SSL/TLS šifravimas
- [ ] Autentifikacija ir autorizacija
- [ ] Video srautas vietoj ekrano nuotraukų
- [ ] Piešinių sinchronizacija su mokiniais
- [ ] Chat funkcionalumas
- [ ] Failų dalijimasis
- [ ] Sesijų įrašymas ir peržiūra
- [ ] Mokinių grupavimas
- [ ] Prieigos kontrolė

## Licencija

MIT License

## Autoriai

Sukurta su Claude AI pagalba.

## Kontaktai

Jei turite klausimų ar pastabų, prašome susisiekti per GitHub Issues.

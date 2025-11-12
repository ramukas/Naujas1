# 🚀 GREITAS PALEIDIMAS

## ❗ SVARBU: Paleidimo Tvarka

Klaida "Connection refused" reiškia, kad **SERVERIS NEVEIKIA**!

**BŪTINA paleidimo tvarka:**

```
1. PIRMAS - Serveris
2. ANTRAS - Mokytojas
3. TREČIAS - Mokiniai
```

---

## ✅ Metodas 1: Automatinis (Rekomenduojamas)

### Linux/Mac:

```bash
# 1. Patikrinti sistemą
./check-and-start.sh

# 2. Paleisti serverį fone
./start-server-background.sh

# 3. Paleisti mokytoją (naujame terminale)
./run-teacher.sh

# 4. Paleisti mokinį (naujame terminale)
./run-student.sh

# Sustabdyti serverį
./stop-server.sh
```

### Windows:

Paleiskite **3 atskirus Command Prompt** langus:

**Langas 1 - Serveris:**
```cmd
run-server.bat
```
Palaukite kol pamatysite: "Serveris veikia porte: 8887"

**Langas 2 - Mokytojas:**
```cmd
run-teacher.bat
```

**Langas 3 - Mokinys:**
```cmd
run-student.bat
```

---

## 📋 Metodas 2: Rankinis (Jei automatinis neveikia)

### 1. Kompiliavimas (tik pirmą kartą)

```bash
mvn clean install
```

Jei gausite tinklo klaidas, bandykite dar kartą:
```bash
mvn clean install -U
```

### 2. Serveris (Terminalas 1)

```bash
mvn exec:java -Dexec.mainClass="com.classroom.ClassroomServer" -Dexec.args="8887"
```

**Palaukite** kol pamatysite:
```
[main] INFO com.classroom.ClassroomServer - Serveris veikia porte: 8887
```

### 3. Mokytojas (Terminalas 2)

```bash
mvn javafx:run -Djavafx.mainClass="com.classroom.TeacherApp"
```

### 4. Mokinys (Terminalas 3, 4, 5...)

```bash
mvn javafx:run -Djavafx.mainClass="com.classroom.StudentApp"
```

---

## 🔍 Problemų Sprendimas

### Klaida: "Connection refused"

**Priežastis:** Serveris neveikia!

**Sprendimas:**
1. Patikrinkite ar serveris paleistas (turėtumėte matyti terminalą su serverio logais)
2. Patikrinkite ar serveris rodo: "Serveris veikia porte: 8887"
3. Jei ne, uždarykite ir paleiskite serverį iš naujo

### Klaida: "Maven dependencies not found"

**Priežastis:** Trūksta bibliotekų

**Sprendimas:**
```bash
mvn clean install -U
```

Jei neveikia, patikrinkite interneto ryšį ir Maven repozitorijas.

### Klaida: "JavaFX runtime components are missing"

**Priežastis:** Naudojate per seną Java arba ne JavaFX paleidimą

**Sprendimas:**
- Patikrinkite Java versiją: `java -version` (reikia 17+)
- VISUOMET naudokite `mvn javafx:run`, NE `java -jar`

### Programa pasileido bet nerodo turinio

**Sprendimas:**
1. Pirmiausia paleiskite serverį
2. Palaukite 2-3 sekundes
3. Tada paleiskite mokytoją/mokinius
4. Mokinio aplikacijoje paspauskite "Prisijungti"
5. Mokytojo aplikacijoje paspauskite "Prisijungti"

---

## 🎯 Teisinga Prisijungimo Seka

### Mokinys:
1. Paleisti aplikaciją
2. Įvesti vardą (pvz., "Petras")
3. Serverio adresas: `localhost:8887` (jei tame pačiame kompiuteryje)
4. Spauskite **"Prisijungti"**
5. Statusas turi pakeisti į žalią "Prisijungęs"

### Mokytojas:
1. Paleisti aplikaciją
2. Serverio adresas: `localhost:8887`
3. Spauskite **"Prisijungti"**
4. Statusas turi pakeisti į žalią "Prisijungęs"
5. Turėtumėte matyti mokinių thumbnail'us

---

## 🌐 Tinklo Nustatymai

### Viename kompiuteryje (testavimui)
- Serverio adresas: `localhost:8887`

### Keliuose kompiuteriuose (LAN)
1. Serverį paleiskite vieneme kompiuteryje
2. Sužinokite to kompiuterio IP:
   - **Windows:** `ipconfig`
   - **Linux/Mac:** `ip addr` arba `ifconfig`
3. Pavyzdys: jei IP yra `192.168.1.100`, naudokite `192.168.1.100:8887`
4. Įsitikinkite, kad firewall leidžia jungtis prie porto 8887

### Firewall nustatymai (jei reikia)

**Linux:**
```bash
sudo ufw allow 8887/tcp
```

**Windows:**
- Windows Defender Firewall
- Advanced Settings
- Inbound Rules → New Rule
- Port → TCP → 8887 → Allow

---

## 📊 Patikrinimo Komandos

### Ar veikia serveris?

**Linux/Mac:**
```bash
lsof -i :8887
# arba
netstat -an | grep 8887
```

**Windows:**
```cmd
netstat -an | findstr 8887
```

Turėtumėte matyti: `LISTEN` arba `LISTENING`

### Ar veikia Maven?

```bash
mvn -version
```

### Ar veikia Java?

```bash
java -version
```

Turi būti **17 arba naujesnė**!

---

## 💡 Patarimai

1. **Visada** pirmiau paleiskite serverį
2. Palaukite 2-3 sekundes tarp paleidimų
3. Naudokite atskirus terminalo langus kiekvienai aplikacijai
4. Jei kas nors neveikia - uždarykite viską ir paleiskite iš naujo
5. Žiūrėkite serverio logus terminale - ten matysite ryšio informaciją

---

## 📞 Dažni Klausimai

**Q: Kodėl mokytojas nemato mokinių?**
A: Patikrinkite ar:
- Serveris veikia
- Mokinys paspaudė "Prisijungti"
- Mokytojas paspaudė "Prisijungti"
- Abu naudoja tą patį serverio adresą

**Q: Kodėl mokinio ekranas nerodomas?**
A: Laukite 2-3 sekundes - ekranai atnaujinami kas 2 sekundes

**Q: Ar galiu naudoti kitą portą?**
A: Taip, paleiskite serverį su: `mvn exec:java -Dexec.mainClass="com.classroom.ClassroomServer" -Dexec.args="9999"`
(pakeiskite 9999 į norimą portą)

**Q: Kaip sustabdyti viską?**
A: Spauskite Ctrl+C kiekviename terminalo lange

---

## 🎓 Greita Pradžia (3 Žingsniai)

```bash
# 1. Kompiliuoti (tik pirmą kartą)
mvn clean install

# 2. Paleisti serverį (naujas terminalas)
./run-server.sh

# 3. Paleisti mokytoją IR mokinius (nauji terminalai)
./run-teacher.sh
./run-student.sh
```

**Tiek!** 🎉

# Mystery – Uživatelský manuál

*Mystery* je příběhová hra vytvořená v JavaFX, inspirovaná detektivními vizuálními novelami a class‑trial systémem.  
Hráč prochází mapy, komunikuje s postavami, sbírá předměty a důkazy a následně je využívá během **trial** části hry.

Tato hra je spíš editorem pro tvorbu vlastní hry. Má však testové mapy, dialogy a class trial, kde můžete vyzkoušet mechaniky.

Otevřete `pom.xml` jako projekt Maven a použijte JDK 25. Z kořenové složky hru spustíte příkazem `mvn javafx:run`. Okno lze měnit za běhu, mapa i postavy si zachovávají proporce.

---

## 📘 Cíl hry

Hra je rozdělena na **kapitoly** a **dny**.

### Během běžného dne hráč:
- prochází mapy,
- mluví s NPC postavami,
- sbírá předměty,
- získává důkazy,
- odemyká dveře,
- posouvá příběh.

### Během class trial části hráč:
- prochází dialogy,
- používá truth bullets,
- hledá rozpory ve výpovědích,
- odpovídá na otázky ve volbách.

---

## 🎮 Ovládání při průzkumu mapy

| Klávesa | Akce                               |
|---------|------------------------------------|
| **W**   | Pohyb nahoru                       |
| **A**   | Pohyb doleva                       |
| **S**   | Pohyb dolů                         |
| **D**   | Pohyb doprava                      |
| **E**   | Interakce s objektem nebo postavou |
| **TAB** | Otevřít / zavřít inventář          |
| **R** | Karty postav, přátelství a dárky |
| **B** | Historie dialogů, i během rozhovoru |
| **T**   | Spustit trial                      |
| **L**   | Zapnout / vypnout logování         |

Na kartách a v historii vybírej šipkami, posouvej kolečkem nebo PgUp/PgDn a vrať se přes Esc.
Enter v historii přehraje hlas vybrané repliky, pokud má dostupnou nahrávku.
Hra ukládá nejvýše 200 záznamů. Každé dokončené setkání ve volném čase zvyšuje úroveň přátelství.

Hráč nemůže procházet skrz objekty, které blokují pohyb.

---

## 💬 Dialogy

Dialog se spustí při:
- rozhovoru s NPC,
- interakci s objektem,
- během trialu.

### Ovládání dialogů

| Klávesa           | Akce                 |
|-------------------|----------------------|
| **ENTER**         | Přejít na další repliku |
| **SPACE**         | Při průzkumu ihned zobrazit celou repliku |

---

## 🎒 Inventář

Inventář se otevírá klávesou **TAB**.

V inventáři jsou uložené předměty sebrané během průzkumu.  
Některé předměty mohou být potřeba pro otevření dveří (např. klíče).

---

## 🚪 Dveře

Dveře slouží k přechodu mezi mapami.

### Typy dveří:
- **Odemčené** – hráč je po interakci přesunut na cílovou mapu.
- **Zamčené** – hra zkontroluje, zda má hráč požadovaný předmět.

### Chování zamčených dveří:
- Pokud hráč **má** požadovaný předmět → dveře se odemknou.
- Pokud hráč **nemá** požadovaný předmět → zobrazí se dialog o zamčení.

---

## 🧱 Předměty

Předměty se nachází na mapě a hráč je může sebrat interakcí.

Po sebrání:
- předmět se přidá do inventáře,
- označí se jako sebraný,
- nelze ho znovu sebrat.

---

## 🛏️ Postel a přechod na další den

Interakce s postelí může:
- spustit dialog,
- uložit hru,
- posunout příběh na další den,
- načíst mapy dalšího dne,
- přesunout hráče na novou pozici.

**Příklad:**  
`PROLOGUE Day1 → PROLOGUE Day2`

---

## ⚖️ Class Trial

Class trial je speciální část hry, kde hráč řeší případ pomocí dialogů, voleb a nonstop debate minihry.

Trial je definován v JSON souborech, např.:  
`src/main/resources/Story/PROLOGUE/Trial/trial1.json`

### Trial může obsahovat:
- dialog,
- nonstop debate,
- volbu odpovědi,
- rekonstrukci případu (Closing Argument),
- následný dialog.

---

## Nonstop Debate

V nonstop debate se objevují výpovědi postav.  
Hráč musí najít rozpor a zasáhnout ho správným **truth bulletem**.

### Ovládání

| Vstup          | Akce                   |
|----------------|------------------------|
| **Pohyb myší** | Míření                 |
| **SPACE**      | Vystřelit truth bullet |
| **TAB**        | Změna truth bulletu    |
| **E**          | Otevřít spis s důkazy  |

Ve spisu se odpočet zastaví. Šipkami si prohlédněte záznamy a klávesou **Enter** se s vybraným důkazem vraťte k výpovědi. V případu archivních dveří musíte ověřit dvě různá tvrzení.

V celoobrazovkovém spisu lze vybírat také kliknutím nebo kolečkem myši.

- Správný důkaz → trial pokračuje.
- Špatný důkaz → hráč může ztratit život.
    
---

## Výběr v trialu

| Klávesa      | Akce                |
|--------------|---------------------|
| **W / UP**   | Posun výběru nahoru |
| **S / DOWN** | Posun výběru dolů   |
| **ENTER**    | Potvrdit odpověď    |

---

## Rekonstrukce případu

Seřaďte tři panely podle toho, jak se události odehrály. Šipkami vyberte panel a klávesou **Enter** ho potvrďte. Chybný pokus stojí jeden život. Po sestavení všech tří panelů zakončete rekonstrukci klávesou **Enter**.

---

## Životy a čas v trialu

Během trialu má hráč:
- omezený počet životů,
- omezený čas.

Špatná odpověď nebo špatný truth bullet:
- snižuje životy,
- může vést k neúspěchu trialu.

Po vypršení času nebo ztrátě posledního života stiskněte **Enter** pro nový pokus nebo **Esc** pro návrat na mapu.

---

## 💾 Ukládání hry

Hra ukládá například:
- aktuální kapitolu,
- aktuální den,
- pozici hráče,
- aktuální mapu,
- inventář,
- důkazy.

Ukládání probíhá typicky při interakci s postelí.

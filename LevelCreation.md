# Tvorba levelů

Jak vytvořit vlastní level/mapu pro hru.

Levely jsou vytvářeny pomocí programu **Tiled**  
a ukládají se jako `.tmj` soubory do:

`src/main/resources/Story/{název chapteru}/{den}/maps/`

---

## 1. Umístění levelů

Každý level patří do konkrétní kapitoly a dne.

Struktura složek:

```text
src/main/resources/Story/<KAPITOLA>/<DEN>/maps/
```

```text
src/main/resources/Story/PROLOGUE/Day1/maps/
src/main/resources/Story/PROLOGUE/Day2/maps/
src/main/resources/Story/CHAPTER1/Day1/maps/
```

Do složky `maps` se ukládají mapy vytvořené v Tiled editoru:

```text
MyDorm1.tmj
hallway.tmj
```

---

## 2. Názvy kapitol

Názvy složek musí odpovídat enumu:

```java
public enum Chapter {
    PROLOGUE,
    CHAPTER1,
    CHAPTER2,
    CHAPTER3,
    CHAPTER4,
    CHAPTER5,
    CHAPTER6
}
```

Správně:

```text
PROLOGUE
CHAPTER1
CHAPTER2
```

Špatně:

```text
Chapter1
chapter1
CHAPTER_1
```

Pokud se název neshoduje s enumem, hra mapu nenajde.

## 3. Struktura jednoho dne

Každý den musí obsahovat minimálně složku maps.

Struktura:

```text
Day1/
    maps/
    dialogues/
```

Příklad:

```text
src/main/resources/Story/PROLOGUE/Day1/
    maps/
        MyDorm1.tmj
        hallway.tmj
    dialogues/
        dialogue.json
        dialogue2.json
```

## 4. Vytvoření mapy v Tiled

Nastavení:

typ: orthogonal
tile size: např. 16×16
formát: .tmj

Uložení:

```text
src/main/resources/Story/PROLOGUE/Day1/maps/MyDorm1.tmj
```

## 5. Tilesety

Tilesety jsou uložené zde:

```text
src/main/resources/GameAssets/Tilesets/
```

Každý .tsx musí mít odpovídající .png.

Příklad:

```text
Roomsfloor.tsx -> room.png
walls.tsx      -> walls.png
doors.tsx      -> doors.png
```

Cesta z mapy:

```text
../../../../GameAssets/Tilesets/Roomsfloor.tsx
```

## 6. Vrstvy mapy

Mapa obsahuje:

tile vrstvy – pozadí
object vrstvy – herní objekty

## 7. Tile vrstvy

Slouží k vykreslení statického pozadí.

Příklady:

floor
walls
decorations

## 8. Object vrstva

Doporučený název:

```text
objects
```

Každý objekt musí mít type.

Typy:

WALL

DOOR

NPC

ITEM

BED

DIALOGUE

## 9. Typy objektů

## WALL

Kolizní objekt.

```text
type = WALL
```

Nemá povinné vlastnosti.

## DOOR

Přechod mezi mapami.

```text
type = DOOR
```

Vlastnosti:

```text
-targetmapID
-targetXpos
-targetYpos
-locked
-requiredItemName
-lockedDialogue
```
Příklad:


targetmapID = hallway
targetXpos = 5
targetYpos = 7
locked = true
requiredItemName = Dorm Key
lockedDialogue = /Story/PROLOGUE/Day1/dialogues/door_locked.json


## NPC

Postava s dialogem.

```text
type = NPC
```

Vlastnosti:
```text
name

-dialogue
-requiredItems
-missingDialogue
```
Struktura sprite složky:

```text
src/main/resources/sprites/characters/Shuichi Saihara/
    STILL.png
    WALK1.png
    WALK2.png
    HAPPY.png
    SPECIAL.png
```

## ITEM

Předmět k sebrání.

```text
type = ITEM
```

Vlastnosti:

```text
name = Dorm Key
itemtype = KEY
image = /GameAssets/HUD/key_dorm.png
```

## BED

Ukončení dne.

```text
type = BED
```

Vlastnosti:

```text
-targetXpos
-targetYpos
-DIALOGUE
```
Příklad:

```text
targetXpos = 12
targetYpos = 7
DIALOGUE = /Story/PROLOGUE/Day1/dialogues/bed.json
```

## DIALOGUE

Spustí dialog.

```text
type = DIALOGUE
dialogue = /Story/PROLOGUE/Day1/dialogues/map1.json
```

## 10. Dialogové soubory

Dialogy jsou JSON:

```text
/Story/PROLOGUE/Day1/dialogues/bed.json
```

Příklad:

```json
{
  "lines": [
    {
      "speaker": "Nagito Komaeda",
      "spriteState": "STILL",
      "text": "That was a long day... time to sleep.",
      "type": "NORMAL"
    }
  ]
}
```

## 11. Názvy map

Každá mapa má ID.

Použití:

```text
targetmapID = hallway
```

Musí existovat mapa s ID:

```text
hallway
```

## 12. Startovní mapa dne

Hra hledá:

```text
MyDorm + current_day
```

Příklad:

```text
Day1 → MyDorm1
Day2 → MyDorm2
```

## 13. Přidání nového dne

Příklad: PROLOGUE Day2

Vytvořte složky:

```text
Story/PROLOGUE/Day2/maps/
Story/PROLOGUE/Day2/dialogues/
```

Vytvořte mapu:

```text
MyDorm2.tmj
```

Přidejte další mapy:

```text
hallway.tmj
```

Přidejte dialogy.

Nastavte cesty v Tiled:

```text
/Story/PROLOGUE/Day2/dialogues/bed.json
```

## 14. Přidání nové místnosti

Vytvořte mapu .tmj

Nastavte ID:

```text
library
```

V jiné mapě vytvořte dveře:

```text
targetmapID = library
targetXpos = 3
targetYpos = 5
```

## 15. Přidání zamčených dveří

```text
type = DOOR
targetmapID = hallway
locked = true
requiredItemName = Dorm Key
lockedDialogue = /Story/PROLOGUE/Day1/dialogues/door_locked.json
```

## 16. Přidání předmětu

```text
type = ITEM
name = Dorm Key
itemtype = KEY
image = /GameAssets/HUD/key_dorm.png
```

## 17. Přidání NPC

Složka:

```text
sprites/characters/Jmeno Postavy/
```

Objekt:

```text
type = NPC
name = Jmeno Postavy
spriteFolder = /sprites/characters/Jmeno Postavy
dialogue = /Story/PROLOGUE/Day1/dialogues/jmeno_postavy.json
```

## 18. Časté chyby

Špatný název kapitoly (Chapter1 místo CHAPTER1)

Špatná cesta k dialogu

Chybějící složka dalšího dne

Špatný targetmapID

Špatně pojmenovaný sprite (HAPPY.png musí existovat)

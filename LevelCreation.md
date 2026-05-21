****# Tvorba levelů

Jak vytvořit vlastní level/mapu pro hru. 

Levely jsou vytvářeny pomocí programu **Tiled**
a ukládají se jako `.tmj` soubory do 
složky `src/main/resources/Story/{název chapteru}/{den}/maps/`.

---

## 1. Umístění levelů

Každý level patří do konkrétní kapitoly a dne.

Struktura složek:

src/main/resources/Story/<KAPITOLA>/<DEN>/maps/

Příklad:

src/main/resources/Story/PROLOGUE/Day1/maps/
src/main/resources/Story/PROLOGUE/Day2/maps/
src/main/resources/Story/CHAPTER1/Day1/maps/

Do složky maps se ukládají mapy vytvořené v Tiled editoru.

Příklad:

src/main/resources/Story/PROLOGUE/Day1/maps/MyDorm1.tmj
src/main/resources/Story/PROLOGUE/Day1/maps/hallway.tmj

2. Názvy kapitol

Názvy složek kapitol musí odpovídat enumu Chapter.

Příklad:

public enum Chapter {
    PROLOGUE,
    CHAPTER1,
    CHAPTER2,
    CHAPTER3,
    CHAPTER4,
    CHAPTER5,
    CHAPTER6
}

Správné názvy složek:

PROLOGUE
CHAPTER1
CHAPTER2
CHAPTER3

Špatné názvy složek:

Chapter1
chapter1
CHAPTER_1

Pokud se název složky neshoduje s názvem v enumu, hra mapu nenajde.

3. Struktura jednoho dne

Každý den by měl obsahovat minimálně složku maps.


Struktura:

Day1/
    maps/
    dialogues/

Příklad:

src/main/resources/Story/PROLOGUE/Day1/
    maps/
        MyDorm1.tmj
        hallway.tmj
    dialogues/
        dialogue.json
        dialogue2.json
        dialogue3.json
        dialogue4.json

Složka maps obsahuje mapy.
Složka dialogues obsahuje dialogy používané objekty v mapě.

4. Vytvoření mapy v Tiled

Nastavení:
typ mapy: orthogonal,
tile size: podle tilesetů projektu, například 16x16,
formát uložení: .tmj.

Mapu uložte do odpovídající složky:

src/main/resources/Story/PROLOGUE/Day1/maps/

Například:

MyDorm1.tmj
5. Tilesety

Tilesety jsou uložené ve složce:

src/main/resources/GameAssets/Tilesets/

K tilesetu musí být ve složce souvísející .png

Příklad:

Roomsfloor.tsx -> room.png
walls.tsx -> walls.png
doors.tsx -> doors.png
bedroom.tsx -> bedroom.png

Pokud je mapa uložená zde:

src/main/resources/Story/PROLOGUE/Day1/maps/MyDorm1.tmj

pak cesta:

../../../../GameAssets/Tilesets/Roomsfloor.tsx

vede na:

src/main/resources/GameAssets/Tilesets/Roomsfloor.tsx

6. Vrstvy mapy

Mapa může obsahovat dvě hlavní části:

tile vrstvy,
object vrstvy.

Jsou tam layery ale nejsou řešený, k tomu je potřebná implementace navíc

Tile vrstvy slouží k vykreslení pozadí mapy.

Object vrstvy slouží k vytvoření herních objektů jako:

WALL
DOOR
NPC
ITEM
BED
DIALOGUE

7. Tile vrstvy

Tile vrstvy se vykreslují jako statické pozadí.

Příklad vrstev:

floor
walls
decorations

Tyto vrstvy jsou načteny a vykresleny pomocí BackgroundRenderer.

Pokud se objekt nemá hýbat a nemá mít interakci, může být jen součástí tile vrstvy.

8. Object vrstva

Doporučený název vrstvy:

objects

Každý objekt musí mít nastavený typ.
Typ určuje, jaký Java objekt z něj vznikne.

Příklady typů:

WALL
DOOR
NPC
ITEM
BED
DIALOGUE

Typ musí odpovídat tomu, co očekává MapLoader.

9. Typy objektů
WALL

WALL je kolizní objekt.

Použití:

blokuje pohyb hráče,
nemá dialog,
nemá interakční akci,
používá se pro zdi, překážky nebo nábytek.

V Tiled:

type = WALL

Doporučené vlastnosti:

žádné povinné vlastnosti

Objekt musí mít správnou pozici a velikost, protože podle jeho obdélníku se řeší kolize.

DOOR

DOOR slouží k přechodu mezi mapami.

V Tiled:

type = DOOR

Doporučené vlastnosti:

targetmapID
targetXpos
targetYpos
locked
requiredItemName
lockedDialogue

Příklad:

targetmapID = hallway
targetXpos = 5
targetYpos = 7
locked = true
requiredItemName = Dorm Key
lockedDialogue = /Story/PROLOGUE/Day1/dialogues/door_locked.json

Význam vlastností:

Vlastnost	Význam
targetmapID	ID mapy, kam dveře vedou
targetXpos	X pozice hráče po přechodu
targetYpos	Y pozice hráče po přechodu
locked	určuje, jestli jsou dveře zamčené
requiredItemName	název předmětu potřebného k odemčení
lockedDialogue	dialog zobrazený při zamčených dveřích

Pokud jsou dveře odemčené, hráč se přesune na cílovou mapu.
Pokud jsou zamčené, hra zkontroluje inventář.

NPC

NPC je postava, se kterou může hráč mluvit.

V Tiled:

type = NPC

Doporučené vlastnosti:

name / název objektu. -> Jméno postavy. Používá se také pro načtení složky se sprity.
dialogue -> Název dialogového souboru bez .json.
requiredItems -> Seznam předmětů, které musí hráč mít, aby se spustil hlavní dialog.
missingDialogue -> Dialog, který se spustí, pokud hráč nemá požadované předměty.

Složka se sprity může vypadat takto:

src/main/resources/sprites/characters/Shuichi Saihara/
    STILL.png
    WALK1.png
    WALK2.png
    HAPPY.png
    SPECIAL.png

ITEM

ITEM je předmět, který může hráč sebrat.

V Tiled:

type = ITEM

Doporučené vlastnosti:

name
itemtype
image

Příklad:

name = Dorm Key
itemtype = KEY
image = /GameAssets/HUD/key_dorm.png

Význam vlastností:

name	název předmětu
itemtype	typ předmětu
image	obrázek předmětu

Po interakci se předmět přidá do inventáře hráče.

BED

BED slouží k ukončení dne.

V Tiled:

type = BED

Doporučené vlastnosti:

targetXpos
targetYpos
DIALOGUE

Příklad:

targetXpos = 12
targetYpos = 7
DIALOGUE = /Story/PROLOGUE/Day1/dialogues/bed.json

Význam vlastností:

Vlastnost	Význam
targetXpos	X pozice hráče po načtení dalšího dne
targetYpos	Y pozice hráče po načtení dalšího dne
DIALOGUE	dialog při použití postele

Po interakci s postelí se den zvýší o 1 a načte se další den.

Příklad:

PROLOGUE Day1 → PROLOGUE Day2

Proto musí existovat složka:

src/main/resources/Story/PROLOGUE/Day2/maps
DIALOGUE

DIALOGUE je objekt, který pouze spustí dialog.

V Tiled:

type = DIALOGUE

Doporučené vlastnosti:

dialogue

Příklad:

dialogue = /Story/PROLOGUE/Day1/dialogues/map1.json

Tento typ se hodí například pro:

cedule,
vyšetřovací místa,
popisy objektů,
neviditelné trigger objekty.
10. Dialogové soubory

Dialogy jsou uložené jako JSON ve složce dialogues.

Příklad:

src/main/resources/Story/PROLOGUE/Day1/dialogues/bed.json

Cesta používaná v Tiled:

/Story/PROLOGUE/Day1/dialogues/bed.json

Příklad JSON souboru:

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

Pole:

Pole	Význam
speaker	jméno mluvčího
spriteState	výraz nebo stav spritu
text	text dialogu
type	typ dialogu

11. Názvy map

Každá mapa má svoje ID.
ID mapy se používá například ve dveřích:

targetmapID = hallway

To znamená, že ve hře musí existovat mapa s ID:

hallway

Pokud dveře odkazují na mapu, která neexistuje, přechod nebude fungovat.

12. Startovní mapa dne

Po načtení dne se hra snaží najít startovní mapu podle názvu:

MyDorm + current_day

Příklad:

Day1 → MyDorm1
Day2 → MyDorm2

Pokud tedy vytváříte nový den, doporučené názvy startovních map jsou:

MyDorm1.tmj
MyDorm2.tmj
MyDorm3.tmj

13. Přidání nového dne krok za krokem

Příklad: přidání PROLOGUE Day2.

Vytvořte složky:
src/main/resources/Story/PROLOGUE/Day2/maps/
src/main/resources/Story/PROLOGUE/Day2/dialogues/
V Tiled vytvořte mapu.
Uložte ji například jako:
src/main/resources/Story/PROLOGUE/Day2/maps/MyDorm2.tmj
Přidejte další mapy, například:
hallway.tmj
Přidejte dialogy:
bed.json
door.json
map2.json
V objektech map nastavte správné cesty k dialogům:
/Story/PROLOGUE/Day2/dialogues/bed.json
Spusťte hru a použijte postel z předchozího dne.
14. Přidání nové místnosti
Vytvořte novou .tmj mapu v Tiled.
Uložte ji do složky maps.
Nastavte její ID, například:
library
V jiné mapě vytvořte DOOR.
U dveří nastavte:
targetmapID = library
targetXpos = 3
targetYpos = 5

Po interakci s dveřmi se hráč přesune do nové místnosti.

15. Přidání zamčených dveří
V Tiled vytvořte objekt typu:
DOOR
Nastavte vlastnosti:
targetmapID = hallway
targetXpos = 5
targetYpos = 7
locked = true
requiredItemName = Dorm Key
lockedDialogue = /Story/PROLOGUE/Day1/dialogues/door_locked.json
Vytvořte předmět typu ITEM s názvem:
Dorm Key
Po sebrání klíče hráč může dveře otevřít.

Název předmětu musí odpovídat hodnotě requiredItemName.

16. Přidání předmětu
V Tiled vytvořte objekt typu:
ITEM
Nastavte vlastnosti:
name = Dorm Key
itemtype = KEY
image = /GameAssets/HUD/key_dorm.png
Po interakci se předmět přidá hráči do inventáře.
17. Přidání NPC
Přidejte sprity postavy:
(musí mít složku v characters a všechný emoce které jsou prozatím definované)
src/main/resources/sprites/characters/Jmeno Postavy/
Do složky vložte sprity:
STILL.png
WALK1.png
WALK2.png
HAPPY.png
SPECIAL.png
...
...
další lze přídát, zmenou loaderu a enumu

V Tiled vytvořte objekt typu:
NPC
Nastavte vlastnosti:
name = Jmeno Postavy
spriteFolder = /sprites/characters/Jmeno Postavy
dialogue = /Story/PROLOGUE/Day1/dialogues/jmeno_postavy.json
Vytvořte dialogový JSON soubor.
18. Časté chyby při tvorbě levelů
Špatný název kapitoly

Špatně:

Chapter1

Správně:

CHAPTER1
Špatná cesta k dialogu

Špatně:

src/main/resources/Story/PROLOGUE/Day1/dialogues/bed.json

V Tiled používejte:

/Story/PROLOGUE/Day1/dialogues/bed.json
Chybějící složka dalšího dne

Pokud postel přepne z Day1 na Day2, musí existovat:

src/main/resources/Story/PROLOGUE/Day2/maps
Špatný targetmapID

Pokud dveře mají:

targetmapID = hallway

musí existovat mapa s ID:

hallway
Špatně pojmenovaný sprite

Pokud NPC používá:

spriteState = HAPPY

musí existovat:

HAPPY.png

Používejte resource cesty:

/Story/...
/sprites/...
/GameAssets/...
19. Doporučený test levelu

Po vytvoření levelu zkontrolujte:

mapa se načte,
tilesety se zobrazí,
hráč se objeví na správné mapě,
kolize fungují,
dveře přepínají mapy,
zamčené dveře kontrolují item,
NPC spouští dialog,
item jde sebrat,
postel posune den,
další den má existující složku maps.
Hrá je rozdělená na jednotlivé vrstvy

Vrstvy:

1. Model

Obsahuje herní stav a pravidla:

GameWorld - centrální stav hry
GameMap - mapa a kolize
GameMapObject - objekty (Wall, Door, Item)
Player, NPC - postavy
Interaction, Interactable

2. View, neboli UI (vykreslování)

Zajišťuje zobrazení hry:

GameView – hlavní vykreslovací třída
BackgroundRenderer - statické pozadí (mapa)
DynamicRenderer - dynamické objekty (hráč, interakce)
UIRenderer (jeste není jí struktura) - UI a dialogy

3. Controller

Zpracování vstupu uživatele:

GameKeyboardController - pohyb hráče a interakce
GameOnReleasedController - zastavení pohybu

4. Loadery

Načítání dat ze souborů:

TiledLoader, MapLoader - načítání map
DialogueLoader - načítání dialogů z JSON
TrialLoader – načítání trial scén z JSON

5. Dialogue systém
DialogueScene - jedna konverzace
DialogueLine - jedna replika
DialogueManager - manažer toku konverzaci

6. Trial systém

TrialManager - řízení soudu
TrialData, TrialStep - struktura trialu
NonStopDebate - minihra
Evidence, TruthBullet - důkazy

Hra je také rozdělená na stavy

Možné stavy:
EXPLORATION
DIALOGUE
INVESTIGATION
TRIAL

Popis stavů:

EXPLORATION
hráč se pohybuje po mapě
může interagovat s objekty
aktivují se dialogy nebo jiné interakce

DIALOGUE
zobrazuje se konverzace
hráč postupuje mezi replikami
po skončení návrat do EXPLORATION

INVESTIGATION
hráč hledá důkazy
sbírá Evidence

TRIAL
probíhá soudní fáze
střídání dialogů a Nonstop Debate
používají se TruthBullet

Byly pouzíté nasledující knihovny:
-Gson (pro parse JSON)
-Jsoup (pro praci s .tsx (XML) soubory)
-JavaFX (pro UI)
-Canvas

Mapy jsou dělany v Tiled Map Editor


V posledním manualu bude uveden způsob vytvaření svých vlastních příběhu, zatím mapy a příběh dělá autor

Classovy diagram lze najit v repozitaží (diagram.png)

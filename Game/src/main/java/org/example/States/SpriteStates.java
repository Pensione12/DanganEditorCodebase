package org.example.States;

import org.example.Map.Characters.GameMapCharacter;

/*
* enum SpriteStates containing various tags to refer, when
* choosing sprite for walking, staying still, or dialogue poses.
*/
public enum SpriteStates extends GameMapCharacter {
    STILL,
    WALK1,
    WALK2,

    SAD,
    HAPPY,
    SCARED,
    EXCITED,
    CONFUSED,
    NORMAL,
    SPECIAL,
}



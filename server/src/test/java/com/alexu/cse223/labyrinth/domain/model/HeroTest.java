package com.alexu.cse223.labyrinth.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeroTest {

    private static final Position START = new Position(1, 1);

    @Test
    void newHero_hasStartLivesAndStartPosition() {
        Hero hero = new Hero(START);
        assertEquals(Hero.START_LIVES, hero.lives());
        assertEquals(START, hero.position());
        assertTrue(hero.isAlive());
    }

    @Test
    void gainLife_addsOne() {
        Hero hero = new Hero(START);
        hero.loseLife();
        hero.gainLife();
        assertEquals(Hero.START_LIVES, hero.lives());
    }

    @Test
    void gainLife_isCappedAtMaxLives() {
        Hero hero = new Hero(START);
        for (int i = 0; i < Hero.MAX_LIVES + 5; i++) {
            hero.gainLife();
        }
        assertEquals(Hero.MAX_LIVES, hero.lives());
    }

    @Test
    void gainLife_atMaxLives_hasNoEffect() {
        Hero hero = new Hero(START);
        while (hero.lives() < Hero.MAX_LIVES) {
            hero.gainLife();
        }
        hero.gainLife();
        assertEquals(Hero.MAX_LIVES, hero.lives());
    }

    @Test
    void loseLife_removesOne() {
        Hero hero = new Hero(START);
        hero.loseLife();
        assertEquals(Hero.START_LIVES - 1, hero.lives());
        assertTrue(hero.isAlive());
    }

    @Test
    void loseLife_diesAtZero() {
        Hero hero = new Hero(START);
        for (int i = 0; i < Hero.START_LIVES; i++) {
            hero.loseLife();
        }
        assertEquals(0, hero.lives());
        assertFalse(hero.isAlive());
    }

    @Test
    void loseLife_neverGoesBelowZero() {
        Hero hero = new Hero(START);
        for (int i = 0; i < Hero.START_LIVES + 3; i++) {
            hero.loseLife();
        }
        assertEquals(0, hero.lives());
    }

    @Test
    void moveTo_changesPosition() {
        Hero hero = new Hero(START);
        hero.moveTo(new Position(2, 1));
        assertEquals(new Position(2, 1), hero.position());
    }

    @Test
    void respawnAt_movesButKeepsLives() {
        Hero hero = new Hero(START);
        hero.moveTo(new Position(5, 5));
        hero.loseLife();
        hero.respawnAt(START);
        assertEquals(START, hero.position());
        assertEquals(Hero.START_LIVES - 1, hero.lives());
    }

    @Test
    void constructor_rejectsNullStart() {
        assertThrows(NullPointerException.class, () -> new Hero(null));
    }
}
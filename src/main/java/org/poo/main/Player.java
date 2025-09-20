package org.poo.main;

import org.poo.fileio.CardInput;

import java.util.ArrayList;

/**
 * Reprezinta fiecare jucator care ia parte la joc.
 */
public class Player {
    private boolean index;
    private ArrayList<CardInput> deck;
    private ArrayList<CardInput> hand;
    private CardInput hero;
    private int mana;

    /**
     * Construieste un Player nou.
     *
     * @param index indicele (player unu sau doi)
     * @param deck pachetul
     * @param hand mana jucatorului
     * @param hero eroul jucatorului
     * @param mana mana de inceput
     */
    public Player(final boolean index,
                  final ArrayList<CardInput> deck,
                  final ArrayList<CardInput> hand,
                  final CardInput hero,
                  final int mana) {
        this.index = index;
        this.deck = deck;
        this.hand = hand;
        this.hero = hero;
        this.mana = 1;
    }

    /**
     * Indicele jucatorului
     *
     * @return daca este jucator unu.
     */
    public boolean isIndex() {
        return index;
    }

    /**
     * Seteaza indicele jucatorului.
     *
     * @param index indicele jucatorului
     */
    public void setIndex(final boolean index) {
        this.index = index;
    }

    /**
     * Ia pachetul jucatorului
     *
     * @return pachetul.
     */
    public ArrayList<CardInput> getDeck() {
        return deck;
    }

    /**
     * Seteaza un pachet de carti
     *
     * @param deck pachetul jucatorului
     */
    public void setDeck(final ArrayList<CardInput> deck) {
        this.deck = deck;
    }

    /**
     * Returneaza mana jucatorlui
     *
     * @return mana jucatorului.
     */
    public ArrayList<CardInput> getHand() {
        return hand;
    }

    /**
     * Seteaza mana jucatorului
     *
     * @param hand
     */
    public void setHand(final ArrayList<CardInput> hand) {
        this.hand = hand;
    }

    /**
     * Returneaza eroul jucatorului
     *
     * @return eroul jucatorului.
     */
    public CardInput getHero() {
        return hero;
    }

    /**
     * Seteaza eroul jucatorului
     *
     * @param hero
     */
    public void setHero(final CardInput hero) {
        this.hero = hero;
    }

    /**
     *  Returneaza mana curenta a jucatorului
     *
     * @return valoarea de mana
     */
    public int getMana() {
        return mana;
    }

    /**
     * Seteaza mana playerului
     *
     * @param mana
     */
    public void setMana(final int mana) {
        this.mana = mana;
    }
}

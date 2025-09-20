package org.poo.main;

import org.poo.fileio.CardInput;

import static org.poo.main.Constants.FIVE;
import static org.poo.main.Constants.FOUR;

public class CardTable {
    CardInput[][] grid = new CardInput[FOUR][FIVE]; //campul de joc
    int[] rowCapacity = new int[FOUR]; //capacitatea fiecarui rand pentru carti
    int[] rowTanks = new int[FIVE]; //cate tankuri are fiecare rand

    public CardTable() {
        for (int i = 0; i < FOUR; i++) {
            this.rowCapacity[i] = FIVE;
            this.rowTanks[i] = 0;
            for (int j = 0; j < FIVE; j++) {
                this.grid[i][j] = null;
            }
        }
    }

    //this function does some stuff
    public void putCard(final CardInput card, final int row,
                        final int col) {
        grid[row][col] = card;
        rowCapacity[row]--;
        if (card.getName().equals("Goliath")) {
            rowTanks[row] += 1;
        }
        if (card.getName().equals("Warden")) {
            rowTanks[row] += 1;
        }
    }

    public void removeCard(final int row, final int col) { //dfdf
        if (grid[row][col].getName() == "Goliath") {
            rowTanks[row] -= 1;
        }
        if (grid[row][col].getName() == "Warden") {
            rowTanks[row] -= 1;
        }
        grid[row][col] = null;
        for (int i = col; i < FOUR; i++) {
            grid[row][i] = grid[row][i + 1];
        }
        grid[row][FOUR] = null;
        rowCapacity[row]++;
    }
}

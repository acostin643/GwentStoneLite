package org.poo.main;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import org.poo.fileio.*;

import java.util.ArrayList;
import java.util.Random;

import static java.util.Collections.shuffle;
import static org.poo.main.Constants.*;

/**
 * Clasa Flow administreaza descurgerea jocului
 * si se asigura de prepararea mesei, eroilor, jucatorilor etc.
 */
public class Flow {
	private static DecksInput playerOneDecks;
	private static DecksInput playerTwoDecks;
	private static ArrayList<GameInput> games;
	private static int playerOneDeckIdx;
	private static int playerTwoDeckIdx;
	private static int playerOneNrCardsInDeck;
	private static int playerTwoNrCardsInDeck;
	static int turn;
	static int currentPlayer;
	static CardInput playerOneHero;
	static CardInput playerTwoHero;
	static CardTable cardTable = new CardTable();
	private static boolean gameIsOver = false;
	private static CaseHandler CaseHandler;

	/**
	 *
	 * @return true daca a fost omorat un erou,
	 * false altfel.
	 */
	public static boolean isGameIsOver() {
		return gameIsOver;
	}

	/**
	 * @param gameIsOver true sau fals in cazul uciderii unui erou.
	 */
	public static void setGameIsOver(boolean gameIsOver) {
		Flow.gameIsOver = gameIsOver;
	}

	/**
	 *
	 * @return eroul jucatorului.
	 */
	public static CardInput getPlayerOneHero() {
		return playerOneHero;
	}

	/**
	 *
	 * @param playerOneHero .
	 */
	public static void setPlayerOneHero(CardInput playerOneHero) {
		Flow.playerOneHero = playerOneHero;
	}

	/**
	 *
	 * @return eroul jucatorului doi.
	 */
	public static CardInput getPlayerTwoHero() {
		return playerTwoHero;
	}

	/**
	 * @param playerTwoHero .
	 */
	public static void setPlayerTwoHero(CardInput playerTwoHero) {
		Flow.playerTwoHero = playerTwoHero;
	}

	/**
	 * @return masa de joc.
	 */
	public static CardTable getCardTable() {
		return cardTable;
	}

	/**
	 * Seteaza masa de joc
	 *
	 * @param cardTable .
	 */
	public static void setCardTable(CardTable cardTable) {
		Flow.cardTable = cardTable;
	}

	/**
	 * Se seteaza masa de joc pentru inceput.
	 * @param startGame .
	 */
	public static void preparation(final StartGameInput startGame) {
		playerOneDeckIdx = startGame.getPlayerOneDeckIdx();
		playerTwoDeckIdx = startGame.getPlayerTwoDeckIdx();
		playerOneHero = startGame.getPlayerOneHero();
		playerTwoHero = startGame.getPlayerTwoHero();
		playerOneHero.setHealth(THIRTY);
		playerTwoHero.setHealth(THIRTY);
		turn = 2;
		currentPlayer = startGame.getStartingPlayer();
		cardTable = new CardTable();
		gameIsOver = false;
	}

	/**
	 * Se verifica daca este tank cardul primit ca parametrul
	 * @param card cardul care trebuie verificat.
	 * @return true daca este tank, false altfel.
	 */
	public static boolean isTank(final CardInput card) {
		return card.getName().equals("Goliath") || card.getName().equals("Warden");
	}

	/**
	 * Verifica daca un atac este valid.
	 *
	 * @param attacker coordonatele atacatorului.
	 * @param victim coordonatele victimei.
	 * @return codul atacului:
	 *         0 pentru valid, 1 pentru friendly fire,
	 *         2 pentru tank neatacat, 3 pentru frozen,
	 *         4 pentru utilizat.
	 */
	public static int validateAttack(final Coordinates attacker, final Coordinates victim) {
		if (cardTable.grid[attacker.getX()][attacker.getY()] == null) {
			return 1;
		}
		if (cardTable.grid[victim.getX()][victim.getY()] == null) {
			return 1;
		}

		boolean attackerOnPlayerTwoSide = attacker.getX() <= 1;
		boolean victimOnPlayerTwoSide = victim.getX() <= 1;

		if (attackerOnPlayerTwoSide) {
			if (victimOnPlayerTwoSide) {
				return 1;
			}
			if ((cardTable.rowTanks[2] > 0 || cardTable.rowTanks[THREE] > 0)
					&& !isTank(cardTable.grid[victim.getX()][victim.getY()])) {
				return 2;
			}
		} else {
			if (!victimOnPlayerTwoSide) {
				return 1;
			}
			if ((cardTable.rowTanks[0] > 0
					|| cardTable.rowTanks[1] > 0)
					&& !isTank(cardTable.grid[victim.getX()][victim.getY()])) {
				return 2;
			}
		}

		if (cardTable.grid[attacker.getX()][attacker.getY()].isFrozen()) {
			return THREE;
		}

		if (cardTable.grid[attacker.getX()][attacker.getY()].isUsed()) {
			return FOUR;
		}

		return 0;
	}

	/**
	 * Verifica daca utilizarea unei abilitati este valida.
	 *
	 * @param attacker coordonatele atacatorului.
	 * @param victim coordonatele victimei.
	 * @return codul utilizarii:
	 *         0 pentru valid, 1 pentru atac invalid,
	 *         2 pentru tank neatacat,
	 *         3 pentru frozen, 4 pentru used,
	 *         5 pentru abilitate friendly folosita pe un inamic
	 *         6 pentru victima inexistenta,
	 *
	 */
	public static int validateAbility(final Coordinates attacker, final Coordinates victim) {
		if (cardTable.grid[attacker.getX()][attacker.getY()] == null) {
			return 1;
		}
		if (cardTable.grid[victim.getX()][victim.getY()] == null) {
			return SIX;
		}

		CardInput attackerCard = cardTable.grid[attacker.getX()][attacker.getY()];
		CardInput victimCard = cardTable.grid[victim.getX()][victim.getY()];

		if (attackerCard.isFrozen()) {
			return THREE;
		}
		if (attackerCard.isUsed()) {
			return FOUR;
		}
		if (!attackerCard.getName().equals("Disciple")) {
			boolean attackerOnPlayerTwoSide = attacker.getX() <= 1;
			boolean victimOnPlayerTwoSide = victim.getX() <= 1;

			if (attackerOnPlayerTwoSide) {
				if (victimOnPlayerTwoSide) {
					return 1;
				}
				if ((cardTable.rowTanks[2] > 0 || cardTable.rowTanks[THREE] > 0)
&& !isTank(cardTable.grid[victim.getX()][victim.getY()])) {
					return 2;
				}
			} else {
				if (!victimOnPlayerTwoSide) {
					return 1;
				}
				if ((cardTable.rowTanks[0] > 0 || cardTable.rowTanks[1] > 0)
&& !isTank(cardTable.grid[victim.getX()][victim.getY()])) {
					return 2;
				}
			}
		} else {
			boolean attackerOnPlayerTwoSide = attacker.getX() <= 1;
			boolean victimOnPlayerTwoSide = victim.getX() <= 1;

			if (attackerOnPlayerTwoSide != victimOnPlayerTwoSide) {
				return FIVE;
			}
		}

		return 0;
	}

	/**
	 * Functia pentru procesarea datelor
	 *
	 * @param inputData informatia de input.
	 * @param output datele de output.
	 */
	public static void processGame(final Input inputData, final ArrayNode output) {
		ObjectMapper objectMapper = new ObjectMapper();
		playerOneDecks = inputData.getPlayerOneDecks();
		playerTwoDecks = inputData.getPlayerTwoDecks();
		playerOneNrCardsInDeck = playerOneDecks.getNrCardsInDeck();
		playerTwoNrCardsInDeck = playerTwoDecks.getNrCardsInDeck();
		games = inputData.getGames();

		for (GameInput game : games) {
			StartGameInput startGame = game.getStartGame();
			preparation(startGame);

			long shuffleSeed = startGame.getShuffleSeed();
			Random randomPlayerOne = new Random(shuffleSeed);
			Random randomPlayerTwo = new Random(shuffleSeed);

			ArrayList<CardInput> playerOneDeck =
new ArrayList<>(playerOneDecks.getDecks().get(playerOneDeckIdx));
			ArrayList<CardInput> playerTwoDeck =
new ArrayList<>(playerTwoDecks.getDecks().get(playerTwoDeckIdx));

			// se amesteca pachetele
			shuffle(playerOneDeck, randomPlayerOne);
			shuffle(playerTwoDeck, randomPlayerTwo);

			ArrayList<CardInput> playerOneHand = new ArrayList<>();
			ArrayList<CardInput> playerTwoHand = new ArrayList<>();

			//se trage prima carte
			if (playerOneDeck != null) {
				playerOneHand.add(playerOneDeck.get(0));
				playerOneDeck.remove(0);
			}

			if (playerTwoDeck != null) {
				playerTwoHand.add(playerTwoDeck.get(0));
				playerTwoDeck.remove(0);
			}

			Player playerOne = new Player(false, playerOneDeck,
					playerOneHand, playerOneHero, 1);
			Player playerTwo = new Player(true, playerTwoDeck,
					playerTwoHand, playerTwoHero, 1);

			ArrayList<ActionsInput> actions = game.getActions();
			for (ActionsInput action : actions) {
				// se gestioneaza fiecare actiune
				if (action.getCommand().equals("getPlayerDeck")) {
CaseHandler.handleGetPlayerDeck(action, output, playerOneDeck, playerTwoDeck, objectMapper);
				}

				if (action.getCommand().equals("getPlayerHero")) {
CaseHandler.handleGetPlayerHero(action, output, objectMapper);
				}

				if (action.getCommand().equals("getPlayerTurn")) {
CaseHandler.handleGetPlayerTurn(action, output, objectMapper);
				}

				if (action.getCommand().equals("endPlayerTurn") && !gameIsOver) {
CaseHandler.handleEndPlayerTurn(playerOne, playerTwo, playerOneDeck, playerTwoDeck,
		playerOneHand, playerTwoHand);
				}

				if (action.getCommand().equals("placeCard") && !gameIsOver) {
CaseHandler.handlePlaceCard(action, playerOne, playerTwo, playerOneDeck, playerTwoDeck,
		playerOneHand, playerTwoHand, objectMapper, output);
				}

				if (action.getCommand().equals("getCardsOnTable")) {
CaseHandler.handleGetCardsOnTable(objectMapper, output);
				}

				if (action.getCommand().equals("getFrozenCardsOnTable")) {
CaseHandler.handleGetFrozenCardsOnTable(action, objectMapper, output);
				}

				if (action.getCommand().equals("getCardsInHand")) {
CaseHandler.handleGetCardsInHand(objectMapper, action, playerOneHand, playerTwoHand, output);
				}

				if (action.getCommand().equals("getPlayerMana")) {
CaseHandler.handleGetPlayerMana(action, objectMapper, playerOne, playerTwo, output);
				}

				if (action.getCommand().equals("cardUsesAttack") && !gameIsOver) {
CaseHandler.handleCardUsesAttack(action, objectMapper, output);
				}

				if (action.getCommand().equals("getCardAtPosition")) {
CaseHandler.handleGetCardAtPosition(action, objectMapper, output);
				}

				if (action.getCommand().equals("cardUsesAbility") && !gameIsOver) {
CaseHandler.handleCardUsesAbility(action, objectMapper, output);
				}

				if (action.getCommand().equals("useAttackHero") && !gameIsOver) {
CaseHandler.handleUseAttackHero(action, playerOne, playerTwo, objectMapper, output);
				}

				if (action.getCommand().equals("useHeroAbility") && !gameIsOver) {
CaseHandler.handleUseHeroAbility(action, playerOne, playerTwo, objectMapper, output);
				}
			}
		}
	}
}

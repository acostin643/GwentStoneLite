package org.poo.main;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.poo.fileio.ActionsInput;
import org.poo.fileio.CardInput;
import org.poo.fileio.Coordinates;

import java.util.ArrayList;

import static org.poo.main.Constants.FOUR;
import static org.poo.main.Constants.SIX;
import static org.poo.main.Constants.FIVE;
import static org.poo.main.Constants.TEN;
import static org.poo.main.Constants.THREE;
import static org.poo.main.Flow.playerOneHero;
import static org.poo.main.Flow.playerTwoHero;
import static org.poo.main.Flow.currentPlayer;
import static org.poo.main.Flow.turn;
import static org.poo.main.Flow.cardTable;
import static org.poo.main.Flow.validateAttack;
import static org.poo.main.Flow.validateAbility;
import static org.poo.main.Flow.setGameIsOver;


class CaseHandler {
	static void handleGetPlayerDeck(final ActionsInput action, final ArrayNode output,
	                                final ArrayList<CardInput> playerOneDeck,
	                                final ArrayList<CardInput> playerTwoDeck,
	                                final ObjectMapper objectMapper) {
		if (action.getCommand().equals("getPlayerDeck")) {
			int playerIdx = action.getPlayerIdx();
			//System.out.println(playerIdx);
			ObjectNode objectNode = objectMapper.createObjectNode();
			objectNode.put("command", "getPlayerDeck");
			objectNode.put("playerIdx", playerIdx);
			ArrayNode cardsArray = objectMapper.createArrayNode();
			ArrayList<CardInput> chosenDeck;
			if (playerIdx == 1) {
				// se verifica al carui jucator trebuie pachetul afisat
				chosenDeck = playerOneDeck;
			} else {
				chosenDeck = playerTwoDeck;
			}

			for (CardInput card : chosenDeck) {
				//System.out.println(card.getName());
				ObjectNode cardNode = objectMapper.createObjectNode();
				cardNode.put("mana", card.getMana());
				cardNode.put("attackDamage", card.getAttackDamage());
				cardNode.put("health", card.getHealth());
				cardNode.put("description", card.getDescription());

				ArrayNode colorsArray = objectMapper.createArrayNode();
				for (String color : card.getColors()) {
					colorsArray.add(color);
				}
				cardNode.set("colors", colorsArray);
				cardNode.put("name", card.getName());
				cardsArray.add(cardNode);
			}
			objectNode.set("output", cardsArray);
			output.add(objectNode);
		}
	}

	static void handleGetPlayerHero(final ActionsInput action,
	                                final ArrayNode output,
	                                final ObjectMapper objectMapper) {
		int playerIdx = action.getPlayerIdx();
		ObjectNode objectNode = objectMapper.createObjectNode();
		objectNode.put("command", "getPlayerHero");
		objectNode.put("playerIdx", playerIdx);

		CardInput chosenHero;
		if (playerIdx == 1) { // se verifica al carui jucator trebuie eroul afisat
			chosenHero = playerOneHero;
		} else {
			chosenHero = playerTwoHero;
		}
		// se completeaza campurile corespunzatoare
		ObjectNode heroNode = objectMapper.createObjectNode();
		heroNode.put("mana", chosenHero.getMana());
		heroNode.put("description", chosenHero.getDescription());
		ArrayNode colors = objectMapper.createArrayNode();
		for (String color : chosenHero.getColors()) {
			colors.add(color);
		}
		heroNode.set("colors", colors);
		heroNode.put("name", chosenHero.getName());
		heroNode.put("health", chosenHero.getHealth());
		objectNode.set("output", heroNode);
		output.add(objectNode);
	}

	static void handleGetPlayerTurn(final ActionsInput action, final ArrayNode output,
	                                final ObjectMapper objectMapper) {
		ObjectNode objectNode = objectMapper.createObjectNode();
		objectNode.put("command", "getPlayerTurn");
		objectNode.put("output", currentPlayer);
		output.add(objectNode);
	}

	static void handleEndPlayerTurn(final Player playerOne,
	                                final Player playerTwo,
	                                final ArrayList<CardInput> playerOneDeck,
	                                final ArrayList<CardInput> playerTwoDeck,
	                                final ArrayList<CardInput> playerOneHand,
	                                final ArrayList<CardInput> playerTwoHand) {
		int unfreezeRow1;
		int unfreezeRow2;
		//daca jucatorul 2 este cel curent, i se dezgheata lui randurile
		//analog pentru jucatorul 1
		if (currentPlayer == 2) {
			currentPlayer = 1;
			unfreezeRow1 = 0;
			unfreezeRow2 = 1;
		} else {
			currentPlayer = 2;
			unfreezeRow1 = 2;
			unfreezeRow2 = THREE;
		}
		turn += 1;
		// daca amandoi jucatorii si-au terminat randul, se trece la tura urmatoare
		if (turn % 2 == 0 && turn / 2 <= TEN) {
			playerOne.setMana(playerOne.getMana() + turn / 2);
			playerTwo.setMana(playerTwo.getMana() + turn / 2);
			if (playerOneDeck.size() > 0) {
				playerOneHand.add(playerOneDeck.get(0));
				playerOneDeck.remove(0);
			}
			if (playerTwoDeck.size() > 0) {
				playerTwoHand.add(playerTwoDeck.get(0));
				playerTwoDeck.remove(0);
			}
		}
		// se "dezutilizeaza" fiecare carte plus eroii
		playerOneHero.setUsed(false);
		playerTwoHero.setUsed(false);
		for (int i = 0; i < FOUR; i++) {
			for (int j = 0; j < FIVE - cardTable.rowCapacity[i]; j++) {
				cardTable.grid[i][j].setUsed(false);
			}
		}
		for (int i = unfreezeRow1; i <= unfreezeRow2; i++) {
			for (int j = 0; j < FIVE - cardTable.rowCapacity[i]; j++) {
				cardTable.grid[i][j].setFrozen(false);
			}
		}
	}

	static void handlePlaceCard(final ActionsInput action,
	                            final Player playerOne,
	                            final Player playerTwo,
	                            final ArrayList<CardInput> playerOneDeck,
	                            final ArrayList<CardInput> playerTwoDeck,
	                            final ArrayList<CardInput> playerOneHand,
	                            final ArrayList<CardInput> playerTwoHand,
	                            final ObjectMapper objectMapper,
	                            final ArrayNode output) {
		int handIdx = action.getHandIdx();
		Player chosenPlayer;
		ArrayList<CardInput> chosenDeck;
		ArrayList<CardInput> chosenHand;
		CardInput chosenCard;
		if (currentPlayer == 1) {
			chosenPlayer = playerOne;
			chosenDeck = playerOneDeck;
			chosenHand = playerOneHand;
			if (chosenHand.size() < action.getHandIdx() + 1 || playerOneHand == null) {
				return; // daca nu exista cartea
			}
			chosenCard = chosenHand.get(handIdx);
		} else {
			chosenPlayer = playerTwo;
			chosenDeck = playerTwoDeck;
			chosenHand = playerTwoHand;
			if (playerTwoHand.size() < action.getHandIdx() + 1
					|| playerTwoHand == null) {
				return;
			}
			chosenCard = chosenHand.get(handIdx);
		}
		if (chosenCard.getMana() <= chosenPlayer.getMana()) {
			int row = 2; // randul din fata
			if (chosenCard.getName().equals("Sentinel")
					|| chosenCard.getName().equals("Berserker")
					|| chosenCard.getName().equals("The Cursed One")
					|| chosenCard.getName().equals("Disciple")) {
				row = THREE; // randul din spate
			}
			if (currentPlayer == 2) {
				// s-a ales initial pentru jucatorul 1;
				// daca jucatorul curent este al doilea,
				// se schimba corespunzator randurile
				if (row == 2) {
					row = 1;
				} else {
					row = 0;
				}
			}
			if (cardTable.rowCapacity[row] > 0) {
				chosenCard.setUsed(false);
				cardTable.putCard(chosenCard, row,
						FIVE - cardTable.rowCapacity[row]);
				chosenHand.remove(handIdx);
				chosenPlayer.setMana(chosenPlayer.getMana() - chosenCard.getMana());
			} else { // randul nu mai are capacitate
				ObjectNode objectNode = objectMapper.createObjectNode();
				objectNode.put("command", "placeCard");
				objectNode.put("handIdx", action.getHandIdx());
				objectNode.put("error",
						"Cannot place card on table since row is full.");
				output.add(objectNode);
			}
		} else {
			ObjectNode objectNode = objectMapper.createObjectNode();
			objectNode.put("command", "placeCard");
			objectNode.put("handIdx", action.getHandIdx());
			objectNode.put("error",
					"Not enough mana to place card on table.");
			output.add(objectNode);
		}
	}

	static void handleGetCardsOnTable(final ObjectMapper objectMapper,
	                                  final ArrayNode output) {
		ObjectNode objectNode = objectMapper.createObjectNode();
		objectNode.put("command", "getCardsOnTable");
		ArrayNode arrayNode = objectMapper.createArrayNode();
		for (int i = 0; i < FOUR; i++) {
			ArrayNode rowArray = objectMapper.createArrayNode();
			for (int j = 0; j < FIVE; j++) {
				if (cardTable.grid[i][j] != null) {
					ObjectNode cardNode = objectMapper.createObjectNode();
					CardInput card = cardTable.grid[i][j];
					cardNode.put("mana", card.getMana());
					cardNode.put("attackDamage", card.getAttackDamage());
					cardNode.put("health", card.getHealth());
					cardNode.put("description", card.getDescription());
					cardNode.put("name", card.getName());

					ArrayNode colorsArray = objectMapper.createArrayNode();
					for (String color : card.getColors()) {
						colorsArray.add(color);
					}
					cardNode.set("colors", colorsArray);

					rowArray.add(cardNode);
				}
			}
			arrayNode.add(rowArray);
		}
		objectNode.set("output", arrayNode);
		output.add(objectNode);
	}

	static void handleGetFrozenCardsOnTable(final ActionsInput action,
	                                        final ObjectMapper objectMapper,
	                                        final ArrayNode output) {
		// acelasi principiu ca la getCardsOnTable doar ca se afiseaza doar acelea inghetate
		ObjectNode objectNode = objectMapper.createObjectNode();
		objectNode.put("command", "getFrozenCardsOnTable");
		ArrayNode arrayNode = objectMapper.createArrayNode();
		for (int i = 0; i < FOUR; i++) {
			//ArrayNode rowArray = objectMapper.createArrayNode();
			for (int j = 0; j < FIVE; j++) {
				if (cardTable.grid[i][j] != null
						&& cardTable.grid[i][j].isFrozen()) {
					ObjectNode cardNode = objectMapper.createObjectNode();
					CardInput card = cardTable.grid[i][j];
					cardNode.put("mana", card.getMana());
					cardNode.put("attackDamage", card.getAttackDamage());
					cardNode.put("health", card.getHealth());
					cardNode.put("description", card.getDescription());
					cardNode.put("name", card.getName());

					ArrayNode colorsArray = objectMapper.createArrayNode();
					for (String color : card.getColors()) {
						colorsArray.add(color);
					}
					cardNode.set("colors", colorsArray);

					arrayNode.add(cardNode);
				}
			}
		}
		objectNode.set("output", arrayNode);
		output.add(objectNode);
	}

	static void handleGetCardsInHand(final ObjectMapper objectMapper,
	                                 final ActionsInput action,
	                                 final ArrayList<CardInput> playerOneHand,
	                                 final ArrayList<CardInput> playerTwoHand,
	                                 final ArrayNode output) {
		ObjectNode objectNode = objectMapper.createObjectNode();
		objectNode.put("command", "getCardsInHand");
		objectNode.put("playerIdx", action.getPlayerIdx());
		ArrayNode arrayNode = objectMapper.createArrayNode();
		ArrayList<CardInput> chosenHand;
		if (action.getPlayerIdx() == 1) {
			chosenHand = playerOneHand;
		} else {
			chosenHand = playerTwoHand;
		}
		for (CardInput card : chosenHand) {
			ObjectNode cardNode = objectMapper.createObjectNode();
			cardNode.put("mana", card.getMana());
			cardNode.put("attackDamage", card.getAttackDamage());
			cardNode.put("health", card.getHealth());
			cardNode.put("description", card.getDescription());

			ArrayNode colorsArray = objectMapper.createArrayNode();
			for (String color : card.getColors()) {
				colorsArray.add(color);
			}
			cardNode.set("colors", colorsArray);

			cardNode.put("name", card.getName());
			arrayNode.add(cardNode);
		}
		objectNode.set("output", arrayNode);
		output.add(objectNode);
	}

	static void handleGetPlayerMana(final ActionsInput action,
	                                final ObjectMapper objectMapper,
	                                final Player playerOne,
	                                final Player playerTwo,
	                                final ArrayNode output) {
		ObjectNode objectNode = objectMapper.createObjectNode();
		objectNode.put("command", "getPlayerMana");
		Player chosenPlayer;
		if (action.getPlayerIdx() == 1) {
			chosenPlayer = playerOne;
		} else {
			chosenPlayer = playerTwo;
		}
		objectNode.put("output", chosenPlayer.getMana());
		objectNode.put("playerIdx", action.getPlayerIdx());
		output.add(objectNode);
	}

	static void handleCardUsesAttack(final ActionsInput action,
	                                 final ObjectMapper objectMapper,
	                                 final ArrayNode output) {
		Coordinates attacker = new Coordinates();
		attacker = action.getCardAttacker();
		Coordinates victim = new Coordinates();
		victim = action.getCardAttacked();

		int validationCode = validateAttack(attacker, victim);

		if (validationCode == 0) { // este ok
			CardInput attackerCard = cardTable.grid[attacker.getX()][attacker.getY()];
			CardInput victimCard = cardTable.grid[victim.getX()][victim.getY()];
			attackerCard.setUsed(true);
			victimCard.setHealth(victimCard.getHealth()
					- attackerCard.getAttackDamage());
			if (victimCard.getHealth() <= 0) {
				cardTable.removeCard(victim.getX(), victim.getY());
			}
		} else {
			ObjectNode objectNode = objectMapper.createObjectNode();
			objectNode.put("command", "cardUsesAttack");
			ObjectNode attackerNode = objectMapper.createObjectNode();
			attackerNode.put("x", attacker.getX());
			attackerNode.put("y", attacker.getY());
			ObjectNode victimNode = objectMapper.createObjectNode();
			victimNode.put("x", victim.getX());
			victimNode.put("y", victim.getY());
			objectNode.set("cardAttacker", attackerNode);
			objectNode.set("cardAttacked", victimNode);
			//se pune mesajul in functie de eroarea primita
			if (validationCode == 1) {
				objectNode.put("error",
						"Attacked card does not belong to the enemy.");
			} else if (validationCode == 2) {
				objectNode.put("error",
						"Attacked card is not of type 'Tank'.");
			} else if (validationCode == THREE) {
				objectNode.put("error",
						"Attacker card is frozen.");
			} else if (validationCode == FOUR) {
				objectNode.put("error",
						"Attacker card has already attacked this turn.");
			}
			output.add(objectNode);
		}
	}

	static void handleGetCardAtPosition(final ActionsInput action,
	                                    final ObjectMapper objectMapper,
	                                    final ArrayNode output) {
		ObjectNode objectNode = objectMapper.createObjectNode();
		objectNode.put("command", "getCardAtPosition");
		objectNode.put("x", action.getX());
		objectNode.put("y", action.getY());
		if (cardTable.grid[action.getX()][action.getY()] == null) {
			objectNode.put("output",
					"No card available at that position.");
		} else {
			CardInput chosenCard = cardTable.grid[action.getX()][action.getY()];
			ObjectNode cardNode = objectMapper.createObjectNode();
			cardNode.put("mana", chosenCard.getMana());
			cardNode.put("attackDamage", chosenCard.getAttackDamage());
			cardNode.put("health", chosenCard.getHealth());
			cardNode.put("description", chosenCard.getDescription());

			ArrayNode colorsArray = objectMapper.createArrayNode();
			for (String color : chosenCard.getColors()) {
				colorsArray.add(color);
			}
			cardNode.set("colors", colorsArray);
			cardNode.put("name", chosenCard.getName());
			objectNode.set("output", cardNode);
		}
		output.add(objectNode);
	}

	static void handleCardUsesAbility(final ActionsInput action,
	                                  final ObjectMapper objectMapper,
	                                  final ArrayNode output) {
		Coordinates attacker = action.getCardAttacker();
		Coordinates victim = action.getCardAttacked();

		int validationCode = validateAbility(attacker, victim);

		if (validationCode == 0) {
			CardInput attackerCard = cardTable.grid[attacker.getX()][attacker.getY()];
			CardInput victimCard = cardTable.grid[victim.getX()][victim.getY()];
			attackerCard.setUsed(true);

			//se verifica cine foloseste abilitatea, dupa care aceasta este executata
			if (attackerCard.getName().equals("The Ripper")) {
				victimCard.setAttackDamage(Math.max(0,
						victimCard.getAttackDamage() - 2));
			} else if (attackerCard.getName().equals("Miraj")) {
				int tempHealth = attackerCard.getHealth();
				attackerCard.setHealth(victimCard.getHealth());
				victimCard.setHealth(tempHealth);
			} else if (attackerCard.getName().equals("The Cursed One")) {
				int temp = victimCard.getAttackDamage();
				victimCard.setAttackDamage(victimCard.getHealth());
				victimCard.setHealth(temp);
				if (victimCard.getHealth() <= 0) {
					cardTable.removeCard(victim.getX(), victim.getY());
				}
			} else if (attackerCard.getName().equals("Disciple")) {
				victimCard.setHealth(victimCard.getHealth() + 2);
			}
		} else {
			if (validationCode == SIX) {
				return;
			}
			ObjectNode objectNode = objectMapper.createObjectNode();
			objectNode.put("command", "cardUsesAbility");
			ObjectNode attackerNode = objectMapper.createObjectNode();
			attackerNode.put("x", attacker.getX());
			attackerNode.put("y", attacker.getY());
			ObjectNode victimNode = objectMapper.createObjectNode();
			victimNode.put("x", victim.getX());
			victimNode.put("y", victim.getY());
			objectNode.set("cardAttacker", attackerNode);
			objectNode.set("cardAttacked", victimNode);
			if (validationCode == 1) {
				objectNode.put("error",
						"Attacked card does not belong to the enemy.");
			} else if (validationCode == 2) {
				objectNode.put("error",
						"Attacked card is not of type 'Tank'.");
			} else if (validationCode == THREE) {
				objectNode.put("error",
						"Attacker card is frozen.");
			} else if (validationCode == FOUR) {
				objectNode.put("error",
						"Attacker card has already attacked this turn.");
			} else if (validationCode == FIVE) {
				objectNode.put("error",
"Attacked card does not belong to the current player.");
			}
			output.add(objectNode);
		}
	}

	static void handleUseAttackHero(final ActionsInput action,
	                                final Player playerOne,
	                                final Player playerTwo,
	                                final ObjectMapper objectMapper,
	                                final ArrayNode output) {
		Coordinates attacker = action.getCardAttacker();
		CardInput attackerCard = cardTable.grid[attacker.getX()][attacker.getY()];
		if (attackerCard == null) {
			return;
		}
		//se verifica daca se poate efectua atacul
		int validationCode = 0;
		if (attackerCard.isFrozen()) {
			validationCode = THREE;
		} else if (attackerCard.isUsed()) {
			validationCode = FOUR;
		} else if (attacker.getX() <= 1
				&& (cardTable.rowTanks[2] > 0 || cardTable.rowTanks[THREE] > 0)) {
			validationCode = 2;
		} else if (attacker.getX() > 1
				&& (cardTable.rowTanks[0] > 0 || cardTable.rowTanks[1] > 0)) {
			validationCode = 2;
		}

		if (validationCode != 0) {
			//daca atacul nu poate fi efectuat, se afiseza eroarea corespunzatoare
			ObjectNode objectNode = objectMapper.createObjectNode();
			objectNode.put("command", "useAttackHero");
			ObjectNode attackerNode = objectMapper.createObjectNode();
			attackerNode.put("x", attacker.getX());
			attackerNode.put("y", attacker.getY());
			objectNode.set("cardAttacker", attackerNode);
			if (validationCode == 2) {
				objectNode.put("error",
						"Attacked card is not of type 'Tank'.");
			} else if (validationCode == THREE) {
				objectNode.put("error",
						"Attacker card is frozen.");
			} else if (validationCode == FOUR) {
				objectNode.put("error",
						"Attacker card has already attacked this turn.");
			}
			output.add(objectNode);
			return;
		}

		Player chosenPlayer;
		if (attacker.getX() <= 1) {
			chosenPlayer = playerOne;
		} else {
			chosenPlayer = playerTwo;
		}

		CardInput chosenHero = chosenPlayer.getHero();
		chosenHero.setHealth(chosenHero.getHealth() - attackerCard.getAttackDamage());
		attackerCard.setUsed(true);
		if (chosenHero.getHealth() <= 0) {
			String victoryMessage = new String();
			if (attacker.getX() <= 1) {
				victoryMessage = "Player two killed the enemy hero.";
			} else {
				victoryMessage = "Player one killed the enemy hero.";
			}
			ObjectNode objectNode = objectMapper.createObjectNode();
			objectNode.put("gameEnded", victoryMessage);
			output.add(objectNode);
			setGameIsOver(true);
		}
	}

	static void handleUseHeroAbility(final ActionsInput action,
	                                 final Player playerOne,
	                                 final Player playerTwo,
	                                 final ObjectMapper objectMapper,
	                                 final ArrayNode output) {
		CardInput chosenHero;
		Player chosenPlayer;
		if (currentPlayer == 1) {
			chosenPlayer = playerOne;
			chosenHero = playerOneHero;
		} else {
			chosenPlayer = playerTwo;
			chosenHero = playerTwoHero;
		}

		//se verifica daca se poate efectuata abilitatea
		int validationCode = 0;
		if (chosenPlayer.getMana() < chosenHero.getMana()) {
			validationCode = 1;
		} else if (chosenHero.isUsed()) {
			validationCode = 2;
		} else if (chosenHero.getName().equals("Lord Royce")
				|| chosenHero.getName().equals("Empress Thorina")) {
			if (currentPlayer == 1 && action.getAffectedRow() > 1) {
				validationCode = THREE;
			} else if (currentPlayer == 2 && action.getAffectedRow() <= 1) {
				validationCode = THREE;
			}
		} else if (chosenHero.getName().equals("General Kocioraw")
				|| chosenHero.getName().equals("King Mudface")) {
			if (currentPlayer == 1 && action.getAffectedRow() <= 1) {
				validationCode = FOUR;
			}
			if (currentPlayer == 2 && action.getAffectedRow() > 1) {
				validationCode = FOUR;
			}
		}

		if (validationCode != 0) {
			//daca nu poate efectua, se afiseaza mesajul corespunzator
			ObjectNode objectNode = objectMapper.createObjectNode();
			objectNode.put("command", "useHeroAbility");
			objectNode.put("affectedRow", action.getAffectedRow());
			if (validationCode == 1) {
				objectNode.put("error",
						"Not enough mana to use hero's ability.");
			}
			if (validationCode == 2) {
				objectNode.put("error",
						"Hero has already attacked this turn.");
			}
			if (validationCode == THREE) {
				objectNode.put("error",
						"Selected row does not belong to the enemy.");
			}
			if (validationCode == FOUR) {
				objectNode.put("error",
"Selected row does not belong to the current player.");
			}
			output.add(objectNode);
			return;
		}

		chosenHero.setUsed(true);
		chosenPlayer.setMana(chosenPlayer.getMana() - chosenHero.getMana());

		if (chosenHero.getName().equals("Lord Royce")) {
			for (int i = 0; i < FIVE - cardTable.rowCapacity[action.getAffectedRow()];
			     i++) {
				cardTable.grid[action.getAffectedRow()][i].setFrozen(true);
			}
		} else if (chosenHero.getName().equals("Empress Thorina")) {
			CardInput chosenCard;
			int maxHealth = 0;
			int deletionY = 0;
			for (int i = 0;
			     i < FIVE - cardTable.rowCapacity[action.getAffectedRow()];
			     i++) {
				if (cardTable.grid[action.getAffectedRow()][i].getHealth()
						> maxHealth) {
					chosenCard = cardTable.grid[action.getAffectedRow()][i];
					maxHealth =
cardTable.grid[action.getAffectedRow()][i].getHealth();
					deletionY = i;
				}
			}
			if (maxHealth > 0) { // aka s-a gasit un card
				cardTable.removeCard(action.getAffectedRow(), deletionY);
			}
		} else if (chosenHero.getName().equals("King Mudface")) {
			for (int i = 0;
			     i < FIVE - cardTable.rowCapacity[action.getAffectedRow()];
			     i++) {
				CardInput chosenCard = cardTable.grid[action.getAffectedRow()][i];
				chosenCard.setHealth(chosenCard.getHealth() + 1);
			}
		} else if (chosenHero.getName().equals("General Kocioraw")) {
			for (int i = 0;
			     i < FIVE - cardTable.rowCapacity[action.getAffectedRow()];
			     i++) {
				CardInput chosenCard = cardTable.grid[action.getAffectedRow()][i];
				chosenCard.setAttackDamage(chosenCard.getAttackDamage() + 1);
			}
		}
	}
}

package logic.GameManaging.test;
import logic.CardParts.Card;
import logic.CardParts.Colour;
import logic.CardParts.Deck;
import logic.CardParts.Name;
import logic.GameManaging.GameController;
import logic.GameManaging.GameState;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.beans.Transient;
import java.util.ArrayDeque;
import java.util.Deque;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import logic.GameModes.AbstractGameLogic;
import logic.GameModes.ClassicGameLogic;
import logic.GameModes.SwitchGame;
import logic.PlayerParts.BadFundsException;
import logic.PlayerParts.Hand;
import logic.PlayerParts.Player;

@DisplayName("GameControllerTests")
class GameControllerTest {

    //deals the given cards in this order (then random ones), so the dealt cards are known
    //deal order at startRound: dealer, every hand, dealer, every hand
    static class StackedDeck extends Deck {
        private final Deque<Card> next = new ArrayDeque<>();
        StackedDeck(Name... names) {
            super(false);
            for (Name n : names) next.add(new Card(Colour.CLUBS, n));
        }
        @Override
        public Card deal() {
            return next.isEmpty() ? super.deal() : next.poll();
        }
    }

    static class StackedClassic extends ClassicGameLogic {
        StackedClassic(Name... names) { deck = new StackedDeck(names); }
    }

    static class StackedSwitch extends SwitchGame {
        StackedSwitch(Name... names) { deck = new StackedDeck(names); }
    }

    GameController gc;
    Player p1;
    Player p2;
    Hand h1;
    Hand h2;
    @BeforeEach
    public void init(){
        p1 = new Player("TEST_PLAYER_1", 1000);
        p2 = new Player("TEST_PLAYER_2", 100);
        gc = new GameController(new ClassicGameLogic());
        h1 = new Hand();
        h2 = new Hand();
    }
    //TESTS
    @Test
    public void raiseBetTest(){
        //hand1: 2,4  hand2: 3,5 -> nobody finishes at the deal
        gc = new GameController(new StackedClassic(Name.TEN, Name.TWO, Name.THREE, Name.SEVEN, Name.FOUR, Name.FIVE));
        //cant afford
        gc.addPlayer(p2);
        assertEquals(false,gc.raiseBet(1000));
        //can afford one hand, but not both (55*2 > 100)
        p2.addHand(h1);
        assertEquals(false,gc.raiseBet(55));
        assertEquals(100,p2.getWallet().getBalance());
        //happy path
        assertEquals(true,gc.raiseBet(10));
        //the bets were deducted from the balance
        assertEquals(80,p2.getWallet().getBalance());

        //not in BETTING
        assertEquals(true,gc.startRound());
        assertEquals(false,gc.raiseBet(10));
        //nothing was deducted
        assertEquals(80,p2.getWallet().getBalance());
    }
    @Test
    public void raiseBetRollbackTest(){
        //failed in one hand out of many: the 2nd hand is finished, so its raise fails
        gc.addPlayer(p2);
        p2.addHand(h1);
        h1.setFinished();
        assertEquals(false,gc.raiseBet(10));
        //the 1st hand got its bet back
        assertEquals(0,p2.getHands().get(0).getBet());
        assertEquals(100,p2.getWallet().getBalance());
    }
    @Test
    public void startRoundTest(){
        //dealer: 10,7  p1: 2,3 -> no blackjack, the round stays in PLAYER_TURN
        gc = new GameController(new StackedClassic(Name.TEN, Name.TWO, Name.SEVEN, Name.THREE));
        gc.addPlayer(p1);
        //not betted players
        assertEquals(false,gc.startRound());
        //happy path
        gc.raiseBet(10);
        assertEquals(true,gc.startRound());
        assertEquals(GameState.PLAYER_TURN,gc.getState());
        assertEquals(2,p1.getHands().get(0).getCards().size());
        //not in BETTING phase
        assertEquals(false,gc.startRound());
    }

    @Test
    public void removePlayerTest(){
        gc.addPlayer(p1);
        gc.addPlayer(p2);
        gc.removePlayer(p1);
        assertEquals(1,gc.getPlayers().size());
        gc.removePlayer(p2);
        assertEquals(0,gc.getPlayers().size());
    }
    @Test
    public void switchTest(){
        //hand1: 2,4  hand2: 3,5 -> no 21, the round does not end at the deal
        gc = new GameController(new StackedSwitch(Name.TEN, Name.TWO, Name.THREE, Name.SEVEN, Name.FOUR, Name.FIVE));
        //only switch cards
        gc.addPlayer(p1); //Switch mode gives two hands
        gc.raiseBet(10);
        assertEquals(true,gc.startRound());
        Card c1 = p1.getHands().get(0).getCards().get(1);
        Card c2 = p1.getHands().get(1).getCards().get(1);
        //happy path
        assertEquals(true,gc.switchCards());
        assertEquals(c2,p1.getHands().get(0).getCards().get(1));
        assertEquals(c1,p1.getHands().get(1).getCards().get(1));
        //only once
        assertEquals(false,gc.switchCards());

        //!canSwitch (not in switch mode), with a fresh player
        gc = new GameController(new StackedClassic(Name.TEN, Name.TWO, Name.SEVEN, Name.THREE));
        gc.addPlayer(p2);
        gc.raiseBet(10);
        assertEquals(true,gc.startRound());
        assertEquals(GameState.PLAYER_TURN,gc.getState());
        assertEquals(false,gc.switchCards());
    }
    @Test
    public void hitTest(){
        //dealer: 10,7  p1: 2,3  hits: 4, then KING, KING
        gc = new GameController(new StackedClassic(Name.TEN, Name.TWO, Name.SEVEN, Name.THREE,
                Name.FOUR, Name.KING, Name.KING));
        gc.addPlayer(p1);
        Hand h = p1.getHands().get(0);
        //before PLAYER_TURN
        gc.hit();
        assertEquals(0,h.getCards().size());
        //happy path
        gc.raiseBet(100);
        assertEquals(true,gc.startRound());
        gc.hit();
        //3 cards (2 base + 1 hit): 2+3+4 = 9, still playing
        assertEquals(3,h.getCards().size());
        assertEquals(9,h.getScore());
        assertEquals(GameState.PLAYER_TURN,gc.getState());
        //bust: 9+10+10 = 29 -> the hand is finished, the round is over
        gc.hit();
        gc.hit();
        assertEquals(29,h.getScore());
        assertEquals(true,h.isFinished());
        assertEquals(GameState.ROUND_OVER,gc.getState());
        //after the round: hit does nothing
        gc.hit();
        assertEquals(5,h.getCards().size());
    }
    @Test
    public void prepareNewRoundBeforeStartTest(){
        //bets placed, but the round was not started (e.g. game mode switch) -> refund
        gc.addPlayer(p1);
        gc.raiseBet(100);
        assertEquals(900,p1.getWallet().getBalance());
        gc.prepareNewRound();
        assertEquals(1000,p1.getWallet().getBalance());
        assertEquals(0,p1.getHands().get(0).getBet());
        assertEquals(GameState.BETTING,gc.getState());
        assertEquals(p1,gc.getCurrentPlayer());
    }
    @Test
    public void prepareNewRoundAfterRoundTest(){
        //dealer: 10,7 = 17 (stands)  p1: 10,9 = 19 -> p1 wins
        gc = new GameController(new StackedClassic(Name.TEN, Name.TEN, Name.SEVEN, Name.NINE));
        gc.addPlayer(p1);
        gc.raiseBet(100);
        gc.startRound();
        gc.stand();
        assertEquals(GameState.ROUND_OVER,gc.getState());
        assertEquals(1100,p1.getWallet().getBalance()); //900 + 2*100

        gc.prepareNewRound();
        //gameState==BETTING?
        assertEquals(GameState.BETTING,gc.getState());
        //activePlayerIndex==0?
        assertEquals(p1,gc.getCurrentPlayer());
        //fresh hand, dealer cleared, no refund after a played round
        assertEquals(1,p1.getHands().size());
        assertEquals(0,p1.getHands().get(0).getCards().size());
        assertEquals(0,p1.getHands().get(0).getBet());
        assertEquals(0,gc.getDealer().getDealerHand().getCards().size());
        assertEquals(1100,p1.getWallet().getBalance());
    }
}

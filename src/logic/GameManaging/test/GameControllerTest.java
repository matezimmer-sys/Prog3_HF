package logic.GameManaging.test;
import logic.GameManaging.GameController;
import logic.GameManaging.GameState;

import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.beans.Transient;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import logic.GameModes.AbstractGameLogic;
import logic.GameModes.ClassicGameLogic;
import logic.PlayerParts.BadFundsException;
import logic.PlayerParts.Hand;
import logic.PlayerParts.Player;

@DisplayName("GameControllerTests")
class GameControllerTest {
    GameController gc;
    @BeforeAll
    public void init(){
        gc = new GameController(new ClassicGameLogic());
        gc.addPlayer(new Player("TEST_PLAYER_1", 1000));
        gc.addPlayer(new Player("TEST_PLAYER_2", 100));
        gc.getPlayers().get(0).addHand(new Hand());
        gc.getPlayers().get(1).addHand(new Hand());
    }
    //TESTS
    @Test
    public void getTests(){
        assertEquals(gc.getModeName(), "NORMAL");
        assertEquals(gc.getCurrentPlayer().getId(), "TEST_PLAYER_1");
        assertEquals(gc.getPlayers().getLast().getId(), "TEST_PLAYER_2");
    }
    @Test 
    public void raiseBetTest(){
        assertEquals(gc.raiseBet(30), true);
        Hand h = gc.getCurrentHand();
        assertEquals(h.getBet(), 30);
        assertEquals(gc.getCurrentPlayer().getWallet().getBalance(), 970);
        assertEquals(gc.raiseBet(10000),false);
    }
    @Test
    public void startRoundTest(){
        gc.raiseBet(10);
        assertEquals(gc.startRound(), true);

    }

}

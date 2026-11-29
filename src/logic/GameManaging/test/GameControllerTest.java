package logic.GameManaging.test;
import logic.GameManaging.GameController;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import logic.GameModes.ClassicGameLogic;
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
}

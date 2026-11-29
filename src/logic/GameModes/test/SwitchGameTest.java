package logic.GameModes.test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;

import logic.GameModes.AbstractGameLogic;
import logic.GameModes.SwitchGame;

@DisplayName("Switch Game TESTS")
public class SwitchGameTest {
    SwitchGame sg;
    @BeforeAll
    public void init(){
        sg = new SwitchGame();
    }
}

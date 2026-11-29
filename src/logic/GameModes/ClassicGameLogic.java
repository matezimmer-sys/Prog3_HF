package logic.GameModes;
import logic.PlayerParts.Hand;
public class ClassicGameLogic extends AbstractGameLogic {
    public ClassicGameLogic() {
        super(false);
    }

    public String getName(){
        return "NORMAL";
    }

    @Override
    public void hit(Hand hand) {
        deck.shuffle();
        super.hit(hand);
    }
}
package logic.GameManaging;
import logic.GameModes.AbstractGameLogic;
import logic.PlayerParts.Hand;
import logic.PlayerParts.Player;
import logic.CardParts.Card;
import java.util.List;

public class Dealer {
    private AbstractGameLogic gl;
    private final Hand h = new Hand();

    public Dealer(AbstractGameLogic g) {
        this.gl = g;
    }

    public void setGameLogic(AbstractGameLogic g) {
        this.gl = g;
    }

    public Card getVisibleCard() {
        return h.getCards().getFirst();
    }

    public Hand getDealerHand() {
        return h;
    }

    public boolean shouldHit() {
        return h.getScore() < 17;
    }

    public void resetHand() {
        h.resetHand();
    }

    public void selfDeal() {
        h.addCard(gl.getDeck().deal());
    }

    public void firstDeal(List<Player> players) {
        this.selfDeal();
        for (Player p : players) {
            for (Hand ha : p.getHands()) {
                ha.addCard(gl.getDeck().deal());
            }
        }

        this.selfDeal();
        for (Player p : players) {
            for (Hand ha : p.getHands()) {
                ha.addCard(gl.getDeck().deal());
            }
        }
    }
}
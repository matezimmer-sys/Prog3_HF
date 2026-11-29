package logic.GameModes;
import java.util.List;
import logic.CardParts.Deck;
import logic.PlayerParts.Player;
import logic.PlayerParts.Hand;
import logic.PlayerParts.BadFundsException;
import logic.GameManaging.Dealer;
import logic.GameManaging.Result;


public abstract class AbstractGameLogic {
    protected Deck deck;

    protected AbstractGameLogic(boolean isSpanish) {
        this.deck = new Deck(isSpanish);
    }

    public Deck getDeck() {
        return deck;
    }

    abstract public String getName();

    //how many hands a player gets at the start of a round (Switch: 2)
    public int handsPerRound() {
        return 1;
    }

    //card switching between the two hands, only Switch mode allows it
    public boolean canSwitch(Player player) {
        return false;
    }

    public void switchCards(Player player) {
    }

    public boolean decreaseBet(Player player, Hand hand, int amount) {
        if (hand.isFinished()) return false;
        try {
            hand.decreaseBetInHand(amount);
            player.addChips(amount);
            return true;
        } catch (BadFundsException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public void hit(Hand hand) {
        if (hand.isFinished()) return;
        hand.addCard(deck.deal());
    }

    public boolean split(Player player, Hand originalHand) {
        if (!canSplit(player, originalHand)) return false;

        Hand newHand = new Hand();
        if (!this.raiseBet(player, newHand, originalHand.getBet())) {
            return false;
        }
        newHand.addCard(originalHand.getCards().removeLast());
        newHand.setFromSplit();
        originalHand.setFromSplit();

        originalHand.addCard(deck.deal());
        newHand.addCard(deck.deal());
        player.addHand(newHand);

        return true;
    }

    public boolean doubleHandBet(Player player, Hand hand) {
        if (!canDouble(player, hand)) return false;

        if (!this.raiseBet(player, hand, hand.getBet())) {
            return false;
        }
        hand.addCard(deck.deal());
        hand.setFinished();
        return true;
    }

    public boolean raiseBet(Player player, Hand hand, int raiseAmount) {
        if (hand.isFinished()) return false;
        try {
            player.deductChips(raiseAmount);
            hand.increaseBet(raiseAmount);
            return true;
        } catch (BadFundsException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    public void stand(Hand hand) {
        hand.setFinished();
    }

    public boolean canDouble(Player player, Hand hand) {
        return !hand.isFinished()
                && hand.getCards().size() == 2
                && player.getWallet().getBalance() >= hand.getBet();
    }

    public boolean canSplit(Player player, Hand hand) {
        return canDouble(player, hand)
                && hand.getCards().getFirst().getCardValue() == hand.getCards().getLast().getCardValue() && player.getHands().size()<4;
    }

    public void payout(Dealer dealer, List<Player> players) {
        while (dealer.shouldHit()) {
            dealer.selfDeal();
        }
        
        int dealerScore = dealer.getDealerHand().getScore();
        boolean dealerBust = dealerScore > 21;
        boolean dealerBJ = (dealerScore == 21 && dealer.getDealerHand().getCards().size() == 2);

        for (Player p : players) {
            for (Hand ha : p.getHands()) {
                ha.setFinished();
                int playerScore = ha.getScore();
                settleHand(p, ha, playerScore, dealerScore, dealerBJ, dealerBust);
            }
        }
    }

    public void settleHand(Player p, Hand ha, int playerScore, int dealerScore, boolean dealerBJ, boolean dealerBust){
        if (playerScore > 21) {
                    ha.setResult(Result.BUST);
                    return;
                }

                try {
                    boolean playerBJ = (playerScore == 21 && ha.getCards().size() == 2 && !ha.isFromSplit());

                    if (playerBJ && !dealerBJ) {
                        p.addChips((int) (ha.getBet() * 2.5));
                        ha.setResult(Result.BLACKJACK);
                    } else if (dealerBJ && !playerBJ) {
                        //dealer blackjack beats every non-blackjack hand, a 21 too
                        ha.setResult(Result.LOSE);
                    } else if (playerScore == dealerScore && !dealerBust) {
                        p.addChips(ha.getBet());
                        ha.setResult(Result.PUSH);
                    } else if (dealerBust || playerScore > dealerScore) {
                        p.addChips(ha.getBet() * 2);
                        ha.setResult(Result.WIN);
                    } else {
                        ha.setResult(Result.LOSE);
                    }
                } catch (BadFundsException e) {
                    System.out.println(e.getMessage());
                }
    }
    
}

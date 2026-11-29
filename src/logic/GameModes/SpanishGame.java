package logic.GameModes;
import logic.PlayerParts.*;
import logic.GameManaging.Result;
public class SpanishGame extends AbstractGameLogic {
    public SpanishGame(){
        super(true);
    }

    public String getName(){
        return "SPANISH";
    }

    @Override
    public boolean canDouble(Player player, Hand hand) {
        return !hand.isFinished()
                && hand.getCards().size() >= 2
                && player.getWallet().getBalance() >= hand.getBet();
    }

    @Override 
    public boolean canSplit(Player player, Hand hand) {
        return super.canSplit(player, hand) && hand.getCards().size()==2 && player.getHands().size() < 4;
    }

    @Override
    public void settleHand(Player p, Hand ha, int playerScore, int dealerScore, boolean dealerBJ, boolean dealerBust){
        if (playerScore > 21) {
            ha.setResult(Result.BUST);
            return;
        }

        try {
            boolean playerBJ = (playerScore == 21 && ha.getCards().size() == 2 && !ha.isFromSplit());
            int bet = ha.getBet();
            int cards = ha.getCards().size();

            if (playerBJ && !dealerBJ) {
                p.addChips((int) (bet * 2.5));
                ha.setResult(Result.BLACKJACK);
            } else if (dealerBJ && !playerBJ) {
                ha.setResult(Result.LOSE);
            } else if (playerBJ) {
                p.addChips(bet);
                ha.setResult(Result.PUSH);
            } else if (playerScore == 21) {
                int profit;
                if (cards >= 7)      profit = bet * 3;           // 3:1
                else if (cards == 6) profit = bet * 2;           // 2:1
                else if (cards == 5) profit = bet * 3 / 2;       // 3:2
                else                 profit = bet;               // 1:1
                p.addChips(bet + profit);
                ha.setResult(Result.WIN);
            } else if (dealerBust || playerScore > dealerScore) {
                p.addChips(bet * 2);
                ha.setResult(Result.WIN);
            } else if (playerScore == dealerScore) {
                p.addChips(bet);
                ha.setResult(Result.PUSH);
            } else {
                ha.setResult(Result.LOSE);
            }
        } catch (BadFundsException e) {
            System.out.println(e.getMessage());
        }
    }

}

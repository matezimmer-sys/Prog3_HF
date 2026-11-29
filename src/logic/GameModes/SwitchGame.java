package logic.GameModes;
import logic.PlayerParts.*;
import logic.GameManaging.Result;
import logic.CardParts.Card;

//Blackjack Switch: two hands with equal bets, the 2nd cards can be swapped once,
//blackjack pays 1:1, dealer 22 pushes every non-blackjack hand
public class SwitchGame extends AbstractGameLogic {

    public SwitchGame(){
        super(false);
    }

    public String getName(){
        return "SWITCH";
    }

    @Override
    public int handsPerRound() {
        return 2;
    }

    @Override
    public boolean canSwitch(Player p){
        if(p.getHands().size() != 2) return false;
        return p.getHands().get(0).getCards().size() == 2
            && p.getHands().get(1).getCards().size() == 2;
    }

    @Override
    public void switchCards(Player p){
        Hand hand1 = p.getHands().get(0);
        Hand hand2 = p.getHands().get(1);
        Card c2 = hand2.swapLastCard(hand1.getCards().getLast());
        hand1.swapLastCard(c2);
    }

    @Override
    public void settleHand(Player p, Hand ha, int playerScore, int dealerScore, boolean dealerBJ, boolean dealerBust){
        //order matters: BUST -> BJ vs BJ -> BJ -> dealer BJ -> dealer 22 -> WIN -> PUSH -> LOSE
        if(playerScore > 21){
            ha.setResult(Result.BUST);
            return;
        }
        try{
            //a 2-card 21 after switching counts as blackjack, after a split it does not
            boolean playerBJ = (playerScore == 21 && ha.getCards().size() == 2 && !ha.isFromSplit());
            int bet = ha.getBet();

            if(playerBJ && dealerBJ){
                p.addChips(bet);
                ha.setResult(Result.PUSH);
            }else if(playerBJ){
                //pays 1:1 in Switch, beats dealer 22 too
                p.addChips(bet * 2);
                ha.setResult(Result.BLACKJACK);
            }else if(dealerBJ){
                ha.setResult(Result.LOSE);
            }else if(dealerScore == 22){
                p.addChips(bet);
                ha.setResult(Result.PUSH);
            }else if(dealerBust || playerScore > dealerScore){
                p.addChips(bet * 2);
                ha.setResult(Result.WIN);
            }else if(playerScore == dealerScore){
                p.addChips(bet);
                ha.setResult(Result.PUSH);
            }else{
                ha.setResult(Result.LOSE);
            }
        }catch(BadFundsException e){
            System.out.println(e.getMessage());
        }
    }
}

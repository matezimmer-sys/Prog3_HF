package logic.PlayerParts;
import java.util.ArrayList;
import logic.GameManaging.Result;
import logic.CardParts.Card;

public class Hand {
    private ArrayList<Card> cards = new ArrayList<>();;
    private int bet;
    private boolean isFinished = false;
    private Result result = null; //a payout tolti ki, addig null
    private boolean fromSplit = false; //a split result can't be a blackjack

    public Hand(){
        bet = 0;
    }

    public boolean isFromSplit(){ return fromSplit; }

    public void setFromSplit(){ fromSplit = true; }

    //replaces the last card (Switch mode); the hand can become playable again
    public Card swapLastCard(Card c){
        Card old = cards.set(cards.size() - 1, c);
        isFinished = getScore() >= 21;
        return old;
    }

    public int getBet(){ return bet; }

    public Result getResult(){ return result; }

    public void setResult(Result r){ result = r; }

    public ArrayList<Card> getCards(){ return cards; }

    public boolean isFinished(){ return isFinished; }

    public void setFinished(){ isFinished = true; }


    public int getScore(){
        int score = 0;
        int aces = 0;
        for(Card c : cards){
            if(c.getCardName().equals("ACE")) aces++;
            score += c.getCardValue();
        }
        while(aces > 0 && score > 21){
            score -= 10;
            aces--;
        }
        return score;
    }

    public void addCard(Card c){
        cards.add(c);
        if(this.getScore() >= 21) isFinished = true;
        
    }

    public int increaseBet(int value) throws BadFundsException{
        if(value<0) throw new BadFundsException("Can't raise negative funds.");
        bet += value;
        return bet;
    }

    public int decreaseBetInHand(int value) throws BadFundsException{
        if(value<0) throw new BadFundsException("Can't get negative funds.");
        if(bet-value<0) throw new BadFundsException("Can't get: negative bet could happen.");
        bet -= value;
        return bet;
    }


    public void resetHand(){
        cards = new ArrayList<>();
        bet = 0;
        isFinished = false;
        result = null;
        fromSplit = false;
    }

    public Card removeCard(Card c){
        int index = cards.indexOf(c);
        return cards.remove(index);
    }
}

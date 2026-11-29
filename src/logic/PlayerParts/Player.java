package logic.PlayerParts;
import java.util.ArrayList;
public class Player {
    private final String id;
    private Wallet w;
    private ArrayList<Hand> hands;

    public Player(String id, int chips){
        w = new Wallet(chips);
        this.id = id;
        hands = new ArrayList<>();
    }

    public Wallet getWallet(){ return w; }

    public String getId(){ return id; }

    public void addHand(Hand h){
        hands.add(h);
    }

    public ArrayList<Hand> getHands(){ return hands; }
    
    public void resetHands(){
        hands.clear();
    }

    public void deductChips(int value) throws BadFundsException{
        if(value<0) throw new BadFundsException("Negative funds");
        if(!w.canAfford(value)) throw new BadFundsException("Not enough funds.");
        w.getMoneyFrom(value);
    }

    public void addChips(int value) throws BadFundsException{
        if(value<0) throw new BadFundsException("Negative funds");
        w.putMoneyTo(value);
    }
}

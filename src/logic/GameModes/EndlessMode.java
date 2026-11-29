package logic.GameModes;
import logic.PlayerParts.*;
import logic.GameManaging.Result;
public class EndlessMode extends AbstractGameLogic{
    private int streak = 0;
    private int gamesWon = 0;
    private double multiplier = 1;
    private double mult = calculateMult();

    public EndlessMode(){
        super(false);
    }

    //restores a saved game; the multiplier is computed directly (calculateMult() would multiply again on every call)
    public EndlessMode(int wins, int streak){
        super(false);
        this.gamesWon = wins;
        this.streak = streak;
        this.multiplier = Math.pow(1.05, wins / 5); //x1.05 after every 5th win
        this.mult = multiplier + ((multiplier-1)*Math.max(1,streak / 2));
    }

    public String getName(){
        return "ENDLESS";
    }

    public double getMult() {
        return Math.round(mult * 100.0) / 100.0;
    }

    public int getStreak(){return streak;}

    public int gamesWon(){return gamesWon;}

    public double getMultiplier(){return Math.round(multiplier * 100.0) / 100.0;}

    public void increaseMultiplier(){
        if(gamesWon%5==0 && gamesWon!=0) multiplier = multiplier*1.05;
    }

    public double calculateMult(){
        increaseMultiplier();
        return multiplier + ((multiplier-1)*Math.max(1,streak / 2));
    }

    @Override
    public void settleHand(Player p, Hand ha, int playerScore, int dealerScore, boolean dealerBJ, boolean dealerBust) {
        if (playerScore > 21) {
            ha.setResult(Result.BUST);
            streak = 0;
            return;
        }
        
        try {
            boolean playerBJ = (playerScore == 21 && ha.getCards().size() == 2 && !ha.isFromSplit());

            if (playerBJ && !dealerBJ) {
                streak++;
                gamesWon++;
                mult = calculateMult();
                //the bet comes back, only the 3:2 profit is multiplied
                p.addChips(ha.getBet() + (int) Math.round(ha.getBet() * 1.5 * mult));
                ha.setResult(Result.BLACKJACK);
            } else if (dealerBJ && !playerBJ) {
                //dealer blackjack beats every non-blackjack hand, a 21 too
                ha.setResult(Result.LOSE);
                streak = 0;
            } else if (playerScore == dealerScore && !dealerBust) {
                p.addChips(ha.getBet());
                ha.setResult(Result.PUSH);
            } else if (dealerBust || playerScore > dealerScore) {
                streak++;
                gamesWon++;
                mult = calculateMult();
                p.addChips(ha.getBet() + (int) Math.round(ha.getBet() * mult));
                ha.setResult(Result.WIN);
                
            } else {
                streak = 0;
                ha.setResult(Result.LOSE);
            }
        } catch (BadFundsException e) {
            System.out.println(e.getMessage());
        }
    }
}

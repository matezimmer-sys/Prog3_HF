package file;

import java.io.Serializable;

public class PlayerData implements Serializable {
    private final String name;
    private int balance;
    private int endlessWins;
    private int endlessStreak;

    public PlayerData(String name, int balance){
        this.name = name;
        this.balance = balance;
        this.endlessWins = 0;
        this.endlessStreak = 0;
    }

    public String getName(){ return name; }

    public int getBalance(){ return balance; }
    public void setBalance(int balance){ this.balance = balance; }

    public int getEndlessWins(){ return endlessWins; }
    public void setEndlessWins(int wins){ this.endlessWins = wins; }

    public int getEndlessStreak(){ return endlessStreak; }
    public void setEndlessStreak(int streak){ this.endlessStreak = streak; }
}

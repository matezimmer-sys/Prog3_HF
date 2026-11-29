package logic.PlayerParts;

public class Wallet {
    private int balance;

    public Wallet(){
        balance = 0;
    }

    public Wallet(int value){
        balance = value;
    }

    public int getBalance(){ return balance;}

    public boolean canAfford(int value){
        return balance >= value;
    }

    //kivétel
    protected int getMoneyFrom(int value) throws BadFundsException {
        if(value<0) throw new BadFundsException("Negative funds to get.");
        if(!this.canAfford(value)) throw new BadFundsException("Not enough money to get.");
        balance -= value;
        return balance;
    }

    //betétel
    protected int putMoneyTo(int value) throws BadFundsException{
        if(value<0) throw new BadFundsException("Negative amount to put.");
        balance += value;
        return balance;
    }
}

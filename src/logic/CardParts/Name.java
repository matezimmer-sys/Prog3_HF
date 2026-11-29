package logic.CardParts;
public enum Name {
    TWO(2,"TWO"),
    THREE(3,"THREE"),
    FOUR(4,"FOUR"),
    FIVE(5,"FIVE"),
    SIX(6,"SIX"),
    SEVEN(7,"SEVEN"),
    EIGHT(8,"EIGHT"),
    NINE(9,"NINE"),
    TEN(10,"TEN"),
    JACK(10,"JACK"),
    QUEEN(10,"QUEEN"),
    KING(10,"KING"),
    ACE(11,"ACE");
    
    private final int value;
    private final String displayName;

    Name(int defaultValue, String displayName) {
        this.value = defaultValue;
        this.displayName = displayName;
    }

    public int getValue() {
        return value;
    }

    public String getName(){
        return displayName;
    }
}

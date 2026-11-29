package logic.CardParts;
public class Card {
    private Colour c;
    private Name n;

    public Card(Colour colour, Name name){
        c = colour;
        n = name;
    }

    public Colour getCardColour(){ return c;}
    public String getCardName(){ return this.n.getName();}
    public int getCardValue(){ return this.n.getValue();}
}

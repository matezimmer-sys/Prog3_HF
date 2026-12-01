package logic.CardParts;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;


public class Deck  {
    private ArrayList<Card> deck = new ArrayList<>();
    private final boolean isSpanish;

    Random rand = new Random();

    public Deck(boolean spanish) {
        this.isSpanish = spanish;
        resetDeck();
    }

    public void resetDeck() {
        deck.clear();
        for (int i = 0; i < 6; i++) {
            for (Colour c : Colour.values()) {
                for (Name n : Name.values()) {
                    if (isSpanish && n.getName().equals("TEN")) continue;
                    deck.add(new Card(c, n));
                }
            }
        }
        shuffle();
    }

    public int getCardsNumber(){
        return deck.size();
    }

    public void shuffle(){
        Collections.shuffle(deck);
    }

    public Card deal(){
        if(deck.isEmpty()) resetDeck();
        int index = rand.nextInt(this.deck.size());
        return this.deck.remove(index);
    }

}

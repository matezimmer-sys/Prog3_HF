package logic.GameModes.test;
import static org.junit.Assert.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.beans.Transient;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import logic.CardParts.Colour;
import logic.CardParts.Name;
import logic.GameModes.AbstractGameLogic;
import logic.GameModes.ClassicGameLogic;
import logic.GameModes.SwitchGame;
import logic.PlayerParts.BadFundsException;
import logic.PlayerParts.Hand;
import logic.PlayerParts.Player;
import logic.CardParts.Card;

import logic.GameModes.AbstractGameLogic;
import logic.GameModes.SwitchGame;

@DisplayName("Switch Game TESTS")
public class SwitchGameTest {
    SwitchGame sg;
    @BeforeEach 
    public void init(){
        sg = new SwitchGame();
    }
    @Test
    public void switchCards(){
        Player p = new Player("null",1000);
        p.addHand(new Hand());
        Card c1 = new Card(Colour.DIAMONDS,Name.TEN);
        Card c2 = new Card(Colour.DIAMONDS,Name.NINE);
        p.getHands().get(0).addCard(c1);
        p.getHands().get(0).addCard(c2);
        
        Hand h = new Hand();
        Card c3 = new Card(Colour.CLUBS,Name.KING);
        Card c4 = new Card(Colour.CLUBS,Name.ACE);
        h.addCard(c3);
        h.addCard(c4);
        p.addHand(h);
        sg.switchCards(p);
        //really switched
        assertEquals(c4, p.getHands().get(0).getCards().getLast());
        assertEquals(c2, p.getHands().get(1).getCards().getLast());
        //are finished or not
        assertEquals(true,p.getHands().get(0).isFinished());
        assertEquals(false,p.getHands().get(1).isFinished());
    }
}

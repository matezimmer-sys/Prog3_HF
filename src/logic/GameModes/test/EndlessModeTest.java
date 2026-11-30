package logic.GameModes.test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSources;

import logic.GameModes.AbstractGameLogic;
import logic.GameModes.EndlessMode;
import logic.PlayerParts.BadFundsException;
import logic.PlayerParts.Hand;
import logic.PlayerParts.Player;
import logic.CardParts.Card;
import logic.CardParts.Colour;
import logic.CardParts.Name;
import logic.GameManaging.Result;

@DisplayName ("Endless Mode TESTS")
public class EndlessModeTest {
    EndlessMode em;
    @BeforeEach 
    public void init(){
        em = new EndlessMode(0,0); //means 1x multiplier (base)
    }
    @Test
    public void settleHandTest(){
        Player p = new Player("name",1000);
        Hand h = new Hand();
        //BUST
        em.settleHand(p, h, 23, 4, false, false);
        assertEquals(Result.BUST,h.getResult());
        assertEquals(1000,p.getWallet().getBalance());
        
        //player BJ
        h.addCard(new Card(Colour.CLUBS,Name.ACE));
        h.addCard(new Card(Colour.CLUBS,Name.KING));
        try {
            h.increaseBet(100);
        } catch (Exception e) {
        }
        em.settleHand(p, h, 21, 4, false, false);
        //player got the extra money
        assertEquals(Math.round((float)(1000+100+100*1.5*1)),p.getWallet().getBalance());
        assertEquals(Result.BLACKJACK,h.getResult());
        assertEquals(1,em.getStreak());
        assertEquals(1,em.gamesWon());

        //standard PUSH
        h = new Hand();
        try {
            h.increaseBet(100);
        } catch (Exception e) {
        }
        p = new Player("name",1000);
        em.settleHand(p, h, 17, 17, false, false);
        assertEquals(Result.PUSH,h.getResult());
        assertEquals(1100,p.getWallet().getBalance());
        assertEquals(1,em.getStreak());
        assertEquals(1,em.gamesWon());
        
        //dealer BJ
        em.settleHand(p, h, 14, 21, true, false);
        assertEquals(1100,p.getWallet().getBalance());
        assertEquals(Result.LOSE,h.getResult());
        assertEquals(0,em.getStreak());
        assertEquals(1,em.gamesWon());

        //average player WIN
        h = new Hand();
        try {
            h.increaseBet(100);
        } catch (Exception e) {
        }
        p = new Player("name",1000);
        em.settleHand(p, h, 20, 17, false, false);
        assertEquals(1000+100+100*1,p.getWallet().getBalance());
        assertEquals(Result.WIN,h.getResult());
        assertEquals(1,em.getStreak());
        assertEquals(2,em.gamesWon());
    }
}

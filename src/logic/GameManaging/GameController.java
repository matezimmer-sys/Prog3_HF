package logic.GameManaging;
import java.util.ArrayList;
import java.util.List;
import logic.PlayerParts.*;
import logic.GameModes.*;

public class GameController {
    private AbstractGameLogic gameLogic;
    private final Dealer dealer;
    private final List<Player> players;
    private GameState state;

    private int activePlayerIndex;
    private int activeHandIndex;
    private boolean switchAllowed; //Switch mode: only once, before any other action

    public GameController(AbstractGameLogic initialLogic) {
        this.gameLogic = initialLogic;
        this.dealer = new Dealer(initialLogic);
        this.players = new ArrayList<>();
        this.state = GameState.BETTING;
    }

    public String getModeName(){
        return gameLogic.getName();
    }

    public void removePlayer(Player player) {
        players.remove(player);
    }


    public AbstractGameLogic getGameLogic(){
        return gameLogic;
    }

    public void setGameLogic(AbstractGameLogic newLogic) {
        this.gameLogic = newLogic;
        this.dealer.setGameLogic(newLogic);
        prepareNewRound();
    }

    public void addPlayer(Player player) {
        while (player.getHands().size() < gameLogic.handsPerRound()) {
            player.addHand(new Hand());
        }
        players.add(player);
    }

    public GameState getState() {
        return state;
    }

    public Dealer getDealer() {
        return dealer;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public Player getCurrentPlayer() {
        if (players.isEmpty() || activePlayerIndex >= players.size()) return null;
        return players.get(activePlayerIndex);
    }

    public Hand getCurrentHand() {
        Player p = getCurrentPlayer();
        if (p == null || activeHandIndex >= p.getHands().size()) return null;
        return p.getHands().get(activeHandIndex);
    }

    //----------------------------------------------------------------------------

    //single player shortcut (the GUI uses this): the bet goes to the first player
    public boolean raiseBet(int amount) {
        if (players.isEmpty()) return false;
        return raiseBet(players.getFirst(), amount);
    }

    //the same amount goes on every hand (Switch: both hands)
    public boolean raiseBet(Player p, int amount) {
        if (state != GameState.BETTING || !players.contains(p)) return false;
        if (!p.getWallet().canAfford(amount * p.getHands().size())) return false;
        List<Hand> raised = new ArrayList<>();
        for (Hand h : p.getHands()) {
            if (!gameLogic.raiseBet(p, h, amount)) {
                //all or nothing: the hands raised so far get their bet back
                for (Hand r : raised) {
                    gameLogic.decreaseBet(p, r, amount);
                }
                return false;
            }
            raised.add(h);
        }
        return true;
    }

    public boolean decreaseBet(int amount) {
        if (players.isEmpty()) return false;
        return decreaseBet(players.getFirst(), amount);
    }

    public boolean decreaseBet(Player p, int amount) {
        if (state != GameState.BETTING || !players.contains(p)) return false;
        int lower = Math.min(amount, p.getHands().getFirst().getBet()); //never below 0
        if (lower <= 0) return false;
        for (Hand h : p.getHands()) {
            if (!gameLogic.decreaseBet(p, h, lower)) return false;
        }
        return true;
    }

    public boolean startRound() {
        if (state != GameState.BETTING || players.isEmpty()) return false;
        if(gameLogic.getDeck().getCardsNumber() < 20){ gameLogic.getDeck().resetDeck();}

        for (Player p : players) {
            if (p.getHands().getFirst().getBet() <= 0) {
                return false; 
            }
        }   

        
        dealer.firstDeal(players);
        state = GameState.PLAYER_TURN;
        activePlayerIndex = 0;
        activeHandIndex = 0;
        switchAllowed = true;


        advanceTurnIfNeeded();
        return true;
    }

    //Switch mode: the current player swaps the 2nd cards of their two hands
    public boolean canSwitch() {
        Player p = getCurrentPlayer();
        return state == GameState.PLAYER_TURN && switchAllowed && p != null && gameLogic.canSwitch(p);
    }

    public boolean switchCards() {
        if (!canSwitch()) return false;
        gameLogic.switchCards(getCurrentPlayer());
        switchAllowed = false;
        //a hand finished by a dealt 21 can become playable again -> start from the player's first hand
        activeHandIndex = 0;
        advanceTurnIfNeeded();
        return true;
    }

    // --------------------------------------------------------------------------------------------

    public void hit() {
        if (state != GameState.PLAYER_TURN) return;
        Hand current = getCurrentHand();
        if (current != null) {
            switchAllowed = false;
            gameLogic.hit(current);
            advanceTurnIfNeeded();
        }
    }

    public void stand() {
        if (state != GameState.PLAYER_TURN) return;
        Hand current = getCurrentHand();
        if (current != null) {
            switchAllowed = false;
            gameLogic.stand(current);
            advanceTurnIfNeeded();
        }
    }

    public boolean doubleDown() {
        if (state != GameState.PLAYER_TURN) return false;
        Player p = getCurrentPlayer();
        Hand current = getCurrentHand();
        if (p != null && current != null && gameLogic.doubleHandBet(p, current)) {
            switchAllowed = false;
            advanceTurnIfNeeded();
            return true;
        }
        return false;
    }

    public boolean canDoubleDown() {
        if (state != GameState.PLAYER_TURN) return false;
        Player p = getCurrentPlayer();
        Hand current = getCurrentHand();
        return p != null && current != null && gameLogic.canDouble(p, current);
    }

    public boolean canSplit() {
        if (state != GameState.PLAYER_TURN) return false;
        Player p = getCurrentPlayer();
        Hand current = getCurrentHand();
        return p != null && current != null && gameLogic.canSplit(p, current);
    }

    public boolean split() {
        if (state != GameState.PLAYER_TURN) return false;
        Player p = getCurrentPlayer();
        Hand current = getCurrentHand();
        if (p != null && current != null && gameLogic.split(p, current)) {
            switchAllowed = false;
            advanceTurnIfNeeded();
            return true;
        }
        return false;
    }

    //-----------------------------------------------------------

    private void advanceTurnIfNeeded() {
        while (activePlayerIndex < players.size()) {
            Player p = players.get(activePlayerIndex);
            List<Hand> hands = p.getHands();

            while (activeHandIndex < hands.size()) {
                if (!hands.get(activeHandIndex).isFinished()) {
                    return;
                }
                activeHandIndex++;
            }
            activePlayerIndex++;
            activeHandIndex = 0;
            switchAllowed = true; //every player may switch once, before their first action
        }

        
        finishRound();
    }

    private void finishRound() {
        gameLogic.payout(dealer, players);
        state = GameState.ROUND_OVER;
    }

    //--------------------------------------------------------------------------------------------------

    public void prepareNewRound() {
        dealer.resetHand();
        for (Player p : players) {
            if (state == GameState.BETTING) {
                for (Hand h : p.getHands()) {
                    try {
                        p.addChips(h.getBet());
                    } catch (BadFundsException e) {
                        System.out.println(e.getMessage());
                    }
                }
            }
            p.resetHands();
            for (int i = 0; i < gameLogic.handsPerRound(); i++) { //a new round starts with fresh hands (SWITCH: 2)
                p.addHand(new Hand()); 
            }
        }
        activePlayerIndex = 0;
        activeHandIndex = 0;
        switchAllowed = false;
        state = GameState.BETTING;
    }
}
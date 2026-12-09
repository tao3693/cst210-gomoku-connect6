package cst210.model;

/**
 * Keeps the score over several rounds, for example "Black 2 : 1 White".
 * GameView keeps one ScoreBoard while the players press "Play Again";
 * going back to the main menu starts a new one.
 */
public class ScoreBoard {

    private int blackWins;
    private int whiteWins;
    private int draws;

    /** Records one finished round. Pass EMPTY when the round was a draw. */
    public void record(Stone winner) {
        if (winner == Stone.BLACK) {
            blackWins++;
        } else if (winner == Stone.WHITE) {
            whiteWins++;
        } else {
            draws++;
        }
    }

    /** Returns the number of rounds Black has won. */
    public int getBlackWins() {
        return blackWins;
    }

    /** Returns the number of rounds White has won. */
    public int getWhiteWins() {
        return whiteWins;
    }

    /** Returns the number of drawn rounds. */
    public int getDraws() {
        return draws;
    }

    /** Returns the score as one line of text, shown in the side panel and result window. */
    @Override
    public String toString() {
        return "Black " + blackWins + " : " + whiteWins + " White   (draws: " + draws + ")";
    }
}

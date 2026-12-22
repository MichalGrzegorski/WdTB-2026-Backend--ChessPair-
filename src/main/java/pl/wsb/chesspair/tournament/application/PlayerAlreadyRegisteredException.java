package pl.wsb.chesspair.tournament.application;

public class PlayerAlreadyRegisteredException extends RuntimeException {

    public PlayerAlreadyRegisteredException(String player, String tournament) {
        super("Gracz " + player + " jest już zapisany na turniej " + tournament);
    }
}

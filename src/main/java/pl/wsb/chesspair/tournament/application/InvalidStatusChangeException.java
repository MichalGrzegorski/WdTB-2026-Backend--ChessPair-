package pl.wsb.chesspair.tournament.application;

public class InvalidStatusChangeException extends RuntimeException {

    public InvalidStatusChangeException(Long id) {
        super("Zapis " + id + " jest anulowany i nie można zmienić jego statusu");
    }
}

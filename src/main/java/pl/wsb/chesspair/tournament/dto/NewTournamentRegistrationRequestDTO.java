package pl.wsb.chesspair.tournament.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class NewTournamentRegistrationRequestDTO {

    @NotNull
    @Positive
    private Long playerId;

    @NotNull
    @Positive
    private Long tournamentId;

    public Long getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Long playerId) {
        this.playerId = playerId;
    }

    public Long getTournamentId() {
        return tournamentId;
    }

    public void setTournamentId(Long tournamentId) {
        this.tournamentId = tournamentId;
    }
}

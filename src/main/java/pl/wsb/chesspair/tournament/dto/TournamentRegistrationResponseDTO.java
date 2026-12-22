package pl.wsb.chesspair.tournament.dto;

import java.time.LocalDateTime;
import pl.wsb.chesspair.tournament.entity.TournamentRegistration;

public class TournamentRegistrationResponseDTO {

    private final Long id;
    private final String player;
    private final String tournament;
    private final LocalDateTime registeredAt;
    private final String status;

    public TournamentRegistrationResponseDTO(Long id, String player, String tournament,
                                             LocalDateTime registeredAt, String status) {
        this.id = id;
        this.player = player;
        this.tournament = tournament;
        this.registeredAt = registeredAt;
        this.status = status;
    }

    public static TournamentRegistrationResponseDTO from(TournamentRegistration registration) {
        return new TournamentRegistrationResponseDTO(
                registration.getId(),
                registration.getPlayer().getNickname(),
                registration.getTournament().getName(),
                registration.getRegisteredAt(),
                registration.getStatus());
    }

    public Long getId() {
        return id;
    }

    public String getPlayer() {
        return player;
    }

    public String getTournament() {
        return tournament;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public String getStatus() {
        return status;
    }
}

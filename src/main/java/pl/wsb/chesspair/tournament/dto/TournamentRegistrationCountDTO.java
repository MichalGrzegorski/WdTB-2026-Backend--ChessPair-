package pl.wsb.chesspair.tournament.dto;

import pl.wsb.chesspair.tournament.repository.TournamentRegistrationCount;

public class TournamentRegistrationCountDTO {

    private final String tournament;
    private final long registrations;

    public TournamentRegistrationCountDTO(String tournament, long registrations) {
        this.tournament = tournament;
        this.registrations = registrations;
    }

    public static TournamentRegistrationCountDTO from(TournamentRegistrationCount row) {
        return new TournamentRegistrationCountDTO(row.getTournamentName(), row.getRegistrations());
    }

    public String getTournament() {
        return tournament;
    }

    public long getRegistrations() {
        return registrations;
    }
}
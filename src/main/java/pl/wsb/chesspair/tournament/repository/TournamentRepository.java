package pl.wsb.chesspair.tournament.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.wsb.chesspair.tournament.entity.Tournament;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
}

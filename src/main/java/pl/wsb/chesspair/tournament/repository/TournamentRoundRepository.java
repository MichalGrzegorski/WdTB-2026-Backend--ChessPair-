package pl.wsb.chesspair.tournament.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import pl.wsb.chesspair.tournament.entity.TournamentRound;

public interface TournamentRoundRepository extends JpaRepository<TournamentRound, Long> {

    List<TournamentRound> findByTournament_NameOrderByRoundNumberAsc(String name);
}

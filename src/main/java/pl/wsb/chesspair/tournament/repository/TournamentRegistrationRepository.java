package pl.wsb.chesspair.tournament.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import pl.wsb.chesspair.tournament.entity.TournamentRegistration;

public interface TournamentRegistrationRepository extends JpaRepository<TournamentRegistration, Long> {

    @Query("""
            select t.name as tournamentName, count(r) as registrations
            from TournamentRegistration r join r.tournament t
            group by t.name
            order by count(r) desc, t.name
            """)
    List<TournamentRegistrationCount> countRegistrationsPerTournament();

    boolean existsByPlayer_IdAndTournament_Id(Long playerId, Long tournamentId);

    List<TournamentRegistration> findByStatus(String status);
}

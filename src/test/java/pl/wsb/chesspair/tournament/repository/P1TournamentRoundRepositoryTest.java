package pl.wsb.chesspair.tournament.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;
import pl.wsb.chesspair.tournament.entity.TournamentRound;

@DataJpaTest
class P1TournamentRoundRepositoryTest {

    @Autowired
    private TournamentRoundRepository rounds;

    @Test
    @Sql("/sql/p1.sql")
    @DisplayName("P1 Jakie rundy obejmuje turniej o podanej nazwie? W kolejności numerów rund.")
    void p1RoundsOfTournament() {
        List<TournamentRound> found = rounds.findByTournament_NameOrderByRoundNumberAsc("Jesienny turniej Merito");

        assertThat(found).extracting(TournamentRound::getRoundNumber).containsExactly(1, 2, 3);
        assertThat(found).allSatisfy(r -> assertThat(r.getTournament().getName()).isEqualTo("Jesienny turniej Merito"));
    }

    @Test
    @DisplayName("P1 Turniej o nieistniejącej nazwie nie ma rund")
    void p1UnknownTournament() {
        assertThat(rounds.findByTournament_NameOrderByRoundNumberAsc("Brak turnieju")).isEmpty();
    }
}

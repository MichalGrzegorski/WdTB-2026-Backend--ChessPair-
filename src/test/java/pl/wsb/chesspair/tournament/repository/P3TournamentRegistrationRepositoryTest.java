package pl.wsb.chesspair.tournament.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;

@DataJpaTest
class P3TournamentRegistrationRepositoryTest {

    @Autowired
    private TournamentRegistrationRepository registrations;

    @Test
    @Sql("/sql/p3.sql")
    @DisplayName("P3 Ile zgłoszeń graczy wpłynęło na każdy turniej? Od największej liczby zgłoszeń.")
    void p3RegistrationsPerTournament() {
        List<TournamentRegistrationCount> rows = registrations.countRegistrationsPerTournament();

        assertThat(rows)
                .extracting(TournamentRegistrationCount::getTournamentName, TournamentRegistrationCount::getRegistrations)
                .containsExactly(
                        tuple("Jesienny turniej Merito", 4L),
                        tuple("Wieczorny turniej błyskawiczny", 3L),
                        tuple("Październikowy turniej akademicki", 2L));
    }
}

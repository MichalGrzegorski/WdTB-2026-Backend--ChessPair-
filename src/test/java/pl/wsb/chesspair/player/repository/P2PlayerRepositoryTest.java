package pl.wsb.chesspair.player.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.jdbc.Sql;
import pl.wsb.chesspair.player.entity.Player;

@DataJpaTest
class P2PlayerRepositoryTest {

    @Autowired
    private PlayerRepository players;

    @Test
    @Sql("/sql/p2.sql")
    @DisplayName("P2 Którzy gracze mają co najmniej jedno zgłoszenie na turniej złożone w podanym okresie? Każdy gracz tylko raz.")
    void p2PlayersRegisteredInPeriod() {
        List<Player> found = players.playersRegisteredBetween(
                LocalDateTime.of(2026, 11, 1, 0, 0), LocalDateTime.of(2026, 11, 30, 23, 59));

        assertThat(found).extracting(Player::getNickname)
                .containsExactly("BialaWieza", "BialySkoczek", "CzarnyGoniec", "CzarnyHetman");
    }
}

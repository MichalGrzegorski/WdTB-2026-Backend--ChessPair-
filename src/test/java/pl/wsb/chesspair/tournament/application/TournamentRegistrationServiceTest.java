package pl.wsb.chesspair.tournament.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import pl.wsb.chesspair.tournament.dto.NewTournamentRegistrationRequestDTO;
import pl.wsb.chesspair.tournament.dto.TournamentRegistrationResponseDTO;

@DataJpaTest
@Import(TournamentRegistrationService.class)
class TournamentRegistrationServiceTest {

    @Autowired
    private TournamentRegistrationService service;

    @Test
    @DisplayName("Lista zwraca wszystkie zapisy z data.sql")
    void all() {
        assertThat(service.all()).hasSize(7)
                .extracting(TournamentRegistrationResponseDTO::getPlayer)
                .contains("BialaWieza", "CzarnyHetman");
    }

    @Test
    @DisplayName("Nowy zapis dostaje id, status PENDING i trafia na listę")
    void register() {
        TournamentRegistrationResponseDTO saved = service.register(request(1L, 1L));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getPlayer()).isEqualTo("BialySkoczek");
        assertThat(saved.getTournament()).isEqualTo("Jesienny turniej Merito");
        assertThat(saved.getStatus()).isEqualTo("PENDING");
        assertThat(service.all()).hasSize(8);
    }

    @Test
    @DisplayName("Gracz nie może zapisać się drugi raz na ten sam turniej")
    void registerTwice() {
        assertThatThrownBy(() -> service.register(request(3L, 1L)))
                .isInstanceOf(PlayerAlreadyRegisteredException.class)
                .hasMessageContaining("BialaWieza");
    }

    private static NewTournamentRegistrationRequestDTO request(Long playerId, Long tournamentId) {
        NewTournamentRegistrationRequestDTO request = new NewTournamentRegistrationRequestDTO();
        request.setPlayerId(playerId);
        request.setTournamentId(tournamentId);
        return request;
    }
}

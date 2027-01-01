package pl.wsb.chesspair.tournament.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.tuple;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import pl.wsb.chesspair.tournament.dto.NewTournamentRegistrationRequestDTO;
import pl.wsb.chesspair.tournament.dto.TournamentRegistrationResponseDTO;
import pl.wsb.chesspair.tournament.dto.TournamentRegistrationCountDTO;
import pl.wsb.chesspair.tournament.dto.ChangeRegistrationStatusRequestDTO;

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

    @Test
    @DisplayName("Zapis po id zwraca gracza i turniej")
    void byId() {
        TournamentRegistrationResponseDTO found = service.byId(1L);

        assertThat(found.getPlayer()).isEqualTo("BialaWieza");
        assertThat(found.getTournament()).isEqualTo("Jesienny turniej Merito");
    }

    @Test
    @DisplayName("Nieistniejący zapis rzuca ResourceNotFoundException")
    void byIdNotFound() {
        assertThatThrownBy(() -> service.byId(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    @DisplayName("Nie można zapisać gracza, który nie istnieje")
    void registerUnknownPlayer() {
        assertThatThrownBy(() -> service.register(request(99L, 1L)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("Raport zwraca liczbę zgłoszeń na każdy turniej")
    void report() {
        assertThat(service.report())
                .extracting(TournamentRegistrationCountDTO::getTournament,
                        TournamentRegistrationCountDTO::getRegistrations)
                .containsExactly(
                        tuple("Wieczorny turniej błyskawiczny", 3L),
                        tuple("Jesienny turniej Merito", 2L),
                        tuple("Październikowy turniej akademicki", 2L));
    }

    @Test
    @DisplayName("Wyszukiwanie zwraca 7 potwierdzonych zapisów")
    void searchConfirmed() {
        assertThat(service.search("CONFIRMED")).hasSize(7)
                .extracting(TournamentRegistrationResponseDTO::getStatus)
                .containsOnly("CONFIRMED");
    }

    @Test
    @DisplayName("Brak anulowanych zapisów zwraca pustą listę")
    void searchCancelled() {
        assertThat(service.search("CANCELLED")).isEmpty();
    }

    @Test
    @DisplayName("Anulowanie zapisu zmienia status na CANCELLED")
    void cancelRegistration() {
        ChangeRegistrationStatusRequestDTO request = new ChangeRegistrationStatusRequestDTO();
        request.setStatus("CANCELLED");
        TournamentRegistrationResponseDTO result = service.changeStatus(1L, request);
        assertThat(result.getStatus()).isEqualTo("CANCELLED");
    }

    @Test
    @DisplayName("Nie można zmienić statusu anulowanego zapisu")
    void changeCancelledRegistration() {
        ChangeRegistrationStatusRequestDTO request = new ChangeRegistrationStatusRequestDTO();
        request.setStatus("CANCELLED");
        service.changeStatus(1L, request);
        request.setStatus("CONFIRMED");
        assertThatThrownBy(() -> service.changeStatus(1L, request))
                .isInstanceOf(InvalidStatusChangeException.class);
    }



    private static NewTournamentRegistrationRequestDTO request(Long playerId, Long tournamentId) {
        NewTournamentRegistrationRequestDTO request = new NewTournamentRegistrationRequestDTO();
        request.setPlayerId(playerId);
        request.setTournamentId(tournamentId);
        return request;
    }
}

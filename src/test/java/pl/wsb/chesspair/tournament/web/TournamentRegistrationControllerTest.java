package pl.wsb.chesspair.tournament.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pl.wsb.chesspair.tournament.application.PlayerAlreadyRegisteredException;
import pl.wsb.chesspair.tournament.application.TournamentRegistrationService;
import pl.wsb.chesspair.tournament.dto.TournamentRegistrationResponseDTO;
import pl.wsb.chesspair.tournament.application.ResourceNotFoundException;
import pl.wsb.chesspair.tournament.dto.TournamentRegistrationCountDTO;
import pl.wsb.chesspair.tournament.application.InvalidStatusChangeException;

@WebMvcTest(TournamentRegistrationController.class)
class TournamentRegistrationControllerTest {

    private static final String URL = "/api/registrations";
    private static final String BODY = "{\"playerId\": 1, \"tournamentId\": 1}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private TournamentRegistrationService service;

    @Test
    @DisplayName("GET zwraca 200 i listę zapisów")
    void all() throws Exception {
        when(service.all()).thenReturn(List.of(registration()));

        mvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].player").value("BialySkoczek"));
    }

    @Test
    @DisplayName("POST zwraca 201 i adres nowego zapisu")
    void register() throws Exception {
        when(service.register(any())).thenReturn(registration());

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/registrations/8"))
                .andExpect(jsonPath("$.id").value(8));
    }

    @Test
    @DisplayName("POST bez gracza zwraca 400 i nie woła serwisu")
    void registerInvalid() throws Exception {
        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content("{\"tournamentId\": 1}"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("POST zapisanego już gracza zwraca 409")
    void registerTwice() throws Exception {
        when(service.register(any())).thenThrow(new PlayerAlreadyRegisteredException("BialySkoczek", "Turniej"));

        mvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(BODY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Gracz już zapisany"));
    }

    @Test
    @DisplayName("GET po id zwraca 200 i jeden zapis")
    void byId() throws Exception {
        when(service.byId(8L)).thenReturn(registration());

        mvc.perform(get(URL + "/8"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(8));
    }

    @Test
    @DisplayName("GET nieistniejącego zapisu zwraca 404")
    void byIdNotFound() throws Exception {
        when(service.byId(999L)).thenThrow(new ResourceNotFoundException("Zapis 999 nie istnieje"));

        mvc.perform(get(URL + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Nie znaleziono"));
    }

    @Test
    @DisplayName("GET raportu zwraca 200 i liczbę zgłoszeń")
    void report() throws Exception {
        when(service.report()).thenReturn(List.of(new TournamentRegistrationCountDTO("Jesienny turniej Merito", 2)));

        mvc.perform(get(URL + "/report"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].registrations").value(2));
    }

    @Test
    @DisplayName("PATCH z niepoprawnym statusem zwraca 400")
    void changeStatusInvalid() throws Exception {
        mvc.perform(patch(URL + "/8/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"ABC\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    @DisplayName("PATCH anulowanego zapisu zwraca 409")
    void changeStatusConflict() throws Exception {
        when(service.changeStatus(eq(8L), any()))
                .thenThrow(new InvalidStatusChangeException(8L));
        mvc.perform(patch(URL + "/8/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"CONFIRMED\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title")
                        .value("Niedozwolona zmiana statusu"));
    }

    private static TournamentRegistrationResponseDTO registration() {
        return new TournamentRegistrationResponseDTO(8L, "BialySkoczek", "Jesienny turniej Merito",
                LocalDateTime.of(2026, 12, 13, 12, 0), "PENDING");
    }
}

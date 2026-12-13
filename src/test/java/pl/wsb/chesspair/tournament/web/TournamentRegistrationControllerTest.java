package pl.wsb.chesspair.tournament.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

    private static TournamentRegistrationResponseDTO registration() {
        return new TournamentRegistrationResponseDTO(8L, "BialySkoczek", "Jesienny turniej Merito",
                LocalDateTime.of(2026, 12, 13, 12, 0), "PENDING");
    }
}

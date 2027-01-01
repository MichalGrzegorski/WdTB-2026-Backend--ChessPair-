package pl.wsb.chesspair.tournament.web;

import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import pl.wsb.chesspair.tournament.application.TournamentRegistrationService;
import pl.wsb.chesspair.tournament.dto.NewTournamentRegistrationRequestDTO;
import pl.wsb.chesspair.tournament.dto.TournamentRegistrationResponseDTO;
import pl.wsb.chesspair.tournament.dto.TournamentRegistrationCountDTO;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PatchMapping;
import pl.wsb.chesspair.tournament.dto.ChangeRegistrationStatusRequestDTO;

@RestController
@RequestMapping("/api/registrations")
public class TournamentRegistrationController {

    private final TournamentRegistrationService service;

    public TournamentRegistrationController(TournamentRegistrationService service) {
        this.service = service;
    }

    @GetMapping
    public List<TournamentRegistrationResponseDTO> all() {
        return service.all();
    }

    @GetMapping("/search")
    public List<TournamentRegistrationResponseDTO> search(@RequestParam String status) {
        return service.search(status);
    }

    @GetMapping("/{id}")
    public TournamentRegistrationResponseDTO byId(@PathVariable Long id) {
        return service.byId(id);
    }

    @GetMapping("/report")
    public List<TournamentRegistrationCountDTO> report() {
        return service.report();
    }

    @PostMapping
    public ResponseEntity<TournamentRegistrationResponseDTO> register(
            @Valid @RequestBody NewTournamentRegistrationRequestDTO request) {
        TournamentRegistrationResponseDTO saved = service.register(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @PatchMapping("/{id}/status")
    public TournamentRegistrationResponseDTO
    changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeRegistrationStatusRequestDTO request) {
        return service.changeStatus(id, request);
    }


}

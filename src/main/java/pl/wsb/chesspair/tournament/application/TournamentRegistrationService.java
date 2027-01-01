package pl.wsb.chesspair.tournament.application;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.wsb.chesspair.player.entity.Player;
import pl.wsb.chesspair.player.repository.PlayerRepository;
import pl.wsb.chesspair.tournament.dto.NewTournamentRegistrationRequestDTO;
import pl.wsb.chesspair.tournament.dto.TournamentRegistrationResponseDTO;
import pl.wsb.chesspair.tournament.entity.Tournament;
import pl.wsb.chesspair.tournament.entity.TournamentRegistration;
import pl.wsb.chesspair.tournament.repository.TournamentRegistrationRepository;
import pl.wsb.chesspair.tournament.repository.TournamentRepository;
import pl.wsb.chesspair.tournament.dto.TournamentRegistrationCountDTO;
import pl.wsb.chesspair.tournament.dto.ChangeRegistrationStatusRequestDTO;

@Service
@Transactional(readOnly = true)
public class TournamentRegistrationService {

    private static final String NEW_STATUS = "PENDING";

    private final TournamentRegistrationRepository registrations;
    private final PlayerRepository players;
    private final TournamentRepository tournaments;

    public TournamentRegistrationService(TournamentRegistrationRepository registrations,
                                         PlayerRepository players,
                                         TournamentRepository tournaments) {
        this.registrations = registrations;
        this.players = players;
        this.tournaments = tournaments;
    }

    public List<TournamentRegistrationResponseDTO> all() {
        return registrations.findAll().stream().map(TournamentRegistrationResponseDTO::from).toList();
    }

    public List<TournamentRegistrationResponseDTO> search(String status) {
        return registrations.findByStatus(status).stream().map(TournamentRegistrationResponseDTO::from).toList();
    }

    public TournamentRegistrationResponseDTO byId(Long id) {
        return TournamentRegistrationResponseDTO.from(find(id));
    }

    public List<TournamentRegistrationCountDTO> report() {
        return registrations.countRegistrationsPerTournament().stream()
                .map(TournamentRegistrationCountDTO::from)
                .toList();
    }

    @Transactional
    public TournamentRegistrationResponseDTO register(NewTournamentRegistrationRequestDTO request) {
        Player player = players.findById(request.getPlayerId())
                .orElseThrow(() -> new ResourceNotFoundException("Gracz " + request.getPlayerId() + " nie istnieje"));
        Tournament tournament = tournaments.findById(request.getTournamentId())
                .orElseThrow(() -> new ResourceNotFoundException("Turniej " + request.getTournamentId() + " nie istnieje"));
        if (registrations.existsByPlayer_IdAndTournament_Id(player.getId(), tournament.getId())) {
            throw new PlayerAlreadyRegisteredException(player.getNickname(), tournament.getName());
        }
        TournamentRegistration saved = registrations.save(
                new TournamentRegistration(player, tournament, LocalDateTime.now(), NEW_STATUS));
        return TournamentRegistrationResponseDTO.from(saved);
    }

    @Transactional
    public TournamentRegistrationResponseDTO changeStatus(Long id, ChangeRegistrationStatusRequestDTO request) {
        TournamentRegistration registration = find(id);

        if ("CANCELLED".equals(registration.getStatus())) {
            throw new InvalidStatusChangeException(id);
        }

        registration.changeStatus(request.getStatus());
        return TournamentRegistrationResponseDTO.from(registration);
    }

    private TournamentRegistration find(Long id) {
        return registrations.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Zapis " + id + " nie istnieje"));
    }
}

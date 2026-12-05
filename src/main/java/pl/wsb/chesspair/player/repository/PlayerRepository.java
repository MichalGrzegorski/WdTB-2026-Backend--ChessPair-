package pl.wsb.chesspair.player.repository;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import pl.wsb.chesspair.player.entity.Player;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    @Query("""
            select distinct p from TournamentRegistration r join r.player p
            where r.registeredAt between :from and :to
            order by p.nickname
            """)
    List<Player> playersRegisteredBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}

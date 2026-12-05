insert into tournament_registration (player_id, tournament_id, registered_at, status) values
    ((select id from player where nickname = 'CzarnySkoczek'), (select id from tournament where name = 'Wieczorny turniej błyskawiczny'), '2026-12-01 09:00:00', 'CONFIRMED');

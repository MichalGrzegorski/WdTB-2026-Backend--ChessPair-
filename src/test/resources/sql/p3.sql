insert into tournament_registration (player_id, tournament_id, registered_at, status) values
    ((select id from player where nickname = 'BialySkoczek'), (select id from tournament where name = 'Jesienny turniej Merito'), '2026-11-19 10:00:00', 'CONFIRMED'),
    ((select id from player where nickname = 'CzarnyGoniec'), (select id from tournament where name = 'Jesienny turniej Merito'), '2026-11-19 10:15:00', 'CONFIRMED');

insert into tournament_round (tournament_id, round_number, starts_at, status) values
    ((select id from tournament where name = 'Jesienny turniej Merito'), 3, '2026-11-21 16:00:00', 'SCHEDULED'),
    ((select id from tournament where name = 'Jesienny turniej Merito'), 2, '2026-11-21 13:00:00', 'SCHEDULED');

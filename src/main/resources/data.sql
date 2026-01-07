INSERT INTO team (id, name, continent)
VALUES
    (1,'Real Madrid', 'EUROPA'),
    (2,'FC Barcelona', 'EUROPA'),
    (3,'Atletico de Madrid', 'EUROPA'),
    (4,'Al Ahly SC', 'AFRICA'),
    (5,'Inter Miami CF', 'AMERICA');


INSERT INTO player(id, name, age, position, id_team, goal_nb)
VALUES
    (1,'Thibault Courtois', 32, 'GK', 1),
    (2,'Dani Carvajal', 33, 'DEF', 1),
    (3,'Jude Bellingham', 21, 'MIDF', 1),
    (4,'Robert Lewandowski', 36, 'STR', 2),
    (5,'Antoine Griezmann', 33, 'STR', 3);

--Nombre de but de chaque joueur
UPDATE player SET goal_nb = 0    WHERE name = 'Thibault Courtois';
UPDATE player SET goal_nb = 5    WHERE name = 'Dani Carvajal';
UPDATE player SET goal_nb = 65   WHERE name = 'Jude Bellingham';
UPDATE player SET goal_nb = NULL  WHERE name = 'Robert Lewandowski';
UPDATE player SET goal_nb = NULL  WHERE name = 'Antoine Griezmann';
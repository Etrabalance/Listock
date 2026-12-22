BEGIN;
INSERT INTO users(login, password_hash, name, role)
VALUES ('Admin', crypt('Admin1234', gen_salt('bf', 10)), 'Администратор', 'ADMIN');

INSERT INTO users(login, password_hash, name, role)
SELECT login, crypt('Demo1234', gen_salt('bf', 10)), name, role FROM (VALUES
    ('alina','Алина Соколова','CLIENT'),
    ('damir','Дамир Ахметов','CLIENT'),
    ('vera','Вера Попова','CLIENT'),
    ('roman','Роман Левин','CLIENT'),
    ('aliya','Алия Омарова','CLIENT'),
    ('max','Максим Орлов','CLIENT'),
    ('olga','Ольга Сафина','CLIENT'),
    ('timur','Тимур Алиев','CLIENT'),
    ('sofia','София Ким','CLIENT'),
    ('anton','Антон Белов','CLIENT'),
    ('artem','Артём Власов','WORKER'),
    ('dina','Дина Мусина','WORKER'),
    ('igor','Игорь Носов','WORKER'),
    ('elena','Елена Ли','WORKER'),
    ('askar','Аскар Садыков','WORKER'),
    ('liza','Елизавета Фомина','WORKER'),
    ('oleg','Олег Крылов','WORKER'),
    ('amina','Амина Касымова','WORKER'),
    ('denis','Денис Смирнов','WORKER'),
    ('mira','Мира Юн','WORKER')
) AS demo(login,name,role);

INSERT INTO jobs(client_id,title,category,description,budget)
SELECT users.id,title,category,description,budget FROM (VALUES
    ('alina','Логотип для кофейни','Дизайн','Нужны две версии логотипа для стаканчиков и вывески. Итог в SVG.',18000),
    ('damir','Сайт студии йоги','Разработка','Сверстать адаптивную страницу с расписанием и формой записи.',75000),
    ('olga','Описание коллекции свечей','Тексты','Написать короткие описания для восьми ароматов.',12000),
    ('vera','Монтаж видео из похода','Видео','Собрать из исходников трёхминутный ролик с музыкой.',26000),
    ('roman','Бот для записи на стрижку','Разработка','Добавить выбор мастера, времени и отправку напоминаний.',55000),
    ('alina','Меню на весну','Дизайн','Подготовить к печати двустороннее меню A4.',16000),
    ('timur','Перевод каталога','Перевод','Перевести 20 карточек товара на английский язык.',32000)
) AS sample(login,title,category,description,budget) JOIN users USING(login);
UPDATE jobs SET worker_id=(SELECT id FROM users WHERE login='artem'), status='ACTIVE'
WHERE title='Меню на весну';
COMMIT;

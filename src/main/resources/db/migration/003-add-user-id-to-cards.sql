-- добавляем колонку user_id в таблицу cards
-- раньше карты вообще не были привязаны к пользователям на уровне БД — только в Java коде
ALTER TABLE cards ADD COLUMN user_id BIGINT;

-- говорим БД: user_id в cards должен указывать на реального пользователя из таблицы users
-- если пользователя удалят — БД не даст оставить его карты висеть в воздухе
ALTER TABLE cards ADD CONSTRAINT fk_cards_user
    FOREIGN KEY (user_id) REFERENCES users(id);

BEGIN;
CREATE OR REPLACE FUNCTION check_job_category() RETURNS trigger AS $$
BEGIN
    IF NEW.category NOT IN (
        'Дизайн', 'Разработка', 'Тексты', 'Видео', 'Перевод',
        'Маркетинг', 'Фотография', 'Аудио', 'Анимация', 'Анализ данных'
    ) THEN
        RAISE EXCEPTION 'Unknown category' USING ERRCODE = 'P0010';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS category_limit ON jobs;
CREATE TRIGGER category_limit BEFORE INSERT OR UPDATE OF category ON jobs
FOR EACH ROW EXECUTE FUNCTION check_job_category();
COMMIT;

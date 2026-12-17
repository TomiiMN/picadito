ALTER TABLE clubs ADD COLUMN city_normalized VARCHAR(100);

-- Backfill existing rows. New rows get the value from the application (SearchText.normalize).
UPDATE clubs
SET city_normalized = lower(translate(trim(city),
        'ÁÀÄÂÃáàäâãÉÈËÊéèëêÍÌÏÎíìïîÓÒÖÔÕóòöôõÚÙÜÛúùüûÑñÇç',
        'AAAAAaaaaaEEEEeeeeIIIIiiiiOOOOOoooooUUUUuuuuNnCc'));

ALTER TABLE clubs ALTER COLUMN city_normalized SET NOT NULL;

CREATE INDEX idx_clubs_city_normalized ON clubs (city_normalized);

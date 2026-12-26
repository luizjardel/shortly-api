ALTER TABLE short_urls
    ALTER COLUMN id DROP IDENTITY IF EXISTS;

ALTER TABLE short_urls
    ALTER COLUMN id TYPE UUID
    USING gen_random_uuid();

ALTER TABLE short_urls
    ALTER COLUMN id SET DEFAULT gen_random_uuid();
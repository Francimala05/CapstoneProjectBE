DO $$
DECLARE col text;
BEGIN
  SELECT column_name INTO col FROM information_schema.columns
  WHERE table_name = 'prenotazioni' AND lower(replace(column_name, '_', '')) = 'idutente';
  IF col IS NOT NULL THEN
    EXECUTE format('ALTER TABLE prenotazioni ALTER COLUMN %I DROP NOT NULL', col);
  END IF;
END $$;

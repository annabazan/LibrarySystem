-- Serialized LOB: book metadata from the ISBN lookup stored as one JSON document.
ALTER TABLE book ADD COLUMN metadata TEXT;
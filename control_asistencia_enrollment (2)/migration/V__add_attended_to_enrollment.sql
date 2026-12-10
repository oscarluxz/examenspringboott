-- Ajusta el prefijo V__ al siguiente número disponible en tu proyecto.
ALTER TABLE enrollment
    ADD COLUMN attended BOOLEAN NOT NULL DEFAULT FALSE;

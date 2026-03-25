-- Adiciona campo preferred_language na tabela users
ALTER TABLE users ADD COLUMN preferred_language VARCHAR(5) DEFAULT 'pt';

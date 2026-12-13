-- Indice especifico do PostgreSQL.
--
-- A busca de cliente usa ContainingIgnoreCase, que o Spring traduz para
-- LOWER(nome) LIKE. Um indice sobre a funcao faz essa consulta usar indice
-- em vez de varrer a tabela. H2 nao suporta indice sobre funcao, por isso
-- esta migracao fica numa pasta lida apenas quando o banco e PostgreSQL.
CREATE INDEX IF NOT EXISTS idx_clientes_nome_lower ON clientes (LOWER(nome));

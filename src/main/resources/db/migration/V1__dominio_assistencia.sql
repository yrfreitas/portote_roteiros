-- Schema do dominio de assistencia tecnica.
--
-- Portado do sistema em producao da Porto Tec. As decisoes de tipo seguem o
-- original: valores monetarios em NUMERIC (nunca ponto flutuante, por causa
-- do arredondamento) e datas em TIMESTAMP, nao em texto.

CREATE TABLE clientes (
    id              BIGSERIAL PRIMARY KEY,
    nome            VARCHAR(160) NOT NULL,
    tipo_pessoa     VARCHAR(2)   NOT NULL DEFAULT 'PF',
    cpf_cnpj        VARCHAR(18),
    telefone        VARCHAR(20),
    email           VARCHAR(160),
    cep             VARCHAR(9),
    endereco        VARCHAR(200),
    numero          VARCHAR(20),
    complemento     VARCHAR(80),
    bairro          VARCHAR(80),
    cidade          VARCHAR(80),
    estado          VARCHAR(2),
    observacao      TEXT,
    criado_em       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMP
);
-- Busca por nome e o filtro mais usado na tela de atendimento.
CREATE INDEX idx_clientes_nome ON clientes (nome);
-- UNIQUE aceita varios NULL, entao cliente sem documento nao conflita.
CREATE UNIQUE INDEX uq_clientes_cpf_cnpj ON clientes (cpf_cnpj);

CREATE TABLE tecnicos (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(120) NOT NULL,
    cor         VARCHAR(7)   NOT NULL DEFAULT '#1a6fd4',
    ativo       BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE catalogo_servicos (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(160)  NOT NULL UNIQUE,
    valor       NUMERIC(12,2) NOT NULL DEFAULT 0,
    ativo       BOOLEAN       NOT NULL DEFAULT TRUE,
    criado_em   TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ordens_servico (
    id                BIGSERIAL PRIMARY KEY,
    cliente_id        BIGINT NOT NULL REFERENCES clientes (id) ON DELETE RESTRICT,
    tecnico_id        BIGINT REFERENCES tecnicos (id) ON DELETE SET NULL,
    atendente         VARCHAR(120),
    tipo_aparelho     VARCHAR(80),
    marca             VARCHAR(80),
    modelo            VARCHAR(80),
    numero_serie      VARCHAR(80),
    acessorios        VARCHAR(255),
    defeito_declarado TEXT,
    taxa_avaliacao    NUMERIC(12,2) NOT NULL DEFAULT 0,
    status            VARCHAR(30)   NOT NULL DEFAULT 'ABERTA',
    observacao        TEXT,
    criado_em         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em     TIMESTAMP,
    encerrado_em      TIMESTAMP
);
CREATE INDEX idx_os_cliente ON ordens_servico (cliente_id);
CREATE INDEX idx_os_status  ON ordens_servico (status);

CREATE TABLE ordem_servico_itens (
    id                BIGSERIAL PRIMARY KEY,
    ordem_servico_id  BIGINT NOT NULL REFERENCES ordens_servico (id) ON DELETE CASCADE,
    descricao         VARCHAR(200)  NOT NULL,
    quantidade        NUMERIC(12,3) NOT NULL DEFAULT 1,
    valor_unitario    NUMERIC(12,2) NOT NULL DEFAULT 0,
    criado_em         TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_os_itens_os ON ordem_servico_itens (ordem_servico_id);

CREATE TABLE estoque_itens (
    id            BIGSERIAL PRIMARY KEY,
    codigo        VARCHAR(60)   NOT NULL UNIQUE,
    descricao     VARCHAR(200),
    marca         VARCHAR(80),
    aparelho      VARCHAR(80),
    modelo        VARCHAR(80),
    saldo         NUMERIC(12,3) NOT NULL DEFAULT 0,
    custo_medio   NUMERIC(12,4) NOT NULL DEFAULT 0,
    preco_venda   NUMERIC(12,2) NOT NULL DEFAULT 0,
    estoque_minimo NUMERIC(12,3) NOT NULL DEFAULT 0,
    criado_em     TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP
);

CREATE TABLE estoque_movimentos (
    id          BIGSERIAL PRIMARY KEY,
    item_id     BIGINT NOT NULL REFERENCES estoque_itens (id) ON DELETE CASCADE,
    tipo        VARCHAR(10)   NOT NULL,
    quantidade  NUMERIC(12,3) NOT NULL,
    saldo_apos  NUMERIC(12,3) NOT NULL,
    custo_unitario NUMERIC(12,4),
    origem      VARCHAR(40),
    referencia  VARCHAR(80),
    observacao  VARCHAR(255),
    criado_em   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_mov_item ON estoque_movimentos (item_id, criado_em DESC);

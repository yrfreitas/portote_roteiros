-- Dados de demonstracao.
--
-- Nomes, documentos e enderecos sao ficticios, criados para que qualquer
-- pessoa possa abrir o sistema e testar sem cadastrar nada antes. Nenhum
-- dado real de cliente da operacao original aparece aqui.

INSERT INTO tecnicos (nome, cor, ativo) VALUES
  ('Ricardo Alves',  '#1a6fd4', TRUE),
  ('Juliana Prado',  '#17a673', TRUE),
  ('Marcos Tavares', '#d68910', TRUE);

INSERT INTO catalogo_servicos (nome, valor, ativo) VALUES
  ('Diagnostico em bancada',            80.00,  TRUE),
  ('Troca de placa eletronica',         420.00, TRUE),
  ('Limpeza e higienizacao completa',   160.00, TRUE),
  ('Reparo de sistema de refrigeracao', 540.00, TRUE),
  ('Visita tecnica em domicilio',       120.00, TRUE);

INSERT INTO clientes (nome, tipo_pessoa, cpf_cnpj, telefone, cep, endereco, numero, bairro, cidade, estado) VALUES
  ('Helena Barcelos',        'PF', '123.456.789-00',     '(11) 94000-1010', '03010-000', 'Rua das Acacias',    '240', 'Bras',        'Sao Paulo', 'SP'),
  ('Otavio Pimenta',         'PF', '987.654.321-00',     '(11) 94000-2020', '04101-300', 'Rua Vergueiro',      '1180','Vila Mariana','Sao Paulo', 'SP'),
  ('Padaria Trigo de Ouro',  'PJ', '12.345.678/0001-90', '(11) 3555-7070',  '02011-000', 'Av. Santa Ines',     '905', 'Santana',     'Sao Paulo', 'SP'),
  ('Clara Monteiro',         'PF', '456.789.123-00',     '(11) 94000-3030', '05420-010', 'Rua Harmonia',       '77',  'Pinheiros',   'Sao Paulo', 'SP'),
  ('Mercado Sao Jorge',      'PJ', '98.765.432/0001-10', '(11) 3555-8080',  '08191-350', 'Av. Ragueb Chohfi',  '2300','Itaquera',    'Sao Paulo', 'SP');

-- Ordens em estados diferentes, para a lista mostrar o fluxo inteiro.
INSERT INTO ordens_servico (cliente_id, tecnico_id, atendente, tipo_aparelho, marca, modelo, numero_serie, defeito_declarado, taxa_avaliacao, status, observacao) VALUES
  (1, 1, 'Balcao', 'Micro-ondas',  'Panasonic', 'NN-ST35',   'PA2291045', 'Nao aquece e faz ruido ao ligar',            80.00,  'EM_REPARO',            'Peca ja aprovada pelo cliente'),
  (2, 2, 'Balcao', 'Geladeira',    'Brastemp',  'BRM54',     'BR8830112', 'Nao gela na parte de baixo',                 80.00,  'AGUARDANDO_APROVACAO', 'Orcamento enviado por WhatsApp'),
  (3, 3, 'Balcao', 'Forno eletrico','Fischer',  'Gourmet 46','FI5520398', 'Resistencia inferior queimada',              80.00,  'PRONTA',               'Cliente avisado, aguardando retirada'),
  (4, 1, 'Balcao', 'Lava-roupas',  'Electrolux','LTD15',     'EL7741260', 'Nao centrifuga e trava no enxague',          80.00,  'EM_ANALISE',           NULL),
  (5, 2, 'Balcao', 'Freezer',      'Consul',    'CVU30',     'CO3318874', 'Formacao excessiva de gelo',                 80.00,  'ENTREGUE',             'Servico concluido e retirado'),
  (1, NULL,'Balcao','Cooktop',     'Fischer',   'Sintese 4', 'FI9902233', 'Acendimento automatico falha em duas bocas', 80.00,  'ABERTA',               NULL);

INSERT INTO ordem_servico_itens (ordem_servico_id, descricao, quantidade, valor_unitario) VALUES
  (1, 'Troca de placa eletronica',         1, 420.00),
  (1, 'Diagnostico em bancada',            1,  80.00),
  (2, 'Reparo de sistema de refrigeracao', 1, 540.00),
  (3, 'Resistencia inferior 220V',         1, 185.00),
  (3, 'Limpeza e higienizacao completa',   1, 160.00),
  (5, 'Limpeza e higienizacao completa',   1, 160.00);

INSERT INTO estoque_itens (codigo, descricao, marca, aparelho, modelo, saldo, custo_medio, preco_venda, estoque_minimo) VALUES
  ('PLC-NNST35',  'Placa eletronica de potencia',   'Panasonic',  'Micro-ondas',   'NN-ST35',    6, 180.0000, 420.00, 2),
  ('RES-FG46',    'Resistencia inferior 220V',      'Fischer',    'Forno',         'Gourmet 46', 1,  72.5000, 185.00, 3),
  ('TRM-BRM54',   'Termostato de controle',         'Brastemp',   'Geladeira',     'BRM54',      9,  48.0000, 130.00, 4),
  ('BMB-LTD15',   'Bomba de drenagem',              'Electrolux', 'Lava-roupas',   'LTD15',      4,  65.0000, 170.00, 2),
  ('SEN-CVU30',   'Sensor de degelo',               'Consul',     'Freezer',       'CVU30',      0,  39.9000, 110.00, 2),
  ('VLV-SNT4',    'Valvula de gas para cooktop',    'Fischer',    'Cooktop',       'Sintese 4',  12, 27.3000,  79.00, 5);

-- Movimentos que explicam os saldos acima, como manda a regra do livro-razao.
INSERT INTO estoque_movimentos (item_id, tipo, quantidade, saldo_apos, custo_unitario, origem, referencia, observacao) VALUES
  (1, 'ENTRADA', 8,  8, 180.0000, 'compra', 'NF 10233', 'Lote inicial'),
  (1, 'SAIDA',   2,  6, 180.0000, 'os',     'OS 1',     'Aplicada no reparo'),
  (2, 'ENTRADA', 4,  4,  72.5000, 'compra', 'NF 10240', NULL),
  (2, 'SAIDA',   3,  1,  72.5000, 'os',     'OS 3',     'Consumo do mes'),
  (3, 'ENTRADA', 9,  9,  48.0000, 'compra', 'NF 10251', NULL),
  (4, 'ENTRADA', 4,  4,  65.0000, 'compra', 'NF 10260', NULL),
  (5, 'ENTRADA', 2,  2,  39.9000, 'compra', 'NF 10266', NULL),
  (5, 'SAIDA',   2,  0,  39.9000, 'balcao', 'VD 88',    'Venda de balcao'),
  (6, 'ENTRADA', 12, 12, 27.3000, 'compra', 'NF 10271', NULL);

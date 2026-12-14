# Portotec Roteiros

API de gestão de uma assistência técnica autorizada: ordem de serviço,
clientes, técnicos, catálogo de serviços e estoque com custo médio ponderado.

> **Sobre esta versão.** O sistema rodou um ano em produção numa assistência
> técnica em São Paulo, atendendo a equipe todos os dias. Esta é a reescrita
> do núcleo em **Java com Spring Boot**. O histórico de commits anterior a
> dezembro de 2026 é da implementação original, e continua aqui.

---

## Stack

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 17 |
| Framework | Spring Boot 3.5 |
| Persistência | Spring Data JPA · Hibernate |
| Banco | PostgreSQL |
| Migrações | Flyway |
| Validação | Bean Validation |
| Testes | JUnit 5 · Mockito · AssertJ |
| Build | Maven |

---

## O domínio

Um equipamento entra, é diagnosticado, orçado, aprovado ou não, reparado e
devolvido. Cada etapa é um estado, e as transições válidas estão declaradas
num único lugar.

```
ABERTA ──► EM_ANALISE ──► AGUARDANDO_APROVACAO ──┬──► APROVADA ──► EM_REPARO ──► PRONTA ──► ENTREGUE
                                                 └──► REPROVADA ─────────────────────────► ENTREGUE

qualquer etapa em andamento ──► CANCELADA
```

`PRONTA` só vai para `ENTREGUE`: depois que o reparo terminou, cancelar
deixaria o aparelho consertado sem documento de saída.

---

## Decisões que valem explicação

**Máquina de estados num só arquivo.** No sistema original a regra de
transição vivia espalhada e divergia entre a tela do balcão e a do técnico —
dava para marcar uma ordem como entregue sem ter passado pelo reparo.
Centralizada em `StatusOrdemServico`, existe uma única resposta para
"essa mudança pode".

**`BigDecimal` em todo valor monetário.** `double` acumula erro de
arredondamento, e aqui o número vira fatura. O custo médio guarda quatro
casas, não duas: é resultado de divisão, e arredondar a cada entrada faz o
erro crescer com o tempo.

**Estoque é livro-razão.** Nenhum ponto do sistema escreve em `saldo` ou
`custo_medio` diretamente — toda alteração passa pelo `EstoqueService` e
gera um movimento. Lançamento errado se corrige com outro em sentido
contrário, nunca apagando. Foi assim que o estoque divergiu antes: duas
telas mexendo no mesmo número por caminhos diferentes.

**Descrição do item é cópia, não referência.** Se o preço de um serviço
mudar no catálogo em março, a ordem fechada em janeiro continua mostrando
o que foi cobrado na época.

**Técnico e serviço são desativados, nunca apagados.** Os dois aparecem no
histórico de ordens antigas; remover a linha deixaria esse histórico órfão.

**`ddl-auto=validate`.** O schema é versionado em migrações Flyway, não
inferido pelo Hibernate. Evita alteração silenciosa de tabela em produção.

---

## Custo médio ponderado

```
custoNovo = (saldoAntigo × custoAntigo + quantidade × custoUnitário)
            ÷ (saldoAntigo + quantidade)
```

Dez peças a R$ 100 e depois dez a R$ 200 dão custo médio de R$ 150, não
R$ 200. A saída reduz o saldo e **não** altera o custo médio: tirar peça da
prateleira não muda quanto as que ficaram custaram.

---

## API

### Clientes
```
GET    /api/clientes?busca=&page=&size=
GET    /api/clientes/{id}
POST   /api/clientes
PUT    /api/clientes/{id}
```

### Ordens de serviço
```
GET    /api/ordens?status=EM_REPARO
GET    /api/ordens/{id}
GET    /api/ordens/{id}/resumo
GET    /api/ordens/{id}/total
POST   /api/ordens?clienteId={id}
PATCH  /api/ordens/{id}/status?novo=EM_ANALISE
PATCH  /api/ordens/{id}/tecnico?tecnicoId={id}
POST   /api/ordens/{id}/itens
DELETE /api/ordens/{id}/itens/{itemId}
```

### Estoque
```
GET    /api/estoque
GET    /api/estoque/reposicao
GET    /api/estoque/{codigo}
POST   /api/estoque
POST   /api/estoque/{codigo}/entradas
POST   /api/estoque/{codigo}/saidas
POST   /api/estoque/{codigo}/ajustes
```

### Técnicos e serviços
```
GET    /api/tecnicos        POST /api/tecnicos        DELETE /api/tecnicos/{id}
GET    /api/servicos        POST /api/servicos        DELETE /api/servicos/{id}
```

---

## Erros

Formato único, qualquer que seja a rota:

| Situação | HTTP |
|---|---|
| Recurso inexistente | `404` |
| Validação de campo | `400`, com o mapa de campos |
| Regra de negócio recusou | `422` |

```json
{
  "momento": "2026-12-07T09:30:00",
  "status": 422,
  "erro": "Transicao invalida: ABERTA para ENTREGUE. A partir de ABERTA sao possiveis: [EM_ANALISE, CANCELADA]"
}
```

---

## Rodando

### Sem instalar nada além do Java

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Sobe em `http://localhost:8080` com banco em memória, schema criado pelo
Flyway e dados fictícios já carregados. O painel abre na raiz e a API fica
documentada em `/swagger-ui.html`.

### Com PostgreSQL

Nenhuma credencial fica no repositório: tudo vem de variável de ambiente.

```bash
export DB_URL='jdbc:postgresql://localhost:5432/portotec'
export DB_USER='postgres'
export DB_PASSWORD='...'

./mvnw spring-boot:run      # :8080, Flyway cria o schema
./mvnw test                 # 21 testes
```

### Docker

```bash
docker build -t portotec .
docker run -p 8080:8080 -e DB_URL=... -e DB_USER=... -e DB_PASSWORD=... portotec
```

---

## Painel

A raiz serve uma tela em HTML, CSS e JavaScript puro, sem build: lista de
ordens com os botões de avanço que a máquina de estados permite naquele
momento, cadastro de cliente e de peça, e entrada, saída e ajuste de
estoque. Serve para abrir o sistema e usar, não só ler a documentação da
API.

Sem framework de frontend porque são três telas sem estado compartilhado
complexo — não pagam o custo de build, dependência e atualização.

---

## Testes

```
StatusOrdemServicoTest   11 testes   transições válidas e proibidas
EstoqueServiceTest       10 testes   custo médio, saldo negativo, auditoria
```

O foco é a regra de negócio, não a infraestrutura: custo médio errado
contamina margem e fechamento do mês, e o erro só aparece no inventário,
meses depois.

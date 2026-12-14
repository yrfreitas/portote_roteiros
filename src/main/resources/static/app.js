// Painel do Portotec Roteiros.
//
// Consome a propria API REST da aplicacao. Mantido sem framework de
// proposito: poucas telas e nenhum estado compartilhado complexo nao
// pagam o custo de build, dependencia e manutencao.

const dinheiro = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

let clientesCache = [];
let tecnicosCache = [];
let movimentoAtual = { codigo: null, tipo: null };

// ----------------------------------------------------------------- utilidades

async function api(caminho, opcoes) {
  const r = await fetch(caminho, opcoes);
  if (!r.ok) {
    let msg = `erro ${r.status}`;
    try {
      const corpo = await r.json();
      // O TratadorDeErros devolve sempre o mesmo formato: campo "erro",
      // ou "campos" quando a falha foi de validacao.
      if (corpo.erro) msg = corpo.erro;
      else if (corpo.campos) msg = Object.values(corpo.campos).join(" · ");
    } catch (_) { /* resposta sem corpo JSON */ }
    throw new Error(msg);
  }
  return r.status === 204 ? null : r.json();
}

const enviarJson = (metodo, corpo) => ({
  method: metodo,
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify(corpo),
});

// A API devolve pagina do Spring Data em alguns recursos e lista em outros.
const itens = (r) => (Array.isArray(r) ? r : r.content || []);

function recado(texto, ruim) {
  const el = document.getElementById("recado");
  el.textContent = texto;
  el.classList.toggle("ruim", !!ruim);
  el.classList.add("visivel");
  setTimeout(() => el.classList.remove("visivel"), 3200);
}

function abrirModal(id) {
  document.getElementById(id).classList.add("aberto");
}
function fecharModal(id) {
  document.getElementById(id).classList.remove("aberto");
  const e = document.querySelector(`#${id} .erro`);
  if (e) e.textContent = "";
}
const valor = (id) => document.getElementById(id).value.trim();

// ----------------------------------------------------------------- ordens

const ROTULO_STATUS = {
  ABERTA: "aberta", EM_ANALISE: "em análise", AGUARDANDO_APROVACAO: "aguardando aprovação",
  APROVADA: "aprovada", REPROVADA: "reprovada", EM_REPARO: "em reparo",
  PRONTA: "pronta", ENTREGUE: "entregue", CANCELADA: "cancelada",
};
const CLASSE_STATUS = {
  ABERTA: "aberta", EM_ANALISE: "analise", AGUARDANDO_APROVACAO: "aguardando",
  APROVADA: "aprovada", REPROVADA: "reprovada", EM_REPARO: "reparo",
  PRONTA: "pronta", ENTREGUE: "entregue", CANCELADA: "cancelada",
};

function marcaStatus(s) {
  return `<span class="marca-status s-${CLASSE_STATUS[s] || "aberta"}">${ROTULO_STATUS[s] || s}</span>`;
}

async function carregarOrdens() {
  const corpo = document.getElementById("tabela-ordens");
  try {
    const lista = itens(await api("/api/ordens?size=50"));
    const resumos = await Promise.all(
      lista.map((o) => api(`/api/ordens/${o.id}/resumo`).catch(() => null))
    );

    corpo.innerHTML = lista.map((o, i) => {
      const r = resumos[i];
      const total = r ? dinheiro.format(r.total) : "—";
      const proximos = r ? r.proximosStatus : [];
      const aparelho = [o.tipoAparelho, o.marca].filter(Boolean).join(" · ") || "—";
      const botoes = proximos.length
        ? proximos.map((p) => {
            const cor = p === "CANCELADA" || p === "REPROVADA" ? "ocre" : "verde";
            return `<button class="mini ${cor}" onclick="mudarStatus(${o.id},'${p}')">${ROTULO_STATUS[p]}</button>`;
          }).join("")
        : '<span class="vazio" style="padding:0">encerrada</span>';
      return `<tr>
        <td>#${o.id}</td>
        <td>${o.cliente ? o.cliente.nome : "—"}</td>
        <td>${aparelho}</td>
        <td>${o.tecnico ? o.tecnico.nome : "—"}</td>
        <td>${marcaStatus(o.status)}</td>
        <td class="num">${total}</td>
        <td>${botoes}</td></tr>`;
    }).join("") || '<tr><td colspan="7" class="vazio">nenhuma ordem</td></tr>';

    const emAndamento = lista.filter((o) => !["ENTREGUE", "CANCELADA"].includes(o.status)).length;
    const prontas = lista.filter((o) => o.status === "PRONTA").length;
    const faturado = resumos.reduce((s, r) => s + (r ? r.total : 0), 0);

    document.getElementById("resumo-ordens").innerHTML = `
      <div class="cartao"><div class="valor">${lista.length}</div><div class="rotulo">ordens no sistema</div></div>
      <div class="cartao"><div class="valor">${emAndamento}</div><div class="rotulo">em andamento</div></div>
      <div class="cartao"><div class="valor">${prontas}</div><div class="rotulo">prontas para retirada</div></div>
      <div class="cartao"><div class="valor">${dinheiro.format(faturado)}</div><div class="rotulo">valor total em ordens</div></div>`;
  } catch (e) {
    corpo.innerHTML = `<tr><td colspan="7" class="vazio">não foi possível carregar: ${e.message}</td></tr>`;
  }
}

async function mudarStatus(id, novo) {
  try {
    await api(`/api/ordens/${id}/status?novo=${novo}`, { method: "PATCH" });
    recado(`OS #${id} agora está ${ROTULO_STATUS[novo]}`);
    carregarOrdens();
  } catch (e) {
    recado(e.message, true);
  }
}

async function criarOrdem() {
  const alvo = document.getElementById("erro-os");
  alvo.textContent = "";
  const clienteId = valor("os-cliente");
  if (!clienteId) { alvo.textContent = "Escolha um cliente."; return; }

  const corpo = {
    tipoAparelho: valor("os-tipo") || null,
    marca: valor("os-marca") || null,
    modelo: valor("os-modelo") || null,
    defeitoDeclarado: valor("os-defeito") || null,
    taxaAvaliacao: Number(valor("os-taxa") || 0),
    atendente: "Balcao",
  };
  try {
    const os = await api(`/api/ordens?clienteId=${clienteId}`, enviarJson("POST", corpo));
    const tecnicoId = valor("os-tecnico");
    if (tecnicoId) {
      await api(`/api/ordens/${os.id}/tecnico?tecnicoId=${tecnicoId}`, { method: "PATCH" });
    }
    fecharModal("modal-os");
    recado(`Ordem #${os.id} aberta`);
    carregarOrdens();
  } catch (e) {
    alvo.textContent = e.message;
  }
}

// ----------------------------------------------------------------- clientes

async function carregarClientes() {
  const corpo = document.getElementById("tabela-clientes");
  try {
    clientesCache = itens(await api("/api/clientes?size=50"));
    corpo.innerHTML = clientesCache.map((c) => `<tr>
        <td>${c.nome}</td><td>${c.tipoPessoa}</td><td>${c.cpfCnpj || "—"}</td>
        <td>${c.telefone || "—"}</td><td>${c.cidade || "—"}</td></tr>`).join("")
      || '<tr><td colspan="5" class="vazio">nenhum cliente</td></tr>';

    document.getElementById("os-cliente").innerHTML =
      '<option value="">selecione…</option>' +
      clientesCache.map((c) => `<option value="${c.id}">${c.nome}</option>`).join("");
  } catch (e) {
    corpo.innerHTML = `<tr><td colspan="5" class="vazio">não foi possível carregar: ${e.message}</td></tr>`;
  }
}

async function carregarTecnicos() {
  try {
    tecnicosCache = await api("/api/tecnicos");
    document.getElementById("os-tecnico").innerHTML =
      '<option value="">sem técnico por enquanto</option>' +
      tecnicosCache.map((t) => `<option value="${t.id}">${t.nome}</option>`).join("");
  } catch (_) { /* a tela continua util mesmo sem a lista */ }
}

async function criarCliente() {
  const alvo = document.getElementById("erro-cliente");
  alvo.textContent = "";
  const corpo = {
    nome: valor("cl-nome"),
    tipoPessoa: valor("cl-tipo"),
    cpfCnpj: valor("cl-doc") || null,
    telefone: valor("cl-fone") || null,
    cidade: valor("cl-cidade") || null,
    estado: "SP",
  };
  try {
    await api("/api/clientes", enviarJson("POST", corpo));
    fecharModal("modal-cliente");
    recado(`Cliente ${corpo.nome} cadastrado`);
    document.getElementById("cl-nome").value = "";
    document.getElementById("cl-doc").value = "";
    carregarClientes();
  } catch (e) {
    alvo.textContent = e.message;
  }
}

// ----------------------------------------------------------------- estoque

async function carregarEstoque() {
  const corpo = document.getElementById("tabela-estoque");
  try {
    const lista = itens(await api("/api/estoque"));
    corpo.innerHTML = lista.map((i) => {
      const baixo = Number(i.saldo) < Number(i.estoqueMinimo);
      return `<tr>
        <td>${i.codigo}</td>
        <td>${i.descricao || "—"}</td>
        <td class="num">${Number(i.saldo).toLocaleString("pt-BR")}</td>
        <td class="num">${dinheiro.format(i.custoMedio)}</td>
        <td class="num">${dinheiro.format(i.precoVenda)}</td>
        <td class="${baixo ? "alerta" : "ok"}">${baixo ? "repor" : "ok"}</td>
        <td>
          <button class="mini verde" onclick="pedirMovimento('${i.codigo}','entrada')">entrada</button>
          <button class="mini ocre"  onclick="pedirMovimento('${i.codigo}','saida')">saída</button>
        </td></tr>`;
    }).join("") || '<tr><td colspan="7" class="vazio">estoque vazio</td></tr>';

    const abaixo = lista.filter((i) => Number(i.saldo) < Number(i.estoqueMinimo)).length;
    const imobilizado = lista.reduce((s, i) => s + Number(i.saldo) * Number(i.custoMedio), 0);
    document.getElementById("resumo-estoque").innerHTML = `
      <div class="cartao"><div class="valor">${lista.length}</div><div class="rotulo">peças cadastradas</div></div>
      <div class="cartao"><div class="valor">${abaixo}</div><div class="rotulo">abaixo do mínimo</div></div>
      <div class="cartao"><div class="valor">${dinheiro.format(imobilizado)}</div><div class="rotulo">valor imobilizado, a custo médio</div></div>`;
  } catch (e) {
    corpo.innerHTML = `<tr><td colspan="7" class="vazio">não foi possível carregar: ${e.message}</td></tr>`;
  }
}

function pedirMovimento(codigo, tipo) {
  movimentoAtual = { codigo, tipo };
  const entrada = tipo === "entrada";
  document.getElementById("mov-titulo").textContent =
    (entrada ? "Entrada de peça" : "Saída de peça") + " · " + codigo;
  document.getElementById("mov-dica").textContent = entrada
    ? "A entrada recalcula o custo médio ponderado da peça."
    : "A saída reduz o saldo e não altera o custo médio.";
  document.getElementById("rotulo-custo").style.display = entrada ? "block" : "none";
  document.getElementById("erro-mov").textContent = "";
  abrirModal("modal-mov");
}

async function confirmarMovimento() {
  const alvo = document.getElementById("erro-mov");
  alvo.textContent = "";
  const { codigo, tipo } = movimentoAtual;
  const quantidade = Number(valor("mov-qtd") || 0);
  const referencia = valor("mov-ref") || null;

  const corpo = tipo === "entrada"
    ? { quantidade, custoUnitario: Number(valor("mov-custo") || 0), origem: "compra", referencia }
    : { quantidade, origem: "balcao", referencia };

  try {
    await api(`/api/estoque/${codigo}/${tipo === "entrada" ? "entradas" : "saidas"}`,
              enviarJson("POST", corpo));
    fecharModal("modal-mov");
    recado(`${tipo === "entrada" ? "Entrada" : "Saída"} de ${quantidade} em ${codigo}`);
    carregarEstoque();
  } catch (e) {
    alvo.textContent = e.message;
  }
}

async function criarPeca() {
  const alvo = document.getElementById("erro-peca");
  alvo.textContent = "";
  const corpo = {
    codigo: valor("pc-codigo"),
    descricao: valor("pc-desc") || null,
    aparelho: valor("pc-aparelho") || null,
    precoVenda: Number(valor("pc-venda") || 0),
    estoqueMinimo: Number(valor("pc-minimo") || 0),
  };
  try {
    await api("/api/estoque", enviarJson("POST", corpo));
    fecharModal("modal-peca");
    recado(`Peça ${corpo.codigo} cadastrada. Use "entrada" para dar saldo.`);
    document.getElementById("pc-codigo").value = "";
    document.getElementById("pc-desc").value = "";
    carregarEstoque();
  } catch (e) {
    alvo.textContent = e.message;
  }
}

// ----------------------------------------------------------------- inicio

document.querySelectorAll(".aba").forEach((b) => {
  b.addEventListener("click", () => {
    document.querySelectorAll(".aba").forEach((x) => x.classList.remove("ativa"));
    document.querySelectorAll(".painel").forEach((x) => x.classList.remove("ativo"));
    b.classList.add("ativa");
    document.getElementById(b.dataset.painel).classList.add("ativo");
  });
});

// Clicar no fundo escuro fecha o modal.
document.querySelectorAll(".fundo-modal").forEach((f) => {
  f.addEventListener("click", (ev) => {
    if (ev.target === f) fecharModal(f.id);
  });
});

carregarClientes();
carregarTecnicos();
carregarOrdens();
carregarEstoque();

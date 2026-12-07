import { useState } from "react";
import { api } from "../services/api";

export default function RelatoriosPage() {
  const [conteudo, setConteudo] = useState("");

  async function carregar(tipo: "faturamento" | "servicos-realizados" | "desempenho-lavadores") {
    const { data } = await api.get(`/relatorios/${tipo}`);
    setConteudo(JSON.stringify(data, null, 2));
  }

  return (
    <section className="space-y-6">
      <div>
        <p className="page-eyebrow">Análise</p>
        <h1 className="mt-2 font-display text-2xl font-extrabold text-white sm:text-3xl">Relatórios</h1>
        <p className="mt-2 text-sm text-slate-400">Consulte indicadores de faturamento e operação.</p>
      </div>
      <div className="flex flex-wrap gap-2">
        <button className="primary-action"
          onClick={() => carregar("faturamento")}>Faturamento</button>
        <button className="primary-action"
          onClick={() => carregar("servicos-realizados")}>Serviços</button>
        <button className="primary-action"
          onClick={() => carregar("desempenho-lavadores")}>Lavadores</button>
      </div>
      {conteudo && (
        <pre className="panel-card overflow-auto p-5 text-sm leading-6 text-slate-300">{conteudo}</pre>
      )}
    </section>
  );
}

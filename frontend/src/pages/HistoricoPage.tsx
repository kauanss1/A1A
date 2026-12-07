import { useState } from "react";
import { api } from "../services/api";

export default function HistoricoPage() {
  const [tipo, setTipo] = useState("clientes");
  const [id, setId] = useState("");
  const [dados, setDados] = useState("");

  async function buscar() {
    const path = tipo === "clientes" ? `/historico/clientes/${id}` : `/historico/veiculos/${id}`;
    try {
      const { data } = await api.get(path);
      setDados(JSON.stringify(data, null, 2));
    } catch {
      setDados("Historico nao encontrado.");
    }
  }

  return (
    <section className="mx-auto max-w-3xl space-y-6">
      <div><p className="page-eyebrow">Consulta</p><h1 className="mt-2 font-display text-3xl font-extrabold text-white">Historico</h1></div>
      <div className="panel-card flex flex-wrap gap-3 p-5">
        <select value={tipo} onChange={(event) => setTipo(event.target.value)} className="field-control"><option value="clientes">Por cliente</option><option value="veiculos">Por veiculo</option></select>
        <input value={id} onChange={(event) => setId(event.target.value)} type="number" min="1" placeholder="ID" className="field-control" />
        <button onClick={buscar} className="primary-action">Consultar</button>
      </div>
      {dados && <pre className="panel-card overflow-auto p-5 text-sm text-slate-300">{dados}</pre>}
    </section>
  );
}

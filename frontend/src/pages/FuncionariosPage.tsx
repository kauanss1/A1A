import { useEffect, useState } from "react";
import { api } from "../services/api";

export default function FuncionariosPage() {
  const [lista, setLista] = useState<any[]>([]);
  const [mensagem, setMensagem] = useState("");

  async function carregar() {
    const { data } = await api.get("/funcionarios");
    setLista(data);
  }
  useEffect(() => { carregar(); }, []);

  return (
    <section className="space-y-6">
      <div><p className="page-eyebrow">Equipe</p><h1 className="mt-2 font-display text-3xl font-extrabold text-white">Funcionarios</h1></div>
      <div className="panel-card overflow-auto p-5">
        {lista.length === 0 ? <p className="text-sm text-slate-400">Nenhum funcionario cadastrado.</p> : (
          <table className="w-full text-left text-sm"><thead className="text-slate-500"><tr><th className="p-2">Nome</th><th className="p-2">Especialidade</th><th className="p-2">Status</th></tr></thead>
            <tbody>{lista.map((item) => <tr key={item.id} className="border-t border-white/5"><td className="p-2 text-white">{item.nome}</td><td className="p-2 text-slate-300">{item.especialidade}</td><td className="p-2 text-slate-300">{item.status}</td></tr>)}</tbody>
          </table>
        )}
      </div>
      {mensagem && <p role="status">{mensagem}</p>}
    </section>
  );
}

import { FormEvent, useEffect, useState } from "react";
import { api } from "../services/api";

export default function TiposServicoPage() {
  const [lista, setLista] = useState<any[]>([]);
  const [mensagem, setMensagem] = useState("");

  async function carregar() {
    const { data } = await api.get("/tipos-servico");
    setLista(data);
  }
  useEffect(() => { carregar(); }, []);

  async function cadastrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      await api.post("/tipos-servico", {
        descricao: form.get("descricao"),
        precoBase: Number(form.get("precoBase")),
        duracaoMin: Number(form.get("duracaoMin")),
        categoria: form.get("categoria")
      });
      setMensagem("Tipo de serviço cadastrado.");
      event.currentTarget.reset();
      await carregar();
    } catch (erro: any) {
      setMensagem(erro?.response?.data?.message ?? "Nao foi possivel cadastrar.");
    }
  }

  return (
    <section className="space-y-6">
      <div><p className="page-eyebrow">Catalogo</p><h1 className="mt-2 font-display text-3xl font-extrabold text-white">Tipos de serviço</h1></div>
      <form onSubmit={cadastrar} className="panel-card grid gap-4 p-6 sm:grid-cols-2">
        <label className="field-label">Descrição<input name="descricao" className="field-control" required /></label>
        <label className="field-label">Categoria<select name="categoria" className="field-control"><option>LAVAGEM_SIMPLES</option><option>LAVAGEM_COMPLETA</option><option>CERA</option><option>HIGIENIZACAO</option></select></label>
        <label className="field-label">Preço base<input name="precoBase" type="number" step="0.01" min="0.01" className="field-control" required /></label>
        <label className="field-label">Duração (min)<input name="duracaoMin" type="number" min="1" className="field-control" required /></label>
        <button className="primary-action sm:col-span-2">Cadastrar tipo</button>
      </form>
      {mensagem && <p role="status" className="rounded-xl border border-brand-400/20 bg-brand-500/10 px-4 py-3 text-sm text-brand-300">{mensagem}</p>}
      <div className="grid gap-3 sm:grid-cols-2">{lista.map((tipo) => <article key={tipo.id} className="panel-card p-5"><p className="text-white font-bold">{tipo.descricao}</p><p className="mt-1 text-sm text-slate-400">R$ {tipo.precoBase} · {tipo.duracaoMin} min · {tipo.categoria}</p></article>)}</div>
    </section>
  );
}

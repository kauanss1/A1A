import { FormEvent, useState } from "react";
import { api } from "../services/api";

export default function VeiculosPage() {
  const [mensagem, setMensagem] = useState("");
  async function cadastrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      await api.post("/veiculos", { clienteId: Number(form.get("clienteId")), placa: form.get("placa"), modelo: form.get("modelo"), cor: form.get("cor") });
      setMensagem("Veiculo cadastrado.");
    } catch (erro: any) {
      setMensagem(erro?.response?.data?.message ?? "Nao foi possivel cadastrar o veiculo.");
    }
  }
  return (
    <section className="mx-auto max-w-2xl space-y-6">
      <div><p className="page-eyebrow">Cadastro rapido</p><h1 className="mt-2 font-display text-3xl font-extrabold text-white">Veiculos</h1></div>
      <form onSubmit={cadastrar} className="panel-card grid gap-5 p-7">
        <label className="field-label">ID do cliente<input name="clienteId" type="number" min="1" className="field-control" required /></label>
        <label className="field-label">Placa<input name="placa" placeholder="ABC-1D23" className="field-control" required /></label>
        <label className="field-label">Modelo<input name="modelo" className="field-control" required /></label>
        <label className="field-label">Cor<input name="cor" className="field-control" required /></label>
        <button className="primary-action">Cadastrar veiculo</button>
        {mensagem && <p role="status" className="rounded-xl border border-brand-400/20 bg-brand-500/10 px-4 py-3 text-sm text-brand-300">{mensagem}</p>}
      </form>
    </section>
  );
}

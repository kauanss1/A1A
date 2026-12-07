import { FormEvent, useState } from "react";
import { api } from "../services/api";

export default function OrdensPage() {
  const [mensagem, setMensagem] = useState("");

  async function registrar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      await api.post("/ordens-servico", {
        clienteId: Number(form.get("clienteId")),
        veiculoId: Number(form.get("veiculoId")),
        lavadorAtendenteId: form.get("lavadorId")
          ? Number(form.get("lavadorId"))
          : null,
        itens: [{
          tipoServicoId: Number(form.get("tipoServicoId")),
          quantidade: 1
        }]
      });
      setMensagem("Ordem de servico registrada.");
      event.currentTarget.reset();
    } catch {
      setMensagem("Nao foi possivel registrar a ordem.");
    }
  }

  return (
    <section className="mx-auto max-w-2xl space-y-6">
      <div>
        <p className="page-eyebrow">Atendimento</p>
        <h1 className="mt-2 font-display text-2xl font-extrabold text-white sm:text-3xl">Nova ordem de serviço</h1>
        <p className="mt-2 text-sm text-slate-400">Informe o cliente, o veículo e o serviço solicitado.</p>
      </div>
      <form onSubmit={registrar} className="panel-card grid gap-5 p-5 sm:p-7">
        {[
          ["clienteId", "ID do cliente"],
          ["veiculoId", "ID do veículo"],
          ["tipoServicoId", "ID do tipo de serviço"],
          ["lavadorId", "ID do lavador (opcional)"]
        ].map(([name, label]) => (
          <label key={name} className="field-label">
            {label}
            <input name={name} type="number" min="1" className="field-control"
              required={name !== "lavadorId"} />
          </label>
        ))}
        <button className="primary-action w-full sm:w-auto">Registrar OS</button>
        {mensagem && <p role="status" className="rounded-xl border border-brand-400/20 bg-brand-500/10 px-4 py-3 text-sm text-brand-300">{mensagem}</p>}
      </form>
    </section>
  );
}

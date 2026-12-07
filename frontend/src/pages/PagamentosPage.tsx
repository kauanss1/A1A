import { FormEvent, useState } from "react";
import { api } from "../services/api";

export default function PagamentosPage() {
  const [mensagem, setMensagem] = useState("");

  async function processar(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    try {
      const { data } = await api.post(`/pagamentos/ordens/${form.get("osId")}`, {
        formaPagamento: form.get("forma")
      });
      setMensagem(`Pagamento: ${data.status}`);
    } catch {
      setMensagem("Pagamento nao processado.");
    }
  }

  return (
    <section className="mx-auto max-w-2xl space-y-6">
      <div>
        <p className="page-eyebrow">Financeiro</p>
        <h1 className="mt-2 font-display text-2xl font-extrabold text-white sm:text-3xl">Processar pagamento</h1>
        <p className="mt-2 text-sm text-slate-400">Registre o pagamento de uma ordem de serviço pronta.</p>
      </div>
      <form onSubmit={processar} className="panel-card grid gap-5 p-5 sm:p-7">
        <label className="field-label">
          ID da OS
          <input name="osId" type="number" min="1" className="field-control" required />
        </label>
        <label className="field-label">
          Forma de pagamento
          <select name="forma" className="field-control">
            <option value="DINHEIRO">Dinheiro</option>
            <option value="PIX">Pix</option>
            <option value="CARTAO_CREDITO">Cartão de crédito</option>
            <option value="CARTAO_DEBITO">Cartão de débito</option>
          </select>
        </label>
        <button className="primary-action w-full sm:w-auto">Processar pagamento</button>
        {mensagem && <p role="status" className="rounded-xl border border-brand-400/20 bg-brand-500/10 px-4 py-3 text-sm text-brand-300">{mensagem}</p>}
      </form>
    </section>
  );
}

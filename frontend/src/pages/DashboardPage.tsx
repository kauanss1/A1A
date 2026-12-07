import { ArrowRight, CarFront, ClipboardList, CreditCard, UsersRound } from "lucide-react";
import { Link } from "react-router-dom";
import StatusBadge from "../components/StatusBadge";

const metricas = [
  { titulo: "Clientes", legenda: "Cadastros e relacionamento", href: "/clientes", Icon: UsersRound },
  { titulo: "Ordens de serviço", legenda: "Acompanhe cada etapa", href: "/ordens", Icon: ClipboardList },
  { titulo: "Veículos", legenda: "Dados vinculados às OS", href: "/ordens", Icon: CarFront },
  { titulo: "Pagamentos", legenda: "Registros e comprovantes", href: "/pagamentos", Icon: CreditCard }
];

export default function DashboardPage() {
  const nome = localStorage.getItem("a1a-nome") ?? "";
  const perfil = localStorage.getItem("a1a-perfil") ?? "";
  return (
    <section className="space-y-8">
      <div>
        <p className="page-eyebrow">Visão geral</p>
        <h1 className="mt-2 font-display text-2xl font-extrabold tracking-tight text-white sm:text-3xl">
          Bem-vindo, {nome.split(" ")[0] || "à A1A"}
        </h1>
        <p className="mt-2 text-sm text-slate-400">
          Acesse rapidamente as ferramentas do seu painel.
        </p>
      </div>

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        {metricas.map(({ titulo, legenda, href, Icon }) => (
          <Link key={titulo} to={href} className="panel-card group p-5 transition hover:-translate-y-0.5 hover:border-brand-400/25 hover:bg-white/[0.055]">
            <div className="flex items-start justify-between">
              <span className="flex h-11 w-11 items-center justify-center rounded-xl border border-brand-400/15 bg-brand-500/10 text-brand-400">
                <Icon size={20} aria-hidden="true" />
              </span>
              <ArrowRight size={17} className="text-slate-600 transition group-hover:translate-x-1 group-hover:text-brand-400" aria-hidden="true" />
            </div>
            <h2 className="mt-5 font-display text-base font-bold text-white">{titulo}</h2>
            <p className="mt-1 text-xs text-slate-400">{legenda}</p>
          </Link>
        ))}
      </div>

      <div className="grid gap-4 lg:grid-cols-[1.4fr_1fr]">
        <article className="panel-card relative overflow-hidden p-6 sm:p-8">
          <div aria-hidden="true" className="absolute -right-10 -top-20 h-56 w-56 rounded-full bg-brand-600/10 blur-3xl" />
          <p className="page-eyebrow">Fluxo de atendimento</p>
          <h2 className="mt-2 font-display text-xl font-bold text-white">Do primeiro contato à entrega.</h2>
          <p className="mt-2 max-w-xl text-sm leading-6 text-slate-400">
            Registre a ordem, acompanhe o serviço e finalize o atendimento com o pagamento vinculado.
          </p>
          <div className="mt-6 flex flex-wrap gap-2" aria-label="Legenda dos status das ordens de serviço">
            <StatusBadge status="AGUARDANDO" />
            <StatusBadge status="EM_LAVAGEM" />
            <StatusBadge status="PRONTO" />
            <StatusBadge status="FINALIZADO" />
            <StatusBadge status="CANCELADO" />
          </div>
        </article>
        <article className="panel-card flex flex-col justify-between p-6">
          <div>
            <p className="page-eyebrow">Seu perfil</p>
            <h2 className="mt-2 font-display text-xl font-bold text-white">{perfil.replaceAll("_", " ")}</h2>
            <p className="mt-2 text-sm leading-6 text-slate-400">
              As opções do menu refletem as ferramentas disponíveis para o seu acesso.
            </p>
          </div>
          <Link to="/ordens" className="mt-6 inline-flex items-center gap-2 text-sm font-semibold text-brand-400 transition hover:text-brand-300">
            Acessar ordens <ArrowRight size={16} aria-hidden="true" />
          </Link>
        </article>
      </div>
    </section>
  );
}

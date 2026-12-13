"use client";

import Link from "next/link";
import { useCallback, useEffect, useMemo, useState } from "react";
import {
  Activity, ArrowDownToLine, ArrowLeft, ArrowRight, BadgeCheck, Bell,
  BriefcaseBusiness, Building2, Check, CheckCircle2, ChevronDown, ChevronLeft,
  ChevronRight, CircleHelp, ClipboardCheck, Download, FileSpreadsheet, FileUp,
  Filter, FolderKanban, GraduationCap, Home, Layers3, LogOut, Menu, MessageSquareText,
  MoreHorizontal, Plus, Printer, Search, ShieldCheck, SlidersHorizontal,
  Sparkles, Target, Trash2, TrendingUp, Upload, UserRound, Users, X, XCircle,
} from "lucide-react";
import type { AnswerOption, Candidate, Competency, Factor, Position, Question } from "@/lib/types";
import {
  ApiError, SESSION_EXPIRED_EVENT, clearSession, downloadBlob, getSession, saveSession,
  type Session,
} from "@/lib/api/client";
import {
  adaptCandidato, adaptComparativoCompetencia, adaptCompetencia, adaptEvaluacionResumen,
  adaptFactor, adaptMeritoCandidato, adaptOpcion, adaptPregunta, adaptPuesto,
  toCandidatoAEvaluar,
  type ComparativeReport, type EvaluacionResumen, type MeritReport, type MeritRow,
} from "@/lib/api/adapters";
import { authApi, candidatosApi, catalogosApi, evaluacionesApi } from "@/lib/api/endpoints";
import type { CandidatoClaveDTO } from "@/lib/api/dto";

type Section = "overview" | "import" | "positions" | "competencies" | "factors" | "questions" | "options" | "evaluation" | "merit" | "comparative";
type ToastState = { type: "success" | "error" | "info"; message: string } | null;
type NavItem = { id: Section; label: string; icon: typeof Home; tag?: string };
type Notify = (type: "success" | "error" | "info", message: string) => void;

type WorkspaceData = {
  candidates: Candidate[];
  competencies: Competency[];
  factors: Factor[];
  answerOptions: AnswerOption[];
  questions: Question[];
  positions: Position[];
  companies: string[];
};

type PositionSummary = { position: Position; evaluations: EvaluacionResumen[] };
type EvaluationRow = EvaluacionResumen & { positionName: string; company: string };

const emptyData: WorkspaceData = {
  candidates: [], competencies: [], factors: [], answerOptions: [], questions: [], positions: [], companies: [],
};

const navGroups: { label: string; items: NavItem[] }[] = [
  { label: "GENERAL", items: [{ id: "overview", label: "Resumen", icon: Home }] },
  { label: "GESTIÓN DE TALENTO", items: [
    { id: "import", label: "Importar candidatos", icon: Upload },
    { id: "evaluation", label: "Evaluar candidatos", icon: ClipboardCheck },
    { id: "merit", label: "Orden de mérito", icon: TrendingUp },
    { id: "comparative", label: "Reporte comparativo", icon: Activity },
  ] },
  { label: "CONFIGURACIÓN", items: [
    { id: "positions", label: "Puestos", icon: BriefcaseBusiness },
    { id: "competencies", label: "Competencias", icon: Target },
    { id: "factors", label: "Factores", icon: Layers3 },
    { id: "questions", label: "Preguntas", icon: MessageSquareText },
    { id: "options", label: "Opciones de respuesta", icon: SlidersHorizontal },
  ] },
];

const statusLabel: Record<string, string> = {
  ACTIVO: "Activo", EN_PROCESO: "En proceso", COMPLETO: "Completo", INCOMPLETO: "Incompleto", SIN_CONTESTAR: "Sin contestar",
};
const statusClass: Record<string, string> = {
  ACTIVO: "status-blue", EN_PROCESO: "status-amber", COMPLETO: "status-green", INCOMPLETO: "status-red", SIN_CONTESTAR: "status-gray",
};

function messageOf(error: unknown, fallback = "Ocurrió un error inesperado."): string {
  return error instanceof ApiError ? error.detalle : fallback;
}

function initials(name: string) {
  return name.split(" ").filter(Boolean).slice(0, 2).map((part) => part[0]).join("").toUpperCase();
}
function downloadFile(filename: string, content: string, mime = "text/plain;charset=utf-8") {
  const blob = new Blob([content], { type: mime });
  const url = URL.createObjectURL(blob);
  const anchor = document.createElement("a");
  anchor.href = url; anchor.download = filename; anchor.click();
  URL.revokeObjectURL(url);
}
function csvEscape(value: string) { return `"${String(value ?? "").replace(/"/g, '""')}"`; }

function PrimaryButton({ children, onClick, disabled, type = "button", icon: Icon, className = "" }: {
  children: React.ReactNode; onClick?: () => void; disabled?: boolean; type?: "button" | "submit"; icon?: typeof Plus; className?: string;
}) {
  return <button type={type} className={`btn btn-primary ${className}`} onClick={onClick} disabled={disabled}>{Icon && <Icon size={16} />}{children}</button>;
}
function SecondaryButton({ children, onClick, disabled, icon: Icon, className = "" }: {
  children: React.ReactNode; onClick?: () => void; disabled?: boolean; icon?: typeof Plus; className?: string;
}) {
  return <button type="button" className={`btn btn-secondary ${className}`} onClick={onClick} disabled={disabled}>{Icon && <Icon size={16} />}{children}</button>;
}
function Field({ label, hint, children, className = "" }: { label: string; hint?: string; children: React.ReactNode; className?: string }) {
  return <div className={`field ${className}`}><label>{label}</label>{children}{hint && <small>{hint}</small>}</div>;
}
// CU009, CU013, CU017, CU021 y CU029: tras el alta se ofrece cargar otro registro.
function CreatedPrompt({ message, onYes, onNo }: { message: string; onYes: () => void; onNo: () => void }) {
  return <div className="alert-box alert-success"><Check size={18} /><div><strong>{message}</strong><div className="alert-actions"><button type="button" className="btn btn-secondary btn-small" onClick={onYes}>SI</button><button type="button" className="btn btn-primary btn-small" onClick={onNo}>NO</button></div></div></div>;
}
function StatusPill({ status }: { status: string }) {
  return <span className={`status-pill ${statusClass[status] ?? "status-gray"}`}><span />{statusLabel[status] ?? status}</span>;
}
function SectionTitle({ eyebrow, title, description, action }: { eyebrow: string; title: string; description: string; action?: React.ReactNode }) {
  return <div className="section-title"><div><div className="eyebrow">{eyebrow}</div><h1>{title}</h1><p>{description}</p></div>{action && <div className="section-actions">{action}</div>}</div>;
}
function Toast({ toast, onClose }: { toast: ToastState; onClose: () => void }) {
  if (!toast) return null;
  const Icon = toast.type === "success" ? CheckCircle2 : toast.type === "error" ? XCircle : CircleHelp;
  return <div className={`toast toast-${toast.type}`} role="status"><Icon size={18} /><span>{toast.message}</span><button onClick={onClose} aria-label="Cerrar"><X size={16} /></button></div>;
}
function FormFooter({ onCancel, label = "Guardar", saving = false }: { onCancel: () => void; label?: string; saving?: boolean }) {
  return <div className="form-footer"><SecondaryButton onClick={onCancel} disabled={saving}>Cancelar</SecondaryButton><PrimaryButton type="submit" icon={Check} disabled={saving}>{saving ? "Guardando..." : label}</PrimaryButton></div>;
}
function LoadingNote({ text = "Cargando datos del servidor..." }: { text?: string }) {
  return <div className="data-loading"><Activity size={14} />{text}</div>;
}

export default function HRWorkspace() {
  const [session, setSession] = useState<Session | null>(null);
  const [booting, setBooting] = useState(true);
  const [mobileNavOpen, setMobileNavOpen] = useState(false);
  const [section, setSection] = useState<Section>("overview");
  const [toast, setToast] = useState<ToastState>(null);
  const [data, setData] = useState<WorkspaceData>(emptyData);
  const [summaries, setSummaries] = useState<PositionSummary[]>([]);
  const [dataLoading, setDataLoading] = useState(false);

  const notify = useCallback<Notify>((type, message) => setToast({ type, message }), []);

  const reload = useCallback(async () => {
    setDataLoading(true);
    try {
      const [candidatos, competencias, factores, opciones, preguntas, empresas, puestos] = await Promise.all([
        candidatosApi.listar(),
        catalogosApi.competencias(),
        catalogosApi.factores(),
        catalogosApi.opciones(),
        catalogosApi.preguntas(),
        catalogosApi.empresas(),
        catalogosApi.puestos(),
      ]);
      const competencies = competencias.map(adaptCompetencia);
      const factors = factores.map((dto) => adaptFactor(dto, competencies));
      const answerOptions = opciones.map(adaptOpcion);
      const questions = preguntas.map((dto) => adaptPregunta(dto, competencies, factors));
      const details = await Promise.all(puestos.map((puesto) => catalogosApi.puesto(String(puesto.id))));
      const positions = details.map(adaptPuesto);
      const byPosition = await Promise.all(positions.map(async (position) => ({
        position,
        evaluations: (await evaluacionesApi.listar(position.id)).map(adaptEvaluacionResumen),
      })));
      setData({
        candidates: candidatos.map(adaptCandidato),
        competencies, factors, answerOptions, questions, positions,
        companies: empresas.map((empresa) => empresa.razonSocial),
      });
      setSummaries(byPosition);
    } catch (error) {
      if (error instanceof ApiError && error.status === 401) return;
      notify("error", messageOf(error, "No se pudieron cargar los datos del servidor."));
    } finally {
      setDataLoading(false);
    }
  }, [notify]);

  // CU001: al recargar la página se restaura la sesión con el token guardado.
  useEffect(() => {
    const stored = getSession();
    if (!stored) { setBooting(false); return; }
    authApi.sesion()
      .then((sesion) => { saveSession(sesion); setSession(sesion); })
      .catch(() => { clearSession(); setSession(null); })
      .finally(() => setBooting(false));
  }, []);

  useEffect(() => {
    if (session) void reload();
  }, [session, reload]);

  useEffect(() => {
    const onExpired = () => {
      setSession(null);
      setData(emptyData);
      setSummaries([]);
      setToast({ type: "error", message: "La sesión venció. Volvé a ingresar." });
    };
    window.addEventListener(SESSION_EXPIRED_EVENT, onExpired);
    return () => window.removeEventListener(SESSION_EXPIRED_EVENT, onExpired);
  }, []);

  const handleLogin = useCallback(async (usuario: string, contrasenia: string): Promise<string | null> => {
    try {
      const sesion = await authApi.login(usuario.trim().toUpperCase(), contrasenia);
      saveSession(sesion);
      setSession(sesion);
      setSection("overview");
      return null;
    } catch (error) {
      return messageOf(error, "No se pudo iniciar sesión.");
    }
  }, []);

  const handleLogout = useCallback(async () => {
    try { await authApi.logout(); } catch { /* la sesión local se limpia igual */ }
    clearSession();
    setSession(null);
    setData(emptyData);
    setSummaries([]);
    setSection("overview");
  }, []);

  const goTo = (next: Section) => { setSection(next); setMobileNavOpen(false); setToast(null); };

  const evaluationRows = useMemo<EvaluationRow[]>(
    () => summaries.flatMap(({ position, evaluations }) => evaluations.map((evaluation) => ({
      ...evaluation, positionName: position.name, company: position.company,
    }))),
    [summaries],
  );

  if (booting) {
    return <div className="app-shell"><main className="main-area"><div className="page-content"><div className="panel"><div className="empty-state">Verificando sesión...</div></div></div></main></div>;
  }

  if (!session) {
    return <LoginScreen onLogin={handleLogin} />;
  }

  const userLabel = session.usuario || "CONSULTOR";
  const userInitials = initials(userLabel) || "CH";
  const currentTitle = navGroups.flatMap((group) => group.items).find((item) => item.id === section)?.label ?? "Resumen";

  return <div className="app-shell">
    <aside className={`sidebar ${mobileNavOpen ? "sidebar-open" : ""}`}>
      <div className="brand-lockup">
        <div className="brand-mark"><span>c</span><i /></div>
        <div><strong>Capit<span>@</span>l Humano</strong><small>GESTIÓN DE TALENTO</small></div>
      </div>
      <div className="workspace-chip"><div className="workspace-avatar">CH</div><div><strong>Consultora</strong><small>Espacio de trabajo</small></div><ChevronDown size={15} /></div>
      <nav className="side-nav">
        {navGroups.map((group) => <div className="nav-group" key={group.label}>
          <div className="nav-label">{group.label}</div>
          {group.items.map((item) => {
            const Icon = item.icon;
            return <button key={item.id} className={`nav-item ${section === item.id ? "active" : ""}`} onClick={() => goTo(item.id)}><Icon size={18} strokeWidth={1.8} /><span>{item.label}</span>{section === item.id && <i />}</button>;
          })}
        </div>)}
      </nav>
      <div className="sidebar-bottom">
        <div className="help-card"><div className="help-icon"><CircleHelp size={16} /></div><div><strong>¿Necesitás ayuda?</strong><span>Consultá la guía de uso</span></div><ChevronRight size={15} /></div>
        <Link href="/portal" className="portal-link"><UserRound size={16} /> Portal del candidato <ArrowRight size={14} /></Link>
        <div className="sidebar-user"><div className="user-avatar">{userInitials}</div><div><strong>{userLabel}</strong><small>{session.tipoUsuario || "Consultor"}</small></div><button title="Cerrar sesión" onClick={handleLogout}><LogOut size={16} /></button></div>
      </div>
    </aside>

    <main className="main-area">
      <header className="topbar">
        <button className="mobile-menu" onClick={() => setMobileNavOpen((open) => !open)} aria-label="Abrir menú"><Menu size={20} /></button>
        <div className="breadcrumb"><span>Capit@l Humano</span><ChevronRight size={14} /><strong>{currentTitle}</strong></div>
        <div className="topbar-actions"><div className="topbar-date"><span className="date-dot" /> Panel de consultoría</div><button className="icon-button" aria-label="Notificaciones"><Bell size={18} /><i /></button><div className="topbar-profile"><div className="user-avatar small">{userInitials}</div><span>{userLabel}</span><ChevronDown size={14} /></div></div>
      </header>
      <div className="page-content">
        <Toast toast={toast} onClose={() => setToast(null)} />
        {dataLoading && <LoadingNote />}
        {section === "overview" && <Overview candidates={data.candidates} positions={data.positions} questions={data.questions} evaluationRows={evaluationRows} onNavigate={goTo} />}
        {section === "import" && <ImportCandidates notify={notify} onReload={reload} onNavigate={goTo} />}
        {section === "positions" && <PositionsPage positions={data.positions} competencies={data.competencies} companies={data.companies} notify={notify} onReload={reload} />}
        {section === "competencies" && <CompetenciesPage competencies={data.competencies} factors={data.factors} notify={notify} onReload={reload} />}
        {section === "factors" && <FactorsPage factors={data.factors} competencies={data.competencies} notify={notify} onReload={reload} />}
        {section === "questions" && <QuestionsPage questions={data.questions} competencies={data.competencies} factors={data.factors} answerOptions={data.answerOptions} notify={notify} onReload={reload} />}
        {section === "options" && <OptionsPage answerOptions={data.answerOptions} notify={notify} onReload={reload} />}
        {section === "evaluation" && <EvaluationPage positions={data.positions} competencies={data.competencies} notify={notify} onReload={reload} onNavigate={goTo} />}
        {section === "merit" && <MeritPage notify={notify} />}
        {section === "comparative" && <ComparativePage positions={data.positions} notify={notify} />}
      </div>
      <footer className="app-footer"><span>Capit@l Humano · Gestión de evaluaciones de perfiles</span><span>Versión académica · 2026</span></footer>
    </main>
  </div>;
}

function LoginScreen({ onLogin }: { onLogin: (usuario: string, contrasenia: string) => Promise<string | null> }) {
  const [username, setUsername] = useState("");
  const [password, setPassword] = useState("");
  const [showPassword, setShowPassword] = useState(false);
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!username.trim() || !password.trim()) { setError("Completá ambos campos para continuar."); return; }
    setSubmitting(true);
    const message = await onLogin(username, password);
    setError(message ?? "");
    setSubmitting(false);
  };

  return <div className="login-layout">
    <div className="login-visual"><div className="login-visual-top"><div className="brand-mark light"><span>c</span><i /></div><span>CAPIT@L HUMANO</span></div><div className="login-visual-content"><div className="login-kicker"><span /> TALENTO QUE TRANSFORMA</div><h1>Las personas<br />son el centro<br />de todo.</h1><p>Una nueva forma de acompañar procesos de selección, evaluar competencias y descubrir potencial.</p><div className="login-orbit"><div className="orbit-circle orbit-one" /><div className="orbit-circle orbit-two" /><div className="orbit-center"><Users size={30} /></div><div className="orbit-node node-a"><Target size={17} /></div><div className="orbit-node node-b"><BriefcaseBusiness size={17} /></div><div className="orbit-node node-c"><BadgeCheck size={17} /></div></div></div><div className="login-visual-footer"><span>Personas · Perfiles · Potencial</span><span>© 2026</span></div></div>
    <div className="login-form-side"><div className="login-form-wrap"><div className="login-mobile-brand"><div className="brand-mark"><span>c</span><i /></div><strong>Capit@l Humano</strong></div><div className="login-welcome"><div className="eyebrow">BIENVENIDA/O</div><h2>Ingresá a tu espacio</h2><p>Accedé a la plataforma de gestión de talento.</p></div>
      <form className="login-form" onSubmit={submit}>
        <Field label="Usuario"><div className="input-with-icon"><UserRound size={17} /><input value={username} onChange={(event) => setUsername(event.target.value.toUpperCase())} placeholder="Tu usuario" maxLength={15} autoComplete="username" disabled={submitting} /></div></Field>
        <Field label="Contraseña"><div className="input-with-icon"><ShieldCheck size={17} /><input type={showPassword ? "text" : "password"} value={password} onChange={(event) => setPassword(event.target.value)} placeholder="Tu contraseña" maxLength={20} autoComplete="current-password" disabled={submitting} /><button type="button" onClick={() => setShowPassword(!showPassword)}>{showPassword ? "Ocultar" : "Ver"}</button></div></Field>
        {error && <div className="inline-error"><XCircle size={15} />{error}</div>}
        <button type="submit" className="btn btn-primary login-submit" disabled={submitting}>{submitting ? "Ingresando..." : "Ingresar"} <ArrowRight size={17} /></button>
      </form>
      <div className="login-divider"><span /> o ingresá como <span /></div>
      <Link href="/portal" className="candidate-entry"><div className="candidate-entry-icon"><GraduationCap size={19} /></div><div><strong>Candidato/a</strong><small>Completar un cuestionario de evaluación</small></div><ChevronRight size={18} /></Link>
      <div className="login-security"><ShieldCheck size={15} /> Acceso seguro · Conexión protegida</div>
      <div className="login-demo-note">Perfil dev: usuario <b>docente</b> · contraseña <b>capital2026</b></div>
    </div></div></div>;
}

function Overview({ candidates, positions, questions, evaluationRows, onNavigate }: {
  candidates: Candidate[]; positions: Position[]; questions: Question[]; evaluationRows: EvaluationRow[]; onNavigate: (section: Section) => void;
}) {
  const candidateCount = candidates.length;
  const activeQuestions = questions.filter((question) => question.active);
  const completed = evaluationRows.reduce((sum, row) => sum + row.cantidadCompletos, 0);
  const pending = evaluationRows.reduce((sum, row) => sum + Math.max(row.cantidadCandidatos - row.cantidadCompletos, 0), 0);
  return <>
    <div className="welcome-row"><div><div className="eyebrow">PANEL DE CONSULTORÍA</div><h1>Buen día, revisemos el talento <span>✦</span></h1><p>Este es el resumen de actividad de tu consultora.</p></div><div className="welcome-actions"><button className="btn btn-secondary" onClick={() => onNavigate("import")}><Upload size={16} /> Importar datos</button><PrimaryButton icon={Plus} onClick={() => onNavigate("evaluation")}>Nueva evaluación</PrimaryButton></div></div>
    <div className="stats-grid">
      <div className="stat-card"><div className="stat-top"><span className="stat-icon stat-blue"><Users size={19} /></span><span className="stat-trend"><TrendingUp size={13} /> Activos</span></div><div className="stat-value">{candidateCount.toLocaleString("es-AR")}</div><div className="stat-label">Candidatos registrados</div><div className="stat-foot">Base de talento disponible</div></div>
      <div className="stat-card"><div className="stat-top"><span className="stat-icon stat-green"><BriefcaseBusiness size={19} /></span><span className="stat-trend neutral">Activos</span></div><div className="stat-value">{positions.length}</div><div className="stat-label">Puestos configurados</div><div className="stat-foot">Perfiles en búsqueda</div></div>
      <div className="stat-card"><div className="stat-top"><span className="stat-icon stat-violet"><MessageSquareText size={19} /></span><span className="stat-trend neutral">Biblioteca</span></div><div className="stat-value">{activeQuestions.length}</div><div className="stat-label">Preguntas activas</div><div className="stat-foot">Listas para evaluar</div></div>
      <div className="stat-card"><div className="stat-top"><span className="stat-icon stat-amber"><ClipboardCheck size={19} /></span><span className="stat-trend"><Activity size={13} /> En curso</span></div><div className="stat-value">{pending}</div><div className="stat-label">Cuestionarios pendientes</div><div className="stat-foot">{completed} completados en total</div></div>
    </div>
    <div className="dashboard-grid">
      <section className="panel process-panel"><div className="panel-heading"><div><div className="eyebrow">SEGUIMIENTO</div><h2>Actividad de evaluaciones</h2></div><button className="text-button" onClick={() => onNavigate("merit")}>Ver órdenes de mérito <ArrowRight size={14} /></button></div>
        <div className="process-summary"><div><strong>{completed}</strong><span>Completados</span></div><div><strong>{pending}</strong><span>Pendientes</span></div><div><strong>{evaluationRows.length}</strong><span>Evaluaciones</span></div></div>
        <div className="progress-track"><span style={{ width: `${completed + pending ? Math.max(12, completed / Math.max(completed + pending, 1) * 100) : 0}%` }} /></div>
        <div className="legend-row"><span><i className="legend-dot green" /> Completados</span><span><i className="legend-dot amber" /> Pendientes</span></div>
        <div className="recent-evaluations">{evaluationRows.slice(0, 3).map((row) => {
          const total = row.cantidadCandidatos;
          const done = row.cantidadCompletos;
          return <div className="recent-evaluation" key={row.id}><div className="evaluation-symbol"><FolderKanban size={17} /></div><div className="evaluation-info"><strong>{row.positionName}</strong><span>{row.company} · Evaluación {row.id}</span></div><div className="evaluation-meter"><div className="mini-progress"><span style={{ width: `${total ? done / total * 100 : 0}%` }} /></div><small>{done}/{total} completos</small></div><ChevronRight size={16} className="muted-icon" /></div>;
        })}{evaluationRows.length === 0 && <div className="empty-small">Todavía no hay evaluaciones generadas.</div>}</div>
      </section>
      <section className="panel quick-panel"><div className="panel-heading"><div><div className="eyebrow">ACCESOS RÁPIDOS</div><h2>¿Qué necesitás hacer?</h2></div><span className="soft-icon"><Sparkles size={18} /></span></div>
        <div className="quick-action-list">
          <button className="quick-action" onClick={() => onNavigate("import")}><div className="quick-action-icon tint-blue"><FileUp size={18} /></div><div><strong>Importar candidatos</strong><span>Actualizar la base desde un archivo CSV</span></div><ArrowRight size={16} /></button>
          <button className="quick-action" onClick={() => onNavigate("questions")}><div className="quick-action-icon tint-violet"><MessageSquareText size={18} /></div><div><strong>Gestionar preguntas</strong><span>Crear y organizar preguntas de evaluación</span></div><ArrowRight size={16} /></button>
          <button className="quick-action" onClick={() => onNavigate("positions")}><div className="quick-action-icon tint-green"><BriefcaseBusiness size={18} /></div><div><strong>Crear un puesto</strong><span>Definir el perfil y sus competencias</span></div><ArrowRight size={16} /></button>
          <button className="quick-action" onClick={() => onNavigate("merit")}><div className="quick-action-icon tint-amber"><TrendingUp size={18} /></div><div><strong>Emitir orden de mérito</strong><span>Consultar resultados por puesto</span></div><ArrowRight size={16} /></button>
        </div>
      </section>
    </div>
    <div className="bottom-insight"><div className="insight-art"><span /><span /><span /></div><div><strong>Una buena evaluación empieza con un buen perfil.</strong><p>Revisá que cada competencia tenga factores y preguntas suficientes antes de iniciar una nueva evaluación.</p></div><button className="btn btn-soft" onClick={() => onNavigate("competencies")}>Revisar competencias <ArrowRight size={15} /></button></div>
  </>;
}

function ImportCandidates({ notify, onReload, onNavigate }: { notify: Notify; onReload: () => Promise<void>; onNavigate: (section: Section) => void }) {
  const [file, setFile] = useState<File | null>(null);
  const [fileName, setFileName] = useState("");
  const [rows, setRows] = useState<Record<string, string>[]>([]);
  const [previewError, setPreviewError] = useState("");
  const [busy, setBusy] = useState(false);
  const [stats, setStats] = useState<{ created: number; updated: number; deleted: number } | null>(null);
  const requiredHeaders = ["Nro candidato", "Apellido", "Nombre", "Nro documento", "Tipo documento", "Fecha de nacimiento", "Género", "Nacionalidad", "Email", "Escolaridad", "Eliminado"];
  const normalize = (value: string) => value.trim().toLocaleLowerCase("es-AR").normalize("NFD").replace(/[\u0300-\u036f]/g, "");

  const readFile = (selected?: File) => {
    if (!selected) return;
    setStats(null); setPreviewError(""); setFileName(selected.name); setFile(null);
    if (!selected.name.toLowerCase().endsWith(".csv")) { setPreviewError("El archivo debe tener formato .csv."); setRows([]); return; }
    const reader = new FileReader();
    reader.onload = () => {
      const content = String(reader.result ?? "").replace(/^\uFEFF/, "");
      const lines = content.split(/\r?\n/).filter((line) => line.trim().length > 0);
      if (lines.length < 2) { setPreviewError("El archivo no contiene filas para importar."); setRows([]); return; }
      const headers = lines[0].split(";").map((item) => item.trim());
      const aliases: Record<string, string> = {
        "nro candidato": "nro candidato", "numero de candidato": "nro candidato", "nro. candidato": "nro candidato",
        "apellido": "apellido", "nombre": "nombre", "nro documento": "nro documento", "numero documento": "nro documento",
        "tipo documento": "tipo documento", "fecha de nacimiento": "fecha de nacimiento", "fecha nacimiento": "fecha de nacimiento",
        "genero": "genero", "nacionalidad": "nacionalidad", "email": "email", "escolaridad": "escolaridad", "eliminado": "eliminado",
      };
      const mappedHeaders = headers.map((header) => aliases[normalize(header)] ?? normalize(header));
      const parsed = lines.slice(1).map((line) => {
        const values = line.split(";");
        return Object.fromEntries(mappedHeaders.map((header, index) => [header, (values[index] ?? "").trim()]));
      }).filter((row) => row["nro candidato"]);
      setRows(parsed);
      setFile(selected);
    };
    reader.onerror = () => setPreviewError("No se pudo leer el archivo seleccionado.");
    reader.readAsText(selected, "UTF-8");
  };

  const clearFile = () => { setFile(null); setFileName(""); setRows([]); setStats(null); setPreviewError(""); };

  const importRows = async () => {
    if (!file) { notify("error", "Seleccioná un CSV válido con candidatos antes de importar."); return; }
    setBusy(true); setPreviewError("");
    try {
      const result = await candidatosApi.importar(file);
      setStats({ created: result.candidatosCreados, updated: result.candidatosActualizados, deleted: result.candidatosEliminados });
      await onReload();
      notify("success", "La importación finalizó correctamente.");
    } catch (error) {
      setPreviewError(messageOf(error, "No se pudo importar el archivo."));
      notify("error", "La importación no se pudo completar.");
    } finally {
      setBusy(false);
    }
  };

  return <>
    <SectionTitle eyebrow="CU 06 · SINCRONIZACIÓN DE PERSONAS" title="Importar candidatos" description="Actualizá la base de candidatos desde el sistema de gestión de candidatos y CV." action={<span className="feature-tag"><ShieldCheck size={14} /> Acceso consultor</span>} />
    <div className="import-layout">
      <div className="panel import-main"><div className="panel-heading"><div><h2>Archivo de importación</h2><p>Seleccioná el archivo CSV exportado desde el sistema de origen.</p></div><span className="step-badge">01</span></div>
        <label className={`upload-zone ${fileName ? "upload-zone-selected" : ""}`} htmlFor="candidate-file"><input id="candidate-file" type="file" accept=".csv,text/csv" onChange={(event) => readFile(event.target.files?.[0])} disabled={busy} /><div className="upload-icon"><FileSpreadsheet size={25} /></div><strong>{fileName || "Arrastrá tu archivo CSV acá"}</strong><span>{fileName ? "Archivo listo para revisar" : "o hacé clic para buscarlo en tu equipo"}</span><small>Formato admitido: .csv · Separador: punto y coma (;)</small><span className="upload-browse">Seleccionar archivo</span></label>
        {previewError && <div className="inline-error"><XCircle size={15} />{previewError}</div>}
        {fileName && !previewError && <div className="selected-file"><div className="file-type-icon"><FileSpreadsheet size={19} /></div><div><strong>{fileName}</strong><span>{rows.length} registros detectados</span></div><button onClick={clearFile}><X size={16} /></button></div>}
        {rows.length > 0 && <div className="preview-block"><div className="preview-heading"><div><h3>Vista previa</h3><span>Mostrando los primeros {Math.min(rows.length, 5)} registros</span></div><span className="soft-count">{rows.length} filas</span></div><div className="table-wrap"><table><thead><tr><th>N° candidato</th><th>Apellido y nombre</th><th>Documento</th><th>Email</th><th>Acción</th></tr></thead><tbody>{rows.slice(0, 5).map((row, index) => <tr key={`${row["nro candidato"]}-${index}`}><td className="mono">{row["nro candidato"]}</td><td><strong>{row.apellido} {row.nombre}</strong></td><td>{row["tipo documento"]} {row["nro documento"]}</td><td>{row.email}</td><td>{["true", "1", "si", "sí"].includes(normalize(row.eliminado ?? "false")) ? <span className="mini-action deleted">Baja lógica</span> : <span className="mini-action active">Activo</span>}</td></tr>)}</tbody></table></div></div>}
        {busy && <div className="import-progress"><div className="progress-label"><span>Importando candidatos...</span><b>Procesando</b></div><div className="progress-track"><span style={{ width: "92%" }} /></div></div>}
        <div className="panel-footer-actions"><SecondaryButton onClick={clearFile} disabled={busy}>Cancelar</SecondaryButton><PrimaryButton icon={Upload} disabled={!file || busy} onClick={importRows}>{busy ? "Importando..." : "Importar candidatos"}</PrimaryButton></div>
      </div>
      <aside className="import-aside"><div className="info-card"><div className="info-card-icon"><CircleHelp size={18} /></div><h3>Formato esperado</h3><p>El CSV debe incluir encabezados en la primera fila y separar sus columnas con punto y coma.</p><div className="expected-fields">{requiredHeaders.map((header) => <span key={header}><Check size={12} />{header}</span>)}</div><button className="text-button" onClick={() => downloadFile("plantilla-candidatos.csv", `${requiredHeaders.join(";")}\n1007;Fernández;Ana;40111222;DNI;1999-05-12;M;Argentina;ana.fernandez@mail.com;Ingeniería en Sistemas;false`, "text/csv;charset=utf-8")}>Descargar plantilla <Download size={14} /></button></div>
        <div className="result-card"><div className="result-card-top"><span className="result-icon"><Activity size={17} /></span><span>RESUMEN DE IMPORTACIÓN</span></div>{stats ? <><h3>¡Importación exitosa!</h3><p>Los registros fueron procesados y la base quedó actualizada.</p><div className="result-stats"><div><strong>{stats.created}</strong><span>Creados</span></div><div><strong>{stats.updated}</strong><span>Actualizados</span></div><div><strong>{stats.deleted}</strong><span>Eliminados</span></div></div><div className="result-actions"><PrimaryButton onClick={() => onNavigate("overview")}>Aceptar</PrimaryButton></div></> : <><h3>Sin procesos recientes</h3><p>Cuando importes un archivo, vas a ver acá el resumen de candidatos creados, actualizados y eliminados.</p><div className="result-placeholder"><div><span /><span /><span /></div><b>Esperando archivo</b></div></>}</div></aside>
    </div>
  </>;
}

function PositionsPage({ positions, competencies, companies, notify, onReload }: {
  positions: Position[]; competencies: Competency[]; companies: string[]; notify: Notify; onReload: () => Promise<void>;
}) {
  const [mode, setMode] = useState<"new" | "edit" | null>(null);
  const [editingId, setEditingId] = useState<string | null>(null);
  const [search, setSearch] = useState("");
  const [saving, setSaving] = useState(false);
  // CU009, pasos 3 a 5: tras el alta el sistema pregunta si se desea cargar otro puesto.
  const [createdName, setCreatedName] = useState<string | null>(null);
  const blank = { code: "", name: "", description: "", company: "", cuit: "", competencies: [{ competencyId: "", requiredWeight: 5 }] };
  const [form, setForm] = useState(blank);
  const visible = positions.filter((position) => `${position.code} ${position.name} ${position.company}`.toLowerCase().includes(search.toLowerCase()));
  const companyExists = companies.some((company) => company.trim().toUpperCase() === form.company.trim().toUpperCase());
  const openNew = () => { setForm({ ...blank, competencies: [{ competencyId: competencies[0]?.id ?? "", requiredWeight: 5 }] }); setEditingId(null); setMode("new"); };
  const openEdit = (position: Position) => { setForm({ code: position.code, name: position.name, description: position.description, company: position.company, cuit: "", competencies: position.competencies.map((item) => ({ ...item })) }); setEditingId(position.id); setMode("edit"); };
  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    const issues: string[] = [];
    if (!form.code.trim()) issues.push("Código"); if (!form.name.trim()) issues.push("Nombre del puesto"); if (!form.description.trim()) issues.push("Descripción"); if (!form.company.trim()) issues.push("Empresa");
    if (!form.competencies.length || form.competencies.some((item) => !item.competencyId)) issues.push("Competencias");
    if (issues.length) { notify("error", `Revisá los campos: ${issues.join(", ")}.`); return; }
    if (!companyExists && !form.cuit.trim()) { notify("error", "La empresa no existe en el sistema. Ingresá su CUIT para darla de alta."); return; }
    setSaving(true);
    try {
      if (!companyExists) {
        await catalogosApi.crearEmpresa({ razonSocial: form.company.trim(), cuit: form.cuit.trim() });
      }
      const dto = {
        codigo: form.code.trim().toUpperCase(),
        nombrePuesto: form.name.trim(),
        descripcion: form.description.trim(),
        empresa: form.company.trim(),
        competencias: form.competencies.map((item) => ({
          idCompetencia: Number(item.competencyId),
          nombreCompetencia: competencies.find((competency) => competency.id === item.competencyId)?.name ?? "",
          ponderacionRequerida: Number(item.requiredWeight),
        })),
      };
      if (mode === "edit" && editingId) await catalogosApi.modificarPuesto({ id: Number(editingId), ...dto });
      else await catalogosApi.crearPuesto(dto);
      await onReload();
      setMode(null);
      if (mode === "edit") notify("success", "El puesto se actualizó correctamente.");
      else setCreatedName(dto.nombrePuesto);
    } catch (error) {
      notify("error", messageOf(error, "No se pudo guardar el puesto."));
    } finally {
      setSaving(false);
    }
  };
  return <>
    <SectionTitle eyebrow="CU 09 · ESTRUCTURA ORGANIZACIONAL" title="Puestos y funciones" description="Definí los perfiles que las empresas necesitan cubrir y sus competencias requeridas." action={<PrimaryButton icon={Plus} onClick={openNew} disabled={saving}>Nuevo puesto</PrimaryButton>} />
    {mode && <form className="panel form-panel" onSubmit={submit}><div className="form-heading"><div><div className="eyebrow">{mode === "new" ? "NUEVO REGISTRO" : "EDITAR REGISTRO"}</div><h2>{mode === "new" ? "Crear puesto" : "Modificar puesto"}</h2><p>Completá la información general y asociá las competencias del perfil.</p></div><button type="button" className="icon-button" onClick={() => setMode(null)}><X size={18} /></button></div>
      <div className="form-grid"><Field label="Código"><input value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value.toUpperCase() })} maxLength={20} placeholder="Ej. PST-004" disabled={saving} /></Field><Field label="Nombre del puesto"><input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} maxLength={100} placeholder="Ej. Analista funcional" disabled={saving} /></Field><Field label="Empresa"><input list="company-suggestions" value={form.company} onChange={(e) => setForm({ ...form, company: e.target.value })} maxLength={100} placeholder="Ingresá el nombre de la empresa" disabled={saving} /><datalist id="company-suggestions">{companies.map((company) => <option key={company} value={company} />)}</datalist>{!companyExists && form.company.trim() && <small>La empresa no existe: se dará de alta con el CUIT.</small>}</Field>{!companyExists && form.company.trim() && <Field label="CUIT de la empresa nueva"><input value={form.cuit} onChange={(e) => setForm({ ...form, cuit: e.target.value })} maxLength={20} placeholder="Ej. 30-33333333-3" disabled={saving} /></Field>}<Field label="Descripción" className="span-2"><textarea rows={3} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} maxLength={500} placeholder="Describí el propósito y las principales responsabilidades del puesto." disabled={saving} /></Field></div>
      <div className="subform-heading"><div><h3>Características del puesto</h3><p>Asociá competencias y asigná una ponderación requerida de 0 a 10.</p></div><button type="button" className="text-button" disabled={saving} onClick={() => setForm({ ...form, competencies: [...form.competencies, { competencyId: competencies.find((c) => !form.competencies.some((item) => item.competencyId === c.id))?.id ?? "", requiredWeight: 5 }] })}><Plus size={15} /> Agregar línea</button></div>
      <div className="competency-editor">{form.competencies.map((item, index) => <div className="competency-editor-row" key={index}><span className="row-number">{String(index + 1).padStart(2, "0")}</span><div className="grow"><select value={item.competencyId} disabled={saving} onChange={(e) => setForm({ ...form, competencies: form.competencies.map((row, i) => i === index ? { ...row, competencyId: e.target.value } : row) })}><option value="">Seleccionar competencia</option>{competencies.filter((c) => c.active).map((competency) => <option value={competency.id} key={competency.id} disabled={form.competencies.some((row, i) => i !== index && row.competencyId === competency.id)}>{competency.name}</option>)}</select></div><div className="weight-input"><input type="number" min="0" max="10" step="0.5" value={item.requiredWeight} disabled={saving} onChange={(e) => setForm({ ...form, competencies: form.competencies.map((row, i) => i === index ? { ...row, requiredWeight: Number(e.target.value) } : row) })} /><span>/ 10</span></div><button type="button" className="icon-button danger-icon" disabled={form.competencies.length === 1} onClick={() => setForm({ ...form, competencies: form.competencies.filter((_, i) => i !== index) })}><Trash2 size={16} /></button></div>)}</div>
      <FormFooter onCancel={() => setMode(null)} label={mode === "new" ? "Crear puesto" : "Guardar cambios"} saving={saving} />
    </form>}
    {createdName && <CreatedPrompt message={`El puesto ${createdName} se ha creado correctamente ¿Desea cargar otro?`} onYes={() => { setCreatedName(null); openNew(); }} onNo={() => setCreatedName(null)} />}
    <div className="panel table-panel"><div className="table-toolbar"><div><h2>Perfiles configurados</h2><span>{positions.length} puestos registrados</span></div><div className="toolbar-controls"><div className="search-field"><Search size={16} /><input placeholder="Buscar puesto o empresa..." value={search} onChange={(e) => setSearch(e.target.value)} /></div><button className="filter-button"><Filter size={15} /> Filtros</button></div></div>
      <div className="table-wrap"><table><thead><tr><th>CÓDIGO</th><th>PUESTO / FUNCIÓN</th><th>EMPRESA</th><th>COMPETENCIAS</th><th>ESTADO</th><th /></tr></thead><tbody>{visible.map((position) => <tr key={position.id}><td className="mono">{position.code}</td><td><div className="primary-cell"><strong>{position.name}</strong><span>{position.description}</span></div></td><td><div className="company-cell"><Building2 size={15} />{position.company}</div></td><td><span className="count-chip">{position.competencies.length} competencias</span></td><td><span className="mini-action active">Publicado</span></td><td><button className="row-action" title="Modificar" onClick={() => openEdit(position)}><MoreHorizontal size={18} /></button></td></tr>)}</tbody></table>{visible.length === 0 && <div className="empty-state">No encontramos puestos con ese criterio.</div>}</div>
      <div className="table-bottom"><span>Mostrando {visible.length} de {positions.length} puestos</span><span className="pagination"><button disabled><ChevronLeft size={15} /></button><b>1</b><button disabled><ChevronRight size={15} /></button></span></div>
    </div>
  </>;
}

function CompetenciesPage({ competencies, factors, notify, onReload }: {
  competencies: Competency[]; factors: Factor[]; notify: Notify; onReload: () => Promise<void>;
}) {
  const [mode, setMode] = useState(false); const [search, setSearch] = useState(""); const [saving, setSaving] = useState(false);
  const [createdName, setCreatedName] = useState<string | null>(null);
  const [form, setForm] = useState({ code: "", name: "", description: "", kind: "Técnica" as Competency["kind"] });
  const visible = competencies.filter((item) => `${item.code} ${item.name} ${item.kind}`.toLowerCase().includes(search.toLowerCase()));
  const factorCount = (competencyId: string) => factors.filter((factor) => factor.competencyId === competencyId).length;
  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    setSaving(true);
    try {
      await catalogosApi.crearCompetencia({
        codigo: form.code.trim().toUpperCase(),
        nombre: form.name.trim(),
        descripcion: form.description.trim(),
        tipo: form.kind === "Técnica" ? "TECNICA" : "ACTITUDINAL",
      });
      await onReload();
      setForm({ code: "", name: "", description: "", kind: "Técnica" }); setMode(false);
      setCreatedName(form.name.trim());
    } catch (error) {
      notify("error", messageOf(error, "No se pudo crear la competencia."));
    } finally {
      setSaving(false);
    }
  };
  return <>
    <SectionTitle eyebrow="CU 13 · MODELO DE COMPETENCIAS" title="Competencias" description="Administrá las competencias técnicas y actitudinales que describen cada perfil." action={<PrimaryButton icon={Plus} onClick={() => setMode(!mode)}>{mode ? "Cerrar formulario" : "Nueva competencia"}</PrimaryButton>} />
    {mode && <form className="panel form-panel compact-form" onSubmit={submit}><div className="form-heading"><div><div className="eyebrow">NUEVA COMPETENCIA</div><h2>Crear competencia</h2><p>Los campos son obligatorios y el código y nombre deben ser únicos.</p></div><span className="step-badge">CU 13</span></div><div className="form-grid"><Field label="Código"><input value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value.toUpperCase() })} maxLength={20} placeholder="COMP-005" disabled={saving} /></Field><Field label="Nombre"><input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} maxLength={100} placeholder="Ej. Pensamiento analítico" disabled={saving} /></Field><Field label="Tipo"><select value={form.kind} onChange={(e) => setForm({ ...form, kind: e.target.value as Competency["kind"] })} disabled={saving}><option>Técnica</option><option>Actitudinal</option></select></Field><Field label="Descripción" className="span-2"><textarea rows={3} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} placeholder="Describí el alcance de esta competencia." disabled={saving} /></Field></div><FormFooter onCancel={() => setMode(false)} label="Crear competencia" saving={saving} /></form>}
    {createdName && <CreatedPrompt message={`La competencia ${createdName} se ha creado correctamente ¿Desea cargar otra?`} onYes={() => { setCreatedName(null); setMode(true); }} onNo={() => setCreatedName(null)} />}
    <div className="catalog-summary-row"><div className="catalog-mini-card"><span className="stat-icon stat-blue"><Target size={18} /></span><div><strong>{competencies.filter((item) => item.kind === "Técnica").length}</strong><span>Técnicas</span></div></div><div className="catalog-mini-card"><span className="stat-icon stat-green"><Users size={18} /></span><div><strong>{competencies.filter((item) => item.kind === "Actitudinal").length}</strong><span>Actitudinales</span></div></div><div className="catalog-mini-card"><span className="stat-icon stat-violet"><Layers3 size={18} /></span><div><strong>{competencies.length}</strong><span>Total de competencias</span></div></div></div>
    <div className="panel table-panel"><div className="table-toolbar"><div><h2>Biblioteca de competencias</h2><span>Catálogo general del sistema</span></div><div className="toolbar-controls"><div className="search-field"><Search size={16} /><input placeholder="Buscar competencia..." value={search} onChange={(e) => setSearch(e.target.value)} /></div></div></div><div className="table-wrap"><table><thead><tr><th>CÓDIGO</th><th>COMPETENCIA</th><th>TIPO</th><th>FACTORES</th><th>ESTADO</th></tr></thead><tbody>{visible.map((item) => <tr key={item.id}><td className="mono">{item.code}</td><td><div className="primary-cell"><strong>{item.name}</strong><span>{item.description}</span></div></td><td><span className={`type-pill ${item.kind === "Técnica" ? "type-tech" : "type-att"}`}>{item.kind}</span></td><td><span className="count-chip">{factorCount(item.id)} factores</span></td><td><span className="mini-action active">Activa</span></td></tr>)}</tbody></table>{visible.length === 0 && <div className="empty-state">No hay competencias que coincidan.</div>}</div><div className="table-bottom"><span>Mostrando {visible.length} de {competencies.length} competencias</span></div></div>
  </>;
}

function FactorsPage({ factors, competencies, notify, onReload }: {
  factors: Factor[]; competencies: Competency[]; notify: Notify; onReload: () => Promise<void>;
}) {
  const [mode, setMode] = useState(false); const [search, setSearch] = useState(""); const [saving, setSaving] = useState(false);
  const [createdName, setCreatedName] = useState<string | null>(null);
  const [form, setForm] = useState({ code: "", name: "", description: "", competencyId: "", order: 1 });
  const activeCompetencies = competencies.filter((item) => item.active);
  const selectedCompetencyFactors = factors.filter((factor) => factor.competencyId === form.competencyId);
  const visible = factors.filter((factor) => `${factor.code} ${factor.name} ${competencies.find((c) => c.id === factor.competencyId)?.name ?? ""}`.toLowerCase().includes(search.toLowerCase()));
  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    const competency = competencies.find((item) => item.id === form.competencyId);
    if (!competency) { notify("error", "Seleccioná una competencia."); return; }
    setSaving(true);
    try {
      await catalogosApi.crearFactor({
        codigo: form.code.trim().toUpperCase(),
        nombre: form.name.trim(),
        descripcion: form.description.trim(),
        nroOrden: Number(form.order),
        nombreCompetencia: competency.name,
      });
      await onReload();
      setForm({ code: "", name: "", description: "", competencyId: "", order: 1 }); setMode(false);
      setCreatedName(form.name.trim());
    } catch (error) {
      notify("error", messageOf(error, "No se pudo crear el factor."));
    } finally {
      setSaving(false);
    }
  };
  return <>
    <SectionTitle eyebrow="CU 17 · ESTRUCTURA DE FACTORES" title="Factores" description="Organizá cada competencia en factores evaluables y definí su orden." action={<PrimaryButton icon={Plus} onClick={() => { setForm({ code: "", name: "", description: "", competencyId: activeCompetencies[0]?.id ?? "", order: (factors.filter((f) => f.competencyId === activeCompetencies[0]?.id).length + 1) }); setMode(!mode); }}>Nuevo factor</PrimaryButton>} />
    {mode && <form className="panel form-panel compact-form" onSubmit={submit}><div className="form-heading"><div><div className="eyebrow">NUEVO FACTOR</div><h2>Crear factor</h2><p>Un factor pertenece a una única competencia. Su orden no puede repetirse dentro de ella.</p></div><span className="step-badge">CU 17</span></div><div className="form-grid"><Field label="Código"><input value={form.code} onChange={(e) => setForm({ ...form, code: e.target.value.toUpperCase() })} maxLength={20} placeholder="FACT-006" disabled={saving} /></Field><Field label="Nombre"><input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} maxLength={100} placeholder="Ej. Resolución de problemas" disabled={saving} /></Field><Field label="Competencia"><select value={form.competencyId} disabled={saving} onChange={(e) => setForm({ ...form, competencyId: e.target.value, order: factors.filter((f) => f.competencyId === e.target.value).length + 1 })}><option value="">Seleccionar competencia</option>{activeCompetencies.map((item) => <option value={item.id} key={item.id}>{item.name}</option>)}</select></Field><Field label="Número de orden"><select value={form.order} disabled={saving} onChange={(e) => setForm({ ...form, order: Number(e.target.value) })}>{Array.from({ length: Math.max(8, selectedCompetencyFactors.length + 2) }, (_, index) => index + 1).map((number) => <option value={number} key={number}>{number}{factors.some((f) => f.competencyId === form.competencyId && f.order === number) ? " · ocupado" : ""}</option>)}</select></Field><Field label="Descripción" className="span-2"><textarea rows={3} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} maxLength={500} placeholder="Describí qué aspecto de la competencia evalúa este factor." disabled={saving} /></Field></div><FormFooter onCancel={() => setMode(false)} label="Crear factor" saving={saving} /></form>}
    {createdName && <CreatedPrompt message={`El factor ${createdName} se ha creado correctamente ¿Desea cargar otro?`} onYes={() => { setCreatedName(null); setMode(true); }} onNo={() => setCreatedName(null)} />}
    <div className="panel table-panel"><div className="table-toolbar"><div><h2>Factores registrados</h2><span>{factors.length} factores en {competencies.length} competencias</span></div><div className="toolbar-controls"><div className="search-field"><Search size={16} /><input placeholder="Buscar factor o competencia..." value={search} onChange={(e) => setSearch(e.target.value)} /></div></div></div><div className="table-wrap"><table><thead><tr><th>ORDEN</th><th>CÓDIGO</th><th>FACTOR</th><th>COMPETENCIA</th><th>DESCRIPCIÓN</th></tr></thead><tbody>{[...visible].sort((a, b) => a.order - b.order).map((item) => <tr key={item.id}><td><span className="order-chip">{String(item.order).padStart(2, "0")}</span></td><td className="mono">{item.code}</td><td><strong>{item.name}</strong></td><td>{competencies.find((c) => c.id === item.competencyId)?.name ?? "—"}</td><td className="secondary-cell">{item.description}</td></tr>)}</tbody></table>{visible.length === 0 && <div className="empty-state">No hay factores que coincidan.</div>}</div><div className="table-bottom"><span>Mostrando {visible.length} de {factors.length} factores</span></div></div>
  </>;
}

function QuestionsPage({ questions, competencies, factors, answerOptions, notify, onReload }: {
  questions: Question[]; competencies: Competency[]; factors: Factor[]; answerOptions: AnswerOption[]; notify: Notify; onReload: () => Promise<void>;
}) {
  const [searchCompetency, setSearchCompetency] = useState(""); const [searchFactor, setSearchFactor] = useState(""); const [searchName, setSearchName] = useState("");
  const [mode, setMode] = useState<"new" | "edit" | null>(null); const [editingId, setEditingId] = useState<string | null>(null); const [selectedId, setSelectedId] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);
  const [createdName, setCreatedName] = useState<string | null>(null);
  const [searching, setSearching] = useState(false);
  // CU020, paso 2: la grilla arranca vacía hasta que el actor busca con al menos un criterio.
  const [results, setResults] = useState<Question[] | null>(null);
  const [applied, setApplied] = useState<{ competency: string; factor: string; name: string } | null>(null);
  const [form, setForm] = useState({ competencyId: "", factorId: "", name: "", statement: "", description: "", answerOptionId: "", weights: [] as number[] });
  const [showAI, setShowAI] = useState(false);
  const activeFactors = factors.filter((factor) => factor.competencyId === form.competencyId && factor.active);
  const visible = results ?? [];
  const runSearch = async (criteria: { competency: string; factor: string; name: string }) => {
    if (!criteria.competency.trim() && !criteria.factor.trim() && !criteria.name.trim()) {
      notify("error", "Ingresá al menos un criterio de búsqueda.");
      return;
    }
    setSearching(true);
    try {
      const dtos = await catalogosApi.preguntas({ competencia: criteria.competency, factor: criteria.factor, nombre: criteria.name });
      // CU022: la lista no trae idOpcionRespuesta; se identifica la opción comparando orden y descripción de los ítems.
      const adapted = dtos.map((dto) => {
        const question = adaptPregunta(dto, competencies, factors);
        if (question.answerOptionId) return question;
        const match = answerOptions.find((option) =>
          option.items.length === dto.respuestas.length &&
          [...dto.respuestas].sort((a, b) => a.orden - b.orden).every((item, index) =>
            option.items[index].order === item.orden &&
            option.items[index].description.trim().toUpperCase() === (item.descripcion ?? "").trim().toUpperCase()));
        return match ? { ...question, answerOptionId: match.id } : question;
      });
      setResults(adapted);
      setApplied(criteria);
      setSelectedId(null);
    } catch (error) {
      notify("error", messageOf(error, "No se pudieron buscar las preguntas."));
    } finally {
      setSearching(false);
    }
  };
  const currentOption = answerOptions.find((option) => option.id === form.answerOptionId);
  const openNew = () => { setEditingId(null); setSelectedId(null); setForm({ competencyId: competencies[0]?.id ?? "", factorId: factors.find((item) => item.competencyId === competencies[0]?.id)?.id ?? "", name: "", statement: "", description: "", answerOptionId: answerOptions[0]?.id ?? "", weights: answerOptions[0]?.items.map(() => 0) ?? [] }); setMode("new"); };
  const openEdit = (question: Question) => { setEditingId(question.id); setSelectedId(question.id); setForm({ competencyId: question.competencyId, factorId: question.factorId, name: question.name, statement: question.statement, description: question.description, answerOptionId: question.answerOptionId, weights: [...question.weights] }); setMode("edit"); };
  const chooseOption = (optionId: string) => { const option = answerOptions.find((item) => item.id === optionId); setForm({ ...form, answerOptionId: optionId, weights: option?.items.map(() => 0) ?? [] }); };
  const sumWeights = form.weights.reduce((sum, value) => sum + Number(value || 0), 0);
  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    const option = answerOptions.find((item) => item.id === form.answerOptionId);
    if (!option) { notify("error", "Seleccioná una opción de respuesta."); return; }
    const respuestas = option.items.map((item, index) => ({
      id: null,
      orden: item.order,
      descripcion: item.description,
      ponderacion: Number(form.weights[index] ?? 0),
    }));
    setSaving(true);
    try {
      const dto = {
        nombre: form.name.trim(),
        enunciado: form.statement.trim(),
        descripcion: form.description.trim() || null,
        idFactor: Number(form.factorId),
        idOpcionRespuesta: Number(form.answerOptionId),
        nombreCompetencia: null,
        nombreFactor: null,
        respuestas,
      };
      if (mode === "edit" && editingId) await catalogosApi.modificarPregunta({ id: Number(editingId), ...dto });
      else await catalogosApi.crearPregunta(dto);
      await onReload();
      setMode(null);
      if (applied) await runSearch(applied);
      if (mode === "edit") notify("success", "La pregunta se modificó correctamente.");
      else setCreatedName(form.name.trim());
    } catch (error) {
      notify("error", messageOf(error, "No se pudo guardar la pregunta."));
    } finally {
      setSaving(false);
    }
  };
  const deleteQuestion = async () => {
    if (!selectedId) { notify("error", "Seleccioná una pregunta de la grilla."); return; }
    const item = visible.find((question) => question.id === selectedId); if (!item) return;
    if (!window.confirm(`Los datos de la pregunta “${item.name}” serán eliminados del sistema. ¿Continuar?`)) return;
    setSaving(true);
    try {
      await catalogosApi.eliminarPregunta(selectedId);
      await onReload();
      setSelectedId(null);
      if (applied) await runSearch(applied);
      notify("success", `La pregunta “${item.name}” fue dada de baja.`);
    } catch (error) {
      notify("error", messageOf(error, "No se pudo dar de baja la pregunta."));
    } finally {
      setSaving(false);
    }
  };
  const suggestAI = () => {
    const competency = competencies.find((item) => item.id === form.competencyId)?.name ?? "la competencia";
    const factor = factors.find((item) => item.id === form.factorId)?.name ?? "el factor";
    setForm({ ...form, name: `Evaluación de ${factor.toLocaleLowerCase()}`, statement: `En una situación profesional vinculada con ${factor.toLocaleLowerCase()}, ¿cómo aplicarías tus conocimientos de ${competency.toLocaleLowerCase()} para resolver el desafío?`, description: `Pregunta sugerida como punto de partida. Revisar y adaptar al perfil antes de guardar.` });
    setShowAI(false); notify("info", "Se generó una sugerencia de ejemplo. Revisala antes de guardarla; el servicio de IA todavía no está conectado.");
  };
  return <>
    <SectionTitle eyebrow="CU 20 · 21 · 22 · 23 · BANCO DE EVALUACIÓN" title="Preguntas" description="Buscá, creá, modificá y administrá las preguntas asociadas a cada factor." action={<PrimaryButton icon={Plus} onClick={openNew}>Nueva pregunta</PrimaryButton>} />
    {mode && <form className="panel form-panel question-form" onSubmit={submit}><div className="form-heading"><div><div className="eyebrow">{mode === "new" ? "CU 21 · ALTA DE PREGUNTA" : "CU 22 · MODIFICACIÓN"}</div><h2>{mode === "new" ? "Crear pregunta" : "Modificar pregunta"}</h2><p>Completá los datos y asigná la ponderación correspondiente a cada respuesta.</p></div><button type="button" className="icon-button" onClick={() => setMode(null)}><X size={18} /></button></div>
      <div className="form-grid"><Field label="Competencia"><select value={form.competencyId} disabled={mode === "edit" || saving} onChange={(e) => { const firstFactor = factors.find((factor) => factor.competencyId === e.target.value)?.id ?? ""; setForm({ ...form, competencyId: e.target.value, factorId: firstFactor }); }}><option value="">Seleccionar competencia</option>{competencies.filter((item) => item.active).map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}</select></Field><Field label="Factor"><select value={form.factorId} disabled={mode === "edit" || saving} onChange={(e) => setForm({ ...form, factorId: e.target.value })}><option value="">Seleccionar factor</option>{activeFactors.map((item) => <option key={item.id} value={item.id}>{item.name}</option>)}</select></Field><Field label="Nombre de pregunta"><input value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} maxLength={100} placeholder="Nombre identificador" disabled={saving} /><small>{form.name.length}/100 caracteres</small></Field><Field label="Opción de respuesta"><select value={form.answerOptionId} disabled={saving} onChange={(e) => chooseOption(e.target.value)}><option value="">Seleccionar opción</option>{answerOptions.filter((item) => item.active).map((item) => <option value={item.id} key={item.id}>{item.name}</option>)}</select></Field><Field label="Enunciado de la pregunta" className="span-2"><textarea rows={3} value={form.statement} onChange={(e) => setForm({ ...form, statement: e.target.value })} maxLength={255} placeholder="Escribí el enunciado que verá el candidato." disabled={saving} /><small>{form.statement.length}/255 caracteres</small></Field><Field label="Descripción (opcional)" className="span-2"><textarea rows={2} value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} maxLength={500} placeholder="Contexto interno o aclaraciones para el consultor." disabled={saving} /><small>{form.description.length}/500 caracteres</small></Field></div>
      <div className="answer-weight-panel"><div className="subform-heading"><div><h3>Opciones y ponderaciones</h3><p>Las descripciones se muestran en el orden configurado. Asigná los puntos a cada respuesta.</p></div><span className={`weight-total ${Math.abs(sumWeights - 10) < 0.001 ? "is-valid" : ""}`}>{sumWeights.toLocaleString("es-AR")} / 10 pts</span></div>{currentOption ? <div className="answer-weight-table"><div className="answer-weight-head"><span>ORDEN</span><span>RESPUESTA</span><span>PONDERACIÓN</span></div>{currentOption.items.map((item, index) => <div className="answer-weight-row" key={`${item.order}-${item.description}`}><span className="order-chip">{String(item.order).padStart(2, "0")}</span><span>{item.description}</span><div className="weight-input"><input type="number" min="0" step="0.5" value={form.weights[index] ?? 0} disabled={saving} onChange={(e) => setForm({ ...form, weights: form.weights.map((value, i) => i === index ? Number(e.target.value) : value) })} /><span>pts</span></div></div>)}</div> : <div className="empty-inline">Seleccioná una opción de respuesta para cargar sus ítems.</div>}<div className="weight-note"><CircleHelp size={14} /> La suma de todas las ponderaciones debe ser exactamente 10 puntos.</div></div>
      <div className="question-form-actions"><button type="button" className="btn btn-ai" onClick={() => setShowAI(true)} disabled={saving}><Sparkles size={16} /> Generar con IA <span>Opcional</span></button><div className="form-footer-inline"><SecondaryButton onClick={() => setMode(null)} disabled={saving}>Cancelar</SecondaryButton><PrimaryButton type="submit" icon={Check} disabled={saving}>{saving ? "Guardando..." : mode === "new" ? "Crear pregunta" : "Guardar cambios"}</PrimaryButton></div></div>
      {showAI && <div className="ai-suggestion"><div><Sparkles size={17} /><div><strong>Generar sugerencia de pregunta</strong><p>Se utilizará la competencia y el factor seleccionados como contexto. En esta versión la sugerencia es local; el backend no expone el servicio de IA (CU033 fuera de alcance).</p></div></div><div className="ai-actions"><SecondaryButton onClick={() => setShowAI(false)}>Volver</SecondaryButton><PrimaryButton onClick={suggestAI}>Generar sugerencia</PrimaryButton></div></div>}
    </form>}
    {createdName && <CreatedPrompt message={`La Pregunta ${createdName} se ha creado correctamente ¿Desea cargar otra?`} onYes={() => { setCreatedName(null); openNew(); }} onNo={() => setCreatedName(null)} />}
    <div className="panel filter-panel"><div className="filter-panel-title"><div><h2>Buscar preguntas</h2><p>El criterio de búsqueda es “contiene”. Completá al menos un filtro.</p></div><span className="filter-badge"><Filter size={14} /> Filtros</span></div><div className="filter-grid"><Field label="Competencia"><input placeholder="Todas las competencias" value={searchCompetency} onChange={(e) => setSearchCompetency(e.target.value)} /></Field><Field label="Factor"><input placeholder="Todos los factores" value={searchFactor} onChange={(e) => setSearchFactor(e.target.value)} /></Field><Field label="Nombre de pregunta"><input placeholder="Buscar por nombre..." value={searchName} onChange={(e) => setSearchName(e.target.value)} /></Field><div className="filter-actions"><PrimaryButton icon={Search} onClick={() => void runSearch({ competency: searchCompetency, factor: searchFactor, name: searchName })} disabled={searching}>{searching ? "Buscando..." : "Buscar"}</PrimaryButton><button className="btn btn-secondary filter-clear" onClick={() => { setSearchCompetency(""); setSearchFactor(""); setSearchName(""); setResults(null); setApplied(null); setSelectedId(null); }}><X size={15} /> Limpiar</button></div></div><div className="filter-results-count">{results === null ? "Sin búsqueda realizada" : `${results.length} preguntas encontradas`}</div></div>
    <div className="panel table-panel"><div className="table-toolbar"><div><h2>Preguntas registradas</h2><span>Seleccioná una pregunta para modificarla o darla de baja.</span></div><div className="selection-actions"><button className="btn btn-secondary btn-small" disabled={!selectedId || saving} onClick={() => { const question = visible.find((item) => item.id === selectedId); if (question) openEdit(question); }}>Modificar</button><button className="btn btn-danger-light btn-small" disabled={!selectedId || saving} onClick={deleteQuestion}><Trash2 size={14} /> Eliminar</button></div></div><div className="table-wrap"><table><thead><tr><th></th><th>COMPETENCIA</th><th>FACTOR</th><th>NOMBRE DE PREGUNTA</th><th>OPCIONES</th></tr></thead><tbody>{visible.map((question) => <tr key={question.id} className={selectedId === question.id ? "selected-row" : ""} onClick={() => setSelectedId(question.id)}><td><input type="radio" name="selectedQuestion" checked={selectedId === question.id} onChange={() => setSelectedId(question.id)} /></td><td>{competencies.find((item) => item.id === question.competencyId)?.name ?? "—"}</td><td>{factors.find((item) => item.id === question.factorId)?.name ?? "—"}</td><td><div className="primary-cell"><strong>{question.name}</strong><span>{question.statement}</span></div></td><td><span className="count-chip">{question.weights.length} respuestas</span></td></tr>)}</tbody></table>{visible.length === 0 && <div className="empty-state">{results === null ? "Ingresá al menos un criterio y presioná Buscar." : "No existen preguntas que coincidan con los criterios ingresados."}</div>}</div><div className="table-bottom"><span>Mostrando {visible.length} de {questions.filter((q) => q.active).length} preguntas activas</span></div></div>
  </>;
}

function OptionsPage({ answerOptions, notify, onReload }: {
  answerOptions: AnswerOption[]; notify: Notify; onReload: () => Promise<void>;
}) {
  const [mode, setMode] = useState<"new" | "edit" | null>(null); const [editingId, setEditingId] = useState<string | null>(null); const [selectedId, setSelectedId] = useState<string | null>(null); const [search, setSearch] = useState("");
  const [saving, setSaving] = useState(false);
  // CU029, pasos 3 a 5: tras el alta el sistema pregunta si se desea cargar otra opción.
  const [createdName, setCreatedName] = useState<string | null>(null);
  const [form, setForm] = useState({ name: "", description: "", items: [{ order: 1, description: "" }, { order: 2, description: "" }] });
  const filtered = answerOptions.filter((option) => option.active && option.name.toLowerCase().includes(search.toLowerCase()));
  const openNew = () => { setEditingId(null); setSelectedId(null); setForm({ name: "", description: "", items: [{ order: 1, description: "" }, { order: 2, description: "" }] }); setMode("new"); };
  const openEdit = (option: AnswerOption) => { setEditingId(option.id); setSelectedId(option.id); setForm({ name: option.name, description: option.description, items: option.items.map((item) => ({ ...item })) }); setMode("edit"); };
  const submit = async (event: React.FormEvent) => {
    event.preventDefault();
    const items = form.items.map((item, index) => ({ id: null, orden: index + 1, descripcion: item.description.trim(), ponderacion: null }));
    setSaving(true);
    try {
      if (mode === "edit" && editingId) {
        const original = answerOptions.find((item) => item.id === editingId);
        await catalogosApi.modificarOpcion({ id: Number(editingId), nombre: original?.name ?? form.name.trim(), descripcion: form.description.trim(), items });
      } else {
        await catalogosApi.crearOpcion({ nombre: form.name.trim(), descripcion: form.description.trim(), items });
      }
      await onReload();
      setMode(null);
      if (mode === "edit") notify("success", "La opción de respuesta se actualizó correctamente.");
      else setCreatedName(form.name.trim());
    } catch (error) {
      notify("error", messageOf(error, "No se pudo guardar la opción de respuesta."));
    } finally {
      setSaving(false);
    }
  };
  const deleteOption = async () => {
    if (!selectedId) { notify("error", "Seleccioná una opción de respuesta."); return; }
    const option = answerOptions.find((item) => item.id === selectedId); if (!option) return;
    if (!window.confirm(`¿Dar de baja la opción “${option.name}”? Las preguntas existentes conservarán su referencia histórica.`)) return;
    setSaving(true);
    try {
      await catalogosApi.eliminarOpcion(selectedId);
      await onReload();
      setSelectedId(null);
      notify("success", `La opción “${option.name}” fue dada de baja.`);
    } catch (error) {
      notify("error", messageOf(error, "No se pudo dar de baja la opción."));
    } finally {
      setSaving(false);
    }
  };
  return <>
    <SectionTitle eyebrow="CU 24 · 29 · CATÁLOGO DE RESPUESTAS" title="Opciones de respuesta" description="Configurá conjuntos reutilizables de respuestas para vincularlos a las preguntas." action={<PrimaryButton icon={Plus} onClick={openNew}>Nueva opción</PrimaryButton>} />
    {mode && <form className="panel form-panel" onSubmit={submit}><div className="form-heading"><div><div className="eyebrow">{mode === "new" ? "CU 29 · ALTA DE OPCIÓN" : "MODIFICAR OPCIÓN"}</div><h2>{mode === "new" ? "Crear opción de respuesta" : "Modificar opción de respuesta"}</h2><p>{mode === "new" ? "Definí un conjunto de respuestas ordenadas." : "El nombre se mantiene y no se pueden agregar ni quitar respuestas."}</p></div><button type="button" className="icon-button" onClick={() => setMode(null)}><X size={18} /></button></div>
      <div className="form-grid"><Field label="Nombre de la opción"><input value={form.name} disabled={mode === "edit" || saving} onChange={(e) => setForm({ ...form, name: e.target.value })} maxLength={100} placeholder="Ej. Escala de valoración" /></Field><Field label="Descripción"><input value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} maxLength={255} placeholder="Breve descripción del conjunto" disabled={saving} /></Field></div>
      <div className="subform-heading"><div><h3>Lista de respuestas</h3><p>El orden se asigna automáticamente y debe ser consecutivo.</p></div>{mode === "new" && <button type="button" className="text-button" disabled={saving} onClick={() => setForm({ ...form, items: [...form.items, { order: form.items.length + 1, description: "" }] })}><Plus size={15} /> Agregar respuesta</button>}</div>
      <div className="option-items-editor">{form.items.map((item, index) => <div className="option-item-edit" key={index}><span className="order-chip">{String(index + 1).padStart(2, "0")}</span><input value={item.description} disabled={saving} onChange={(e) => setForm({ ...form, items: form.items.map((row, i) => i === index ? { ...row, description: e.target.value } : row) })} placeholder={`Respuesta ${index + 1}`} /><button type="button" className="icon-button danger-icon" disabled={mode === "edit" || saving || form.items.length <= 2} onClick={() => setForm({ ...form, items: form.items.filter((_, i) => i !== index).map((row, i) => ({ ...row, order: i + 1 })) })}><Trash2 size={15} /></button></div>)}</div>
      <FormFooter onCancel={() => setMode(null)} label={mode === "new" ? "Crear opción" : "Guardar cambios"} saving={saving} />
    </form>}
    {createdName && <CreatedPrompt message={`La opción ${createdName} se ha creado correctamente ¿Desea cargar otra?`} onYes={() => { setCreatedName(null); openNew(); }} onNo={() => setCreatedName(null)} />}
    <div className="panel filter-panel compact-filter"><div className="filter-panel-title"><div><h2>Buscar opciones de respuesta</h2><p>Buscá por nombre. Sin criterio se muestran todas las opciones.</p></div><div className="search-field"><Search size={16} /><input placeholder="Nombre de la opción..." value={search} onChange={(e) => setSearch(e.target.value)} /></div></div></div>
    <div className="option-card-grid">{filtered.map((option) => <button key={option.id} className={`option-card ${selectedId === option.id ? "option-card-selected" : ""}`} onClick={() => setSelectedId(option.id)}><div className="option-card-top"><div className="option-icon"><SlidersHorizontal size={18} /></div><span className="option-arrow"><ChevronRight size={16} /></span></div><h3>{option.name}</h3><p>{option.description}</p><div className="option-preview-list">{option.items.slice(0, 5).map((item) => <span key={item.order}><i>{item.order}</i>{item.description}</span>)}</div><div className="option-card-bottom"><span>{option.items.length} respuestas</span><span className="mini-action active">Activa</span></div></button>)}{filtered.length === 0 && <div className="empty-state full-span">No hay opciones de respuesta que coincidan.</div>}</div>
    {selectedId && <div className="selection-bar"><span><CheckCircle2 size={16} /> Opción seleccionada</span><strong>{answerOptions.find((item) => item.id === selectedId)?.name}</strong><div><button className="btn btn-secondary btn-small" disabled={saving} onClick={() => { const option = answerOptions.find((item) => item.id === selectedId); if (option) openEdit(option); }}>Modificar</button><button className="btn btn-danger-light btn-small" disabled={saving} onClick={deleteOption}><Trash2 size={14} /> Dar de baja</button></div></div>}
  </>;
}

type GeneratedKey = { candidate: Candidate; clave: CandidatoClaveDTO };

function EvaluationPage({ positions, competencies, notify, onReload, onNavigate }: {
  positions: Position[]; competencies: Competency[]; notify: Notify; onReload: () => Promise<void>; onNavigate: (section: Section) => void;
}) {
  const [step, setStep] = useState(1);
  const [filters, setFilters] = useState({ surname: "", name: "", number: "" });
  const [results, setResults] = useState<Candidate[]>([]);
  const [selectedResults, setSelectedResults] = useState<string[]>([]);
  const [selectedCandidates, setSelectedCandidates] = useState<Candidate[]>([]);
  const [selectedForRemoval, setSelectedForRemoval] = useState<string[]>([]);
  const [selectedPositionId, setSelectedPositionId] = useState("");
  const [ineligible, setIneligible] = useState<string[]>([]);
  const [invalidCompetencies, setInvalidCompetencies] = useState<string[]>([]);
  const [generated, setGenerated] = useState<GeneratedKey[]>([]);
  const [createdEvaluationId, setCreatedEvaluationId] = useState("");
  const [busy, setBusy] = useState(false);
  const [searching, setSearching] = useState(false);
  const selectedPosition = positions.find((position) => position.id === selectedPositionId);

  const searchCandidates = async () => {
    if (!filters.surname.trim() && !filters.name.trim() && !filters.number.trim()) { notify("error", "Completá al menos un criterio de búsqueda."); return; }
    setSearching(true);
    try {
      const list = await candidatosApi.listar({ apellido: filters.surname, nombre: filters.name, nroCandidato: filters.number });
      setResults(list.map(adaptCandidato));
      setSelectedResults([]);
    } catch (error) {
      notify("error", messageOf(error, "No se pudo buscar candidatos."));
    } finally {
      setSearching(false);
    }
  };
  const addCandidates = () => {
    if (!selectedResults.length) { notify("error", "Se debe seleccionar UNO o MÁS candidatos."); return; }
    const items = results.filter((candidate) => selectedResults.includes(candidate.id));
    setSelectedCandidates((current) => [...current, ...items.filter((item) => !current.some((existing) => existing.id === item.id))]); setSelectedResults([]); notify("success", `${items.length} candidato/s agregado/s a la evaluación.`);
  };
  const removeCandidates = () => { if (!selectedForRemoval.length) { notify("error", "Seleccioná al menos un candidato para quitar."); return; } setSelectedCandidates(selectedCandidates.filter((candidate) => !selectedForRemoval.includes(candidate.id))); setSelectedForRemoval([]); };
  const nextFromCandidates = async () => {
    if (!selectedCandidates.length) { notify("error", "Agregá al menos un candidato para continuar."); return; }
    setBusy(true);
    try {
      const validados = await evaluacionesApi.validarCuestionarios(selectedCandidates.map(toCandidatoAEvaluar));
      const blocked = validados.filter((candidate) => candidate.habilitado === false);
      if (blocked.length) {
        setIneligible(blocked.map((candidate) => `${candidate.apellido}, ${candidate.nombre} · N° ${candidate.nroCandidato}`));
        notify("error", `Hay ${blocked.length} candidato/s con cuestionarios activos o en proceso. Quitalos para continuar.`);
        return;
      }
      setIneligible([]); setStep(2);
    } catch (error) {
      notify("error", messageOf(error, "No se pudieron validar los cuestionarios."));
    } finally {
      setBusy(false);
    }
  };
  const nextFromPosition = async () => {
    if (!selectedPosition) { notify("error", "Debe seleccionar un Puesto/Función."); return; }
    setBusy(true);
    try {
      const noEvaluables = await evaluacionesApi.condicionesFactores(selectedPosition.id);
      if (noEvaluables.length) {
        setInvalidCompetencies(noEvaluables);
        notify("error", `Hay competencias sin un factor con al menos dos preguntas: ${noEvaluables.join(", ")}.`);
        return;
      }
      const claves = await evaluacionesApi.generarClaves(selectedCandidates.map(toCandidatoAEvaluar));
      setGenerated(claves.map((clave) => ({
        candidate: selectedCandidates.find((candidate) => candidate.number === clave.nroCandidato) as Candidate,
        clave,
      })));
      setInvalidCompetencies([]); setStep(3);
    } catch (error) {
      notify("error", messageOf(error, "No se pudieron generar las claves de ingreso."));
    } finally {
      setBusy(false);
    }
  };
  const finishEvaluation = async () => {
    if (!selectedPosition || !generated.length) return;
    setBusy(true);
    try {
      const { idEvaluacion } = await evaluacionesApi.crear(selectedPosition.id, generated.map((item) => item.clave));
      setCreatedEvaluationId(String(idEvaluacion));
      setStep(4);
      await onReload();
      notify("success", "La evaluación y los cuestionarios fueron creados correctamente.");
    } catch (error) {
      notify("error", messageOf(error, "No se pudo crear la evaluación."));
    } finally {
      setBusy(false);
    }
  };
  const exportKeys = async () => {
    if (!selectedPosition) return;
    setBusy(true);
    try {
      const { blob, filename } = await evaluacionesApi.exportarClaves(selectedPosition.id, generated.map((item) => item.clave));
      downloadBlob(blob, filename);
      // CU025, paso 18: al guardar el archivo el caso de uso finaliza y vuelve a la pantalla principal
      onNavigate("overview");
    } catch (error) {
      notify("error", messageOf(error, "No se pudo generar el archivo Excel."));
    } finally {
      setBusy(false);
    }
  };
  const reset = () => { setStep(1); setFilters({ surname: "", name: "", number: "" }); setResults([]); setSelectedResults([]); setSelectedCandidates([]); setSelectedForRemoval([]); setSelectedPositionId(""); setGenerated([]); setCreatedEvaluationId(""); setIneligible([]); setInvalidCompetencies([]); };
  return <>
    <SectionTitle eyebrow="CU 25 · CREACIÓN DE EVALUACIONES" title="Evaluar candidatos" description="Seleccioná candidatos habilitados, definí el puesto y generá sus claves de acceso." action={<span className="feature-tag"><ClipboardCheck size={14} /> Asistente paso a paso</span>} />
    <div className="wizard-shell"><div className="wizard-steps"><div className={`wizard-step ${step >= 1 ? "current" : ""} ${step > 1 ? "done" : ""}`}><span>{step > 1 ? <Check size={14} /> : "1"}</span><div><strong>Seleccionar candidatos</strong><small>Buscar y agregar personas</small></div></div><div className="wizard-connector" /><div className={`wizard-step ${step >= 2 ? "current" : ""} ${step > 2 ? "done" : ""}`}><span>{step > 2 ? <Check size={14} /> : "2"}</span><div><strong>Elegir puesto</strong><small>Definir perfil a evaluar</small></div></div><div className="wizard-connector" /><div className={`wizard-step ${step >= 3 ? "current" : ""} ${step > 3 ? "done" : ""}`}><span>{step > 3 ? <Check size={14} /> : "3"}</span><div><strong>Confirmar evaluación</strong><small>Generar claves de ingreso</small></div></div></div>
      {step === 1 && <div className="wizard-content"><div className="wizard-content-heading"><div><span className="step-kicker">PASO 01 / 03</span><h2>Seleccioná a quiénes querés evaluar</h2><p>Buscá candidatos registrados y agregalos a la evaluación.</p></div><span className="soft-icon"><Users size={20} /></span></div>
        <div className="candidate-filter-grid"><Field label="Apellido"><input value={filters.surname} onChange={(e) => setFilters({ ...filters, surname: e.target.value })} placeholder="Ej. Pérez" maxLength={25} /></Field><Field label="Nombre"><input value={filters.name} onChange={(e) => setFilters({ ...filters, name: e.target.value })} placeholder="Ej. Ana" maxLength={25} /></Field><Field label="N° candidato"><input value={filters.number} onChange={(e) => setFilters({ ...filters, number: e.target.value })} placeholder="Ej. C-1" maxLength={10} /></Field><PrimaryButton icon={Search} onClick={searchCandidates} disabled={searching}>{searching ? "Buscando..." : "Buscar"}</PrimaryButton></div>
        <div className="split-grids"><div className="selection-grid"><div className="grid-heading"><div><h3>Resultados de candidatos</h3><span>{results.length} coincidencias</span></div><button className="text-button" onClick={() => { setFilters({ surname: "", name: "", number: "" }); setResults([]); }}>Limpiar</button></div><div className="table-wrap small-table"><table><thead><tr><th></th><th>N° CANDIDATO</th><th>APELLIDO Y NOMBRE</th></tr></thead><tbody>{results.map((candidate) => <tr key={candidate.id}><td><input type="checkbox" checked={selectedResults.includes(candidate.id)} onChange={(e) => setSelectedResults(e.target.checked ? [...selectedResults, candidate.id] : selectedResults.filter((id) => id !== candidate.id))} /></td><td className="mono">{candidate.number}</td><td><strong>{candidate.surname}, {candidate.name}</strong></td></tr>)}</tbody></table>{!results.length && <div className="empty-small">Usá los filtros y presioná Buscar.</div>}</div><button className="btn btn-secondary btn-small grid-action" onClick={addCandidates}><Plus size={14} /> Agregar seleccionados</button></div>
          <div className="selection-grid selected-grid"><div className="grid-heading"><div><h3>Candidatos a evaluar</h3><span>{selectedCandidates.length} seleccionados</span></div><span className="count-chip">{selectedCandidates.length} / —</span></div><div className="table-wrap small-table"><table><thead><tr><th></th><th>N° CANDIDATO</th><th>APELLIDO Y NOMBRE</th></tr></thead><tbody>{selectedCandidates.map((candidate) => <tr key={candidate.id}><td><input type="checkbox" checked={selectedForRemoval.includes(candidate.id)} onChange={(e) => setSelectedForRemoval(e.target.checked ? [...selectedForRemoval, candidate.id] : selectedForRemoval.filter((id) => id !== candidate.id))} /></td><td className="mono">{candidate.number}</td><td><strong>{candidate.surname}, {candidate.name}</strong></td></tr>)}</tbody></table>{!selectedCandidates.length && <div className="empty-small">Los candidatos que agregues aparecerán acá.</div>}</div><button className="btn btn-ghost btn-small grid-action remove-action" onClick={removeCandidates} disabled={!selectedCandidates.length}><Trash2 size={14} /> Quitar seleccionados</button></div></div>
        {ineligible.length > 0 && <div className="alert-box alert-error"><XCircle size={18} /><div><strong>Hay candidatos que no pueden volver a evaluarse</strong><p>Los siguientes candidatos tienen cuestionarios activos o en proceso: {ineligible.join("; ")}. Quitalos de la selección para continuar.</p></div></div>}
        <div className="wizard-footer"><span className="subtle-note"><ShieldCheck size={15} /> Se validará que no tengan cuestionarios activos o en proceso.</span><PrimaryButton icon={ArrowRight} onClick={nextFromCandidates} disabled={busy}>{busy ? "Validando..." : "Siguiente"}</PrimaryButton></div>
      </div>}
      {step === 2 && <div className="wizard-content"><div className="wizard-content-heading"><div><span className="step-kicker">PASO 02 / 03</span><h2>¿Para qué puesto vamos a evaluar?</h2><p>Elegí una función o puesto. Las competencias requeridas se mostrarán a modo informativo.</p></div><span className="soft-icon"><BriefcaseBusiness size={20} /></span></div><div className="position-choice-list">{positions.map((position) => <label key={position.id} className={`position-choice ${selectedPositionId === position.id ? "selected" : ""}`}><input type="radio" name="evaluation-position" checked={selectedPositionId === position.id} onChange={() => setSelectedPositionId(position.id)} /><span className="choice-radio" /><div className="choice-main"><strong>{position.name}</strong><small>{position.company} · {position.code}</small></div><div className="choice-competencies">{position.competencies.map((item) => <span key={item.competencyId}>{competencies.find((c) => c.id === item.competencyId)?.name} <b>{item.requiredWeight}/10</b></span>)}</div><ChevronRight size={17} className="muted-icon" /></label>)}</div>{invalidCompetencies.length > 0 && <div className="alert-box alert-error"><XCircle size={17} /><div><strong>Competencias no evaluables</strong><p>{invalidCompetencies.join(", ")}. Cada competencia debe tener al menos un factor con dos preguntas activas.</p></div></div>}<div className="wizard-footer"><SecondaryButton icon={ArrowLeft} onClick={() => setStep(1)} disabled={busy}>Volver</SecondaryButton><PrimaryButton icon={ArrowRight} onClick={nextFromPosition} disabled={busy}>{busy ? "Generando claves..." : "Siguiente"}</PrimaryButton></div></div>}
      {step === 3 && <div className="wizard-content"><div className="wizard-content-heading"><div><span className="step-kicker">PASO 03 / 03</span><h2>Revisá y confirmá la evaluación</h2><p>Se generará un cuestionario activo y una clave de acceso única por candidato.</p></div><span className="soft-icon"><ShieldCheck size={20} /></span></div><div className="evaluation-confirm-summary"><div><span>PUESTO SELECCIONADO</span><strong>{selectedPosition?.name}</strong><small>{selectedPosition?.company}</small></div><div><span>CANDIDATOS</span><strong>{generated.length}</strong><small>Cuestionarios a generar</small></div><div><span>COMPETENCIAS</span><strong>{selectedPosition?.competencies.length ?? 0}</strong><small>Con ponderaciones requeridas</small></div></div><div className="table-wrap"><table><thead><tr><th>CANDIDATO</th><th>DOCUMENTO</th><th>CLAVE DE INGRESO</th><th>ESTADO INICIAL</th></tr></thead><tbody>{generated.map(({ candidate, clave }) => <tr key={candidate.id}><td><div className="candidate-cell"><div className="candidate-avatar">{initials(`${candidate.name} ${candidate.surname}`)}</div><div><strong>{candidate.surname}, {candidate.name}</strong><span>N° {candidate.number}</span></div></div></td><td>{candidate.documentType} {candidate.documentNumber}</td><td><code className="access-key">{clave.claveIngreso}</code></td><td><StatusPill status="ACTIVO" /></td></tr>)}</tbody></table></div><div className="alert-box alert-info"><CircleHelp size={17} /><div><strong>Una misma versión del cuestionario para todos</strong><p>Los cuestionarios se crean con el mismo modelo de competencias, factores, preguntas y opciones de respuesta. Las claves se generan en el servidor.</p></div></div><div className="wizard-footer"><SecondaryButton icon={ArrowLeft} onClick={() => setStep(2)} disabled={busy}>Volver</SecondaryButton><PrimaryButton icon={Check} onClick={finishEvaluation} disabled={busy}>{busy ? "Creando evaluación..." : "Finalizar y crear evaluación"}</PrimaryButton></div></div>}
      {step === 4 && <div className="wizard-content success-content"><div className="success-illustration"><div><Check size={35} /></div><span /><span /></div><span className="success-kicker">EVALUACIÓN CREADA</span><h2>¡Todo listo para comenzar!</h2><p>Se generó la evaluación <b>{createdEvaluationId}</b> para <b>{selectedPosition?.name}</b>. Compartí las claves con cada candidato para que ingresen a su cuestionario.</p><div className="created-keys-list">{generated.map(({ candidate, clave }) => <div key={candidate.id}><div className="candidate-avatar">{initials(`${candidate.name} ${candidate.surname}`)}</div><div><strong>{candidate.surname}, {candidate.name}</strong><span>{candidate.documentType} {candidate.documentNumber}</span></div><code>{clave.claveIngreso}</code><button className="icon-button" onClick={() => { navigator.clipboard?.writeText(`${candidate.documentType} ${candidate.documentNumber} · ${clave.claveIngreso}`); notify("success", "Datos de acceso copiados."); }} title="Copiar acceso"><ArrowDownToLine size={15} /></button></div>)}</div><div className="success-actions"><SecondaryButton icon={FileSpreadsheet} onClick={exportKeys} disabled={busy}>Exportar claves a Excel</SecondaryButton><Link className="btn btn-secondary" href="/portal">Abrir portal candidato <ArrowRight size={15} /></Link><PrimaryButton icon={Check} onClick={() => { reset(); onNavigate("overview"); }}>Finalizar</PrimaryButton></div></div>}
    </div>
  </>;
}

function MeritPage({ notify }: { notify: Notify }) {
  const [filters, setFilters] = useState({ code: "", name: "", company: "" });
  const [searched, setSearched] = useState(false);
  const [found, setFound] = useState<Position[]>([]);
  const [summariesByPosition, setSummariesByPosition] = useState<Record<string, EvaluacionResumen[]>>({});
  const [searching, setSearching] = useState(false);
  const [selectedPositionId, setSelectedPositionId] = useState("");
  const [selectedEvaluationIds, setSelectedEvaluationIds] = useState<string[]>([]);
  const [allEvaluations, setAllEvaluations] = useState(true);
  const [report, setReport] = useState<MeritReport | null>(null);
  const [emitting, setEmitting] = useState(false);
  const selectedPosition = found.find((position) => position.id === selectedPositionId);
  const availableEvaluations = selectedPosition ? summariesByPosition[selectedPosition.id] ?? [] : [];

  const searchPositions = async () => {
    if (!filters.code && !filters.name && !filters.company) { notify("error", "Completá al menos un criterio de búsqueda."); return; }
    setSearching(true);
    try {
      const list = await catalogosApi.puestos({ codigo: filters.code, nombre: filters.name, empresa: filters.company });
      const positions = list.map(adaptPuesto);
      const entries = await Promise.all(positions.map(async (position) => [
        position.id,
        (await evaluacionesApi.listar(position.id)).map(adaptEvaluacionResumen),
      ] as const));
      setFound(positions);
      setSummariesByPosition(Object.fromEntries(entries));
      setSearched(true); setSelectedPositionId(""); setReport(null);
    } catch (error) {
      notify("error", messageOf(error, "No se pudieron buscar los puestos."));
    } finally {
      setSearching(false);
    }
  };

  const emitReport = async () => {
    if (!selectedPosition) return;
    if (!allEvaluations && !selectedEvaluationIds.length) { notify("error", "Seleccioná una o más evaluaciones o elegí TODAS."); return; }
    setEmitting(true);
    try {
      const dto = await evaluacionesApi.ordenMerito(selectedPosition.id, allEvaluations ? [] : selectedEvaluationIds);
      setReport({
        positionName: dto.nombrePuesto,
        company: dto.empresa,
        approved: dto.candidatosAprobados.map(adaptMeritoCandidato),
        notApproved: dto.candidatosNoAprobados.map(adaptMeritoCandidato),
        others: dto.otrosCandidatos.map(adaptMeritoCandidato),
      });
    } catch (error) {
      notify("error", messageOf(error, "No se pudo emitir el orden de mérito."));
    } finally {
      setEmitting(false);
    }
  };

  const exportReport = () => {
    if (!report || !selectedPosition) return;
    const header = "Grupo;Tipo documento;Nro documento;Apellido;Nombre;Puntaje;Estado;Fecha inicio;Fecha fin;Último ingreso;Cantidad accesos";
    const sections = [
      { title: "ORDEN DE MÉRITO", rows: report.approved },
      { title: "COMPLETOS QUE NO ALCANZARON LA PONDERACIÓN", rows: report.notApproved },
      { title: "OTROS ESTADOS", rows: report.others },
    ];
    const lines = sections.flatMap((section) => section.rows.length ? [section.title, header, ...section.rows.map((row) => [section.title, row.documentType, row.documentNumber, row.surname, row.name, row.score ?? "", row.status, row.startedAt ?? "", row.finishedAt ?? "", row.lastAccess ?? "", row.accessCount].map((value) => csvEscape(String(value ?? ""))).join(";")), ""] : []);
    downloadFile(`orden-merito-${selectedPosition.code}.csv`, lines.join("\n"), "text/csv;charset=utf-8");
  };

  return <>
    <SectionTitle eyebrow="CU 28 · REPORTE DE RESULTADOS" title="Orden de mérito" description="Consultá los resultados de las evaluaciones y obtené el orden de mérito por puesto." action={<span className="feature-tag"><Printer size={14} /> Reporte imprimible</span>} />
    <div className="panel filter-panel"><div className="filter-panel-title"><div><h2>Buscar puesto o función</h2><p>Ingresá al menos un criterio para encontrar las evaluaciones asociadas.</p></div><span className="step-badge">01</span></div><div className="filter-grid merit-filter-grid"><Field label="Código"><input value={filters.code} onChange={(e) => setFilters({ ...filters, code: e.target.value })} placeholder="P001" /></Field><Field label="Nombre del puesto"><input value={filters.name} onChange={(e) => setFilters({ ...filters, name: e.target.value })} placeholder="Ej. Analista de RRHH" /></Field><Field label="Empresa"><input value={filters.company} onChange={(e) => setFilters({ ...filters, company: e.target.value })} placeholder="Nombre de empresa" /></Field><PrimaryButton icon={Search} onClick={searchPositions} disabled={searching}>{searching ? "Buscando..." : "Buscar"}</PrimaryButton></div>
      {searched && <div className="merit-position-results"><div className="grid-heading"><div><h3>Puestos encontrados</h3><span>{found.length} coincidencias</span></div></div><div className="table-wrap small-table"><table><thead><tr><th></th><th>CÓDIGO</th><th>PUESTO</th><th>EMPRESA</th><th>CANDIDATOS</th><th>EVALUACIONES COMPLETAS</th></tr></thead><tbody>{found.map((position) => { const related = summariesByPosition[position.id] ?? []; const total = related.reduce((sum, evaluation) => sum + evaluation.cantidadCandidatos, 0); const complete = related.reduce((sum, evaluation) => sum + evaluation.cantidadCompletos, 0); return <tr key={position.id} className={selectedPositionId === position.id ? "selected-row" : ""} onClick={() => { setSelectedPositionId(position.id); setSelectedEvaluationIds([]); setAllEvaluations(true); setReport(null); }}><td><input type="radio" name="merit-position" checked={selectedPositionId === position.id} onChange={() => setSelectedPositionId(position.id)} /></td><td className="mono">{position.code}</td><td><strong>{position.name}</strong></td><td>{position.company}</td><td>{total}</td><td>{complete}</td></tr>; })}</tbody></table>{!found.length && <div className="empty-small">No existen puestos para los criterios ingresados.</div>}</div></div>}
    </div>
    {selectedPosition && <div className="panel merit-select-panel"><div className="panel-heading"><div><div className="eyebrow">PASO 02 · SELECCIÓN DE EVALUACIONES</div><h2>{selectedPosition.name}</h2><p>{selectedPosition.company} · {selectedPosition.code}</p></div><span className="count-chip">{availableEvaluations.length} evaluaciones</span></div>{!availableEvaluations.length ? <div className="alert-box alert-error"><XCircle size={18} /><div><strong>El puesto seleccionado no posee evaluaciones.</strong><p>Elegí otro puesto o generá una evaluación desde el módulo correspondiente.</p></div></div> : <><label className="all-evaluations-toggle"><input type="checkbox" checked={allEvaluations} onChange={(e) => { setAllEvaluations(e.target.checked); setReport(null); }} /><span className="toggle-check"><Check size={12} /></span><div><strong>Seleccionar TODAS las evaluaciones</strong><small>Incluir todos los procesos asociados a este puesto.</small></div></label><div className="evaluation-choice-list">{availableEvaluations.map((evaluation) => <label key={evaluation.id} className="evaluation-choice"><input type="checkbox" checked={allEvaluations || selectedEvaluationIds.includes(evaluation.id)} disabled={allEvaluations} onChange={(e) => setSelectedEvaluationIds(e.target.checked ? [...selectedEvaluationIds, evaluation.id] : selectedEvaluationIds.filter((id) => id !== evaluation.id))} /><div><strong>Evaluación {evaluation.id}</strong><span>Creada el {new Date(evaluation.fechaCreacion).toLocaleDateString("es-AR")} · {evaluation.cantidadCandidatos} candidatos</span></div><span className="count-chip">{evaluation.cantidadCompletos} completos</span></label>)}</div><div className="panel-footer-actions"><SecondaryButton onClick={() => { setSelectedPositionId(""); setReport(null); }} disabled={emitting}>Cancelar</SecondaryButton><PrimaryButton icon={TrendingUp} onClick={emitReport} disabled={emitting}>{emitting ? "Emitiendo..." : "Emitir orden de mérito"}</PrimaryButton></div></>}</div>}
    {report && <div className="merit-report" id="merit-report"><div className="report-header"><div><div className="eyebrow">CAPIT@L HUMANO · INFORME DE SELECCIÓN</div><h2>Orden de mérito</h2><p>{report.positionName} · {report.company}</p></div><div className="report-meta"><span>Emitido el</span><strong>{new Date().toLocaleDateString("es-AR")}</strong><small>{report.approved.length + report.notApproved.length + report.others.length} candidatos incluidos</small></div></div><div className="report-kpis"><div><strong>{report.approved.length}</strong><span>En orden de mérito</span></div><div><strong>{report.notApproved.length}</strong><span>No alcanzaron mínimos</span></div><div><strong>{report.others.length}</strong><span>Otros estados</span></div></div>
        <div className="report-section"><div className="report-section-title"><div><span className="report-number">01</span><div><h3>Orden de mérito</h3><p>Cuestionarios completos que alcanzaron las ponderaciones mínimas. Ordenados por puntaje.</p></div></div><span className="section-count">{report.approved.length} candidatos</span></div><MeritTable rows={report.approved} /></div>
        <div className="report-section"><div className="report-section-title"><div><span className="report-number warn">02</span><div><h3>Completos que no alcanzaron la ponderación</h3><p>Cuestionarios completos que no cumplen los mínimos requeridos.</p></div></div><span className="section-count">{report.notApproved.length} candidatos</span></div><MeritTable rows={report.notApproved} /></div>
        <div className="report-section"><div className="report-section-title"><div><span className="report-number muted">03</span><div><h3>Otros estados</h3><p>Candidatos agrupados por estado del cuestionario.</p></div></div><span className="section-count">{report.others.length} candidatos</span></div><MeritTable rows={report.others} /></div>
        <div className="report-actions no-print"><span><ShieldCheck size={15} /> Informe generado a partir de las evaluaciones seleccionadas.</span><div><SecondaryButton icon={Download} onClick={exportReport}>Exportar CSV</SecondaryButton><PrimaryButton icon={Printer} onClick={() => window.print()}>Imprimir informe</PrimaryButton></div></div>
      </div>}
  </>;
}

function ComparativePage({ positions, notify }: { positions: Position[]; notify: Notify }) {
  const [positionId, setPositionId] = useState("");
  const [filters, setFilters] = useState({ surname: "", name: "", number: "" });
  const [results, setResults] = useState<Candidate[]>([]);
  const [selectedCandidate, setSelectedCandidate] = useState<Candidate | null>(null);
  const [searching, setSearching] = useState(false);
  const [emitting, setEmitting] = useState(false);
  const [report, setReport] = useState<ComparativeReport | null>(null);
  const [reportError, setReportError] = useState("");
  const selectedPosition = positions.find((position) => position.id === positionId);

  const searchCandidates = async () => {
    if (!filters.surname.trim() && !filters.name.trim() && !filters.number.trim()) { notify("error", "Completá al menos un criterio de búsqueda."); return; }
    setSearching(true); setReport(null); setReportError(""); setSelectedCandidate(null);
    try {
      const list = await candidatosApi.listar({ apellido: filters.surname, nombre: filters.name, nroCandidato: filters.number });
      setResults(list.map(adaptCandidato));
    } catch (error) {
      notify("error", messageOf(error, "No se pudo buscar candidatos."));
    } finally {
      setSearching(false);
    }
  };

  const emitReport = async () => {
    if (!selectedPosition) { notify("error", "Seleccioná un puesto o función."); return; }
    if (!selectedCandidate) { notify("error", "Seleccioná un candidato de la grilla."); return; }
    setEmitting(true); setReportError(""); setReport(null);
    try {
      const dto = await evaluacionesApi.reporteComparativo(selectedPosition.id, selectedCandidate.number);
      setReport({
        positionName: dto.nombrePuesto,
        candidateName: dto.nombreCandidato,
        rows: dto.competencias.map(adaptComparativoCompetencia),
      });
    } catch (error) {
      if (error instanceof ApiError) setReportError(error.detalle);
      else setReportError("No se pudo emitir el reporte comparativo.");
    } finally {
      setEmitting(false);
    }
  };

  return <>
    <SectionTitle eyebrow="CU 27 · RESULTADOS POR CANDIDATO" title="Reporte comparativo" description="Compará las ponderaciones requeridas del puesto con los puntajes obtenidos por un candidato." action={<span className="feature-tag"><Activity size={14} /> Resultados</span>} />
    <div className="panel filter-panel"><div className="filter-panel-title"><div><h2>Seleccionar puesto y candidato</h2><p>El candidato debe poseer un cuestionario completo para el puesto.</p></div><span className="step-badge">01</span></div>
      <div className="filter-grid"><Field label="Puesto / función"><select value={positionId} onChange={(e) => { setPositionId(e.target.value); setReport(null); setReportError(""); }}><option value="">Seleccionar puesto</option>{positions.map((position) => <option key={position.id} value={position.id}>{position.code} · {position.name}</option>)}</select></Field><Field label="Apellido"><input value={filters.surname} onChange={(e) => setFilters({ ...filters, surname: e.target.value })} placeholder="Ej. Pérez" /></Field><Field label="Nombre"><input value={filters.name} onChange={(e) => setFilters({ ...filters, name: e.target.value })} placeholder="Ej. Ana" /></Field><Field label="N° candidato"><input value={filters.number} onChange={(e) => setFilters({ ...filters, number: e.target.value })} placeholder="Ej. C-1" /></Field><PrimaryButton icon={Search} onClick={searchCandidates} disabled={searching}>{searching ? "Buscando..." : "Buscar"}</PrimaryButton></div>
      {results.length > 0 && <div className="table-wrap small-table"><table><thead><tr><th></th><th>N° CANDIDATO</th><th>APELLIDO Y NOMBRE</th><th>DOCUMENTO</th></tr></thead><tbody>{results.map((candidate) => <tr key={candidate.id} className={selectedCandidate?.id === candidate.id ? "selected-row" : ""} onClick={() => { setSelectedCandidate(candidate); setReport(null); setReportError(""); }}><td><input type="radio" name="comparative-candidate" checked={selectedCandidate?.id === candidate.id} onChange={() => { setSelectedCandidate(candidate); setReport(null); setReportError(""); }} /></td><td className="mono">{candidate.number}</td><td><strong>{candidate.surname}, {candidate.name}</strong></td><td>{candidate.documentType} {candidate.documentNumber}</td></tr>)}</tbody></table></div>}
      <div className="panel-footer-actions"><span className="subtle-note"><ShieldCheck size={15} /> El puntaje por competencia lo calcula el servidor.</span><PrimaryButton icon={Activity} onClick={emitReport} disabled={emitting}>{emitting ? "Emitiendo..." : "Emitir reporte comparativo"}</PrimaryButton></div>
    </div>
    {reportError && <div className="alert-box alert-error"><XCircle size={18} /><div><strong>No se pudo emitir el reporte</strong><p>{reportError}</p></div></div>}
    {report && <div className="merit-report"><div className="report-header"><div><div className="eyebrow">CAPIT@L HUMANO · REPORTE COMPARATIVO</div><h2>{report.positionName}</h2><p>{report.candidateName}</p></div><div className="report-meta"><span>Emitido el</span><strong>{new Date().toLocaleDateString("es-AR")}</strong><small>{report.rows.length} competencias</small></div></div><div className="table-wrap"><table><thead><tr><th>COMPETENCIA</th><th>PONDERACIÓN REQUERIDA</th><th>PUNTAJE OBTENIDO</th></tr></thead><tbody>{report.rows.map((row) => <tr key={row.competency}><td><strong>{row.competency}</strong></td><td>{row.requiredWeight === null ? "—" : `${row.requiredWeight.toFixed(1)} / 10`}</td><td>{row.obtainedScore === null ? "—" : <strong className="score-value">{row.obtainedScore.toFixed(1)} / 10</strong>}</td></tr>)}</tbody></table></div><div className="report-actions no-print"><span><ShieldCheck size={15} /> {report.rows.length} competencias comparadas.</span><div><PrimaryButton icon={Printer} onClick={() => window.print()}>Imprimir reporte</PrimaryButton></div></div></div>}
  </>;
}

function MeritTable({ rows }: { rows: MeritRow[] }) {
  if (!rows.length) return <div className="empty-small report-empty">No hay candidatos en este grupo.</div>;
  return <div className="table-wrap"><table><thead><tr><th>CANDIDATO</th><th>DOCUMENTO</th><th>PUNTAJE</th><th>ESTADO</th><th>FECHAS Y ACCESOS</th></tr></thead><tbody>{rows.map((row, index) => <tr key={`${row.documentNumber}-${index}`}><td><div className="primary-cell"><strong>{row.surname}, {row.name}</strong><span>{row.documentType} {row.documentNumber}</span></div></td><td>{row.documentType} {row.documentNumber}</td><td>{row.score === null ? "—" : <strong className="score-value">{row.score.toFixed(1)} / 10</strong>}</td><td><StatusPill status={row.status} /></td><td><div className="date-detail"><span>Inicio: {row.startedAt ?? "—"}</span><span>{row.status === "COMPLETO" ? `Fin: ${row.finishedAt ?? "—"}` : `Último ingreso: ${row.lastAccess ?? "—"}`}</span><span>{row.accessCount} acceso(s)</span></div></td></tr>)}</tbody></table></div>;
}

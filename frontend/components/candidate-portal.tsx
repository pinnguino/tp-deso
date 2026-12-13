"use client";

import Link from "next/link";
import { useState } from "react";
import {
  ArrowLeft, ArrowRight, BadgeCheck, BookOpenCheck, Check, CheckCircle2, CircleHelp, Clock3,
  GraduationCap, KeyRound, LockKeyhole, LogOut, ShieldCheck, UserRound, XCircle,
} from "lucide-react";
import { ApiError } from "@/lib/api/client";
import { authApi, cuestionariosApi } from "@/lib/api/endpoints";
import type { CuestionarioDTO } from "@/lib/api/dto";

type Stage = "login" | "instructions" | "questionnaire" | "success" | "blocked";

const TIPOS_DOCUMENTO = ["DNI", "LE", "LC", "PP"];

function messageOf(error: unknown, fallback: string) {
  return error instanceof ApiError ? error.detalle : fallback;
}

export default function CandidatePortal() {
  const [stage, setStage] = useState<Stage>("login");
  const [tipoDocumento, setTipoDocumento] = useState("DNI");
  const [nroDocumento, setNroDocumento] = useState("");
  const [clave, setClave] = useState("");
  const [showKey, setShowKey] = useState(false);
  const [cuestionario, setCuestionario] = useState<CuestionarioDTO | null>(null);
  const [respuestas, setRespuestas] = useState<Record<number, number>>({});
  const [error, setError] = useState("");
  const [blockedMessage, setBlockedMessage] = useState("");
  const [loading, setLoading] = useState(false);
  const [savedAt, setSavedAt] = useState("");

  // CU001, paso 3.A.2: valida tipo y número de documento más la clave del cuestionario.
  const enter = async (event: React.FormEvent) => {
    event.preventDefault();
    if (!nroDocumento.trim() || !clave.trim()) {
      setError("Ingresá el número de documento y la clave para continuar.");
      return;
    }
    setError("");
    setLoading(true);
    try {
      const dto = await authApi.candidato(tipoDocumento, nroDocumento.trim(), clave.trim().toUpperCase());
      setCuestionario(dto);
      setRespuestas({});
      if (dto.estado === "EN_PROCESO") {
        // CU026, flujo 1.C: retoma el cuestionario en el bloque pendiente.
        await startQuestionnaire(dto);
      } else {
        setStage("instructions");
      }
    } catch (cause) {
      setError(messageOf(cause, "No se pudo validar el acceso al cuestionario."));
      setNroDocumento("");
      setClave("");
    } finally {
      setLoading(false);
    }
  };

  // CU026, paso 2 y 3: inicia el cuestionario y obtiene el primer bloque.
  const startQuestionnaire = async (actual: CuestionarioDTO = cuestionario as CuestionarioDTO) => {
    setLoading(true);
    setError("");
    try {
      const iniciado = await cuestionariosApi.iniciar(actual.idCuestionario);
      setCuestionario(iniciado);
      setRespuestas({});
      setSavedAt("");
      setStage("questionnaire");
    } catch (cause) {
      setBlockedMessage(messageOf(cause, "No se pudo iniciar el cuestionario."));
      setStage("blocked");
    } finally {
      setLoading(false);
    }
  };

  // CU026, pasos 5 a 8: valida el bloque, guarda las respuestas y avanza.
  const continueBlock = async () => {
    if (!cuestionario) return;
    const pendientes = cuestionario.preguntas.filter((pregunta) => respuestas[pregunta.id] === undefined);
    if (pendientes.length) {
      setError(
        `Te falta responder ${pendientes.length === 1 ? "la pregunta" : "las preguntas"} ` +
        `${pendientes.map((pregunta) => cuestionario.preguntas.indexOf(pregunta) + 1).join(", ")} de este bloque.`,
      );
      return;
    }
    setError("");
    setLoading(true);
    try {
      const resultado = await cuestionariosApi.responder(cuestionario.idCuestionario, respuestas);
      setCuestionario(resultado);
      setRespuestas({});
      setSavedAt(new Date().toLocaleTimeString("es-AR", { hour: "2-digit", minute: "2-digit" }));
      if (resultado.estado === "COMPLETO") setStage("success");
    } catch (cause) {
      setError(messageOf(cause, "No se pudieron guardar las respuestas del bloque."));
    } finally {
      setLoading(false);
    }
  };

  const leave = () => {
    setStage("login");
    setCuestionario(null);
    setRespuestas({});
    setError("");
    setBlockedMessage("");
    setSavedAt("");
  };

  const totalBloques = cuestionario?.totalBloques ?? 0;
  const bloqueActual = cuestionario?.bloqueActual ?? 0;
  const progress = totalBloques ? Math.round(((bloqueActual - 1) / totalBloques) * 100) : 0;
  const esUltimoBloque = totalBloques > 0 && bloqueActual >= totalBloques;

  return <div className="candidate-portal">
    <header className="portal-topbar"><Link href="/" className="portal-brand"><div className="brand-mark"><span>c</span><i /></div><div><strong>Capit<span>@</span>l Humano</strong><small>PORTAL DE CANDIDATOS</small></div></Link><div className="portal-secure"><ShieldCheck size={16} /> Entorno seguro <span /> <Link href="/">Volver al sitio</Link></div></header>
    <main className="portal-main">
      {stage === "login" && <div className="portal-login-card"><div className="portal-card-icon"><GraduationCap size={25} /></div><span className="portal-kicker">PORTAL DE EVALUACIÓN</span><h1>Tu próximo paso<br />empieza acá.</h1><p>Ingresá los datos que te compartió el equipo de selección para completar tu cuestionario.</p><form onSubmit={enter} className="portal-access-form"><div className="portal-field"><label>Tipo y número de documento</label><div><UserRound size={17} /><select value={tipoDocumento} onChange={(event) => setTipoDocumento(event.target.value)} disabled={loading} aria-label="Tipo de documento">{TIPOS_DOCUMENTO.map((tipo) => <option key={tipo} value={tipo}>{tipo}</option>)}</select><span className="portal-field-separator" /><input value={nroDocumento} onChange={(event) => setNroDocumento(event.target.value.replace(/\D/g, ""))} placeholder="Ej. 30111222" inputMode="numeric" maxLength={15} disabled={loading} /></div></div><div className="portal-field"><label>Clave</label><div><KeyRound size={17} /><input type={showKey ? "text" : "password"} value={clave} onChange={(event) => setClave(event.target.value.toUpperCase())} placeholder="Ingresá tu clave" maxLength={8} disabled={loading} /><button type="button" onClick={() => setShowKey(!showKey)}>{showKey ? "Ocultar" : "Ver"}</button></div></div>{error && <div className="inline-error"><XCircle size={15} />{error}</div>}<button type="submit" className="btn btn-primary portal-submit" disabled={loading}>{loading ? "Validando acceso..." : "Ingresar al cuestionario"}<ArrowRight size={17} /></button></form><div className="portal-help"><CircleHelp size={15} /><span>¿No tenés tus datos de acceso? Comunicate con la persona de contacto de selección.</span></div><div className="portal-demo">Datos de prueba del perfil dev: DNI <b>30111222</b> · clave <b>CAND0001</b></div></div>}

      {stage === "instructions" && cuestionario && <div className="portal-instructions-card"><div className="candidate-welcome"><div className="candidate-avatar large"><GraduationCap size={26} /></div><div><span className="portal-kicker">CANDIDATO/A · {tipoDocumento} {nroDocumento}</span><h1>Antes de comenzar</h1><p>Estás por realizar una evaluación para el puesto de <b>{cuestionario.nombrePuesto}</b>.</p></div></div><div className="instructions-divider" /><div className="instructions-grid"><div className="instruction-item"><span><Clock3 size={18} /></span><div><strong>Tomate tu tiempo</strong><p>Leé cada pregunta con atención antes de elegir una respuesta.</p></div></div><div className="instruction-item"><span><BookOpenCheck size={18} /></span><div><strong>Completá cada bloque</strong><p>Debés responder todas las preguntas del bloque para avanzar.</p></div></div><div className="instruction-item"><span><LockKeyhole size={18} /></span><div><strong>Un solo intento por respuesta</strong><p>Una vez finalizado, no podrás volver a modificar el cuestionario.</p></div></div><div className="instruction-item"><span><ShieldCheck size={18} /></span><div><strong>Tu información está protegida</strong><p>Las respuestas serán utilizadas dentro del proceso de selección.</p></div></div></div><div className="portal-instruction-callout"><CircleHelp size={17} /><div><strong>Importante</strong><p>El cuestionario está dividido en bloques. Podés avanzar cuando hayas respondido todas las preguntas que se presentan en cada uno.</p></div></div><div className="portal-action-row"><button className="btn btn-ghost" onClick={leave} disabled={loading}><ArrowLeft size={15} /> Cancelar</button><button className="btn btn-primary" onClick={() => void startQuestionnaire()} disabled={loading}>{loading ? "Iniciando..." : "Aceptar y comenzar"} <ArrowRight size={16} /></button></div></div>}

      {stage === "questionnaire" && cuestionario && <div className="questionnaire-shell"><div className="questionnaire-top"><div><span className="portal-kicker">EVALUACIÓN DE PERFIL</span><h1>{cuestionario.nombrePuesto}</h1><p>Candidato/a · {tipoDocumento} {nroDocumento}</p></div><button className="btn btn-ghost" onClick={leave}><LogOut size={15} /> Salir</button></div><div className="questionnaire-progress-card"><div className="progress-top"><div><strong>Tu progreso</strong><span>Bloque {bloqueActual} de {totalBloques}</span></div><b>{progress}%</b></div><div className="portal-progress-track"><span style={{ width: `${progress}%` }} /></div><div className="portal-progress-steps">{Array.from({ length: totalBloques }, (_, index) => index + 1).map((block) => <div key={block} className={`${block < bloqueActual ? "complete" : block === bloqueActual ? "current" : ""}`}><i>{block < bloqueActual ? <Check size={12} /> : block}</i><span>Bloque {block}</span></div>)}</div></div><div className="question-block-card"><div className="question-block-heading"><div><span className="portal-kicker">BLOQUE {String(bloqueActual).padStart(2, "0")}</span><h2>Preguntas del bloque</h2><p>Respondé todas las preguntas para continuar.</p></div><span className="question-count">{cuestionario.preguntas.length} preguntas</span></div>
        {cuestionario.preguntas.map((pregunta, index) => <div className="candidate-question" key={pregunta.id}><div className="candidate-question-top"><span>{String(index + 1).padStart(2, "0")}</span><div><strong>{pregunta.enunciado}</strong>{pregunta.descripcion && <small>{pregunta.descripcion}</small>}</div></div><div className="candidate-answer-list">{[...pregunta.respuestas].sort((a, b) => a.orden - b.orden).map((item) => <label key={item.orden} className={`candidate-answer ${respuestas[pregunta.id] === item.id ? "chosen" : ""}`}><input type="radio" name={`pregunta-${pregunta.id}`} checked={respuestas[pregunta.id] === item.id} disabled={loading} onChange={() => { setRespuestas((current) => ({ ...current, [pregunta.id]: item.id as number })); setError(""); }} /><span className="answer-radio" /><span>{item.descripcion}</span></label>)}</div></div>)}
        {error && <div className="inline-error question-error"><XCircle size={15} />{error}</div>}
        <div className="question-block-footer"><div className="autosave-note"><CheckCircle2 size={15} />{savedAt ? `Bloque guardado · ${savedAt}` : "Las respuestas se guardan al avanzar de bloque"}</div><button className="btn btn-primary" onClick={() => void continueBlock()} disabled={loading}>{loading ? "Guardando..." : esUltimoBloque ? "Finalizar cuestionario" : "Siguiente bloque"}<ArrowRight size={16} /></button></div>
      </div><div className="portal-privacy-note"><ShieldCheck size={14} /> No compartas tu clave de acceso con otras personas.</div></div>}

      {stage === "success" && cuestionario && <div className="portal-success-card"><div className="portal-success-icon"><Check size={36} /></div><span className="portal-kicker">CUESTIONARIO COMPLETADO</span><h1>¡Gracias por completar tu cuestionario!</h1><p>Tu cuestionario para <b>{cuestionario.nombrePuesto}</b> fue completado correctamente. Tus respuestas fueron registradas y ya están disponibles para el equipo de selección.</p><div className="portal-success-summary"><div><span>Estado</span><strong><BadgeCheck size={16} /> Completo</strong></div><div><span>Bloques respondidos</span><strong>{totalBloques} de {totalBloques}</strong></div><div><span>Cuestionario</span><strong>N° {cuestionario.idCuestionario}</strong></div></div><button className="btn btn-primary portal-submit" onClick={leave}>Finalizar <Check size={16} /></button><div className="portal-help centered"><ShieldCheck size={15} /> Ya podés cerrar esta ventana.</div></div>}

      {stage === "blocked" && <div className="portal-success-card blocked-card"><div className="portal-block-icon"><LockKeyhole size={29} /></div><span className="portal-kicker">ACCESO NO DISPONIBLE</span><h1>No es posible continuar</h1><p>{blockedMessage}</p><button className="btn btn-primary portal-submit" onClick={leave}>Volver al inicio <ArrowLeft size={16} /></button></div>}
    </main>
    <footer className="portal-footer"><span>© 2026 Capit@l Humano</span><span>Gestión de Evaluaciones de Perfiles</span><span><ShieldCheck size={13} /> Plataforma segura</span></footer>
  </div>;
}

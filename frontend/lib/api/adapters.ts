/**
 * Adaptadores DTO ↔ modelos de la interfaz.
 * Los componentes trabajan con los tipos de `lib/types.ts`; la API usa ids numéricos y
 * referencias por nombre (competencia). Toda la conversión queda acá.
 */

import type { AnswerOption, Candidate, Competency, Factor, Position, Question } from "../types";
import type {
  CandidatoAEvaluarDTO,
  CandidatoDTO,
  CandidatoMeritoDTO,
  ComparativoCompetenciaDTO,
  CompetenciaDTO,
  EvaluacionResumenDTO,
  FactorDTO,
  OpcionDeRespuestaDTO,
  PreguntaDTO,
  PuestoDTO,
} from "./dto";

export type EvaluacionResumen = {
  id: string;
  fechaCreacion: string;
  nombreArchivo: string;
  cantidadCandidatos: number;
  cantidadCompletos: number;
};

export type MeritRow = {
  documentType: string;
  documentNumber: string;
  surname: string;
  name: string;
  score: number | null;
  status: string;
  startedAt: string | null;
  finishedAt: string | null;
  lastAccess: string | null;
  accessCount: number;
};

export type MeritReport = {
  positionName: string;
  company: string;
  approved: MeritRow[];
  notApproved: MeritRow[];
  others: MeritRow[];
};

export type ComparativeRow = {
  competency: string;
  requiredWeight: number | null;
  obtainedScore: number | null;
};

export type ComparativeReport = {
  positionName: string;
  candidateName: string;
  rows: ComparativeRow[];
};

const uppercase = (value: string | null | undefined) => (value ?? "").trim().toUpperCase();

export function adaptCompetencia(dto: CompetenciaDTO): Competency {
  return {
    id: String(dto.id),
    code: dto.codigo,
    name: dto.nombre,
    description: dto.descripcion,
    kind: dto.tipo === "TECNICA" ? "Técnica" : "Actitudinal",
    active: true,
  };
}

export function adaptFactor(dto: FactorDTO, competencies: Competency[]): Factor {
  const competency = competencies.find((item) => uppercase(item.name) === uppercase(dto.nombreCompetencia));
  return {
    id: String(dto.id),
    code: dto.codigo,
    name: dto.nombre,
    description: dto.descripcion,
    competencyId: competency?.id ?? "",
    order: dto.nroOrden,
    active: true,
  };
}

export function adaptOpcion(dto: OpcionDeRespuestaDTO): AnswerOption {
  return {
    id: String(dto.id),
    name: dto.nombre,
    description: dto.descripcion,
    items: [...dto.items]
      .sort((a, b) => a.orden - b.orden)
      .map((item) => ({ order: item.orden, description: item.descripcion ?? "" })),
    active: true,
  };
}

export function adaptPregunta(dto: PreguntaDTO, competencies: Competency[], factors: Factor[]): Question {
  const factor = factors.find((item) => item.id === String(dto.idFactor));
  const competency =
    competencies.find((item) => uppercase(item.name) === uppercase(dto.nombreCompetencia)) ??
    competencies.find((item) => item.id === factor?.competencyId);
  return {
    id: String(dto.id),
    name: dto.nombre,
    statement: dto.enunciado,
    description: dto.descripcion ?? "",
    competencyId: competency?.id ?? "",
    factorId: String(dto.idFactor),
    answerOptionId: dto.idOpcionRespuesta === null ? "" : String(dto.idOpcionRespuesta),
    weights: [...dto.respuestas]
      .sort((a, b) => a.orden - b.orden)
      .map((item) => item.ponderacion ?? 0),
    active: true,
  };
}

export function adaptCandidato(dto: CandidatoDTO): Candidate {
  return {
    id: dto.nroCandidato,
    number: dto.nroCandidato,
    surname: dto.apellido,
    name: dto.nombre,
    documentType: (dto.tipoDocumento || "DNI") as Candidate["documentType"],
    documentNumber: dto.nroDocumento,
    email: dto.email ?? "",
    nationality: dto.nacionalidad ?? "",
    education: "",
    birthDate: dto.fechaNacimiento ?? "",
    gender: dto.genero === "H" ? "H" : "M",
  };
}

export function adaptPuesto(dto: PuestoDTO): Position {
  return {
    id: String(dto.id),
    code: dto.codigo,
    name: dto.nombrePuesto,
    description: dto.descripcion,
    company: dto.empresa,
    competencies: dto.competencias.map((item) => ({
      competencyId: String(item.idCompetencia),
      requiredWeight: item.ponderacionRequerida,
    })),
  };
}

export function adaptEvaluacionResumen(dto: EvaluacionResumenDTO): EvaluacionResumen {
  return {
    id: String(dto.id),
    fechaCreacion: dto.fechaCreacion,
    nombreArchivo: dto.nombreArchivoExcel,
    cantidadCandidatos: dto.cantidadCandidatos,
    cantidadCompletos: dto.cantidadCompletos,
  };
}

function formatDateTime(value: string | null): string | null {
  if (!value) return null;
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return new Intl.DateTimeFormat("es-AR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  }).format(date);
}

export function adaptMeritoCandidato(dto: CandidatoMeritoDTO): MeritRow {
  return {
    documentType: dto.tipoDocumento,
    documentNumber: dto.nroDocumento,
    surname: dto.apellido,
    name: dto.nombre,
    score: dto.puntajeObtenido,
    status: dto.estadoCuestionario,
    startedAt: formatDateTime(dto.fechaInicio),
    finishedAt: formatDateTime(dto.fechaFin),
    lastAccess: formatDateTime(dto.fechaUltimoIngreso),
    accessCount: dto.cantidadAccesos ?? 0,
  };
}

export function adaptComparativoCompetencia(dto: ComparativoCompetenciaDTO): ComparativeRow {
  return {
    competency: dto.nombreCompetencia,
    requiredWeight: dto.ponderacionRequerida,
    obtainedScore: dto.puntajeObtenido,
  };
}

/** Payload de CU025 con los datos que ya están en la grilla de candidatos. */
export function toCandidatoAEvaluar(candidate: Candidate): CandidatoAEvaluarDTO {
  return {
    nroCandidato: candidate.number,
    apellido: candidate.surname,
    nombre: candidate.name,
    tipoDocumento: candidate.documentType,
    nroDocumento: candidate.documentNumber,
  };
}

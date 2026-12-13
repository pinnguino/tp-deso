/**
 * Todos los endpoints de la API agrupados por caso de uso.
 * Ningún componente arma URLs: sólo llama a estas funciones.
 */

import { apiBlob, apiJson, apiSend, apiUpload } from "./client";
import type {
  CandidatoAEvaluarDTO,
  CandidatoClaveDTO,
  CandidatoDTO,
  CompetenciaDTO,
  CuestionarioDTO,
  EmpresaDTO,
  EvaluacionResumenDTO,
  FactorDTO,
  OpcionDeRespuestaDTO,
  OrdenMeritoDTO,
  PreguntaDTO,
  PuestoDTO,
  ReporteComparativoDTO,
  ResultadoImportacionDTO,
  SesionDTO,
} from "./dto";

type QueryValue = string | number | undefined | null;

function withQuery(path: string, params: Record<string, QueryValue>): string {
  const search = new URLSearchParams();
  Object.entries(params).forEach(([key, value]) => {
    if (value !== undefined && value !== null && String(value).trim() !== "") {
      search.set(key, String(value));
    }
  });
  const query = search.toString();
  return query ? `${path}?${query}` : path;
}

/** CU001: autenticación del consultor y del candidato. */
export const authApi = {
  login: (usuario: string, contrasenia: string) =>
    apiJson<SesionDTO>("/auth/login", { method: "POST", body: { usuario, contrasenia }, auth: false }),
  sesion: () => apiJson<SesionDTO>("/auth/sesion"),
  logout: () => apiSend("/auth/logout", { method: "POST" }),
  candidato: (tipoDocumento: string, nroDocumento: string, clave: string) =>
    apiJson<CuestionarioDTO>("/auth/candidato", {
      method: "POST",
      body: { tipoDocumento, nroDocumento, clave },
      auth: false,
    }),
};

/** CU006: importación y consulta de candidatos. */
export const candidatosApi = {
  listar: (filtros: { apellido?: string; nombre?: string; nroCandidato?: string } = {}) =>
    apiJson<CandidatoDTO[]>(withQuery("/candidatos", filtros)),
  importar: (archivo: File) =>
    apiUpload<ResultadoImportacionDTO>("/candidatos/importar-archivo", archivo, "archivo"),
};

/** CU009, CU013, CU017, CU021/022/023, CU024/029/030/031 y catálogos auxiliares. */
export const catalogosApi = {
  competencias: () => apiJson<CompetenciaDTO[]>("/competencias"),
  crearCompetencia: (dto: Omit<CompetenciaDTO, "id">) => apiSend("/competencias", { method: "POST", body: dto }),

  factores: () => apiJson<FactorDTO[]>("/factores"),
  crearFactor: (dto: Omit<FactorDTO, "id">) => apiSend("/factores", { method: "POST", body: dto }),

  preguntas: (filtros: { competencia?: string; factor?: string; nombre?: string } = {}) =>
    apiJson<PreguntaDTO[]>(withQuery("/preguntas", filtros)),
  crearPregunta: (dto: Omit<PreguntaDTO, "id">) => apiSend("/preguntas", { method: "POST", body: dto }),
  modificarPregunta: (dto: PreguntaDTO) => apiSend("/preguntas", { method: "PUT", body: dto }),
  eliminarPregunta: (id: string) => apiSend(`/preguntas/${id}`, { method: "DELETE" }),

  opciones: () => apiJson<OpcionDeRespuestaDTO[]>("/opciones-respuesta"),
  crearOpcion: (dto: Omit<OpcionDeRespuestaDTO, "id">) =>
    apiSend("/opciones-respuesta", { method: "POST", body: dto }),
  modificarOpcion: (dto: OpcionDeRespuestaDTO) =>
    apiSend("/opciones-respuesta", { method: "PUT", body: dto }),
  eliminarOpcion: (id: string) => apiSend(`/opciones-respuesta/${id}`, { method: "DELETE" }),

  empresas: () => apiJson<EmpresaDTO[]>("/empresas"),
  crearEmpresa: (dto: Omit<EmpresaDTO, "id">) => apiSend("/empresas", { method: "POST", body: dto }),

  puestos: (filtros: { codigo?: string; nombre?: string; empresa?: string } = {}) =>
    apiJson<PuestoDTO[]>(withQuery("/puestos", filtros)),
  puesto: (id: string) => apiJson<PuestoDTO>(`/puestos/${id}`),
  crearPuesto: (dto: Omit<PuestoDTO, "id">) => apiSend("/puestos", { method: "POST", body: dto }),
  modificarPuesto: (dto: PuestoDTO) => apiSend("/puestos", { method: "PUT", body: dto }),
};

/** CU025, CU027 y CU028. */
export const evaluacionesApi = {
  validarCuestionarios: (candidatos: CandidatoAEvaluarDTO[]) =>
    apiJson<CandidatoAEvaluarDTO[]>("/evaluaciones/validar-cuestionarios", { method: "POST", body: candidatos }),
  condicionesFactores: (idPuesto: string) => apiJson<string[]>(`/puestos/${idPuesto}/condiciones-factores`),
  generarClaves: (candidatos: CandidatoAEvaluarDTO[]) =>
    apiJson<CandidatoClaveDTO[]>("/evaluaciones/claves", { method: "POST", body: candidatos }),
  crear: (idPuesto: string, claves: CandidatoClaveDTO[]) =>
    apiJson<{ idEvaluacion: number }>("/evaluaciones", {
      method: "POST",
      body: { idPuesto: Number(idPuesto), claves },
    }),
  exportarClaves: (idPuesto: string, claves: CandidatoClaveDTO[]) =>
    apiBlob("/evaluaciones/exportar-claves", {
      method: "POST",
      body: { idPuesto: Number(idPuesto), claves },
    }),
  listar: (idPuesto: string) => apiJson<EvaluacionResumenDTO[]>(withQuery("/evaluaciones", { idPuesto })),
  ordenMerito: (idPuesto: string, idsEvaluaciones: string[]) =>
    apiJson<OrdenMeritoDTO>("/evaluaciones/orden-merito", {
      method: "POST",
      body: { idPuesto: Number(idPuesto), idsEvaluaciones: idsEvaluaciones.map(Number) },
    }),
  reporteComparativo: (idPuesto: string, nroCandidato: string) =>
    apiJson<ReporteComparativoDTO>(
      withQuery("/evaluaciones/reporte-comparativo", { idPuesto, nroCandidato }),
    ),
};

/** CU026: cuestionario del candidato. No requieren token. */
export const cuestionariosApi = {
  activo: (nroCandidato: string) =>
    apiJson<CuestionarioDTO>(`/cuestionarios/${encodeURIComponent(nroCandidato)}/activo`, { auth: false }),
  iniciar: (idCuestionario: number) =>
    apiJson<CuestionarioDTO>(`/cuestionarios/${idCuestionario}/iniciar`, { method: "POST", auth: false }),
  responder: (idCuestionario: number, respuestas: Record<string, number>) =>
    apiJson<CuestionarioDTO>(`/cuestionarios/${idCuestionario}/respuestas`, {
      method: "PUT",
      body: respuestas,
      auth: false,
    }),
};

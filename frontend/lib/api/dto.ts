/**
 * Tipos de los DTO que expone la API (capa de presentación del backend).
 * Reflejan uno a uno los campos JSON reales; no se usan directamente en los componentes.
 */

export type SesionDTO = { token: string; usuario: string; tipoUsuario: string };

export type CompetenciaDTO = {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  tipo: "TECNICA" | "ACTITUDINAL" | null;
};

export type FactorDTO = {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  nroOrden: number;
  nombreCompetencia: string;
};

export type ItemRespuestaDTO = {
  id: number | null;
  orden: number;
  descripcion: string | null;
  ponderacion: number | null;
};

export type OpcionDeRespuestaDTO = {
  id: number;
  nombre: string;
  descripcion: string;
  items: ItemRespuestaDTO[];
};

export type PreguntaDTO = {
  id: number;
  nombre: string;
  enunciado: string;
  descripcion: string | null;
  idFactor: number;
  idOpcionRespuesta: number | null;
  nombreCompetencia: string | null;
  nombreFactor: string | null;
  respuestas: ItemRespuestaDTO[];
};

export type PuestoCompetenciaDTO = {
  idCompetencia: number;
  nombreCompetencia: string;
  ponderacionRequerida: number;
};

export type PuestoDTO = {
  id: number;
  codigo: string;
  nombrePuesto: string;
  descripcion: string;
  empresa: string;
  competencias: PuestoCompetenciaDTO[];
};

export type EmpresaDTO = { id: number; razonSocial: string; cuit: string };

export type CandidatoDTO = {
  nroCandidato: string;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  fechaNacimiento: string | null;
  genero: string | null;
  nacionalidad: string | null;
  email: string | null;
};

export type ResultadoImportacionDTO = {
  candidatosCreados: number;
  candidatosActualizados: number;
  candidatosEliminados: number;
};

export type CandidatoAEvaluarDTO = {
  nroCandidato: string;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  habilitado?: boolean;
};

export type CandidatoClaveDTO = {
  nroCandidato: string;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  claveIngreso: string;
};

export type CuestionarioDTO = {
  idCuestionario: number;
  nombrePuesto: string;
  estado: string;
  cantidadPreguntas: number;
  bloqueActual: number;
  totalBloques: number;
  preguntas: PreguntaDTO[];
};

export type EvaluacionResumenDTO = {
  id: number;
  fechaCreacion: string;
  nombreArchivoExcel: string;
  cantidadCandidatos: number;
  cantidadCompletos: number;
};

export type CandidatoMeritoDTO = {
  tipoDocumento: string;
  nroDocumento: string;
  apellido: string;
  nombre: string;
  puntajeObtenido: number | null;
  estadoCuestionario: string;
  fechaInicio: string | null;
  fechaFin: string | null;
  fechaUltimoIngreso: string | null;
  cantidadAccesos: number | null;
};

export type OrdenMeritoDTO = {
  nombrePuesto: string;
  empresa: string;
  candidatosAprobados: CandidatoMeritoDTO[];
  candidatosNoAprobados: CandidatoMeritoDTO[];
  otrosCandidatos: CandidatoMeritoDTO[];
};

export type ComparativoCompetenciaDTO = {
  nombreCompetencia: string;
  ponderacionRequerida: number | null;
  puntajeObtenido: number | null;
};

export type ReporteComparativoDTO = {
  nombrePuesto: string;
  nombreCandidato: string;
  competencias: ComparativoCompetenciaDTO[];
};

export type Competency = {
  id: string;
  code: string;
  name: string;
  description: string;
  kind: "Técnica" | "Actitudinal";
  active: boolean;
};

export type Factor = {
  id: string;
  code: string;
  name: string;
  description: string;
  competencyId: string;
  order: number;
  active: boolean;
};

export type AnswerItem = { order: number; description: string };
export type AnswerOption = {
  id: string;
  name: string;
  description: string;
  items: AnswerItem[];
  active: boolean;
};

export type Question = {
  id: string;
  name: string;
  statement: string;
  description: string;
  competencyId: string;
  factorId: string;
  answerOptionId: string;
  weights: number[];
  active: boolean;
};

export type QuestionnaireModel = {
  competencies: Competency[];
  factors: Factor[];
  questions: Question[];
  answerOptions: AnswerOption[];
};

export type Candidate = {
  id: string;
  number: string;
  surname: string;
  name: string;
  documentType: "DNI" | "LE" | "LC" | "PP";
  documentNumber: string;
  email: string;
  nationality: string;
  education: string;
  birthDate: string;
  gender: "H" | "M";
  deleted?: boolean;
};

export type PositionCompetency = { competencyId: string; requiredWeight: number };
export type Position = {
  id: string;
  code: string;
  name: string;
  description: string;
  company: string;
  competencies: PositionCompetency[];
};

export type QuestionnaireStatus = "ACTIVO" | "EN_PROCESO" | "COMPLETO" | "INCOMPLETO" | "SIN_CONTESTAR";
export type EvaluationCandidate = {
  candidateId: string;
  accessKey: string;
  status: QuestionnaireStatus;
  score?: number;
  startedAt?: string;
  finishedAt?: string;
  lastAccess?: string;
  accessCount: number;
  meetsRequirements?: boolean;
  competencyResults?: Record<string, number>;
};
export type Evaluation = {
  id: string;
  positionId: string;
  createdAt: string;
  candidates: EvaluationCandidate[];
  positionSnapshot?: Position;
  questionnaireModel?: QuestionnaireModel;
};

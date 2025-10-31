import { api } from '../config/api';

export const getInstitutions = () => api.get('/instituciones');
export const getInstitutionConfig = (id: string) => api.get(`/institucion/${id}/config`);
export const getProgramsByCode = (institucionCode: string) => api.get(`/institucion/${institucionCode}/programas`);

export const startApplication = (body: { documento: string; email: string; institucionId: string; programId?: string }) =>
  api.post('/postulacion/inicio', body);

export const createApplication = (body: any) => api.post('/postulacion', body);
export const getApplication = (id: string) => api.get(`/postulante/${id}`);
export const addAttachment = (id: string, body: { nombre: string; url: string }) => api.post(`/postulacion/${id}/documento`, body);
export const upsertApplicant = (body: any) => api.patch('/postulante', body);

export const getEstado = (documento: string) => api.get(`/postulacion/estado/${documento}`);
export const getCurrentApplication = (params: { documento: string; institucionId: string; programId?: string }) =>
  api.get(`/postulacion/actual`, { params });
export const getCurrentByDoc = (documento: string) => api.get(`/postulacion/actual/${documento}`);

export const createEnrollment = (body: any) => api.post('/inscripcion', body);
export const getEnrollment = (id: string) => api.get(`/inscripcion/${id}`);
export const genContrato = (id: string) => api.post(`/inscripcion/${id}/contrato`);
export const listApplicants = (params: { institucionId?: string; programId?: string; estado?: string }) =>
  api.get('/postulantes', { params });
export const listEnrollments = (params: { institucionId?: string; programId?: string }) =>
  api.get('/inscripciones', { params });

export const getApplicationsByInstitution = (institutionMongoId: string, estado?: string) =>
  api.get(`/institucion/${institutionMongoId}/postulaciones${estado ? `?estado=${encodeURIComponent(estado)}`: ''}`);

export const graphProgramsByDoc = (doc: string) => api.get(`/relaciones/postulante/${doc}/programas`);
export const graphInstitutionsByDoc = (doc: string) => api.get(`/relaciones/postulante/${doc}/instituciones`);
export const graphApplicantsByInst = (inst: string) => api.get(`/relaciones/institucion/${inst}/postulantes`);
export const graphEnrolledByDoc = (doc: string) => api.get(`/relaciones/inscripto/postulante/${doc}`);
export const graphEnrolledByInst = (inst: string) => api.get(`/relaciones/inscripto/institucion/${inst}/postulantes`);
export const graphProgramsByInstNameOrCode = (inst: string) => api.get(`/relaciones/institucion/${inst}/programas`);
export const graphApplicantsByProgram = (prog: string) => api.get(`/relaciones/programa/${prog}/postulantes`);
export const graphEnrolledByProgram = (prog: string) => api.get(`/relaciones/inscripto/programa/${prog}/postulantes`);
export const graphAllRelations = () => api.get('/relaciones/todas');

// Catalog / attach
export const getDistinctPrograms = () => api.get('/catalogo/programas');
export const attachProgramToInstitution = (institucionId: string, codigo: string) =>
  api.post(`/institucion/${institucionId}/programas/adjuntar`, { codigo });
export const syncProgramsGraph = () => api.post('/sync/graph/programas', {});
export const syncApplicantsGraph = () => api.post('/sync/graph/postulantes', {});



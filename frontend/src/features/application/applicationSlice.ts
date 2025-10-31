import { createSlice, PayloadAction } from '@reduxjs/toolkit';

type AppState = {
  documento?: string;
  email?: string;
  applicationId?: string;
  postulacionId?: string;
  estado?: string;
  nombre?: string;
  apellido?: string;
  fechaNacimiento?: string;
  telefono?: string;
};
const initialState: AppState = {};

const slice = createSlice({
  name: 'application',
  initialState,
  reducers: {
    setInit: (state, action: PayloadAction<{ documento: string; email: string; applicationId: string; estado: string }>) => {
      state.documento = action.payload.documento;
      state.email = action.payload.email;
      state.applicationId = action.payload.applicationId;
      state.estado = action.payload.estado;
    },
    setApplicationId: (state, action: PayloadAction<string>) => {
      state.applicationId = action.payload;
    },
    setPrefill: (state, action: PayloadAction<{ nombre?: string; apellido?: string; fechaNacimiento?: string; telefono?: string }>) => {
      state.nombre = action.payload.nombre;
      state.apellido = action.payload.apellido;
      state.fechaNacimiento = action.payload.fechaNacimiento;
      state.telefono = action.payload.telefono;
    },
    setPostulacion: (state, action: PayloadAction<{ postulacionId: string; estado: string }>) => {
      state.postulacionId = action.payload.postulacionId;
      state.estado = action.payload.estado;
    },
    setEstado: (state, action: PayloadAction<string>) => { state.estado = action.payload; }
  }
});

export const { setInit, setApplicationId, setPrefill, setPostulacion, setEstado } = slice.actions;
export default slice.reducer;



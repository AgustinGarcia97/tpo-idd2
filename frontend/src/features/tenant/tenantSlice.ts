import { createSlice, PayloadAction } from '@reduxjs/toolkit';

type TenantState = { institucionCode: string; institutionMongoId?: string; config?: any };
const initialState: TenantState = { institucionCode: 'AZUL' };

const slice = createSlice({
  name: 'tenant',
  initialState,
  reducers: {
    setInstitutionMongoId: (state, action: PayloadAction<string>) => { state.institutionMongoId = action.payload; },
    setConfig: (state, action: PayloadAction<any>) => { state.config = action.payload; },
    setInstitucionCode: (state, action: PayloadAction<string>) => { state.institucionCode = action.payload; }
  }
});

export const { setInstitutionMongoId, setConfig, setInstitucionCode } = slice.actions;
export default slice.reducer;



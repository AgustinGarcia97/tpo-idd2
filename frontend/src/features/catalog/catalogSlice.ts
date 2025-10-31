import { createSlice, PayloadAction } from '@reduxjs/toolkit';

type CatalogState = { programs: any[]; selectedProgramCode?: string };
const initialState: CatalogState = { programs: [] };

const slice = createSlice({
  name: 'catalog',
  initialState,
  reducers: {
    setPrograms: (state, action: PayloadAction<any[]>) => { state.programs = action.payload; },
    setProgramCode: (state, action: PayloadAction<string>) => { state.selectedProgramCode = action.payload; }
  }
});

export const { setPrograms, setProgramCode } = slice.actions;
export default slice.reducer;



import { createSlice, PayloadAction } from '@reduxjs/toolkit';

type EnrState = { enrollmentId?: string; contratoUrl?: string; status?: string };
const initialState: EnrState = {};

const slice = createSlice({
  name: 'enrollment',
  initialState,
  reducers: {
    setEnrollment: (state, action: PayloadAction<{ enrollmentId: string; status: string }>) => {
      state.enrollmentId = action.payload.enrollmentId;
      state.status = action.payload.status;
    },
    setContrato: (state, action: PayloadAction<string>) => { state.contratoUrl = action.payload; }
  }
});

export const { setEnrollment, setContrato } = slice.actions;
export default slice.reducer;



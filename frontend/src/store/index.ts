import { configureStore } from '@reduxjs/toolkit';
import tenant from '../features/tenant/tenantSlice';
import catalog from '../features/catalog/catalogSlice';
import application from '../features/application/applicationSlice';
import enrollment from '../features/enrollment/enrollmentSlice';

export const store = configureStore({ reducer: { tenant, catalog, application, enrollment } });
export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;



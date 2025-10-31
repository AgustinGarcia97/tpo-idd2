import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { RootState } from '../store';
import { createApplication, getCurrentApplication, upsertApplicant, getCurrentByDoc, getProgramsByCode } from '../services/api';
import { useToast } from '../components/ToastProvider';
import { useNavigate } from 'react-router-dom';
import { setApplicationId, setInit } from '../features/application/applicationSlice';
import { setProgramCode } from '../features/catalog/catalogSlice';
import { setInstitucionCode } from '../features/tenant/tenantSlice';

export default function Application(){
  const d:any = useSelector((s:RootState)=> (s as any).application);
  const tenant:any = useSelector((s:RootState)=> (s as any).tenant);
  const catalog:any = useSelector((s:RootState)=> (s as any).catalog);
  const dispatch = useDispatch();
  const { show } = useToast();
  const navigate = useNavigate();
  const [nombre,setNombre]=useState(d.nombre || '');
  const [apellido,setApellido]=useState(d.apellido || '');
  const [email,setEmail]=useState(d.email || '');
  const [dniRecover, setDniRecover] = useState('');

  useEffect(()=>{
    const recover = async()=>{
      if(d.postulacionId) return;
      if(!d.documento) return;
      try{
        const { data } = await getCurrentApplication({ documento: d.documento, institucionId: tenant.institucionCode, programId: catalog.selectedProgramCode });
        if(data?.applicationId){
          dispatch(setApplicationId(data.applicationId));
          dispatch({ type:'application/setPostulacion', payload:{ postulacionId: data.applicationId, estado: data.status||'postulando' }});
          // traer expediente y completar nombre/email locales
          try{
            const expRes = await (await import('../services/api')).getApplication(data.applicationId);
            const expediente = expRes.data;
            setNombre(expediente?.postulante?.nombre || '');
            setApellido(expediente?.postulante?.apellido || '');
            setEmail(expediente?.respuestas?.email || '');
          }catch{}
        }
      }catch{}
    };
    recover();
  // eslint-disable-next-line react-hooks/exhaustive-deps
  },[d.documento, tenant.institucionCode, catalog.selectedProgramCode]);

  const manualRecover = async()=>{
    if(!dniRecover) return;
    try{
      const { data } = await getCurrentByDoc(dniRecover);
      if(data?.applicationId){
        dispatch(setApplicationId(data.applicationId));
        dispatch({ type:'application/setPostulacion', payload:{ postulacionId: data.applicationId, estado: data.status||'postulando' }});
        // Cargar expediente para setear DNI, institución y carrera
        const exp = await (await import('../services/api')).getApplication(data.applicationId);
        const expediente = (await exp).data;
        const docDni = expediente?.postulante?.documento || dniRecover;
        const instCode = expediente?.institucionId;
        const progCode = expediente?.programId;
        dispatch(setInit({ documento: docDni, email: expediente?.respuestas?.email || '', applicationId: data.applicationId, estado: data.status || 'postulando' }));
        setNombre(expediente?.postulante?.nombre || '');
        setApellido(expediente?.postulante?.apellido || '');
        setEmail(expediente?.respuestas?.email || '');
        if(instCode){
          dispatch(setInstitucionCode(instCode));
          try{
            const progs = await getProgramsByCode(instCode);
            dispatch({ type:'catalog/setPrograms', payload: progs.data||[] });
          }catch{}
        }
        if(progCode){ dispatch(setProgramCode(progCode)); }
        show('Admisión recuperada por DNI', 'success');
      } else {
        show('No se encontró una admisión para ese DNI', 'error');
      }
    }catch{ show('No se pudo recuperar', 'error'); }
  };

  const persistDraft = async(updated: Partial<{ nombre:string; apellido:string; email:string }>)=>{
    if(!d.applicationId) return;
    try{
      await upsertApplicant({
        applicationId: d.applicationId,
        institucionId: tenant.institucionCode,
        programId: catalog.selectedProgramCode,
        postulante: { nombre: updated.nombre ?? nombre, apellido: updated.apellido ?? apellido, documento: d.documento },
        respuestas: { email: updated.email ?? email }
      });
    }catch{}
  };
  const send = async()=>{
    if(!d.applicationId){ show('Iniciá la postulación primero', 'error'); return; }
    try{
      const body = {
        applicationId: d.applicationId,
        institucionId: tenant.institucionCode,
        programId: catalog.selectedProgramCode,
        postulante: { nombre, apellido, documento: d.documento },
        respuestas: { origen: 'MVP-Start', email },
        adjuntos: []
      };
      const { data } = await createApplication(body);
      dispatch({ type:'application/setPostulacion', payload:{ postulacionId:data.id, estado:'completa' }});
      show('¡Ya estás postulado! Avanzá con tu inscripción.', 'success');
      navigate('/docs');
    }catch{ show('No se pudo enviar la postulación', 'error'); }
  };
  return (
    <div className="card p-6 grid gap-4">
      <h3 className="text-xl font-semibold">Postulación</h3>
      {!d.postulacionId && (
        <p className="text-white/70 text-sm">Paso 2 de 4. Completá tu admisión. Luego vas a subir documentación y confirmar inscripción.</p>
      )}
      {!d.applicationId && (
        <div className="grid md:grid-cols-3 gap-2 items-end">
          <div className="col-span-2 grid gap-1">
            <label className="text-sm text-white/70">¿Ya iniciaste? Recuperar por DNI</label>
            <input className="input" value={dniRecover} onChange={e=>setDniRecover(e.target.value)} placeholder='DNI para recuperar admisión'/>
          </div>
          <button className="btn-primary" onClick={manualRecover}>Recuperar</button>
        </div>
      )}
      {d.applicationId && (
      <div className="rounded border border-white/10 p-3 text-sm text-white/70">
        <div>Universidad: <span className="text-white font-medium">{tenant.institucionCode}</span></div>
        <div>Carrera: <span className="text-white font-medium">{(catalog.programs||[]).find((p:any)=> p.codigo===catalog.selectedProgramCode)?.nombre || catalog.selectedProgramCode}</span></div>
      </div>)}
      {d.applicationId && (<div className="grid md:grid-cols-2 gap-2">
        <input className="input" value={d.documento || ''} readOnly placeholder='Documento (DNI)' autoComplete="off"/>
        <input className="input" value={email} onChange={e=>{ setEmail(e.target.value); }} onBlur={()=>persistDraft({ email })} placeholder='Ej: ana@example.com' autoComplete="off"/>
      </div>)}
      {d.applicationId && (
        <div className="grid md:grid-cols-2 gap-2">
          <input className="input" value={nombre} onChange={e=>{ setNombre(e.target.value); }} onBlur={()=>persistDraft({ nombre })} placeholder='Nombre' autoComplete="off"/>
          <input className="input" value={apellido} onChange={e=>{ setApellido(e.target.value); }} onBlur={()=>persistDraft({ apellido })} placeholder='Apellido' autoComplete="off"/>
        </div>
      )}
      <button className="btn-primary" onClick={send}>Enviar postulación</button>
    </div>
  );
}



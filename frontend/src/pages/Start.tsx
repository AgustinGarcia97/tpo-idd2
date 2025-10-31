import React from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { RootState } from '../store';
import { startApplication, getInstitutions, getProgramsByCode, getInstitutionConfig } from '../services/api';
import { useToast } from '../components/ToastProvider';
import { useNavigate } from 'react-router-dom';
import { useEffect, useState } from 'react';
import { setProgramCode } from '../features/catalog/catalogSlice';
import { setPrefill } from '../features/application/applicationSlice';
import { setInstitucionCode } from '../features/tenant/tenantSlice';

export default function Start(){
  const dispatch = useDispatch();
  const { institucionCode } = useSelector((s:RootState)=> (s as any).tenant) as any;
  const catalog:any = useSelector((s:RootState)=> (s as any).catalog);
  const [institutions,setInstitutions] = useState<any[]>([]);
  const [documento,setDocumento]=useState('');
  const [email,setEmail]=useState('');
  const [nombre,setNombre]=useState('');
  const [apellido,setApellido]=useState('');
  const [starting,setStarting]=useState(false);
  const programId = catalog.selectedProgramCode || '';

  const { show } = useToast();
  const navigate = useNavigate();
  useEffect(()=>{
    const load = async()=>{
      const { data } = await getInstitutions();
      setInstitutions(data||[]);
      if((!institucionCode || institucionCode.length===0) && (data||[]).length>0){
        dispatch(setInstitucionCode((data as any[])[0].codigo));
      }
      const match = (data||[]).find((i:any)=> i.codigo === institucionCode);
      if(match){
        dispatch({ type:'tenant/setInstitutionMongoId', payload: match.id||match._id });
        try{
          const cfg = await getInstitutionConfig(match.id||match._id);
          dispatch({ type:'tenant/setConfig', payload: cfg.data });
          if(cfg.data?.colores?.primary){ document.documentElement.style.setProperty('--brand-primary', cfg.data.colores.primary); }
          if(cfg.data?.textos?.color){ document.documentElement.style.setProperty('--brand-foreground', cfg.data.textos.color); }
        }catch{}
      }
      const progs = await getProgramsByCode(institucionCode);
      dispatch({ type:'catalog/setPrograms', payload: progs.data||[] });
      if((progs.data||[]).length>0){
        dispatch(setProgramCode(progs.data[0].codigo));
      }
    };
    load();
  // eslint-disable-next-line react-hooks/exhaustive-deps
  },[institucionCode]);
  const onStart=async()=>{
    if(!documento || !email){ show('Completá documento y email', 'error'); return; }
    try{
      setStarting(true);
      if(!programId){ show('Elegí una carrera', 'error'); return; }
      const payload = { documento, email, institucionId: institucionCode, programId };
      console.log('POST /postulacion/inicio → payload', payload);
      const { data } = await startApplication(payload);
      dispatch(setPrefill({ nombre, apellido }));
      dispatch({ type:'application/setInit', payload:{documento,email,applicationId:data.applicationId,estado:data.status}});
      show('¡Genial! Ahora completá tu admisión.', 'success');
      navigate('/app');
    }catch(err:any){
      console.error('Error iniciando postulación', err);
      show('No se pudo iniciar', 'error');
    } finally { setStarting(false); }
  };

  return (
    <div className="card p-6 grid gap-4">
      <h3 className="text-xl font-semibold">Inicio de postulación</h3>
      <div className="grid gap-2 md:grid-cols-2">
        <div className="grid gap-2">
          <label className="text-sm text-white/70">Universidad / Institución</label>
          <select className="input" value={institucionCode} onChange={async e=>{
            const code = e.target.value;
            dispatch(setInstitucionCode(code));
            const match = (institutions||[]).find((i:any)=> i.codigo===code);
            if(match){
              dispatch({ type:'tenant/setInstitutionMongoId', payload: match.id||match._id });
              try{
                const cfg = await getInstitutionConfig(match.id||match._id);
                dispatch({ type:'tenant/setConfig', payload: cfg.data });
                if(cfg.data?.colores?.primary){ document.documentElement.style.setProperty('--brand-primary', cfg.data.colores.primary); }
                if(cfg.data?.textos?.color){ document.documentElement.style.setProperty('--brand-foreground', cfg.data.textos.color); }
              }catch{}
            }
            try{
              // limpiar catálogo y selección antes de cargar nuevos
              dispatch({ type:'catalog/setPrograms', payload: [] });
              dispatch(setProgramCode(''));
              const progs = await getProgramsByCode(code);
              dispatch({ type:'catalog/setPrograms', payload: progs.data || [] });
              if((progs.data||[]).length>0){ dispatch(setProgramCode(progs.data[0].codigo)); }
            }catch{}
          }}>
            {institutions.map((i:any)=> (
              <option key={i.id||i._id} value={i.codigo}>{i.nombre} ({i.codigo})</option>
            ))}
          </select>
        </div>
        <div className="grid gap-2">
          <label className="text-sm text-white/70">Carrera / Programa</label>
          <select className="input" value={programId} onChange={e=> dispatch(setProgramCode(e.target.value))}>
            {(catalog.programs||[]).map((p:any)=> (
              <option key={p.id||p._id} value={p.codigo}>{p.nombre} ({p.codigo})</option>
            ))}
          </select>
        </div>
      </div>
      <input className="input" value={documento} onChange={e=>setDocumento(e.target.value)} placeholder='Documento (DNI)'/>
      <input className="input" value={email} onChange={e=>setEmail(e.target.value)} placeholder='Email'/>
      <div className="grid md:grid-cols-2 gap-2">
        <input className="input" value={nombre} onChange={e=>setNombre(e.target.value)} placeholder='Nombre'/>
        <input className="input" value={apellido} onChange={e=>setApellido(e.target.value)} placeholder='Apellido'/>
      </div>
      {/* retirados campos de fecha de nacimiento y teléfono para simplificar el inicio */}
      <div>
        <button className="btn-primary" onClick={onStart} disabled={starting || !programId || !documento || !email}>
          {starting ? 'Iniciando...' : 'Iniciar'}
        </button>
      </div>
    </div>
  );
}



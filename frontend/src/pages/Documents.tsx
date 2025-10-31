import React, { useEffect, useState } from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { RootState } from '../store';
import { addAttachment, getApplication, getCurrentApplication } from '../services/api';
import { uploadToCloudinary } from '../services/cloudinary';
import { useToast } from '../components/ToastProvider';
import { useNavigate } from 'react-router-dom';

export default function Documents(){
  const d:any = useSelector((s:RootState)=> (s as any).application);
  const tenant:any = useSelector((s:RootState)=> (s as any).tenant);
  const catalog:any = useSelector((s:RootState)=> (s as any).catalog);
  const dispatch = useDispatch();
  const { show } = useToast();
  const navigate = useNavigate();
  const [attName,setAttName]=useState('dni.pdf');
  const [attUrl,setAttUrl]=useState('');
  const [uploading,setUploading]=useState(false);
  const [adjuntos,setAdjuntos]=useState<any[]>([]);
  const [dniRecover, setDniRecover] = useState('');

  const loadExpediente = async()=>{
    if(!d.postulacionId) return;
    try{
      const { data } = await getApplication(d.postulacionId);
      setAdjuntos(data?.adjuntos || []);
    }catch{}
  };
  useEffect(()=>{ loadExpediente(); },[d.postulacionId]);

  useEffect(()=>{
    const recover = async()=>{
      if(d.postulacionId) return;
      if(!d.documento) return;
      try{
        const { data } = await getCurrentApplication({ documento: d.documento, institucionId: tenant.institucionCode, programId: catalog.selectedProgramCode });
        if(data?.applicationId){
          dispatch({ type:'application/setPostulacion', payload:{ postulacionId: data.applicationId, estado: data.status||'postulando' }});
        }
      }catch{}
    };
    recover();
  // eslint-disable-next-line react-hooks/exhaustive-deps
  },[d.documento, tenant.institucionCode, catalog.selectedProgramCode]);

  const manualRecover = async()=>{
    if(!dniRecover) return;
    try{
      const { data } = await getCurrentApplication({ documento: dniRecover, institucionId: tenant.institucionCode, programId: catalog.selectedProgramCode });
      if(data?.applicationId){
        dispatch({ type:'application/setPostulacion', payload:{ postulacionId: data.applicationId, estado: data.status||'postulando' }});
        show('Admisión recuperada por DNI', 'success');
      } else {
        show('No se encontró una admisión para ese DNI', 'error');
      }
    }catch{ show('No se pudo recuperar', 'error'); }
  };

  const sendAttachment = async()=>{
    if(!d.postulacionId){ show('Primero enviá la postulación', 'error'); return; }
    try{
      await addAttachment(d.postulacionId, { nombre: attName, url: attUrl });
      show('Adjunto agregado', 'success');
      await loadExpediente();
    }catch{ show('No se pudo adjuntar', 'error'); }
  };

  const onFile = async(e: React.ChangeEvent<HTMLInputElement>)=>{
    const file = e.target.files?.[0];
    if(!file){ return; }
    try{
      setUploading(true);
      const up = await uploadToCloudinary(file);
      setAttName(up.original_filename || file.name);
      setAttUrl(up.secure_url);
      if(d.postulacionId){
        await addAttachment(d.postulacionId, { nombre: up.original_filename || file.name, url: up.secure_url });
        show('Archivo subido y adjuntado', 'success');
        await loadExpediente();
      } else {
        show('Archivo subido. Recuperá la admisión para adjuntarlo.', 'info');
      }
    }catch(err:any){
      show(err?.message || 'No se pudo subir el archivo', 'error');
    }finally{
      setUploading(false);
      e.target.value = '';
    }
  };

  return (
    <div className="card p-6 grid gap-4">
      <h3 className="text-xl font-semibold">Documentos</h3>
      {!d.postulacionId && (
        <p className="text-white/70 text-sm">Paso 3 de 4. Recuperá tu admisión por DNI si hiciste el paso anterior.</p>
      )}
      {!d.postulacionId && (
        <div className="grid md:grid-cols-3 gap-2 items-end">
          <div className="col-span-2 grid gap-1">
            <label className="text-sm text-white/70">Recuperar por DNI</label>
            <input className="input" value={dniRecover} onChange={e=>setDniRecover(e.target.value)} placeholder='DNI para recuperar admisión'/>
          </div>
          <button className="btn-primary" onClick={manualRecover}>Recuperar</button>
        </div>
      )}
      <div className="grid md:grid-cols-3 gap-2">
        <input className="input" value={attName} onChange={e=>setAttName(e.target.value)} placeholder='Nombre archivo'/>
        <input className="input" value={attUrl} onChange={e=>setAttUrl(e.target.value)} placeholder='URL'/>
        <button className="btn-primary" onClick={sendAttachment}>Agregar</button>
      </div>
      <div className="grid md:grid-cols-3 gap-2 items-center">
        <input type="file" onChange={onFile} className="file:mr-4 file:rounded file:border-0 file:bg-brand-primary file:text-white file:px-3 file:py-2 file:hover:brightness-110" />
        {uploading && <span className="text-sm text-white/70">Subiendo...</span>}
      </div>
      {adjuntos.length>0 && (
        <div className="grid gap-2">
          <h4 className="font-semibold">Adjuntos cargados</h4>
          <div className="grid md:grid-cols-3 gap-2">
            {adjuntos.map((a:any, idx:number)=> (
              <a key={idx} href={a.url} target="_blank" rel="noreferrer" className="rounded border border-white/10 px-3 py-2 hover:bg-white/10">
                {a.nombre || a.url}
              </a>
            ))}
          </div>
        </div>
      )}
      <div className="flex gap-3">
        <button className="btn-primary" onClick={()=>navigate('/enr')}>Continuar a Inscripción</button>
      </div>
    </div>
  );
}



import React from 'react';
import { useSelector, useDispatch } from 'react-redux';
import { RootState } from '../store';
import { createEnrollment, genContrato, getEnrollment } from '../services/api';
import { useToast } from '../components/ToastProvider';

export default function Enrollment(){
  const { postulacionId }:any = useSelector((s:RootState)=> (s as any).application);
  const tenant:any = useSelector((s:RootState)=> (s as any).tenant);
  const catalog:any = useSelector((s:RootState)=> (s as any).catalog);
  const { enrollmentId, contratoUrl }:any = useSelector((s:RootState)=> (s as any).enrollment);
  const dispatch = useDispatch();

  const { show } = useToast();
  const [dniRecover,setDniRecover]=React.useState('');
  // Datos personales adicionales
  const [fechaNac,setFechaNac]=React.useState('');
  const [direccion,setDireccion]=React.useState('');
  const [localidad,setLocalidad]=React.useState('');
  const [provincia,setProvincia]=React.useState('');
  const [telefono,setTelefono]=React.useState('');
  // Datos académicos
  const [colegio,setColegio]=React.useState('');
  const [promedio,setPromedio]=React.useState('');
  const [anioEgreso,setAnioEgreso]=React.useState('');

  // Resolve program display name from catalog
  const programDisplayName = React.useMemo(() => {
    const match = (catalog.programs||[]).find((p:any)=> p.codigo===catalog.selectedProgramCode);
    return match?.nombre || catalog.selectedProgramCode;
  }, [catalog.programs, catalog.selectedProgramCode]);

  const recover = async()=>{
    try{
      // para recuperar necesitamos el código de institución y programa seleccionados
      // si no hay programa, pedimos que lo elija primero
      if(!catalog.selectedProgramCode){ show('Elegí una carrera primero', 'error'); return; }
      const { getCurrentApplication } = await import('../services/api');
      const { data } = await getCurrentApplication({ documento: dniRecover, institucionId: tenant.institucionCode, programId: catalog.selectedProgramCode });
      if(data?.applicationId){
        dispatch({ type:'application/setPostulacion', payload:{ postulacionId: data.applicationId, estado: data.status||'postulando' }});
        show('Admisión recuperada por DNI', 'success');
      } else {
        show('No se encontró una admisión con ese DNI', 'error');
      }
    }catch{ show('No se pudo recuperar', 'error'); }
  };
  const create = async()=>{
    if(!postulacionId){
      show('Primero completá tu admisión. Genial: andá a “Postulación”, cargá tus datos y enviá.', 'error');
      return;
    }
    if(!catalog.selectedProgramCode){
      show('Elegí una carrera en el paso inicial antes de inscribirte.', 'error');
      return;
    }
    // Términos eliminados según requerimiento
    const { data } = await createEnrollment({
      postulanteId: postulacionId,
      institucionId: tenant.institucionCode,
      programId: catalog.selectedProgramCode,
      datosContrato: { plan:'2025', modalidad:'anual' },
      datosAlumno: { fechaNacimiento: fechaNac, direccion, localidad, provincia, telefono },
      datosAcademicos: { colegioOrigen: colegio, promedio, anioEgreso }
    });
    dispatch({ type:'enrollment/setEnrollment', payload:{ enrollmentId: data.enrollmentId, status: data.status }});
    show('Inscripción confirmada', 'success');
  };

  const contrato = async()=>{
    if(!enrollmentId) return;
    await genContrato(enrollmentId);
    const { data } = await getEnrollment(enrollmentId);
    if(data.contratoUrl){
      dispatch({ type:'enrollment/setContrato', payload: data.contratoUrl });
      show('Contrato generado', 'success');
    }
  };

  return (
    <div className="card p-6 grid gap-4">
      <h3 className="text-xl font-semibold">Inscripción</h3>
      <p className="text-white/70 text-sm">Paso 4 de 4. Confirmá tu inscripción y generá el contrato. ¡Casi terminamos!</p>
      <div className="rounded border border-white/10 p-3 text-sm text-white/70">
        <div>Vas a estudiar en: <span className="text-white font-medium">{tenant.institucionCode}</span> — <span className="text-white font-medium">{programDisplayName}</span></div>
      </div>
      {!postulacionId && (
        <div className="grid md:grid-cols-3 gap-2 items-end">
          <div className="col-span-2 grid gap-1">
            <label className="text-sm text-white/70">¿Perdiste el progreso? Recuperar admisión por DNI</label>
            <input className="input" value={dniRecover} onChange={e=>setDniRecover(e.target.value)} placeholder='DNI para recuperar admisión'/>
          </div>
          <button className="btn-primary" onClick={recover}>Recuperar</button>
        </div>
      )}
      {/* Domicilio de contrato removido según requerimiento */}
      {/* Removed terms and billing checkboxes as requested */}
      <div className="border-t border-white/10"/>
      <h4 className="font-semibold">Datos personales</h4>
      <div className="grid md:grid-cols-3 gap-2">
        <input className="input" type="date" value={fechaNac} onChange={e=>setFechaNac(e.target.value)} placeholder='Fecha de nacimiento' autoComplete="off"/>
        <input className="input" value={direccion} onChange={e=>setDireccion(e.target.value)} placeholder='Dirección (calle y número)' autoComplete="off"/>
        <input className="input" value={telefono} onChange={e=>setTelefono(e.target.value)} placeholder='Teléfono de contacto' autoComplete="off"/>
      </div>
      <div className="grid md:grid-cols-2 gap-2">
        <input className="input" value={localidad} onChange={e=>setLocalidad(e.target.value)} placeholder='Localidad' autoComplete="off"/>
        <input className="input" value={provincia} onChange={e=>setProvincia(e.target.value)} placeholder='Provincia' autoComplete="off"/>
      </div>
      <div className="border-t border-white/10"/>
      <h4 className="font-semibold">Datos académicos</h4>
      <div className="grid md:grid-cols-3 gap-2">
        <input className="input" value={colegio} onChange={e=>setColegio(e.target.value)} placeholder='Colegio de origen' autoComplete="off"/>
        <input className="input" value={promedio} onChange={e=>setPromedio(e.target.value)} placeholder='Promedio' autoComplete="off"/>
        <input className="input" value={anioEgreso} onChange={e=>setAnioEgreso(e.target.value)} placeholder='Año de egreso' autoComplete="off"/>
      </div>
      <div className="flex gap-3">
        <button className="btn-primary" onClick={create}>Confirmar inscripción</button>
        <button className="btn-primary" onClick={contrato}>Generar contrato</button>
      </div>
      {contratoUrl && (
        <div>
          <a className="btn-primary inline-block" href={contratoUrl} target="_blank" rel="noreferrer">Ver/Descargar contrato</a>
        </div>
      )}
      {enrollmentId && (
        <div className="rounded border border-white/10 p-4 bg-white/5">
          <div className="text-lg font-semibold text-white">¡Inscripción exitosa!</div>
          <div className="text-white/80">Te anotaste en <span className="font-medium">{catalog.selectedProgramCode}</span> — <span className="font-medium">{tenant.institucionCode}</span>.</div>
          <div className="text-white/60 text-sm">Número de inscripción: {enrollmentId}</div>
        </div>
      )}
    </div>
  );
}



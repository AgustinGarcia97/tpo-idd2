import { useSelector } from 'react-redux';
import { RootState } from '../store';

export default function Stepper(){
  const app:any = useSelector((s:RootState)=> (s as any).application);
  const enr:any = useSelector((s:RootState)=> (s as any).enrollment);
  const steps = [
    { key:'inicio', label:'Inicio', done: !!app.applicationId },
    { key:'postulacion', label:'Postulación', done: !!app.postulacionId },
    { key:'documentos', label:'Documentos', done: !!(app.postulacionId) },
    { key:'inscripcion', label:'Inscripción', done: !!enr.enrollmentId }
  ];
  return (
    <div className="flex items-center gap-4 mb-6">
      {steps.map((s,idx)=> (
        <div key={s.key} className="flex items-center gap-2">
          <div className={`h-7 w-7 rounded-full flex items-center justify-center text-xs font-bold border ${s.done ? 'bg-brand-primary text-white' : 'bg-white/5 text-white/60 border-white/10'}`}>{idx+1}</div>
          <span className={`text-sm ${s.done ? 'text-white' : 'text-white/60'}`}>{s.label}</span>
          {idx<steps.length-1 && <div className="w-10 h-px bg-white/10 mx-2"/>}
        </div>
      ))}
    </div>
  );
}



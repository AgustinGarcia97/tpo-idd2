import { useSelector } from 'react-redux';
import { RootState } from '../store';

export default function Header(){
  const tenant:any = useSelector((s:RootState)=> (s as any).tenant);
  return (
    <header className="sticky top-0 z-10 border-b border-white/10 bg-surface/80 backdrop-blur">
      <div className="mx-auto max-w-5xl px-4 h-16 flex items-center justify-between">
        <div className="flex items-center gap-3">
          {tenant?.config?.logoUrl ? (
            <img src={tenant.config.logoUrl} alt="logo" className="h-8 w-auto"/>
          ) : (
            <div className="h-8 w-8 rounded bg-brand-primary"/>
          )}
          <span className="font-semibold">{tenant?.config?.textos?.bienvenida || 'EduScale'}</span>
          <span className="ml-2 text-white/70 hidden sm:inline">|</span>
          <span className="ml-2 text-sm tracking-wide text-white/90">EduScale</span>
        </div>
        <a href="/admin" className="btn-primary">Admin</a>
      </div>
    </header>
  );
}



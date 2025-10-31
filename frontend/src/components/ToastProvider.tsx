import React, { createContext, useContext, useState, useCallback } from 'react';

type Toast = { id: number; type?: 'success'|'error'|'info'; message: string };
type ToastCtx = { show: (msg: string, type?: Toast['type']) => void };

const Ctx = createContext<ToastCtx>({ show: () => {} });

export function ToastProvider({ children }:{ children: React.ReactNode }){
  const [toasts, setToasts] = useState<Toast[]>([]);
  const show = useCallback((message: string, type: Toast['type'] = 'info') => {
    const id = Date.now() + Math.random();
    setToasts(t => [...t, { id, type, message }]);
    setTimeout(()=> setToasts(t => t.filter(x => x.id !== id)), 3000);
  },[]);
  return (
    <Ctx.Provider value={{ show }}>
      {children}
      <div className="fixed bottom-4 right-4 space-y-2 z-50">
        {toasts.map(t => (
          <div key={t.id} className={`px-4 py-2 rounded-lg shadow-card text-sm ${
            t.type==='success' ? 'bg-emerald-500 text-white' : t.type==='error' ? 'bg-rose-500 text-white' : 'bg-white/10 text-white'
          }`}>{t.message}</div>
        ))}
      </div>
    </Ctx.Provider>
  );
}

export const useToast = () => useContext(Ctx);



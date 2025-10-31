import React, { useEffect, useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { RootState } from '../store';
import { getInstitutions, getProgramsByCode, getApplicationsByInstitution, graphProgramsByDoc, graphInstitutionsByDoc, graphApplicantsByInst, listApplicants, listEnrollments, graphEnrolledByDoc, graphEnrolledByInst, graphAllRelations, graphProgramsByInstNameOrCode, graphApplicantsByProgram, graphEnrolledByProgram, getDistinctPrograms, attachProgramToInstitution, syncProgramsGraph, syncApplicantsGraph } from '../services/api';
import { api } from '../config/api';
import { useToast } from '../components/ToastProvider';
import GraphView from '../components/GraphView';

export default function Admin(){
  const dispatch = useDispatch();
  const { show } = useToast();
  const tenant:any = useSelector((s:RootState)=> (s as any).tenant);
  const catalog:any = useSelector((s:RootState)=> (s as any).catalog);
  const [institutions, setInstitutions] = useState<any[]>([]);
  const [instForm, setInstForm] = useState({ nombre:'', codigo:'', logoUrl:'', primary:'#0ea5e9', bienvenida:'Bienvenido' });
  const [progForm, setProgForm] = useState({ codigo:'', nombre:'' });
  const [estadoFilter, setEstadoFilter] = useState('');
  const [apps, setApps] = useState<any[]>([]);
  const [docProgQuery, setDocProgQuery] = useState('');
  const [docInstQuery, setDocInstQuery] = useState('');
  const [docEnrQuery, setDocEnrQuery] = useState('');
  const [instNameQuery, setInstNameQuery] = useState('');
  const [relProg, setRelProg] = useState<string[]>([]);
  const [relInst, setRelInst] = useState<string[]>([]);
  const [relPst, setRelPst] = useState<string[]>([]);
  const [enrProg, setEnrProg] = useState<string[]>([]);
  const [enrInst, setEnrInst] = useState<string[]>([]);
  const [instForPrograms,setInstForPrograms]=useState('');
  const [programCodeQuery,setProgramCodeQuery]=useState('');
  const [allApps, setAllApps] = useState<any[]>([]);
  const [allEnr, setAllEnr] = useState<any[]>([]);
  const [dpMatch, setDpMatch] = useState<boolean|null>(null);
  const [diMatch, setDiMatch] = useState<boolean|null>(null);
  const [piPosts, setPiPosts] = useState<string[]>([]);
  const [piEnrs, setPiEnrs] = useState<string[]>([]);
  const [catalogDistinct, setCatalogDistinct] = useState<any[]>([]);
  const [attachCode, setAttachCode] = useState('');
  const colorPalette = [
    { name: 'Sky', value: '#0ea5e9' },
    { name: 'Blue', value: '#3b82f6' },
    { name: 'Indigo', value: '#6366f1' },
    { name: 'Violet', value: '#8b5cf6' },
    { name: 'Emerald', value: '#10b981' },
    { name: 'Teal', value: '#14b8a6' },
    { name: 'Amber', value: '#f59e0b' },
    { name: 'Rose', value: '#f43f5e' },
    { name: 'Slate', value: '#64748b' }
  ];
  const [allPP, setAllPP] = useState<any[]>([]); // postulante -> programa
  const [allPI, setAllPI] = useState<any[]>([]); // postulante -> institucion
  const [allPrI, setAllPrI] = useState<any[]>([]); // programa -> institucion
  const [allIP, setAllIP] = useState<any[]>([]); // inscripto -> programa
  const [allII, setAllII] = useState<any[]>([]); // inscripto -> institucion
  const [showPrI, setShowPrI] = useState(true);
  const [showIP, setShowIP] = useState(false);

  const load = async(code?: string)=>{
    const { data } = await getInstitutions();
    setInstitutions(data || []);
    const target = code || tenant.institucionCode;
    if(target){
      const progs = await getProgramsByCode(target);
      dispatch({ type:'catalog/setPrograms', payload: progs.data || [] });
    } else {
      dispatch({ type:'catalog/setPrograms', payload: [] });
    }
  };
  useEffect(()=>{ load(tenant.institucionCode); /* eslint-disable-next-line */ },[]);

  useEffect(()=>{
    const loadRelations = async()=>{
      try{
        const { data } = await graphAllRelations();
        setAllPP(data?.postulantePrograma||[]);
        setAllPI(data?.postulanteInstitucion||[]);
        setAllPrI(data?.programaInstitucion||[]);
        setAllIP(data?.inscriptoPrograma||[]);
        setAllII(data?.inscriptoInstitucion||[]);
        if((data?.inscriptoPrograma||[]).length>0) setShowIP(true);
      }catch{/* ignore */}
    };
    (async()=>{ try{ await syncProgramsGraph(); }catch{}; await loadRelations(); })();
  },[]);

  // Auto-actualización cada 5s para ir agregando relaciones a medida que aparecen
  useEffect(()=>{
    const tick = async()=>{
      try{
        const { data } = await graphAllRelations();
        setAllPP(data?.postulantePrograma||[]);
        setAllPI(data?.postulanteInstitucion||[]);
        setAllPrI(data?.programaInstitucion||[]);
        setAllIP(data?.inscriptoPrograma||[]);
        setAllII(data?.inscriptoInstitucion||[]);
        if((data?.inscriptoPrograma||[]).length>0) setShowIP(true);
      }catch{}
    };
    const id = setInterval(tick, 5000);
    return ()=> clearInterval(id);
  },[]);

  useEffect(()=>{
    const loadCatalog = async()=>{
      try{ const { data } = await getDistinctPrograms(); setCatalogDistinct(data||[]); }catch{}
    };
    loadCatalog();
  },[]);

  const switchTenant = async(codigo:string, id:string)=>{
    dispatch({ type:'tenant/setInstitucionCode', payload: codigo });
    dispatch({ type:'tenant/setInstitutionMongoId', payload: id });
    try{
      const { data: cfg } = await api.get(`/institucion/${id}/config`);
      dispatch({ type:'tenant/setConfig', payload: cfg });
      if(cfg?.colores?.primary){ document.documentElement.style.setProperty('--brand-primary', cfg.colores.primary); }
      if(cfg?.textos?.color){ document.documentElement.style.setProperty('--brand-foreground', cfg.textos.color); }
    }catch{}
    await load(codigo);
    show(`Institución activa: ${codigo}`, 'success');
  };

  const createInstitution = async()=>{
    try{
      const body = {
        nombre: instForm.nombre,
        codigo: instForm.codigo,
        config: { logoUrl: instForm.logoUrl, colores: { primary: instForm.primary }, textos: { bienvenida: instForm.bienvenida } }
      };
      await api.post('/institucion', body);
      setInstForm({ nombre:'', codigo:'', logoUrl:'', primary:'#0ea5e9', bienvenida:'Bienvenido' });
      await load();
      show('Institución creada', 'success');
    }catch{ show('No se pudo crear', 'error'); }
  };

  const createProgram = async()=>{
    try{
      await api.post('/programas', { institucionId: tenant.institucionCode, codigo: progForm.codigo, nombre: progForm.nombre });
      setProgForm({ codigo:'', nombre:'' });
      await load();
      // refrescar catálogo global
      try{ const { data } = await getDistinctPrograms(); setCatalogDistinct(data||[]); }catch{}
      show('Programa creado', 'success');
    }catch{ show('No se pudo crear el programa', 'error'); }
  };

  const listApplications = async()=>{
    if(!tenant.institutionMongoId){ show('Seleccioná una institución', 'error'); return; }
    const { data } = await getApplicationsByInstitution(tenant.institutionMongoId, estadoFilter || undefined);
    setApps((data?.postulaciones)||[]);
  };

  const findInstCodeByName = (name: string)=> {
    const m = (institutions||[]).find((x:any)=> (x.nombre||'').toLowerCase()===name.toLowerCase());
    return m?.codigo || name; // fallback al valor ingresado
  };

  const runProgByDoc = async()=>{
    try{
      const p = await graphProgramsByDoc(docProgQuery);
      setRelProg(p.data?.programas||[]);
      show('Programas por DNI actualizados','success');
    }catch{ show('No se pudo consultar programas por DNI','error'); }
  };
  const runInstByDoc = async()=>{
    try{
      const i = await graphInstitutionsByDoc(docInstQuery);
      setRelInst(i.data?.instituciones||[]);
      show('Instituciones por DNI actualizadas','success');
    }catch{ show('No se pudo consultar instituciones por DNI','error'); }
  };
  const runApplicantsByInstitution = async()=>{
    try{
      const code = findInstCodeByName(instNameQuery);
      const a = await graphApplicantsByInst(code);
      setRelPst(a.data?.postulantes||[]);
      show('Postulantes por institución actualizados','success');
    }catch{ show('No se pudo consultar postulantes por institución','error'); }
  };
  const runEnrolledByDoc = async()=>{
    try{
      const ep = await graphEnrolledByDoc(docEnrQuery);
      setEnrProg(ep.data?.programas||[]);
      setEnrInst(ep.data?.instituciones||[]);
      show('Inscripciones por DNI actualizadas','success');
    }catch{ show('No se pudo consultar inscripciones por DNI','error'); }
  };
  const runProgramsByInstitution = async()=>{
    try{
      const code = findInstCodeByName(instForPrograms);
      const r = await graphProgramsByInstNameOrCode(code);
      setRelProg(r.data?.programas||[]);
      show('Programas por institución actualizados','success');
    }catch{ show('No se pudo consultar programas por institución','error'); }
  };
  const runApplicantsByProgram = async()=>{
    try{
      const r = await graphApplicantsByProgram(programCodeQuery);
      setRelPst(r.data?.postulantes||[]);
      show('Postulantes por programa actualizados','success');
    }catch{ show('No se pudo consultar postulantes por programa','error'); }
  };
  const runEnrolledByProgram = async()=>{
    try{
      const r = await graphEnrolledByProgram(programCodeQuery);
      setPiEnrs(r.data?.postulantes||[]);
      show('Inscriptos por programa actualizados','success');
    }catch{ show('No se pudo consultar inscriptos por programa','error'); }
  };

  const runDniVsProgram = async()=>{
    try{
      const p = await graphProgramsByDoc(docProgQuery);
      const list = p.data?.programas || [];
      setDpMatch(list.includes(programCodeQuery));
    }catch{ setDpMatch(false); }
  };

  const runDniVsInstitution = async()=>{
    try{
      const i = await graphInstitutionsByDoc(docInstQuery);
      const list = i.data?.instituciones || [];
      const code = findInstCodeByName(instNameQuery);
      setDiMatch(list.includes(code));
    }catch{ setDiMatch(false); }
  };

  const runProgramVsInstitution = async()=>{
    try{
      const code = findInstCodeByName(instForPrograms);
      const posts = await graphApplicantsByProgram(programCodeQuery);
      setPiPosts(posts.data?.postulantes || []);
      const enrs = await graphEnrolledByProgram(programCodeQuery);
      setPiEnrs(enrs.data?.postulantes || []);
      const progs = await graphProgramsByInstNameOrCode(code);
      setRelProg(progs.data?.programas || []);
      show('Consulta programa ↔ institución actualizada','success');
    }catch{ show('No se pudo consultar programa ↔ institución','error'); }
  };

  return (
    <div className="grid gap-8">
      <section className="card p-6 grid gap-3">
        <h3 className="text-xl font-semibold">Instituciones</h3>
        <div className="overflow-auto">
          <table className="min-w-full text-sm">
            <thead className="text-white/60">
              <tr><th className="text-left p-2">Nombre</th><th className="text-left p-2">Código</th><th className="text-left p-2">Acciones</th></tr>
            </thead>
            <tbody>
            {institutions.map((i:any)=> (
              <tr key={i.id||i._id} className="border-t border-white/5">
                <td className="p-2">{i.nombre}</td>
                <td className="p-2">{i.codigo}</td>
                <td className="p-2">
                  <button className="btn-primary" onClick={()=> switchTenant(i.codigo, i.id||i._id)}>Usar</button>
                </td>
              </tr>
            ))}
            </tbody>
          </table>
        </div>

        <div className="grid gap-2 md:grid-cols-5 mt-4">
          <input className="input" placeholder="Nombre" value={instForm.nombre} onChange={e=>setInstForm(f=>({...f,nombre:e.target.value}))}/>
          <input className="input" placeholder="Código" value={instForm.codigo} onChange={e=>setInstForm(f=>({...f,codigo:e.target.value}))}/>
          <input className="input" placeholder="Logo URL" value={instForm.logoUrl} onChange={e=>setInstForm(f=>({...f,logoUrl:e.target.value}))}/>
          <div className="flex gap-2 items-center">
            <select className="input flex-1" value={instForm.primary} onChange={e=>setInstForm(f=>({...f,primary:e.target.value}))}>
              {colorPalette.map(c=> (
                <option key={c.value} value={c.value}>{c.name} ({c.value})</option>
              ))}
            </select>
            <span className="rounded w-8 h-8 border border-white/10" style={{ backgroundColor: instForm.primary }}></span>
          </div>
          <input className="input" placeholder="Bienvenida" value={instForm.bienvenida} onChange={e=>setInstForm(f=>({...f,bienvenida:e.target.value}))}/>
        </div>
        <div><button className="btn-primary" onClick={createInstitution}>Crear institución</button></div>
      </section>

      <section className="card p-6 grid gap-3">
        <h3 className="text-xl font-semibold">Programas de {tenant.institucionCode}</h3>
        <div className="grid gap-2 md:grid-cols-3">
          {(catalog.programs||[]).map((p:any)=> (
            <div key={p.id||p._id} className="rounded-lg border border-white/10 p-3">{p.codigo} — {p.nombre}</div>
          ))}
        </div>
        <div className="grid gap-2 md:grid-cols-3 mt-4">
          <input className="input" placeholder="Código (p.ej. ING-SIS)" value={progForm.codigo} onChange={e=>setProgForm(f=>({...f,codigo:e.target.value}))}/>
          <input className="input" placeholder="Nombre" value={progForm.nombre} onChange={e=>setProgForm(f=>({...f,nombre:e.target.value}))}/>
          <button className="btn-primary" onClick={createProgram}>Crear programa</button>
        </div>
        <div className="grid gap-2 md:grid-cols-3 mt-2">
          <select className="input" value={attachCode} onChange={e=>setAttachCode(e.target.value)}>
            <option value="">Elegir desde catálogo existente…</option>
            {catalogDistinct.map((c:any)=> (
              <option key={c.codigo} value={c.codigo}>{c.codigo} — {c.nombre}</option>
            ))}
          </select>
          <button className="btn-secondary" onClick={async()=>{
            if(!attachCode){ show('Elegí un programa', 'error'); return; }
            try{
              await attachProgramToInstitution(tenant.institucionCode, attachCode);
              setAttachCode('');
              await load();
              try{ const { data } = await getDistinctPrograms(); setCatalogDistinct(data||[]); }catch{}
              show('Programa adjuntado a la institución','success');
            }catch(e:any){ show('No se pudo adjuntar (ya existe?)','error'); }
          }}>Adjuntar a institución</button>
        </div>
      </section>

      <section className="card p-6 grid gap-3">
        <h3 className="text-xl font-semibold">Postulaciones por institución</h3>
        <div className="flex gap-2 items-center">
          <select className="input" value={estadoFilter} onChange={e=>setEstadoFilter(e.target.value)}>
            <option value="">(todos)</option>
            <option value="postulando">postulando</option>
            <option value="completa">completa</option>
          </select>
          <button className="btn-primary" onClick={listApplications}>Listar</button>
        </div>
        <div className="grid gap-2">
          {apps.map((a:any)=> {
            const progName = (catalog.programs||[]).find((p:any)=> p.codigo===a.programId)?.nombre || a.programId || '';
            const fullName = [a.nombre, a.apellido].filter(Boolean).join(' ');
            return (
              <div key={a.id} className="rounded-lg border border-white/10 p-3 flex items-center justify-between">
                <div className="text-sm">
                  <div className="text-white">{fullName || '(sin nombre)'} — DNI {a.documento || '(s/dni)'} — {progName}</div>
                  <div className="text-white/60">ID: {a.id}</div>
                </div>
                <span className="text-white/70">{a.status}</span>
              </div>
            );
          })}
        </div>
      </section>

      <section className="card p-6 grid gap-3">
        <h3 className="text-xl font-semibold">Relaciones (Neo4j)</h3>
        {/* Vista general automática (gráfico tipo Neo4j) */}
        <div className="grid gap-4">
          <div className="flex gap-4 items-center text-sm">
            <label className="flex items-center gap-2"><input type="checkbox" checked={showPrI} onChange={e=>setShowPrI(e.target.checked)} /> Programa → Institución</label>
            <label className="flex items-center gap-2"><input type="checkbox" checked={showIP} onChange={e=>setShowIP(e.target.checked)} /> Inscripto (Postulante → Programa)</label>
            <button className="btn-secondary" onClick={async()=>{ try{ await syncProgramsGraph(); const { data } = await graphAllRelations(); setAllPrI(data?.programaInstitucion||[]); }catch{} }}>Sincronizar grafo (programas)</button>
            <button className="btn-secondary" onClick={async()=>{ try{ await syncApplicantsGraph(); const { data } = await graphAllRelations(); setAllPP(data?.postulantePrograma||[]); setAllIP(data?.inscriptoPrograma||[]); }catch{} }}>Sincronizar nombres (postulantes)</button>
            <button className="btn-secondary" onClick={async()=>{
              try{ const { data } = await graphAllRelations();
                setAllPP(data?.postulantePrograma||[]); setAllPI(data?.postulanteInstitucion||[]);
                setAllPrI(data?.programaInstitucion||[]); setAllIP(data?.inscriptoPrograma||[]); setAllII(data?.inscriptoInstitucion||[]);
              }catch{}
            }}>Refrescar relaciones</button>
          </div>
          <GraphView
            postulantePrograma={allPP}
            programaInstitucion={allPrI}
            postulanteInstitucion={allPI}
            inscriptoPrograma={allIP}
            inscriptoInstitucion={allII}
            height={520}
            showProgramaInstitucion={showPrI}
            showInscriptoPrograma={showIP}
          />
        </div>

       
       
      </section>

      <section className="card p-6 grid gap-3">
        <h3 className="text-xl font-semibold">Listados globales</h3>
        <div className="flex gap-2">
          <button className="btn-primary" onClick={async()=>{
            const { data } = await listApplicants({});
            setAllApps(data||[]);
            show(`Postulantes cargados: ${data?.length||0}`,'success');
          }}>Listar postulantes</button>
          <button className="btn-primary" onClick={async()=>{
            const { data } = await listEnrollments({});
            setAllEnr(data||[]);
            show(`Inscripciones cargadas: ${data?.length||0}`,'success');
          }}>Listar inscripciones</button>
        </div>
        {(allApps.length>0) && (
          <div>
            <div className="text-white/70 mb-1">Postulantes</div>
            <div className="grid gap-1 max-h-64 overflow-auto">
              {allApps.map((a:any)=> (
                <div key={a.id} className="rounded border border-white/10 px-3 py-2 text-sm">
                  {(a.applicant?.nombre||'')} {(a.applicant?.apellido||'')} — DNI {(a.applicant?.documento||'')} — {(catalog.programs||[]).find((p:any)=> p.codigo===a.programId)?.nombre || a.programId} — {a.institucionId}
                </div>
              ))}
            </div>
          </div>
        )}
        {(allEnr.length>0) && (
          <div>
            <div className="text-white/70 mb-1">Inscripciones</div>
            <div className="grid gap-1 max-h-64 overflow-auto">
              {allEnr.map((e:any)=> {
                const progName = (catalog.programs||[]).find((p:any)=> p.codigo===e.programId)?.nombre || e.programId;
                const fullName = [e.nombre, e.apellido].filter(Boolean).join(' ');
                return (
                  <div key={e.id} className="rounded border border-white/10 px-3 py-2 text-sm">
                    {fullName || '(sin nombre)'} — DNI {e.documento || '(s/dni)'} — {progName} — {e.institucionId} — Estado: {e.status}
                  </div>
                );
              })}
            </div>
          </div>
        )}
      </section>
    </div>
  );
}



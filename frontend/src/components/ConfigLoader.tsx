import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { RootState } from '../store';
import { getInstitutions, getInstitutionConfig, getProgramsByCode } from '../services/api';

export default function ConfigLoader(){
  const dispatch = useDispatch();
  const { institucionCode, institutionMongoId } : any = useSelector((s:RootState)=> (s as any).tenant);

  useEffect(()=>{
    const run = async()=>{
      try{
        let instId = institutionMongoId;
        if(!instId){
          const { data } = await getInstitutions();
          const match = (data || []).find((i:any)=> i.codigo === institucionCode);
          if(match){
            instId = match.id || match._id; // por si viene _id
            dispatch({ type:'tenant/setInstitutionMongoId', payload: instId });
          }
        }
        if(instId){
          const { data: cfg } = await getInstitutionConfig(instId);
          dispatch({ type:'tenant/setConfig', payload: cfg });
          if(cfg?.colores?.primary){
            document.documentElement.style.setProperty('--brand-primary', cfg.colores.primary);
          }
          if(cfg?.textos?.color){
            document.documentElement.style.setProperty('--brand-foreground', cfg.textos.color);
          }
          const progs = await getProgramsByCode(institucionCode);
          dispatch({ type:'catalog/setPrograms', payload: progs.data || [] });
        }
      }catch{}
    };
    run();
  // eslint-disable-next-line react-hooks/exhaustive-deps
  },[institucionCode]);

  return null;
}



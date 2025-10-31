import React, { useMemo } from 'react';

type PP = { documento: string; programa: string; nombre?: string };
type PI = { documento: string; institucion: string; nombre?: string };
type PrI = { programa: string; institucion: string };

type Props = {
  postulantePrograma: PP[];
  programaInstitucion: PrI[];
  postulanteInstitucion?: PI[];
  inscriptoPrograma?: PP[];
  inscriptoInstitucion?: PI[];
  height?: number;
  showPostulantePrograma?: boolean;
  showProgramaInstitucion?: boolean;
  showPostulanteInstitucion?: boolean;
  showInscriptoPrograma?: boolean;
  showInscriptoInstitucion?: boolean;
};

// Simple 3-column graph (Postulante → Programa → Institución) rendered with SVG
// Colors inspired by Tailwind palette
const EDGE_POSTULA = '#38bdf8';   // sky-400
const EDGE_PERTENECE = '#34d399'; // emerald-400
const EDGE_INSCRIPTO = '#fbbf24'; // amber-400
const NODE_BG = '#111827';        // gray-900
const NODE_STROKE = '#374151';    // gray-700
const TEXT = '#e5e7eb';           // gray-200

export default function GraphView({
  postulantePrograma,
  programaInstitucion,
  postulanteInstitucion = [],
  inscriptoPrograma = [],
  inscriptoInstitucion = [],
  height = 480,
  showPostulantePrograma = false,
  showProgramaInstitucion = true,
  showPostulanteInstitucion = false,
  showInscriptoPrograma = false,
  showInscriptoInstitucion = false
}: Props){
  const padding = 48;
  const columnGap = 320;

  const { applicants, programs, institutions, nameByDoc } = useMemo(()=>{
    const applicantsSet = new Set<string>();
    const programsSet = new Set<string>();
    const instSet = new Set<string>();
    const names = new Map<string, string>();
    postulantePrograma.forEach(r=>{ applicantsSet.add(r.documento); programsSet.add(r.programa); });
    programaInstitucion.forEach(r=>{ programsSet.add(r.programa); instSet.add(r.institucion); });
    postulanteInstitucion.forEach(r=>{ applicantsSet.add(r.documento); instSet.add(r.institucion); if(r.nombre) names.set(r.documento, r.nombre); });
    inscriptoPrograma.forEach(r=>{ applicantsSet.add(r.documento); programsSet.add(r.programa); if(r.nombre) names.set(r.documento, r.nombre); });
    inscriptoInstitucion.forEach(r=>{ applicantsSet.add(r.documento); instSet.add(r.institucion); if(r.nombre) names.set(r.documento, r.nombre); });
    postulantePrograma.forEach(r=>{ if(r.nombre) names.set(r.documento, r.nombre); });
    return {
      applicants: Array.from(applicantsSet),
      programs: Array.from(programsSet),
      institutions: Array.from(instSet),
      nameByDoc: names
    };
  }, [postulantePrograma, programaInstitucion, postulanteInstitucion, inscriptoPrograma, inscriptoInstitucion]);

  const colX = useMemo(()=>{
    return [padding, padding + columnGap, padding + columnGap * 2];
  }, []);

  const colYMaps = useMemo(()=>{
    const layoutColumn = (items: string[])=>{
      const count = items.length;
      if(count<=0) return new Map<string, number>();
      const innerH = height - padding * 2;
      const step = innerH / (count + 1);
      const m = new Map<string, number>();
      items.forEach((id, idx)=> m.set(id, padding + step * (idx + 1)));
      return m;
    };
    const appY = layoutColumn(applicants);
    const progY = layoutColumn(programs);
    const instY = layoutColumn(institutions);
    return { appY, progY, instY };
  }, [applicants, programs, institutions, height]);

  const width = padding + columnGap * 2 + padding;

  const Node = ({ x, y, label, sub }: { x: number; y: number; label: string; sub?: string })=> (
    <g>
      <circle cx={x} cy={y} r={18} fill={NODE_BG} stroke={NODE_STROKE} strokeWidth={1.5} />
      <text x={x} y={y-26} textAnchor="middle" fontSize={10} fill={TEXT} style={{ pointerEvents:'none' }}>{label}</text>
      {sub && (<text x={x} y={y+5} textAnchor="middle" fontSize={10} fill="#9CA3AF" style={{ pointerEvents:'none' }}>{sub}</text>)}
    </g>
  );

  const Arrow = ({ from, to, color, label }: { from: [number, number]; to: [number, number]; color: string; label?: string })=> {
    const markerId = `arrow-${color.replace('#','')}`;
    return (
      <g>
        <defs>
          <marker id={markerId} markerWidth="8" markerHeight="8" refX="8" refY="3.5" orient="auto">
            <polygon points="0 0, 8 3.5, 0 7" fill={color} />
          </marker>
        </defs>
        <line x1={from[0]} y1={from[1]} x2={to[0]} y2={to[1]} stroke={color} strokeWidth={2}
              markerEnd={`url(#${markerId})`} style={{ cursor: label ? 'help' : 'default' }}>
          {label ? <title>{label}</title> : null}
        </line>
      </g>
    );
  };

  return (
    <div className="w-full overflow-auto">
      <svg width={width} height={height} viewBox={`0 0 ${width} ${height}`}>
        {/* Column titles */}
        <text x={colX[0]} y={20} textAnchor="start" fontSize={12} fill="#9CA3AF">Postulante</text>
        <text x={colX[1]} y={20} textAnchor="start" fontSize={12} fill="#9CA3AF">Programa</text>
        <text x={colX[2]} y={20} textAnchor="start" fontSize={12} fill="#9CA3AF">Institución</text>

        {/* Edges */}
        {showPostulantePrograma && postulantePrograma.map((r, i)=> (
          <Arrow key={`pp-${i}`} label="POSTULA_A" from={[colX[0]+18, colYMaps.appY.get(r.documento) || 0]} to={[colX[1]-18, colYMaps.progY.get(r.programa) || 0]} color={EDGE_POSTULA} />
        ))}
        {showProgramaInstitucion && programaInstitucion.map((r, i)=> (
          <Arrow key={`pri-${i}`} label="PERTENECE_A" from={[colX[1]+18, colYMaps.progY.get(r.programa) || 0]} to={[colX[2]-18, colYMaps.instY.get(r.institucion) || 0]} color={EDGE_PERTENECE} />
        ))}
        {showPostulanteInstitucion && postulanteInstitucion.map((r, i)=> (
          <Arrow key={`pi-${i}`} label="POSTULA_A" from={[colX[0]+18, colYMaps.appY.get(r.documento) || 0]} to={[colX[2]-18, colYMaps.instY.get(r.institucion) || 0]} color={EDGE_POSTULA} />
        ))}
        {showInscriptoPrograma && inscriptoPrograma.map((r, i)=> (
          <Arrow key={`ip-${i}`} label="INSCRIPTO_EN" from={[colX[0]+18, colYMaps.appY.get(r.documento) || 0]} to={[colX[1]-18, colYMaps.progY.get(r.programa) || 0]} color={EDGE_INSCRIPTO} />
        ))}
        {showInscriptoInstitucion && inscriptoInstitucion.map((r, i)=> (
          <Arrow key={`ii-${i}`} label="INSCRIPTO_EN" from={[colX[0]+18, colYMaps.appY.get(r.documento) || 0]} to={[colX[2]-18, colYMaps.instY.get(r.institucion) || 0]} color={EDGE_INSCRIPTO} />
        ))}

        {/* Nodes */}
        {applicants.map((d)=> (
          <Node key={`a-${d}`} x={colX[0]} y={colYMaps.appY.get(d) || 0} label={nameByDoc.get(d) || d} />
        ))}
        {programs.map((p)=> (
          <Node key={`p-${p}`} x={colX[1]} y={colYMaps.progY.get(p) || 0} label={p} />
        ))}
        {institutions.map((i)=> (
          <Node key={`i-${i}`} x={colX[2]} y={colYMaps.instY.get(i) || 0} label={i} />
        ))}
      </svg>
      <div className="flex gap-4 text-xs mt-2 text-white/70">
        <div className="flex items-center gap-1"><span style={{ width:12, height:2, background:EDGE_POSTULA, display:'inline-block' }} /> POSTULA_A</div>
        <div className="flex items-center gap-1"><span style={{ width:12, height:2, background:EDGE_PERTENECE, display:'inline-block' }} /> PERTENECE_A</div>
        <div className="flex items-center gap-1"><span style={{ width:12, height:2, background:EDGE_INSCRIPTO, display:'inline-block' }} /> INSCRIPTO_EN</div>
      </div>
    </div>
  );
}



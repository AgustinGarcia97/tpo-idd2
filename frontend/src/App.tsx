import { Routes, Route, Link } from 'react-router-dom';
import Start from './pages/Start';
import Application from './pages/Application';
import Documents from './pages/Documents';
import Enrollment from './pages/Enrollment';
import Layout from './components/Layout';
import ConfigLoader from './components/ConfigLoader';
import Stepper from './components/Stepper';
import { ToastProvider } from './components/ToastProvider';
import Admin from './pages/Admin';

export default function App(){
  return (
    <ToastProvider>
      <Layout>
        <ConfigLoader/>
        <Stepper/>
        <div className="mb-6 flex gap-4 text-sm text-white/80">
          <Link to="/" className="btn-primary">Inicio</Link>
          <Link to="/app" className="btn-primary">Postulación</Link>
          <Link to="/docs" className="btn-primary">Documentos</Link>
          <Link to="/enr" className="btn-primary">Inscripción</Link>
          <Link to="/admin" className="btn-primary">Admin</Link>
        </div>
        <div className="grid gap-6">
          <Routes>
            <Route path="/" element={<Start/>}/>
            <Route path="/app" element={<Application/>}/>
            <Route path="/docs" element={<Documents/>}/>
            <Route path="/enr" element={<Enrollment/>}/>
            <Route path="/admin" element={<Admin/>}/>
          </Routes>
        </div>
      </Layout>
    </ToastProvider>
  );
}



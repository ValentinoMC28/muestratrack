import { useEffect, useState } from 'react';
import { api, fijarUsuario } from './api.js';
import RegistrarMuestra from './pages/RegistrarMuestra.jsx';
import ConsultarMuestra from './pages/ConsultarMuestra.jsx';
import ActualizarEstado from './pages/ActualizarEstado.jsx';

const PESTANAS = [
  { id: 'registro', titulo: 'Registrar muestra', historia: 'US-01 · US-03' },
  { id: 'consulta', titulo: 'Consultar estado', historia: 'US-02' },
  { id: 'estado', titulo: 'Actualizar estado', historia: 'US-06' },
];

export default function App() {
  const [catalogos, setCatalogos] = useState(null);
  const [errorCarga, setErrorCarga] = useState('');
  const [idUsuario, setIdUsuario] = useState('');
  const [pestana, setPestana] = useState('registro');
  const [guiaInicial, setGuiaInicial] = useState('');

  useEffect(() => {
    api
      .catalogos()
      .then((datos) => {
        setCatalogos(datos);
        const recepcion = datos.usuarios.find((u) => u.rol === 'Encargado de recepción');
        const inicial = recepcion || datos.usuarios[0];
        if (inicial) {
          fijarUsuario(inicial.id);
          setIdUsuario(String(inicial.id));
        }
      })
      .catch((e) => setErrorCarga(e.message));
  }, []);

  function elegirUsuario(valor) {
    setIdUsuario(valor);
    fijarUsuario(valor ? Number(valor) : null);
  }

  function irAConsulta(guia) {
    setGuiaInicial(guia);
    setPestana('consulta');
  }

  const usuario = catalogos && catalogos.usuarios.find((u) => String(u.id) === idUsuario);

  return (
    <div className="app">
      <header className="barra">
        <div className="marca">
          <span className="marca-nombre">MuestraTrack</span>
          <span className="marca-sub">Trazabilidad de muestras · Tintotex</span>
        </div>
        <div className="usuario">
          <label htmlFor="usuario-activo">Usuario activo</label>
          <select
            id="usuario-activo"
            value={idUsuario}
            onChange={(e) => elegirUsuario(e.target.value)}
            disabled={!catalogos}
          >
            {catalogos &&
              catalogos.usuarios.map((u) => (
                <option key={u.id} value={u.id}>
                  {u.nombreCompleto} · {u.rol}
                  {u.area ? ' (' + u.area + ')' : ''}
                </option>
              ))}
          </select>
        </div>
      </header>

      <nav className="pestanas" aria-label="Secciones">
        {PESTANAS.map((p) => (
          <button
            key={p.id}
            type="button"
            className={'pestana' + (pestana === p.id ? ' activa' : '')}
            onClick={() => setPestana(p.id)}
            aria-current={pestana === p.id ? 'page' : undefined}
          >
            {p.titulo}
            <small>{p.historia}</small>
          </button>
        ))}
      </nav>

      <main className="contenido">
        {errorCarga && (
          <div className="aviso aviso-error" role="alert">
            {errorCarga}
          </div>
        )}
        {!catalogos && !errorCarga && <p className="cargando">Cargando…</p>}
        {catalogos && pestana === 'registro' && (
          <RegistrarMuestra catalogos={catalogos} onConsultar={irAConsulta} />
        )}
        {catalogos && pestana === 'consulta' && (
          <ConsultarMuestra key={'c' + guiaInicial} guiaInicial={guiaInicial} />
        )}
        {catalogos && pestana === 'estado' && <ActualizarEstado usuario={usuario} />}
      </main>

      <footer className="pie">
        Sprint 1 · Sesión simulada hasta el inicio de sesión del Sprint 2 (US-08)
      </footer>
    </div>
  );
}

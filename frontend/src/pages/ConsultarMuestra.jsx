import { useEffect, useState } from 'react';
import { api } from '../api.js';
import Aviso from '../components/Aviso.jsx';
import DetalleMuestra from '../components/DetalleMuestra.jsx';
import Resultados from '../components/Resultados.jsx';

/** US-02: busqueda por numero de guia o nombre de la empresa. */
export default function ConsultarMuestra({ guiaInicial }) {
  const [texto, setTexto] = useState(guiaInicial || '');
  const [filas, setFilas] = useState([]);
  const [detalle, setDetalle] = useState(null);
  const [error, setError] = useState('');
  const [cargando, setCargando] = useState(false);

  async function buscar(valor) {
    setError('');
    setDetalle(null);
    setFilas([]);
    setCargando(true);
    try {
      const resultado = await api.buscar(valor);
      setFilas(resultado);
      if (resultado.length === 1) {
        setDetalle(await api.detalle(resultado[0].id));
      }
    } catch (e) {
      setError(e.message);
    } finally {
      setCargando(false);
    }
  }

  useEffect(() => {
    if (guiaInicial) buscar(guiaInicial);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function verDetalle(id) {
    setError('');
    try {
      setDetalle(await api.detalle(id));
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div className="pagina">
      <h2>Consultar estado y ubicación</h2>
      <p className="ayuda">Busca por número de guía o por el nombre de la empresa solicitante.</p>

      <form
        className="busqueda"
        onSubmit={(e) => {
          e.preventDefault();
          buscar(texto);
        }}
      >
        <label htmlFor="consulta-texto" className="solo-lectores">
          Número de guía o empresa
        </label>
        <input
          id="consulta-texto"
          type="search"
          value={texto}
          placeholder="Ej.: T001-004521 o Textil San Gabriel"
          onChange={(e) => setTexto(e.target.value)}
        />
        <button type="submit" className="boton" disabled={cargando}>
          Buscar
        </button>
      </form>

      <Aviso tipo="error">{error}</Aviso>

      {filas.length > 0 && (
        <>
          <p className="conteo">
            {filas.length === 1 ? '1 muestra encontrada' : filas.length + ' muestras encontradas'}
          </p>
          <Resultados
            filas={filas}
            onElegir={verDetalle}
            textoBoton="Ver detalle"
            idElegido={detalle ? detalle.id : null}
          />
        </>
      )}

      {detalle && <DetalleMuestra muestra={detalle} />}
    </div>
  );
}

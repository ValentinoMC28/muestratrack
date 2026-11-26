import { useState } from 'react';
import { api } from '../api.js';
import Aviso from '../components/Aviso.jsx';
import DetalleMuestra from '../components/DetalleMuestra.jsx';
import Resultados from '../components/Resultados.jsx';

/** US-06: el tecnico del area actualiza el estado y el cambio queda en el historial. */
export default function ActualizarEstado({ usuario }) {
  const [texto, setTexto] = useState('');
  const [filas, setFilas] = useState([]);
  const [detalle, setDetalle] = useState(null);
  const [idEstado, setIdEstado] = useState('');
  const [error, setError] = useState('');
  const [exito, setExito] = useState('');
  const [cargando, setCargando] = useState(false);

  async function buscar(e) {
    e.preventDefault();
    setError('');
    setExito('');
    setDetalle(null);
    setFilas([]);
    setCargando(true);
    try {
      const resultado = await api.buscar(texto);
      setFilas(resultado);
      if (resultado.length === 1) {
        await elegir(resultado[0].id);
      }
    } catch (err) {
      setError(err.message);
    } finally {
      setCargando(false);
    }
  }

  async function elegir(id) {
    setError('');
    setExito('');
    setIdEstado('');
    try {
      setDetalle(await api.detalle(id));
    } catch (err) {
      setError(err.message);
    }
  }

  async function guardar(e) {
    e.preventDefault();
    setError('');
    setExito('');
    try {
      const actualizado = await api.cambiarEstado(detalle.id, idEstado ? Number(idEstado) : null);
      setDetalle(actualizado);
      setIdEstado('');
      setFilas((previas) =>
        previas.map((f) =>
          f.id === actualizado.id
            ? { ...f, estado: actualizado.estado, estadoEtiqueta: actualizado.estadoEtiqueta }
            : f
        )
      );
      setExito('Estado actualizado a “' + actualizado.estadoEtiqueta + '” y registrado en el historial.');
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div className="pagina">
      <h2>Actualizar estado de la muestra</h2>
      <p className="ayuda">
        Usuario activo:{' '}
        <strong>
          {usuario ? usuario.nombreCompleto + (usuario.area ? ' · ' + usuario.area : '') : '—'}
        </strong>
        . Solo el personal del área donde está la muestra puede cambiar su estado.
      </p>

      <form className="busqueda" onSubmit={buscar}>
        <label htmlFor="estado-texto" className="solo-lectores">
          Número de guía
        </label>
        <input
          id="estado-texto"
          type="search"
          value={texto}
          placeholder="Número de guía, ej.: T001-004521"
          onChange={(e) => setTexto(e.target.value)}
        />
        <button type="submit" className="boton" disabled={cargando}>
          Buscar
        </button>
      </form>

      <Aviso tipo="error">{error}</Aviso>
      <Aviso tipo="exito">{exito}</Aviso>

      {filas.length > 1 && (
        <Resultados
          filas={filas}
          onElegir={elegir}
          textoBoton="Seleccionar"
          idElegido={detalle ? detalle.id : null}
        />
      )}

      {detalle && (
        <>
          <form className="tarjeta cambio" onSubmit={guardar} noValidate>
            <div>
              <label htmlFor="nuevo-estado">Nuevo estado</label>
              <select id="nuevo-estado" value={idEstado} onChange={(e) => setIdEstado(e.target.value)}>
                <option value="">Selecciona un estado</option>
                {detalle.estadosPermitidos.map((o) => (
                  <option key={o.id} value={o.id}>
                    {o.etiqueta}
                  </option>
                ))}
              </select>
              {detalle.estadosPermitidos.length === 0 && (
                <p className="ayuda">
                  Esta muestra no tiene un siguiente estado disponible en esta etapa.
                </p>
              )}
            </div>
            <button type="submit" className="boton" disabled={detalle.estadosPermitidos.length === 0}>
              Guardar cambio
            </button>
          </form>
          <DetalleMuestra muestra={detalle} />
        </>
      )}
    </div>
  );
}

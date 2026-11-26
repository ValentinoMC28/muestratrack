import Insignia from './Insignia.jsx';

/** Tabla de resultados de la busqueda (US-02 y US-06). */
export default function Resultados({ filas, onElegir, textoBoton, idElegido }) {
  return (
    <div className="tabla-envoltorio">
      <table className="tabla">
        <thead>
          <tr>
            <th>N.° de guía</th>
            <th>Cliente</th>
            <th>Prenda</th>
            <th>Área</th>
            <th>Responsable</th>
            <th>Estado</th>
            <th>
              <span className="solo-lectores">Acción</span>
            </th>
          </tr>
        </thead>
        <tbody>
          {filas.map((f) => (
            <tr key={f.id} className={f.id === idElegido ? 'fila-elegida' : ''}>
              <td>{f.numeroGuia}</td>
              <td>{f.cliente}</td>
              <td>{f.tipoPrenda || '—'}</td>
              <td>{f.area}</td>
              <td>{f.responsable}</td>
              <td>
                <Insignia estado={f.estado} etiqueta={f.estadoEtiqueta} />
              </td>
              <td>
                <button type="button" className="boton boton-secundario" onClick={() => onElegir(f.id)}>
                  {textoBoton}
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

import Insignia from './Insignia.jsx';

export function formatearFecha(valor) {
  if (!valor) return '—';
  const fecha = new Date(valor);
  if (Number.isNaN(fecha.getTime())) return valor;
  return fecha.toLocaleString('es-PE', { dateStyle: 'short', timeStyle: 'short' });
}

const EVENTOS = {
  REGISTRO: 'Registro',
  CAMBIO_ESTADO: 'Cambio de estado',
  DERIVACION: 'Derivación',
};

function Dato({ etiqueta, children }) {
  return (
    <div className="dato">
      <dt>{etiqueta}</dt>
      <dd>{children || '—'}</dd>
    </div>
  );
}

/** Ficha de la muestra con su historial (se reutiliza en las tres pantallas). */
export default function DetalleMuestra({ muestra }) {
  return (
    <section className="tarjeta detalle" aria-label={'Muestra ' + muestra.numeroGuia}>
      <div className="detalle-cabecera">
        <h3>{muestra.numeroGuia}</h3>
        <Insignia estado={muestra.estado} etiqueta={muestra.estadoEtiqueta} />
      </div>

      <dl className="datos">
        <Dato etiqueta="Cliente">{muestra.cliente}</Dato>
        <Dato etiqueta="Área actual">{muestra.area}</Dato>
        <Dato etiqueta="Responsable">{muestra.responsable}</Dato>
        <Dato etiqueta="Tipo de pedido">{muestra.tipoPedido === 'PRODUCCION' ? 'Producción' : 'Muestra'}</Dato>
        <Dato etiqueta="Servicio">{muestra.servicio}</Dato>
        <Dato etiqueta="Orden de servicio">{muestra.numeroOrden}</Dato>
        <Dato etiqueta="Prenda">{muestra.tipoPrenda}</Dato>
        <Dato etiqueta="Cantidad">{muestra.cantidad}</Dato>
        <Dato etiqueta="Peso">{muestra.pesoKg + ' kg'}</Dato>
        <Dato etiqueta="Tipo de tela">{muestra.tipoTela}</Dato>
        <Dato etiqueta="Tejido">{muestra.tejido}</Dato>
        <Dato etiqueta="Acabado">{muestra.acabado}</Dato>
        <Dato etiqueta="Muestra física del cliente">{muestra.tieneMuestraFisica ? 'Sí' : 'No'}</Dato>
        <Dato etiqueta="Ingreso">{formatearFecha(muestra.fechaIngreso)}</Dato>
      </dl>

      {muestra.descripcion && <p className="descripcion">{muestra.descripcion}</p>}

      {muestra.pendientes && muestra.pendientes.length > 0 && (
        <p className="pendientes">
          <strong>Datos pendientes:</strong>{' '}
          {muestra.pendientes.map((p) => (
            <span key={p} className="chip">
              {p}
            </span>
          ))}
        </p>
      )}

      <h4>Historial</h4>
      <table className="tabla">
        <thead>
          <tr>
            <th>Fecha y hora</th>
            <th>Evento</th>
            <th>Detalle</th>
            <th>Usuario</th>
          </tr>
        </thead>
        <tbody>
          {muestra.historial.map((h, i) => (
            <tr key={i}>
              <td>{formatearFecha(h.fechaHora)}</td>
              <td>{EVENTOS[h.tipoEvento] || h.tipoEvento}</td>
              <td>{h.detalle || '—'}</td>
              <td>{h.usuario}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}

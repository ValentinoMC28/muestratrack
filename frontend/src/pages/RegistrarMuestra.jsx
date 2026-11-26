import { useState } from 'react';
import { api } from '../api.js';
import Aviso from '../components/Aviso.jsx';
import DetalleMuestra from '../components/DetalleMuestra.jsx';

const VACIO = {
  numeroGuia: '',
  fechaGuia: '',
  numeroOrden: '',
  idCliente: '',
  tipoPedido: '',
  idServicio: '',
  tipoPrenda: '',
  descripcion: '',
  cantidad: '',
  idTipoTela: '',
  idTejido: '',
  idAcabado: '',
  pesoKg: '',
  tieneMuestraFisica: 'S',
};

const aNumero = (v) => (v === '' ? null : Number(v));
const aTexto = (v) => (v.trim() === '' ? null : v.trim());

function Campo({ id, etiqueta, obligatorio, error, children }) {
  return (
    <div className={'campo' + (error ? ' campo-error' : '')}>
      <label htmlFor={id}>
        {etiqueta}
        {obligatorio && <span className="asterisco" aria-hidden="true"> *</span>}
      </label>
      {children}
      {error && (
        <span className="mensaje-campo" id={id + '-error'}>
          {error}
        </span>
      )}
    </div>
  );
}

/** US-01 (registro) y US-03 (aviso de derivacion a produccion). */
export default function RegistrarMuestra({ catalogos, onConsultar }) {
  const [datos, setDatos] = useState(VACIO);
  const [errores, setErrores] = useState({});
  const [mensajeError, setMensajeError] = useState('');
  const [exito, setExito] = useState('');
  const [aviso, setAviso] = useState('');
  const [registrada, setRegistrada] = useState(null);
  const [enviando, setEnviando] = useState(false);

  function cambiar(campo) {
    return (e) => setDatos((previos) => ({ ...previos, [campo]: e.target.value }));
  }

  function propiedades(campo) {
    return {
      id: campo,
      value: datos[campo],
      onChange: cambiar(campo),
      'aria-invalid': errores[campo] ? 'true' : undefined,
      'aria-describedby': errores[campo] ? campo + '-error' : undefined,
    };
  }

  async function enviar(e) {
    e.preventDefault();
    setMensajeError('');
    setErrores({});
    setExito('');
    setAviso('');
    setRegistrada(null);
    setEnviando(true);
    try {
      const respuesta = await api.registrar({
        numeroGuia: datos.numeroGuia,
        fechaGuia: datos.fechaGuia || null,
        numeroOrden: aTexto(datos.numeroOrden),
        idCliente: aNumero(datos.idCliente),
        tipoPedido: datos.tipoPedido || null,
        idServicio: aNumero(datos.idServicio),
        tipoPrenda: aTexto(datos.tipoPrenda),
        descripcion: aTexto(datos.descripcion),
        cantidad: aNumero(datos.cantidad),
        idTipoTela: aNumero(datos.idTipoTela),
        idTejido: aNumero(datos.idTejido),
        idAcabado: aNumero(datos.idAcabado),
        pesoKg: aNumero(datos.pesoKg),
        tieneMuestraFisica: datos.tieneMuestraFisica === 'S',
      });
      setExito(respuesta.mensaje);
      setAviso(respuesta.aviso || '');
      setRegistrada(respuesta.muestra);
      setDatos(VACIO);
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } catch (err) {
      setMensajeError(err.message);
      setErrores(err.errores || {});
      window.scrollTo({ top: 0, behavior: 'smooth' });
    } finally {
      setEnviando(false);
    }
  }

  return (
    <div className="pagina">
      <h2>Registrar nueva muestra</h2>
      <p className="ayuda">
        Los campos con <span className="asterisco">*</span> son obligatorios. Los datos técnicos que la guía no
        especifique pueden quedar pendientes y completarse después.
      </p>

      <Aviso tipo="error">{mensajeError}</Aviso>
      <Aviso tipo="exito">{exito}</Aviso>
      <Aviso tipo="info">{aviso}</Aviso>

      <form className="tarjeta formulario" onSubmit={enviar} noValidate>
        <Campo id="numeroGuia" etiqueta="N.° de guía" obligatorio error={errores.numeroGuia}>
          <input type="text" autoComplete="off" {...propiedades('numeroGuia')} />
        </Campo>
        <Campo id="fechaGuia" etiqueta="Fecha de la guía" error={errores.fechaGuia}>
          <input type="date" {...propiedades('fechaGuia')} />
        </Campo>
        <Campo id="numeroOrden" etiqueta="Orden de servicio" error={errores.numeroOrden}>
          <input type="text" autoComplete="off" {...propiedades('numeroOrden')} />
        </Campo>

        <Campo id="idCliente" etiqueta="Cliente" obligatorio error={errores.idCliente}>
          <select {...propiedades('idCliente')}>
            <option value="">Selecciona un cliente</option>
            {catalogos.clientes.map((c) => (
              <option key={c.id} value={c.id}>
                {c.nombre}
              </option>
            ))}
          </select>
        </Campo>
        <Campo id="tipoPedido" etiqueta="Tipo de pedido" obligatorio error={errores.tipoPedido}>
          <select {...propiedades('tipoPedido')}>
            <option value="">Selecciona el tipo de pedido</option>
            <option value="MUESTRA">Muestra</option>
            <option value="PRODUCCION">Producción</option>
          </select>
        </Campo>
        <Campo id="idServicio" etiqueta="Tipo de servicio" obligatorio error={errores.idServicio}>
          <select {...propiedades('idServicio')}>
            <option value="">Selecciona el tipo de servicio</option>
            {catalogos.servicios.map((s) => (
              <option key={s.id} value={s.id}>
                {s.nombre} · {s.area}
              </option>
            ))}
          </select>
        </Campo>

        <Campo id="tipoPrenda" etiqueta="Tipo de prenda" error={errores.tipoPrenda}>
          <input type="text" autoComplete="off" {...propiedades('tipoPrenda')} />
        </Campo>
        <Campo id="cantidad" etiqueta="Cantidad" error={errores.cantidad}>
          <input type="number" min="1" step="1" {...propiedades('cantidad')} />
        </Campo>
        <Campo id="pesoKg" etiqueta="Peso (kg)" obligatorio error={errores.pesoKg}>
          <input type="number" step="0.01" inputMode="decimal" {...propiedades('pesoKg')} />
        </Campo>

        <Campo id="idTipoTela" etiqueta="Tipo de tela" error={errores.idTipoTela}>
          <select {...propiedades('idTipoTela')}>
            <option value="">Pendiente</option>
            {catalogos.tiposTela.map((t) => (
              <option key={t.id} value={t.id}>
                {t.nombre}
              </option>
            ))}
          </select>
        </Campo>
        <Campo id="idTejido" etiqueta="Tejido" error={errores.idTejido}>
          <select {...propiedades('idTejido')}>
            <option value="">Pendiente</option>
            {catalogos.tejidos.map((t) => (
              <option key={t.id} value={t.id}>
                {t.nombre}
              </option>
            ))}
          </select>
        </Campo>
        <Campo id="idAcabado" etiqueta="Acabado solicitado" error={errores.idAcabado}>
          <select {...propiedades('idAcabado')}>
            <option value="">Pendiente</option>
            {catalogos.acabados.map((a) => (
              <option key={a.id} value={a.id}>
                {a.nombre}
              </option>
            ))}
          </select>
        </Campo>

        <Campo id="receta" etiqueta="Receta">
          <input id="receta" type="text" value="Pendiente: la registra cada área" disabled readOnly />
        </Campo>
        <Campo id="tieneMuestraFisica" etiqueta="Muestra física del cliente" error={errores.tieneMuestraFisica}>
          <select {...propiedades('tieneMuestraFisica')}>
            <option value="S">Sí</option>
            <option value="N">No</option>
          </select>
        </Campo>
        <div className="campo campo-vacio" aria-hidden="true" />

        <Campo id="descripcion" etiqueta="Descripción" error={errores.descripcion}>
          <textarea rows="3" {...propiedades('descripcion')} />
        </Campo>

        <div className="acciones">
          <button type="submit" className="boton" disabled={enviando}>
            {enviando ? 'Registrando…' : 'Registrar muestra'}
          </button>
          <button type="button" className="boton boton-secundario" onClick={() => {
            setDatos(VACIO);
            setErrores({});
            setMensajeError('');
          }}>
            Limpiar
          </button>
        </div>
      </form>

      {registrada && (
        <>
          <DetalleMuestra muestra={registrada} />
          <p>
            <button type="button" className="boton boton-secundario" onClick={() => onConsultar(registrada.numeroGuia)}>
              Consultar esta muestra
            </button>
          </p>
        </>
      )}
    </div>
  );
}

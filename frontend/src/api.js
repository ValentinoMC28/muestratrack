// Cliente de la API REST. El usuario activo viaja en el encabezado X-Usuario-Id
// (hasta que el Sprint 2 agregue el inicio de sesion, US-08).

export class ErrorApi extends Error {
  constructor(mensaje, errores, estado) {
    super(mensaje);
    this.errores = errores || {};
    this.estado = estado;
  }
}

let usuarioActual = null;

export function fijarUsuario(id) {
  usuarioActual = id;
}

async function pedir(ruta, opciones = {}) {
  const cabeceras = { 'Content-Type': 'application/json' };
  if (usuarioActual) {
    cabeceras['X-Usuario-Id'] = String(usuarioActual);
  }
  let respuesta;
  try {
    respuesta = await fetch(ruta, { ...opciones, headers: cabeceras });
  } catch (e) {
    throw new ErrorApi(
      'No se pudo conectar con el servidor. Verifica que la aplicación esté en ejecución.',
      {},
      0
    );
  }
  let cuerpo = null;
  try {
    cuerpo = await respuesta.json();
  } catch (e) {
    cuerpo = null;
  }
  if (!respuesta.ok) {
    throw new ErrorApi(
      (cuerpo && cuerpo.mensaje) || 'Ocurrió un error inesperado.',
      cuerpo && cuerpo.errores,
      respuesta.status
    );
  }
  return cuerpo;
}

export const api = {
  catalogos: () => pedir('/api/catalogos'),
  registrar: (datos) => pedir('/api/muestras', { method: 'POST', body: JSON.stringify(datos) }),
  buscar: (texto) => pedir('/api/muestras?q=' + encodeURIComponent(texto)),
  detalle: (id) => pedir('/api/muestras/' + id),
  cambiarEstado: (id, idEstadoNuevo) =>
    pedir('/api/muestras/' + id + '/estado', {
      method: 'POST',
      body: JSON.stringify({ idEstadoNuevo }),
    }),
};

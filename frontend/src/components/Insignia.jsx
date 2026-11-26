const CLASES = {
  Ingresado: 'ingresado',
  'En proceso': 'proceso',
  Finalizado: 'finalizado',
  'Disponible para recoger': 'disponible',
  Enviado: 'enviado',
  'No procesable': 'no-procesable',
};

/** Etiqueta de estado: siempre lleva texto, el color solo refuerza. */
export default function Insignia({ estado, etiqueta }) {
  return <span className={'insignia insignia-' + (CLASES[estado] || 'ingresado')}>{etiqueta || estado}</span>;
}

/** Banner de mensajes: tipo = exito | error | info. */
export default function Aviso({ tipo, children }) {
  if (!children) return null;
  return (
    <div className={'aviso aviso-' + tipo} role={tipo === 'error' ? 'alert' : 'status'}>
      {children}
    </div>
  );
}

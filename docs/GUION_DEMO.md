# Guion de la demostración del Sprint 1 (5 a 6 minutos)

Preparación: aplicación abierta en http://localhost:8080 con el usuario **Marcos Quispe** (recepción). Base recién cargada
(`docker compose down -v` y `docker compose up -d` si se ensayó antes).

## 1. Registrar una muestra (US-01)
1. Pestaña **Registrar muestra**. Primero deja vacíos tipo de servicio y peso: N.° de guía `T001-004600`, cliente
   *Confecciones Andinas*, tipo de pedido *Muestra*. Pulsa **Registrar muestra**.
   *Resultado:* mensaje rojo "No se registró la muestra. Corrige los campos marcados: Tipo de servicio y Peso (kg).",
   con borde rojo y texto bajo cada campo.
2. Elige servicio *Desarrollo de color (lab dip)*, peso `6` y tipo de prenda *Camisa*. Registra.
   *Resultado:* "Muestra T001-004600 registrada", estado **Ingresado**, área **Laboratorio**, responsable **Rosa Huamán**,
   y datos pendientes (tela, tejido, acabado, receta).

## 2. Derivación por peso (US-03)
3. Registra `T001-004601`, cliente *Textil San Gabriel*, servicio *Desarrollo de color*, peso `24.5`.
   *Resultado:* aviso azul "Aviso para recepción: La muestra T001-004601 pesa 24.5 kg (más de 20 kg). Dirija al cliente
   al área de producción…"; la ficha muestra **Producción de tela** y el historial tiene la derivación.

## 3. Consultar estado (US-02)
4. Pestaña **Consultar estado**, busca `Textil San Gabriel`.
   *Resultado:* tabla con sus muestras, cada una con área, responsable y estado. Pulsa **Ver detalle** en una.
5. Busca `XYZ`. *Resultado:* "No se encontró ninguna muestra con ese dato."

## 4. Actualizar estado (US-06)
6. Cambia el usuario activo a **Diego Ramos · Técnico de área (Laboratorio)**.
7. Pestaña **Actualizar estado**, busca `T001-004600`, pulsa **Guardar cambio** sin elegir nada.
   *Resultado:* "Selecciona un estado válido."
8. Elige **En desarrollo de color** (es "En proceso" visto desde laboratorio) y guarda.
   *Resultado:* estado actualizado y una fila nueva en el historial.
9. (Opcional) Con Diego busca `T001-004601`, que está en producción.
   *Resultado:* "La muestra está en Producción de tela. Solo el personal de esa área puede actualizar su estado."

## Cierre (opcional): mostrar Oracle
```bash
docker exec -it muestratrack-oracle sqlplus muestratrack/muestratrack123@//localhost:1521/FREEPDB1
SQL> select numero_guia, peso_kg, id_estado, id_area_actual from muestra;
SQL> select id_muestra, tipo_evento, detalle from historial order by id_historial;
```

## Plan B
Si Oracle no levanta en la Mac: `cd backend`, `mvn spring-boot:run "-Dspring-boot.run.profiles=h2"` y `npm run dev` en `frontend`.
Último recurso: el video grabado del flujo completo.

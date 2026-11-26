# MuestraTrack · Sprint 1

Trazabilidad de muestras textiles de Tintotex. Grupo TexTrack, Ingeniería de Software I.

**Alcance del Sprint 1:** US-01 (registrar muestra), US-02 (consultar estado), US-03 (derivar por peso) y US-06 (actualizar estado con historial).

| Capa | Tecnología |
|------|------------|
| Frontend | React 18 + Vite |
| Backend | Java 21, Spring Boot 3.3 (API REST), capas Controlador / Servicio / Repositorio / Entidad |
| Base de datos | Oracle Database 23ai Free (Docker). Respaldo: H2 en modo Oracle |

```
muestratrack/
├── backend/            Spring Boot (código en com.textrack.muestratrack)
│   └── src/main/resources/schema.sql   Esquema Oracle (idempotente)
├── frontend/           React (Vite)
├── docs/GUION_DEMO.md  Guion de la demostración
├── Dockerfile          Compila frontend + backend en una imagen
└── docker-compose.yml  Oracle + aplicación
```

## Cómo ejecutarlo

### A) Para programar (PC con Windows)

Requiere Docker Desktop, Java 21, Maven, Node 20 y Git.

```powershell
docker compose up -d oracle          # base de datos (la primera vez descarga ~1 GB)
cd backend
mvn spring-boot:run                  # API en http://localhost:8080
# en otra terminal:
cd frontend
npm install
npm run dev                          # interfaz en http://localhost:5173
```

El esquema se crea solo y los datos de prueba se cargan la primera vez que arranca el backend.
Oracle tarda 1 a 2 minutos en estar listo: si el backend falla al conectar, espera y vuelve a ejecutarlo.

### B) Demostración (Mac con 8 GB, o cualquier equipo con Docker)

```bash
git pull
docker compose up -d --build        # la primera vez tarda varios minutos
docker compose logs -f app          # espera "Started MuestraTrackApplication"
```

Abre **http://localhost:8080**. Solo hay dos contenedores: Oracle y la aplicación (el backend ya sirve el frontend).

Antes de la clase, con buena conexión: corre el comando una vez completo para dejar descargadas las imágenes y las
dependencias, y comprueba el flujo de `docs/GUION_DEMO.md`. En Docker Desktop (Settings → Resources) usa **4 GB de memoria**.

### C) Respaldo sin Oracle (H2)

Si Oracle no arranca, el backend funciona con H2 en memoria (los datos se pierden al apagar):

```powershell
cd backend
mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
```

y la interfaz con `npm run dev` en `frontend`. En este modo el sistema no usa Oracle, solo sirve como plan de contingencia.

## Datos de prueba

Se cargan solo si la base está vacía. Para volver al estado inicial: `docker compose down -v` y luego `docker compose up -d`.

**Usuarios** (sin contraseña hasta el Sprint 2; se elige en la barra superior): Marcos Quispe (recepción), Rosa Huamán (encargada de laboratorio), Carlos Mena (teñido), Lucía Paredes (efectos), Jorge Salas (producción de tela), Diego Ramos (técnico de laboratorio) e Ing. Becerra (Jefa de Planta).

**Muestras:** T001-004521 y T001-004522 (Textil San Gabriel; la segunda pesa 24.5 kg y queda en producción), T001-004530 (teñido), T001-004531 (efectos) y T001-004540 (lavado).

Ver la base en Oracle:

```bash
docker exec -it muestratrack-oracle sqlplus muestratrack/muestratrack123@//localhost:1521/FREEPDB1
SQL> select numero_guia, peso_kg, id_estado, id_area_actual from muestra;
```

## Reglas implementadas

| Historia | Regla |
|----------|-------|
| US-01 | Obligatorios: N.° de guía, cliente, tipo de pedido, tipo de servicio y peso. Peso mayor a 0. Tela, tejido, acabado y receta pueden quedar pendientes. Estado inicial "Ingresado"; área y responsable salen del servicio. |
| US-03 | Peso mayor a `muestratrack.limite-peso-kg` (20, en `application.properties`) o pedido de producción: la muestra va a Producción de tela y se muestra el aviso para recepción. Se registra la derivación en el historial. |
| US-02 | Búsqueda por número de guía o nombre de la empresa (sin distinguir mayúsculas). Si no hay coincidencias, mensaje claro (404). |
| US-06 | Flujo Ingresado → En proceso → Finalizado → Disponible para recoger. Solo el personal del área donde está la muestra puede cambiar el estado. En laboratorio "En proceso" se muestra como "En desarrollo de color" y en efectos como "En efecto". Cada cambio queda en el historial. |

**Decisiones del Sprint 1:** no hay inicio de sesión (US-08 es del Sprint 2), por eso el usuario activo se elige arriba y viaja en el encabezado `X-Usuario-Id`. La receta se registra por área (US-23, Sprint 3), así que aquí aparece como pendiente. "Enviado" lo asigna el despacho (US-17), por eso no está entre las opciones de US-06.

## API

| Método | Ruta | Uso |
|--------|------|-----|
| GET | `/api/catalogos` | Listas para los desplegables y usuarios |
| POST | `/api/muestras` | Registrar muestra (US-01, US-03) |
| GET | `/api/muestras?q=` | Buscar por guía o empresa (US-02) |
| GET | `/api/muestras/{id}` | Ficha con historial |
| POST | `/api/muestras/{id}/estado` | Cambiar estado (US-06) |

## Solución de problemas

- **El backend no conecta a Oracle:** `docker compose ps` debe mostrar `oracle` como *healthy*. Mira `docker compose logs oracle` y espera "DATABASE IS READY TO USE!".
- **El puerto 1521 u 8080 está ocupado:** cierra el programa que lo usa o cambia el puerto izquierdo en `docker-compose.yml`.
- **El healthcheck de Oracle falla:** quita el bloque `healthcheck` y la condición `service_healthy` del servicio `app`, levanta `oracle`, espera a que esté listo y luego `docker compose up -d app`.
- **La Mac va lenta:** cierra otras aplicaciones, deja Docker en 4 GB y usa el modo B, que no necesita Node ni Maven en la Mac.

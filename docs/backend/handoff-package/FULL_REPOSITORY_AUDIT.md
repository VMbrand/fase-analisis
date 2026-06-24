# Full Repository Audit

Fecha: 2026-06-03
Proyecto: Cognitaria Systems S.A.S. / Maximo Core

## 1. Estructura actual

- `backend/`: monorepo Maven multi-modulo. Incluye servicios legacy (`device-service`, `event-service`, `automation-service`, `ai-service`, `ai-gateway`, `user-service`, `shared`) y el nuevo `cognitaria-core-service`.
- `frontend/jarvis-web/`: React + TypeScript + Vite. Consola administrativa y experiencia Jarvis previa.
- `esp32/firmware/`: firmware PlatformIO para ESP32 con audio I2S, OLED, WiFi, heartbeat, JSON y envio al gateway.
- `deployment/`: Docker Compose y scripts MySQL incrementales.
- `docs/`: documentacion amplia, CKS, seguridad, arquitectura, IA, IoT, Fondo Emprender y nuevos informes tecnicos.
- `context/`: memoria de producto, arquitectura, contratos y politicas usadas como fuente de contexto.
- `tools/`: simuladores, consola local y chat auxiliar.

## 2. Fortalezas

- Vision de producto consistente: IoT, software empresarial, datos, evidencia y aprendizaje progresivo.
- Separacion conceptual entre ESP32, backend, dashboard y gateway de IA.
- `cognitaria-core-service` usa estructura compatible con DDD y Clean Architecture.
- Existe documentacion CKS para entrevistas, clientes, cartas, pilotos, evidencias y aprendizajes.
- `.env` esta ignorado por `.gitignore`.
- Frontend compila con `npm.cmd run build`.
- Se corrigio el sembrado de token API en SQL y defaults inseguros de simuladores.

## 3. Debilidades

- No hay Maven instalado ni Maven Wrapper, por lo que backend no queda verificable localmente.
- No hay commits base; todo aparece como `untracked`.
- Hay mezcla de servicios legacy con el nuevo core sin una estrategia formal de retiro, integracion o ownership.
- `cognitaria-core-service` aun usa entidades JPA directamente como respuestas REST.
- La seguridad del core esta abierta para MVP local (`permitAll`), no apta para produccion.
- Documentacion duplicada y con ejemplos de tokens historicos.
- Docker Compose no puede operar por permisos al Docker Engine.

## 4. Deuda tecnica

- Crear Maven Wrapper y pipeline CI.
- Versionar migraciones con Flyway o Liquibase.
- Separar DTOs REST de entidades persistentes.
- Definir un modelo de identidad, tenant, roles y autorizacion para empresas.
- Implementar estrategia de particionamiento/retencion para millones de eventos.
- Reconciliar tablas legacy (`devices`, `events`, `organizations`) con tablas `core_*`.
- Reemplazar mocks y datos estaticos por APIs o fixtures controlados.

## 5. Duplicidades

- Backend: `device-service` y `event-service` duplican responsabilidades con `cognitaria-core-service`.
- Documentacion: existen varias fuentes para arquitectura, IoT, IA y plataforma web (`ARCHITECTURE.md`, `COGNITARIA_ENTERPRISE_ARCHITECTURE.md`, `JARVIS_*`, `EVENT_DOMAIN_*`, `KNOWLEDGE_DOMAIN_*`).
- SQL: tablas legacy y `core_*` cubren conceptos similares.
- Simuladores: Java, Python y shell cubren casos parecidos.

## 6. Archivos innecesarios o no versionables

- `backend/**/target/`: build output, ignorado.
- `frontend/jarvis-web/node_modules/`: dependencias instaladas, ignorado.
- `frontend/jarvis-web/dist/`: build output, ignorado.
- `frontend/jarvis-web/*.log`: logs locales, ignorados.
- `test-audio.wav`: activo de prueba. Mantener solo si es fixture documentado; mover a `tools/fixtures/` en una fase posterior.
- `.env`: existe localmente, esta ignorado y no debe versionarse.

No se eliminaron archivos en esta auditoria.

## 7. Modulos incompletos

- `cognitaria-core-service`: faltan DTOs, auth productiva, paginacion, filtros por fecha y pruebas de controlador.
- `customer`, `pilot`, `evidence`: existen como boundaries, pero la implementacion funcional sigue agrupada en `validation`.
- `ai-service` y `ai-gateway`: existen, pero IA avanzada no debe avanzar hasta cerrar seguridad, datos y pilotos.
- Frontend: formularios basicos, sin validacion fuerte por campo ni rutas profundas.
- ESP32: provisioning futuro documentado, no implementado.

## 8. Riesgos de escalabilidad

- Eventos sin particionamiento, retencion, compresion ni pipeline asincrono.
- APIs sin paginacion para listados.
- MySQL puede servir MVP, pero millones de eventos exigen estrategia de hot/cold storage.
- No hay multi-tenant fuerte.
- No hay outbox/event bus operativo para crecimiento event-driven.

## 9. Riesgos de seguridad

- `docker-compose.yml` y varios `application.yml` contienen passwords de desarrollo.
- Documentacion historica contiene ejemplos de tokens con apariencia de credencial.
- `cognitaria-core-service` permite todas las peticiones.
- Seed SQL tenia token API hardcodeado; fue corregido.
- Simuladores tenian claves por defecto; fueron corregidas.
- Falta rotacion, hashing real por dispositivo, scopes y revocacion probada.

## 10. Riesgos de mantenibilidad

- Exceso de documentacion sin indice de fuente unica.
- Paquetes `interfaces/rest` y `web` conviven, lo que puede confundir boundaries.
- Entidades con nombres y tablas legacy/core diferentes sin ADR de transicion.
- Falta CI para detectar regresiones.

## 11. Riesgos de Fondo Emprender

- Hay documentacion de negocio, pero falta evidencia ejecutable y trazable dentro del sistema.
- Entrevistas, cartas, pilotos y evidencias tienen estructura, pero no esta demostrado con datos reales.
- Build backend no verificado: riesgo tecnico alto para evaluador.
- Seguridad y privacidad estan parcialmente documentadas, pero no productivizadas.

## 12. Proximos pasos recomendados

1. Crear Maven Wrapper y ejecutar backend completo.
2. Crear primer commit local sin `.env`, `target`, `node_modules` ni `dist`.
3. Definir ADR de transicion legacy vs `cognitaria-core-service`.
4. Implementar auth minima productiva para core.
5. Agregar paginacion y filtros por fecha.
6. Preparar dataset real de evidencias Fondo Emprender.
7. Consolidar documentacion en una fuente de verdad.

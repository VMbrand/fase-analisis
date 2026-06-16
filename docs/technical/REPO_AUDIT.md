# Auditoria del repositorio

Fecha: 2026-06-03

## Estructura actual

- `backend/`: backend Maven multi-modulo con `shared`, `device-service`, `event-service`, `automation-service`, `ai-service`, `ai-gateway`, `user-service` y `cognitaria-core-service`.
- `frontend/jarvis-web/`: React + TypeScript + Vite con consola administrativa para clientes, entrevistas, cartas, pilotos, dispositivos, eventos, evidencias y aprendizajes.
- `esp32/firmware/`: firmware PlatformIO para ESP32 con audio I2S, OLED, WiFi, heartbeat y envio a gateway local.
- `deployment/mysql/init/`: scripts SQL incrementales para MySQL, datos base, IA MVP2, negocio/aprendizaje, feature store y foundation enterprise.
- `docs/`: documentacion amplia de arquitectura, seguridad, roadmap, IoT, CKS y Fondo Emprender.
- `context/`: memoria de producto, arquitectura, contratos, politicas y protocolos.
- `tools/`: simuladores y utilidades locales.

## Modulos existentes

- `cognitaria-core-service` ya tenia arbol DDD por paquetes, principalmente con `package-info`.
- `device-service` y `event-service` existen como servicios previos del MVP.
- `ai-gateway` existe para mediacion backend; el ESP32 no llama proveedores IA directamente.
- El dashboard administrativo ya tenia modulos mock para la prioridad comercial y operativa.
- SQL existente ya cubre tablas legacy como `devices`, `events`, `organizations`, `pilot_projects`, `project_evidence`, `knowledge_items` y `letters_of_intent`.

## Riesgos

- La raiz no era repositorio Git al iniciar la sesion.
- Existe `.env` local; esta ignorado por `.gitignore` y no debe publicarse.
- Maven no esta disponible en PATH, por lo que no se pudo ejecutar build backend en esta maquina.
- `spring.jpa.hibernate.ddl-auto=validate` exige que las tablas existan antes de levantar `cognitaria-core-service`.
- Hay solapamiento de dominios entre tablas legacy y nuevas necesidades; se evito romper usando tablas `core_*`.

## Oportunidades

- Consolidar el backend productivo en `cognitaria-core-service` y dejar servicios previos como adaptadores o bounded contexts separados.
- Migrar gradualmente desde mocks del dashboard hacia endpoints reales.
- Activar Flyway cuando el orden de scripts este formalizado.
- Agregar pruebas de contrato HTTP con MockMvc cuando Maven este disponible.
- Separar entidades JPA de modelos de dominio puros si el dominio gana reglas complejas.

## Proximos pasos

1. Instalar o exponer Maven en PATH y ejecutar `mvn -pl cognitaria-core-service -am test`.
2. Levantar MySQL con scripts `deployment/mysql/init` y validar `cognitaria-core-service`.
3. Completar endpoints GET para entrevistas, cartas, pilotos y evidencias.
4. Conectar formularios del dashboard a POST reales.
5. Revisar versionamiento de migraciones y activar Flyway.

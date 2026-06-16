# Backend Foundation

El avance se concentro en `backend/cognitaria-core-service` como nucleo productivo de Maximo Core.

## Decisiones

- Mantener paquetes principales `com.cognitaria.maximo.core`.
- Agregar dominios `validation`, `device`, `event` y `knowledge` con capas `domain`, `application`, `infrastructure` y `web`.
- Usar tablas `core_*` para no colisionar con tablas MVP existentes.
- Implementar servicios transaccionales simples con Spring Data JPA.
- No introducir IA avanzada, agentes ni conexion directa ESP32-proveedor IA.

## Componentes agregados

- Entidades de validacion comercial: clientes potenciales, entrevistas, dolores, oportunidades, cartas, pilotos, metricas y evidencias.
- Entidades IoT: dispositivos, estados, configuracion, health y firmware.
- Eventos IoT: recepcion JSON, filtros y ultimos eventos.
- Aprendizaje: observaciones, decisiones, insights y lecciones.
- `ApiExceptionHandler` para errores de validacion y argumentos invalidos.

## Pendiente

- Ejecutar build Maven cuando exista `mvn` o wrapper.
- Agregar DTOs de respuesta estables si se requiere contrato publico versionado.
- Separar modelos JPA de dominio puro si crece la logica de negocio.

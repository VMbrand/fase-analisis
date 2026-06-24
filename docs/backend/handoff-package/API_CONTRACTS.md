# API Contracts

Base URL local: `http://localhost:8090/api/v1`

## Validacion

- `POST /potential-customers`: crear cliente potencial.
- `GET /potential-customers`: listar clientes potenciales.
- `POST /interviews`: crear entrevista.
- `GET /interviews`: listar entrevistas; filtro opcional `customerId`.
- `POST /pain-points`: registrar dolor del cliente.
- `GET /pain-points`: listar dolores; filtros opcionales `customerId`, `interviewId`.
- `POST /opportunities`: registrar oportunidad.
- `GET /opportunities`: listar oportunidades; filtro opcional `customerId`.
- `POST /letters-of-intent`: registrar carta de intencion.
- `GET /letters-of-intent`: listar cartas de intencion; filtro opcional `customerId`.
- `POST /pilots`: registrar piloto.
- `GET /pilots`: listar pilotos; filtro opcional `customerId`.
- `POST /pilot-metrics`: registrar metrica de piloto.
- `GET /pilot-metrics`: listar metricas; filtro opcional `pilotId`.
- `POST /validation-evidence`: registrar evidencia.
- `GET /validation-evidence`: listar evidencias; filtros opcionales `customerId`, `pilotId`.

## Dispositivos

- `POST /devices`: registrar dispositivo.
- `GET /devices`: listar dispositivos.
- `GET /devices/{deviceId}`: consultar detalle con ultimo health check.
- `PUT /devices/{deviceId}/status`: actualizar estado.
- `POST /devices/{deviceId}/health`: registrar health check.

Estados soportados: `BOOT`, `WIFI_CONFIG`, `WIFI_CONNECTING`, `ONLINE`, `OFFLINE_RETRY`, `FACTORY_RESET`.

## Eventos

- `POST /events`: recibir evento JSON desde ESP32.
- `GET /events`: listar eventos; filtros opcionales `deviceId` y `eventType`, combinables.
- `GET /events/latest?limit=20`: consultar ultimos eventos.

Ejemplo:

```json
{
  "deviceId": "esp32_01",
  "eventType": "clap_detected",
  "value": 1,
  "timestamp": 1715000000
}
```

## Knowledge

- `POST /knowledge/observations`: crear observacion.
- `GET /knowledge/observations`: listar observaciones.
- `POST /knowledge/decisions`: crear decision.
- `GET /knowledge/decisions`: listar decisiones.
- `POST /knowledge/insights`: crear insight y lesson learned derivada.
- `GET /knowledge/lessons`: listar aprendizajes.

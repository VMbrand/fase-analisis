# AI Provider Strategy - Cognitaria / Maximo Core

**Fecha de corte:** 2026-06-14  
**Estado:** estrategia documental; ningún proveedor se integra en este prompt  
**Frontera recomendada:** `ai-gateway`

## 1. Propósito

Definir una estrategia de proveedores que:

- evite acoplar Cognitaria a un proveedor único;
- mantenga seguridad y privacidad;
- controle costo y disponibilidad;
- permita operación local cuando sea útil;
- impida que frontend, ESP32 o servicios de dominio gestionen proveedores;
- no duplique responsabilidades entre `ai-gateway` y `ai-service`.

No se fijan precios, modelos exactos ni garantías comerciales en este documento. Esos datos cambian y deben verificarse durante la decisión de compra y el ADR.

## 2. Estado actual

| Capacidad | `ai-gateway` | `ai-service` | Decisión |
|---|---|---|---|
| OpenAI | Implementado | Implementado | Mantener solo en gateway |
| Ollama | Implementado | Implementado | Mantener solo en gateway |
| Gemini | Reservado/no implementado | Implementado | No ampliar hasta ADR |
| Mock | Implementado | No principal | Solo demo explícita |
| Routing/fallback | Implementado | Selección por modelo | Duplicado; gateway owner |
| Health de providers | Implementado | Implementado | Consolidar conceptualmente |
| Conversaciones | Persistidas en gateway | No | Gateway owner |
| Contexto/tools | Gateway | No | Congelar expansión |

`ai-service` queda congelado. No se despliega como paso obligatorio del chat MVP.

## 3. Proveedores potenciales

### 3.1 OpenAI

**Tipo:** proveedor externo administrado.  
**Fortalezas conceptuales:** calidad general, APIs maduras y capacidades multimodales según servicio contratado.  
**Riesgos:** salida de datos a tercero, costo variable, cuota, dependencia externa y cambios de modelos.  
**Uso potencial:** proveedor principal configurable para chat básico, después de privacidad e identidad.  
**Condición:** contrato, región/política, no entrenamiento según términos aplicables y evaluación de datos enviados.

### 3.2 Gemini

**Tipo:** proveedor externo administrado.  
**Fortalezas conceptuales:** ecosistema Google y capacidades multimodales.  
**Riesgos:** tratamiento externo, cambios de oferta, cuotas y duplicidad actual con `ai-service`.  
**Estado repo:** reservado en gateway; adapter observado en servicio legacy.  
**Decisión:** no portar ni activar hasta ADR y caso de negocio.

### 3.3 Claude

**Tipo:** proveedor externo administrado.  
**Fortalezas conceptuales:** conversación, análisis de texto y ventanas de contexto según oferta vigente.  
**Riesgos:** nuevo adapter, nuevas credenciales, política adicional y costo.  
**Estado repo:** no implementado.  
**Decisión:** candidato futuro, no MVP.

### 3.4 Ollama

**Tipo:** runtime local para modelos compatibles.  
**Fortalezas conceptuales:** control local del runtime, desarrollo sin enviar contenido a un proveedor externo y operación offline parcial.  
**Riesgos:** capacidad del hardware, mantenimiento, seguridad del host, disponibilidad, calidad variable y gestión de modelos.  
**Estado repo:** implementado en gateway y legacy.  
**Uso potencial:** proveedor local opcional de desarrollo/demo, con modelo permitido y runtime administrado.

### 3.5 DeepSeek

**Tipo:** modelos disponibles mediante servicios externos o despliegues compatibles, según opción elegida.  
**Fortalezas conceptuales:** alternativa de costo/calidad a evaluar.  
**Riesgos:** jurisdicción, tratamiento de datos, licencias, operación y procedencia del endpoint.  
**Estado repo:** no implementado.  
**Decisión:** no evaluar técnicamente hasta completar privacy/vendor review.

### 3.6 Llama

**Tipo:** familia de modelos, no un proveedor único. Puede consumirse localmente o mediante terceros.  
**Fortalezas conceptuales:** opciones de despliegue y control.  
**Riesgos:** licencia/versiones, infraestructura, evaluación y responsabilidad operativa.  
**Estado repo:** un modelo Llama puede ejecutarse vía Ollama, pero no existe adapter dedicado.  
**Decisión:** tratar como modelo permitido dentro de un proveedor/runtime, no como nueva frontera.

### 3.7 Qwen

**Tipo:** familia de modelos disponible en distintos runtimes/proveedores.  
**Fortalezas conceptuales:** alternativa local o administrada a evaluar.  
**Riesgos:** licencia, privacidad, hardware, calidad por idioma y operación.  
**Estado repo:** no implementado.  
**Decisión:** candidato futuro después de benchmark y revisión legal.

## 4. Criterios de selección

| Criterio | Pregunta |
|---|---|
| Costo | ¿Cuál es el costo por interacción, ambiente y tenant? |
| Latencia | ¿Cumple el objetivo de experiencia bajo carga real? |
| Privacidad | ¿Qué datos recibe, retiene y usa el proveedor? |
| Disponibilidad | ¿Qué SLA y mecanismos de degradación existen? |
| Calidad | ¿Responde correctamente en casos reales autorizados? |
| Idioma | ¿Mantiene calidad en español colombiano y lenguaje del dominio? |
| Despliegue | ¿Requiere infraestructura local o integración adicional? |
| Datos enviados | ¿Puede operar con contexto minimizado? |
| Control empresarial | ¿Hay controles de organización, región, auditoría y límites? |
| Lock-in | ¿Los contratos internos dependen de una API propietaria? |
| Seguridad | ¿Permite rotación, allowlists, límites y monitoreo? |
| Cumplimiento | ¿Es compatible con las obligaciones y contratos aplicables? |
| Observabilidad | ¿Entrega métricas sin exponer contenido sensible? |
| Continuidad | ¿Existe salida controlada si cambia precio, modelo o política? |

### Benchmark requerido antes de seleccionar

- set de preguntas reales autorizadas;
- exactitud y alucinaciones;
- español;
- latencia percentil 50/95;
- tasa de timeout/error;
- costo estimado;
- sensibilidad a prompt injection;
- comportamiento sin contexto;
- negativa segura;
- consistencia de formato;
- datos enviados y retenidos.

No usar conversaciones reales sin consentimiento durante benchmark.

## 5. Estrategia MVP

1. `ai-gateway` es la única integración.
2. Seleccionar un proveedor principal configurable.
3. Permitir Ollama local opcional en desarrollo.
4. Mantener mock únicamente como modo demo explícito.
5. Desactivar fallback por defecto.
6. Mantener una allowlist de modelos.
7. No aceptar proveedor/modelo arbitrario desde frontend.
8. Sin streaming.
9. Sin tools críticas.
10. Sin autonomía.
11. Sin RAG, embeddings o fine-tuning.
12. Sin `ai-service` en el flujo obligatorio.

### Modos de operación

| Modo | Proveedor | Datos | Uso |
|---|---|---|---|
| `MOCK_DEMO` | mock | seed etiquetado | demostración visual |
| `LOCAL_CONTROLLED` | Ollama | contexto mínimo local | desarrollo/demo administrada |
| `EXTERNAL_MINIMIZED` | proveedor externo aprobado | contexto redactado | chat autorizado |
| `DISABLED` | ninguno | ninguno | operación sin IA |

La interfaz Admin puede ver el modo. Client solo recibe un mensaje funcional.

## 6. Variables por proveedor

### Variables comunes

```text
AI_PROVIDER
AI_GATEWAY_TIMEOUT_MS
AI_GATEWAY_MAX_TOKENS
AI_GATEWAY_ENABLE_EXTERNAL_PROVIDERS
AI_GATEWAY_LOG_PROMPTS
AI_GATEWAY_REDACT_SENSITIVE_DATA
AI_GATEWAY_DEFAULT_MODEL
AI_GATEWAY_ALLOWED_MODELS
AI_GATEWAY_ENABLE_FALLBACK
AI_GATEWAY_RATE_LIMIT_PER_USER
AI_GATEWAY_RATE_LIMIT_PER_TENANT
```

### OpenAI

```text
OPENAI_API_KEY
OPENAI_BASE_URL
OPENAI_MODEL
OPENAI_MAX_OUTPUT_TOKENS
```

### Gemini

```text
GEMINI_API_KEY
GEMINI_BASE_URL
GEMINI_MODEL
```

### Anthropic/Claude

```text
ANTHROPIC_API_KEY
ANTHROPIC_BASE_URL
ANTHROPIC_MODEL
```

### Ollama

```text
OLLAMA_ENABLED
OLLAMA_BASE_URL
OLLAMA_MODEL
OLLAMA_MAX_OUTPUT_TOKENS
```

### Otros proveedores futuros

Usar namespaces propios, por ejemplo:

```text
DEEPSEEK_API_KEY
DEEPSEEK_BASE_URL
DEEPSEEK_MODEL
QWEN_BASE_URL
QWEN_MODEL
```

No crear variables hasta aprobar el adapter y proveedor.

### Reglas

- No hardcodear.
- No documentar valores reales.
- No imprimir.
- No subir `.env`.
- No usar claves reales en README, issues o capturas.
- No exponer en `/providers/status`.
- No incluir secretos en variables Vite.
- Configuración por ambiente.
- Secret manager en cloud.

## 7. Política de modelos

- El gateway mantiene `AI_GATEWAY_ALLOWED_MODELS`.
- El default debe pertenecer a la allowlist.
- El frontend puede pedir una capacidad, no un modelo arbitrario.
- Admin técnico puede consultar el modelo lógico activo.
- Client no ve provider/model.
- Cambiar modelo requiere evaluación regresiva.
- Los prompts y formatos se versionan de forma independiente.
- Modelos locales también requieren allowlist y checksum/procedencia cuando aplique.

## 8. Errores y fallback

### Proveedor caído

- abrir estado degradado;
- no reintentar indefinidamente;
- no cambiar a externo sin autorización;
- retornar error estable;
- conservar mensaje del usuario si corresponde.

### Timeout

- cancelar;
- registrar latencia y código;
- aplicar presupuesto total;
- sugerir retry manual;
- no duplicar por idempotencia.

### Respuesta vacía

- marcar `EMPTY_PROVIDER_RESPONSE`;
- no inventar texto;
- no usar una respuesta seed.

### Cuota agotada

- registrar `PROVIDER_QUOTA_EXCEEDED`;
- evitar retries;
- alertar a Admin;
- no mostrar detalles de facturación al cliente.

### Respuesta insegura

- bloquear;
- registrar categoría;
- entregar respuesta segura;
- escalar si afecta seguridad o privacidad.

### Proveedor local no disponible

- registrar `LOCAL_PROVIDER_UNAVAILABLE`;
- no asumir que Docker puede alcanzar el host;
- permitir modo disabled o mock explícito;
- no cambiar automáticamente a externo.

### Fallback

Fallback solo se habilita cuando:

- ambos proveedores están aprobados;
- la política de datos es compatible;
- el costo está limitado;
- el usuario/tenant está cubierto;
- la auditoría registra cada intento;
- el cambio no altera la finalidad.

## 9. Observabilidad y costo

Registrar por request:

- proveedor lógico;
- modelo;
- latencia;
- status;
- error code;
- número de intentos;
- tokens/unidades cuando estén disponibles;
- tenant y usuario seudonimizados;
- costo estimado agregado;
- política y versión;
- sin prompt completo por defecto.

Límites:

- por usuario;
- por tenant;
- por minuto/día;
- por costo;
- por concurrencia;
- por tamaño;
- por contexto.

Admin puede ver agregados. Client no ve costos ni topología.

## 10. Qué no hacer todavía

- Multiagente.
- Routing complejo por intención.
- Routing basado en datos sensibles.
- Fallback automático entre múltiples externos.
- Entrenamiento.
- Fine-tuning.
- RAG.
- Embeddings.
- Base vectorial.
- Tool calling operativo.
- Decisiones automáticas.
- Acciones sobre hardware.
- Streaming.
- Audio.
- Model marketplace dinámico.
- Selección de modelo por usuario final.
- Exponer raw provider response.
- Ampliar `ai-service`.

## 11. Decisiones pendientes

ADR requerido:

1. `ai-gateway` como owner único.
2. Namespace canónico de Conversation API.
3. Proveedor principal de MVP.
4. Política de Ollama local.
5. External providers y consentimiento.
6. Allowed models.
7. Fallback.
8. Retención de chat.
9. Auditoría y métricas de costo.
10. Retiro o adapter interno de `ai-service`.

Hasta aprobar estos ADRs, el modo seguro es proveedor único o IA deshabilitada.

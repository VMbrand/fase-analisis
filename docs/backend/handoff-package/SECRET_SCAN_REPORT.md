# Secret Scan Report

Fecha: 2026-06-15

## Resumen ejecutivo

Se ejecuto un escaneo dedicado de secretos antes del commit base. Gitleaks y TruffleHog no estan instalados en el entorno actual, por lo que se uso un fallback con busquedas por patrones sobre archivos candidatos a versionar y una busqueda adicional de firmas de alto riesgo.

Estado final: `PARTIAL`

Motivo: no se detectaron firmas de secretos reales en candidatos a staging, pero no se pudo ejecutar una herramienta dedicada como Gitleaks o TruffleHog.

## Herramientas

| Herramienta | Estado |
| --- | --- |
| Gitleaks | No disponible |
| TruffleHog | No disponible |
| Fallback con `rg` y PowerShell | Ejecutado |

## Alcance

Se tomo como base:

```powershell
git ls-files --others --exclude-standard
```

Alcance observado:

- Archivos candidatos no rastreados: 627
- Directorios generados o ignorados excluidos por `.gitignore`: `.git/`, `.tools/`, `node_modules/`, `target/`, `.pio/`, `dist/`, `build/`, logs y caches.
- `.env` permanece ignorado y no debe versionarse.

## Patrones revisados

Patrones generales:

```text
password|passwd|secret|token|api[_-]?key|private[_-]?key|credential|OPENAI|GEMINI|CLAUDE|MYSQL_PASSWORD|JWT_SECRET|AWS_ACCESS_KEY|GOOGLE_API_KEY
```

Firmas de alto riesgo revisadas, redactadas para no parecer secretos reales:

```text
Private key PEM header.
AWS access key style prefix.
OpenAI API key style prefix.
Google API key style prefix.
GitHub token style prefix.
Slack token style prefix.
```

## Resultado

| Categoria | Resultado |
| --- | ---: |
| Archivos con coincidencias de palabras sensibles | 173 |
| Referencias documentales o contractuales | 1021 |
| Referencias a variables de entorno | 59 |
| Placeholders o valores locales esperados | 37 |
| Coincidencias marcadas para revision | 181 |
| Firmas de alto riesgo encontradas | 0 |

No se imprimen valores completos de coincidencias para evitar exponer secretos accidentalmente.

## Archivos con nombres sensibles esperados

- `.env.example`
- `backend/ai-gateway/src/main/java/com/jarvis/aigateway/security/DeviceApiKeyValidator.java`
- `backend/cognitaria-core-service/src/main/java/com/cognitaria/maximo/core/learning/infrastructure/adapter/LearningApiKeyFilter.java`
- `frontend/jarvis-web/src/design-system/tokens.ts`

## Hallazgos

### H-001: `.env` contiene valores locales y permanece ignorado

- Estado: mitigado por `.gitignore`.
- Accion: no versionar `.env`.

### H-002: Hay muchas referencias documentales a secretos y tokens

- Estado: falso positivo controlado.
- Accion: mantener las referencias como reglas de seguridad, sin publicar valores reales.

### H-003: Hay configuracion con placeholders y variables de entorno

- Estado: aceptado.
- Accion: validar que los valores reales se inyecten por ambiente y no por codigo.

### H-004: No hay scanner dedicado instalado

- Estado: limitacion.
- Accion: antes de push remoto o PR, ejecutar Gitleaks o TruffleHog.

## Riesgos

- El fallback por expresiones regulares puede no detectar secretos con formatos no contemplados.
- La ausencia de Gitleaks o TruffleHog impide declarar un `PASS` fuerte.
- Algunos archivos legacy o contextuales pueden contener texto sensible de baja severidad si fueron creados manualmente.

## Estado final

`PARTIAL`

No hay evidencia de secretos reales en candidatos a versionar, pero el estado no sube a `PASS` hasta ejecutar una herramienta dedicada.

## Recomendacion antes de push

```powershell
gitleaks detect --source . --no-git --redact
```

o:

```powershell
trufflehog filesystem . --no-update
```

# Privacidad y reglas de aprendizaje

## Principios obligatorios

1. Finalidad antes de captura.
2. Minimizacion antes de almacenamiento.
3. Evidencia antes de inferencia.
4. Revision humana antes de recomendacion utilizable.
5. Consentimiento/base legal antes de reutilizacion.
6. Backend controlado antes de cualquier proveedor IA.
7. Trazabilidad y revocabilidad antes de ML.

## Datos prohibidos por defecto

- secretos, contrasenas, tokens y credenciales WiFi;
- audio crudo permanente sin consentimiento y finalidad;
- historias clinicas, biometria o datos de menores;
- documentos de identidad y datos financieros completos;
- payloads completos cuando una metrica agregada es suficiente.

## Controles

- Variables de entorno o secret manager para credenciales.
- Acceso minimo; la API inicial usa llave administrativa y cloud debe migrar a OIDC/RBAC.
- TLS en transito y cifrado administrado en reposo.
- Logs sin cuerpos sensibles ni llaves.
- Retencion por categoria y borrado verificable.
- Seudonimizacion de identificadores antes de analitica.
- Registro de consentimiento, finalidad, version y revocacion.
- Revision de anonimization: eliminar identificadores no equivale automaticamente a anonimizar.

## Human in the loop

El validador confirma evidencia y clasificacion. El revisor aprueba o rechaza recomendaciones. El propietario de datos aprueba datasets. Privacidad y seguridad aprueban usos de alto riesgo. Negocio valida resultados.

## Proveedores externos

No se envia informacion a un proveedor por defecto. Toda integracion futura necesita inventario de datos, consentimiento/base legal, contrato, residencia, retencion, redaccion/minimizacion, evaluacion de impacto y opcion de desactivacion.

## Prevencion de autonomia peligrosa

CLE no tiene credenciales de dispositivos ni herramientas de automatizacion. Sus salidas son candidatos persistidos. Un futuro copiloto solo podra consultar fuentes autorizadas y preparar propuestas; cualquier accion material requiere una identidad humana, autorizacion explicita, auditoria y mecanismo de rollback.


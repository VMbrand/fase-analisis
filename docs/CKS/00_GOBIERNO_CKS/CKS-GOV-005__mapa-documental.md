# CKS-GOV-005 Mapa documental

## Mapa de dominios

| Carpeta | Dominio | Responsable principal | Funcion |
|---|---|---|---|
| 00_GOBIERNO_CKS | Gobierno documental | Arquitecto Empresarial | Reglas, trazabilidad, riesgos y versionamiento |
| 01_EMPRESA | Empresa | Arquitecto Empresarial | Vision, modelo operativo y capacidades |
| 02_MERCADO | Mercado | Estratega Comercial | Segmentos, problemas, competencia y pricing |
| 03_CLIENTES | Clientes | Estratega Comercial | Prospectos, clientes, consentimiento y pipeline |
| 04_ENTREVISTAS | Entrevistas | Product Manager | Validacion de problema, solucion y aprendizaje |
| 05_CARTAS_INTENCION | Cartas de intencion | Estratega Comercial | Intencion comercial y soportes |
| 06_PILOTOS | Pilotos | Product Manager | Planes, ejecucion, resultados y cierre |
| 07_EVIDENCIAS | Evidencias | Arquitecto Empresarial | Soportes verificables |
| 08_FONDO_EMPRENDER | Fondo Emprender | Consultor Fondo Emprender | Plan, requisitos, metas y evidencias |
| 09_ARQUITECTURA | Arquitectura | Arquitecto de Software Enterprise | Arquitectura integral de Maximo Core |
| 10_HARDWARE | Hardware | Ingeniero Electronico | Dispositivos, firmware, pruebas y BOM |
| 11_SOFTWARE | Software | CTO | Componentes, APIs, eventos, testing y runbooks |
| 12_IA | IA | Arquitecto de IA | Modelos, datos, prompts, evaluacion y riesgos |
| 13_APP | App | Product Manager | UX, flujos, requisitos y backlog |
| 14_ROADMAP | Roadmap | Product Manager | Evolucion estrategica y priorizacion |
| 15_FINANZAS | Finanzas | CFO | Presupuesto, costos, ingresos y proyecciones |
| 16_LEGAL | Legal | Especialista en Proteccion de Datos | Datos personales, contratos y cumplimiento |
| 17_DECISIONES_ARQUITECTONICAS | Decisiones arquitectonicas | Arquitecto de Software Enterprise | ADR y decisiones tecnicas |
| 18_APRENDIZAJES | Aprendizajes | Product Manager | Lecciones y acciones derivadas |

## Relacion documental minima

```text
Entrevistas -> Aprendizajes -> Roadmap -> Arquitectura/Producto
Clientes -> Cartas de intencion -> Fondo Emprender -> Finanzas
Pilotos -> Evidencias -> Aprendizajes -> Decisiones -> Roadmap
Arquitectura -> ADR -> Software/Hardware/IA/App
Legal -> Clientes/Entrevistas/Pilotos/IA/Evidencias
```


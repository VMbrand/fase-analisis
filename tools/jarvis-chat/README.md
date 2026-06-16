# JARVIS Chat

Cliente simple para comenzar a hablar con la IA cognitiva de JARVIS.

Guia completa para IA real:

```text
docs/AI_REAL_CHAT_QUICKSTART.md
```

## Requisito

El AI Gateway debe estar arriba:

```bash
http://localhost:8087/actuator/health
```

## Terminal

```bash
python tools/jarvis-chat/chat.py
```

Comandos:

```text
/estado
/temperatura
/tools
/memoria
/salir
```

Ejemplos:

```text
Consulta el estado y dime la temperatura actual
Si la temperatura supera 30 grados, activa el ventilador
```

## Web

Opcion 1, abrir como archivo:

```text
tools/jarvis-chat/web/index.html
```

Opcion 2, servirlo localmente:

```bash
python -m http.server 8090 -d tools/jarvis-chat/web
```

Luego abre:

```text
http://localhost:8090
```

En PowerShell tambien puedes usar:

```powershell
.\tools\jarvis-chat\start-web.ps1
```

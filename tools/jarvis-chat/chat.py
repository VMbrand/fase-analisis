#!/usr/bin/env python3
"""
JARVIS Chat CLI

Small terminal client for the MVP#2 AI Gateway.

Usage:
  python tools/jarvis-chat/chat.py
  python tools/jarvis-chat/chat.py --gateway http://localhost:8087
"""

import argparse
import json
import sys
import time
import uuid
from urllib import request, error


class Terminal:
    BLUE = "\033[94m"
    GREEN = "\033[92m"
    YELLOW = "\033[93m"
    RED = "\033[91m"
    BOLD = "\033[1m"
    RESET = "\033[0m"

    @staticmethod
    def color(text, code):
        return f"{code}{text}{Terminal.RESET}"


def post_json(url, payload, timeout=180):
    body = json.dumps(payload).encode("utf-8")
    req = request.Request(
        url,
        data=body,
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with request.urlopen(req, timeout=timeout) as response:
        return json.loads(response.read().decode("utf-8"))


def get_json(url, timeout=10):
    with request.urlopen(url, timeout=timeout) as response:
        return json.loads(response.read().decode("utf-8"))


def print_status(gateway):
    try:
        health = get_json(f"{gateway}/actuator/health")
        status = health.get("status", "UNKNOWN")
        color = Terminal.GREEN if status == "UP" else Terminal.YELLOW
        print(Terminal.color(f"JARVIS Gateway: {status}", color))
        print_provider_status(gateway)
    except Exception as exc:
        print(Terminal.color(f"No pude conectar con {gateway}: {exc}", Terminal.RED))
        print("Arranca el gateway con Docker o revisa que el puerto 8087 este disponible.")
        sys.exit(1)


def print_provider_status(gateway):
    try:
        provider = get_json(f"{gateway}/api/v1/ai/providers/status")
        selected = provider.get("selectedProvider", "no reportado")
        model = provider.get("selectedModel") or "no reportado"
        selected_type = provider.get("selectedType", "no reportado")
        color = Terminal.GREEN if selected in {"openai", "ollama"} else Terminal.YELLOW
        print(Terminal.color(f"Proveedor IA: {selected} ({selected_type}) - modelo: {model}", color))

        providers = provider.get("providers") or {}
        ollama = providers.get("ollama") or {}
        if selected == "ollama":
            print(f"Ollama: {ollama.get('baseUrl', 'no reportado')} / {ollama.get('model', model)}")
            message = ollama.get("message")
            if message:
                print(Terminal.color(f"Ollama detalle: {message}", Terminal.YELLOW))
    except Exception as exc:
        print(Terminal.color(f"No pude leer proveedor IA: {exc}", Terminal.YELLOW))


def print_help():
    print()
    print(Terminal.color("Comandos rapidos", Terminal.BOLD))
    print("  /estado        Consulta estado del sistema")
    print("  /temperatura   Consulta temperatura conocida")
    print("  /tools         Lista herramientas disponibles")
    print("  /memoria       Consulta memoria de la sesion")
    print("  /provider      Muestra proveedor IA activo")
    print("  /salir         Termina la conversacion")
    print()
    print("Tambien puedes escribir natural:")
    print("  Si la temperatura supera 30 grados, activa el ventilador")
    print("  Consulta el estado y dime la temperatura actual")
    print()


def map_shortcut(message):
    shortcuts = {
        "/estado": "Consulta el estado actual del sistema",
        "/temperatura": "Consulta la temperatura actual",
        "/tools": "__TOOLS__",
        "/memoria": "__MEMORY__",
        "/provider": "__PROVIDER__",
    }
    return shortcuts.get(message.strip().lower(), message)


def print_chat_response(response):
    print()
    print(Terminal.color("JARVIS:", Terminal.GREEN), response.get("response", ""))
    print(Terminal.color(
        f"Proveedor: {response.get('provider', 'no reportado')} | Modelo: {response.get('model') or 'no reportado'}",
        Terminal.BLUE,
    ))

    attempted = response.get("attemptedProviders") or []
    if attempted:
        print(Terminal.color(f"Intentos: {', '.join(attempted)}", Terminal.BLUE))

    actions = response.get("actionsTaken") or []
    if actions:
        print(Terminal.color("Acciones:", Terminal.BLUE))
        for action in actions:
            print(f"  - {action.get('tool')}: {action.get('status')} - {action.get('message')}")
            data = action.get("data")
            if data:
                print(f"    {json.dumps(data, ensure_ascii=False)}")

    automations = response.get("automationsCreated") or []
    if automations:
        print(Terminal.color("Automatizaciones propuestas:", Terminal.BLUE))
        for automation in automations:
            print(f"  - {automation.get('name')}")
            print(f"    condition: {automation.get('condition')}")
            print(f"    action:    {automation.get('action')}")
            print(f"    dryRun:    {automation.get('dryRun')}")

    suggestions = response.get("suggestions") or []
    if suggestions:
        print(Terminal.color("Sugerencias:", Terminal.YELLOW))
        for suggestion in suggestions[:3]:
            print(f"  - {suggestion}")


def run_chat(args):
    gateway = args.gateway.rstrip("/")
    session_id = args.session or f"cli_{uuid.uuid4().hex[:8]}"

    print(Terminal.color("JARVIS CLI - MVP#2 Cognitive Gateway", Terminal.BOLD))
    print_status(gateway)
    print(f"Session: {session_id}")
    print_help()

    while True:
        try:
            user_input = input(Terminal.color("Tu > ", Terminal.BOLD)).strip()
        except (EOFError, KeyboardInterrupt):
            print("\nHasta luego.")
            return

        if not user_input:
            continue

        if user_input.lower() in {"/salir", "salir", "exit", "quit"}:
            print("Hasta luego.")
            return

        if user_input.lower() in {"/help", "/ayuda"}:
            print_help()
            continue

        mapped = map_shortcut(user_input)

        if mapped == "__TOOLS__":
            tools = get_json(f"{gateway}/api/v1/ai/tools/available")
            print(Terminal.color("Tools disponibles:", Terminal.BLUE))
            for tool in tools.get("tools", []):
                suffix = " requiere confirmacion" if tool.get("requiresConfirmation") else ""
                print(f"  - {tool.get('name')}: {tool.get('description')}{suffix}")
            continue

        if mapped == "__MEMORY__":
            memory = post_json(
                f"{gateway}/api/v1/ai/memory/query",
                {"memoryType": "STM", "query": "", "limit": 10},
            )
            print(Terminal.color("Memoria STM:", Terminal.BLUE))
            for item in memory.get("results", []):
                print(f"  - [{item.get('category')}] {item.get('content')}")
            continue

        if mapped == "__PROVIDER__":
            print_provider_status(gateway)
            continue

        payload = {
            "message": mapped,
            "sessionId": session_id,
            "userId": args.user_id,
            "role": args.role,
            "inputType": "text",
            "metadata": {
                "source": "jarvis-chat-cli",
                "clientTime": int(time.time()),
            },
        }

        try:
            response = post_json(f"{gateway}/api/v1/ai/chat", payload)
            print_chat_response(response)
        except error.HTTPError as exc:
            detail = exc.read().decode("utf-8", errors="replace")
            print(Terminal.color(f"HTTP {exc.code}: {detail}", Terminal.RED))
        except Exception as exc:
            print(Terminal.color(f"Error: {exc}", Terminal.RED))


def parse_args():
    parser = argparse.ArgumentParser(description="Talk to JARVIS AI Gateway from the terminal")
    parser.add_argument("--gateway", default="http://localhost:8087", help="AI Gateway base URL")
    parser.add_argument("--session", default=None, help="Session id to reuse memory")
    parser.add_argument("--role", default="OPERATOR", choices=["VIEWER", "OPERATOR", "ADMIN"], help="AI role")
    parser.add_argument("--user-id", type=int, default=1, help="User id")
    return parser.parse_args()


if __name__ == "__main__":
    run_chat(parse_args())

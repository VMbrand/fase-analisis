#!/bin/bash

# 
# Event Simulator CLI
# Script para facilitar la simulación de eventos sin hardware ESP32
#
# Uso:
#   ./simulate.sh clap esp32_01 5          # 5 clap events
#   ./simulate.sh motion sensor_01 3       # 3 motion events
#   ./simulate.sh temp sensor_02 10        # 10 temperature readings
#   ./simulate.sh batch clap 50            # Batch of 50 claps
#   ./simulate.sh flood motion 100 500     # Flood 100 motion events every 500ms
#

set -e

SIMULATOR_JAR="${SIMULATOR_JAR:=target/event-simulator-1.0.0-SNAPSHOT.jar}"
BACKEND_URL="${BACKEND_URL:=http://localhost:8080}"
API_KEY="${API_KEY:=}"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

show_help() {
    cat << EOF
${BLUE}🎯 Event Simulator - Fast CLI for Testing${NC}

${YELLOW}Usage:${NC}
  ./simulate.sh <command> [options]

${YELLOW}Commands:${NC}

  ${GREEN}clap${NC}          <deviceId> [count]
    Send clap detection event(s)
    Example: ./simulate.sh clap esp32_01 5

  ${GREEN}motion${NC}        <deviceId> [count]
    Send motion detection event(s)
    Example: ./simulate.sh motion sensor_01 3

  ${GREEN}temp${NC}          <deviceId> [count]
    Send temperature event(s)

  ${GREEN}button${NC}        <deviceId> [count]
    Send button press event(s)

  ${GREEN}batch${NC}         <type> <count>
    Send batch of events rapidly
    Example: ./simulate.sh batch clap 50

  ${GREEN}flood${NC}         <type> <count> <interval_ms>
    Send events in rapid succession
    Example: ./simulate.sh flood motion 100 500

  ${GREEN}register${NC}      <deviceId> <type> <location>
    Register a new device
    Example: ./simulate.sh register esp32_01 clap_detector living_room

  ${GREEN}interactive${NC}
    Start interactive CLI mode

  ${GREEN}help${NC}
    Show this help message

${YELLOW}Environment Variables:${NC}
  BACKEND_URL   - Backend URL (default: http://localhost:8080)
  API_KEY       - API Key for authentication
  SIMULATOR_JAR - Path to simulator JAR (default: target/event-simulator-1.0.0-SNAPSHOT.jar)

${YELLOW}Examples:${NC}
  # Single clap event
  ./simulate.sh clap esp32_01

  # 5 clap events in sequence
  ./simulate.sh clap esp32_01 5

  # Register device
  ./simulate.sh register esp32_01 clap_detector living_room

  # Batch of 50 events
  ./simulate.sh batch clap 50

  # Flood 100 motion events every 500ms
  ./simulate.sh flood motion 100 500

  # Interactive mode
  ./simulate.sh interactive

EOF
}

# Verificar que el JAR existe
if [ ! -f "$SIMULATOR_JAR" ]; then
    echo -e "${RED}❌ Error: Simulator JAR not found at $SIMULATOR_JAR${NC}"
    echo -e "${YELLOW}Please build it first:${NC}"
    echo "  cd tools/simulator"
    echo "  mvn clean package"
    exit 1
fi

if [ $# -eq 0 ]; then
    show_help
    exit 0
fi

COMMAND=$1
shift

case "$COMMAND" in
    interactive)
        echo -e "${BLUE}🚀 Starting Event Simulator CLI${NC}"
        echo -e "${YELLOW}Type 'help' for commands${NC}"
        java -jar "$SIMULATOR_JAR" \
            --simulator.backend-url="$BACKEND_URL" \
            --simulator.api-key="$API_KEY"
        ;;
    
    clap|motion|temp|button|batch|flood|register|heartbeat)
        # Enviar comando al simulador
        # Para MVP, ejecutar en modo no-interactivo
        echo -e "${BLUE}📡 Sending event via simulator...${NC}"
        echo -e "${YELLOW}Command: $COMMAND $@${NC}"
        
        # Crear un archivo temporal con el comando
        TEMP_CMD=$(mktemp)
        echo "$COMMAND $@" > "$TEMP_CMD"
        echo "exit" >> "$TEMP_CMD"
        
        # Ejecutar con el comando automático
        cat "$TEMP_CMD" | java -jar "$SIMULATOR_JAR" \
            --simulator.backend-url="$BACKEND_URL" \
            --simulator.api-key="$API_KEY"
        
        rm -f "$TEMP_CMD"
        
        if [ $? -eq 0 ]; then
            echo -e "${GREEN}✅ Command completed successfully${NC}"
        else
            echo -e "${RED}❌ Command failed${NC}"
            exit 1
        fi
        ;;
    
    help)
        show_help
        ;;
    
    *)
        echo -e "${RED}❌ Unknown command: $COMMAND${NC}"
        echo ""
        show_help
        exit 1
        ;;
esac

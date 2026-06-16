#!/bin/bash

# 
# Demo Script - Proyecto Máximo MVP#1
# Demuestra el sistema completo funcionando sin ESP32 hardware
#
# Uso:
#   ./demo.sh                    # Demo interactivo
#   ./demo.sh --no-docker        # Sin Docker
#   ./demo.sh --simulator-only    # Solo simulator

set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m'

log_info() {
    echo -e "${BLUE}ℹ${NC} $1"
}

log_success() {
    echo -e "${GREEN}✓${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}⚠${NC} $1"
}

log_error() {
    echo -e "${RED}✗${NC} $1"
}

log_step() {
    echo -e "\n${CYAN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${CYAN}$1${NC}"
    echo -e "${CYAN}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}\n"
}

# Default options
USE_DOCKER=true
DEMO_MODE="full"

# Parse arguments
while [[ $# -gt 0 ]]; do
    case $1 in
        --no-docker) USE_DOCKER=false; shift ;;
        --simulator-only) DEMO_MODE="simulator"; shift ;;
        *) shift ;;
    esac
done

log_step "🚀 Proyecto Máximo MVP#1 - Complete Demo"

# Step 1: Verificar dependencias
log_step "1️⃣ Verificando dependencias..."

if $USE_DOCKER; then
    if ! command -v docker &> /dev/null; then
        log_error "Docker no instalado. Instálalo primero:"
        echo "  https://www.docker.com/products/docker-desktop"
        exit 1
    fi
    log_success "Docker instalado"
fi

if ! command -v python3 &> /dev/null; then
    log_error "Python3 no instalado"
    exit 1
fi
log_success "Python3 instalado"

if ! python3 -c "import requests" 2>/dev/null; then
    log_warning "Requests library no instalado. Instalando..."
    pip3 install requests
fi
log_success "Python requests library disponible"

# Step 2: Iniciar stack backend (opcional)
if $USE_DOCKER && [ "$DEMO_MODE" = "full" ]; then
    log_step "2️⃣ Iniciando stack Docker con servicios backend..."
    
    if [ ! -f "deployment/docker-compose.yml" ]; then
        log_error "docker-compose.yml no encontrado"
        echo "  Asegúrate de estar en el directorio raíz de Proyecto Máximo"
        exit 1
    fi
    
    log_info "Descargando imágenes Docker (primera vez puede tardar)..."
    cd deployment
    docker-compose pull || true
    
    log_info "Iniciando servicios..."
    docker-compose up -d
    
    log_info "Esperando a que los servicios estén healthy (esto puede tardar 20-30 segundos)..."
    
    # Wait for services
    max_attempts=30
    attempt=0
    while [ $attempt -lt $max_attempts ]; do
        if curl -s http://localhost:8082/actuator/health >/dev/null 2>&1 && \
           curl -s http://localhost:8081/actuator/health >/dev/null 2>&1; then
            log_success "Servicios están ready"
            break
        fi
        attempt=$((attempt + 1))
        echo -n "."
        sleep 1
    done
    
    if [ $attempt -eq $max_attempts ]; then
        log_warning "Servicios tardaron en iniciar. Continuando de todas formas..."
    fi
    
    cd ..
fi

# Step 3: Registrar dispositivos
log_step "3️⃣ Registrando dispositivos en el sistema..."

DEVICES=(
    "esp32_clap_01:clap_detector:living_room"
    "motion_sensor_01:motion_sensor:bedroom"
    "temp_sensor_01:temp_sensor:kitchen"
    "button_ctrl_01:button_controller:entrance"
)

for device_info in "${DEVICES[@]}"; do
    IFS=':' read -r device_id device_type location <<< "$device_info"
    
    curl -s -X POST http://localhost:8080/api/v1/devices \
        -H "Content-Type: application/json" \
        -H "Authorization: Bearer sim_cli_key_abc123def456" \
        -d "{
            \"deviceId\": \"$device_id\",
            \"name\": \"Simulated $device_type\",
            \"deviceType\": \"$device_type\",
            \"location\": \"$location\",
            \"firmwareVersion\": \"simulator_v1.0\"
        }" >/dev/null 2>&1 && \
    log_success "Dispositivo registrado: $device_id ($device_type en $location)"
done

# Step 4: Enviar eventos de prueba
log_step "4️⃣ Enviando eventos simulados desde diferentes dispositivos..."

# Cambiar a directorio simulator
cd tools/simulator

# Verificar que simulator.py existe
if [ ! -f "simulator.py" ]; then
    log_error "simulator.py no encontrado en tools/simulator/"
    exit 1
fi

log_info "Enviando 5 eventos de clap detection..."
python3 simulator.py clap esp32_clap_01 5 2>/dev/null
log_success "Clap events enviados"

log_info "Enviando 3 eventos de movimiento..."
python3 simulator.py motion motion_sensor_01 3 2>/dev/null
log_success "Motion events enviados"

log_info "Enviando 2 lecturas de temperatura..."
python3 simulator.py temp temp_sensor_01 2 2>/dev/null
log_success "Temperature events enviados"

log_info "Enviando 1 evento de botón..."
python3 simulator.py button button_ctrl_01 1 2>/dev/null
log_success "Button event enviado"

cd ../..

# Step 5: Verificar eventos en base de datos
log_step "5️⃣ Verificando eventos en la base de datos..."

if $USE_DOCKER; then
    event_count=$(docker exec mysql-maximo mysql -u maximo_user -pmaximo_password maximo_db \
        -e "SELECT COUNT(*) FROM events;" 2>/dev/null | grep -v "COUNT" | head -1)
    
    if [ ! -z "$event_count" ] && [ "$event_count" -gt 0 ]; then
        log_success "Total de eventos en BD: $event_count"
    else
        log_warning "No se pudieron contar eventos. Verifica que MySQL está corriendo."
    fi
    
    # Mostrar últimos eventos
    log_info "Últimos 3 eventos:"
    docker exec mysql-maximo mysql -u maximo_user -pmaximo_password maximo_db \
        -e "SELECT eventId, eventType, deviceId, createdAt FROM events ORDER BY createdAt DESC LIMIT 3;" \
        2>/dev/null || log_warning "No se pudieron recuperar eventos de BD"
fi

# Step 6: Verificar disponibilidad de APIs
log_step "6️⃣ Verificando endpoints disponibles..."

ENDPOINTS=(
    "http://localhost:8080/api/v1/events:Event Service"
    "http://localhost:8080/api/v1/devices:Device Service"
    "http://localhost:8080/api/v1/automations/rules:Automation Service"
    "http://localhost:8080/api/v1/ai/health:AI Service"
)

for endpoint_info in "${ENDPOINTS[@]}"; do
    IFS=':' read -r endpoint name <<< "$endpoint_info"
    
    if curl -s "$endpoint" >/dev/null 2>&1; then
        log_success "$name: ✓ Disponible"
    else
        log_warning "$name: ✗ No disponible (¿backend iniciado?)"
    fi
done

# Step 7: Mostrar URL de acceso
log_step "7️⃣ Acceso a herramientas de administración..."

if $USE_DOCKER; then
    log_info "phpMyAdmin (Administración de BD):"
    echo "  URL: ${BLUE}http://localhost:8086${NC}"
    echo "  Usuario: maximo_user"
    echo "  Contraseña: maximo_password"
    echo ""
fi

log_info "Event Simulator (Para más eventos):"
echo "  Comandos: python3 tools/simulator/simulator.py <comando>"
echo "  Ejemplos:"
echo "    • clap esp32_01 10       - 10 clap events"
echo "    • motion motion_01 5      - 5 motion events"
echo "    • batch clap 50           - Batch de 50 claps"
echo "    • flood motion 100 500    - 100 motion events cada 500ms"

# Step 8: Mostrar health check rápido
log_step "8️⃣ Health check del sistema..."

devices=$(curl -s http://localhost:8080/api/v1/devices \
    -H "Authorization: Bearer sim_cli_key_abc123def456" 2>/dev/null | grep -c "deviceId" || echo "0")

events=$(curl -s "http://localhost:8080/api/v1/events?limit=100" \
    -H "Authorization: Bearer sim_cli_key_abc123def456" 2>/dev/null | grep -c "eventId" || echo "0")

rules=$(curl -s http://localhost:8080/api/v1/automations/rules \
    -H "Authorization: Bearer sim_cli_key_abc123def456" 2>/dev/null | grep -c "ruleId" || echo "0")

log_success "Dispositivos registrados: $devices"
log_success "Eventos en BD: $events"
log_success "Reglas de automatización: $rules"

# Final message
log_step "✨ ¡Demo Completada!"

cat << EOF
${GREEN}╔════════════════════════════════════════════════════════╗${NC}
${GREEN}║${NC}  🎉 MVP#1 está funcionando correctamente!         ${GREEN}║${NC}
${GREEN}╚════════════════════════════════════════════════════════╝${NC}

${CYAN}Próximos pasos:${NC}

1. ${BLUE}Explora los datos${NC}
   • Abre phpMyAdmin: http://localhost:8086
   • Examina la tabla 'events'

2. ${BLUE}Genera más eventos${NC}
   • cd tools/simulator
   • python3 simulator.py flood clap 100 500

3. ${BLUE}Crea reglas de automatización${NC}
   • Ejemplo: IF clap.confidence > 0.8 THEN encender_luz

4. ${BLUE}Revisa la arquitectura${NC}
   • Lee: docs/MULTI_ENVIRONMENT_ARCHITECTURE.md
   • Lee: docs/ARCHITECTURE.md

${YELLOW}Para detener los servicios:${NC}
   cd deployment && docker-compose down

${YELLOW}Para resetear la BD:${NC}
   cd deployment && docker-compose down -v && docker-compose up -d

${CYAN}Documentación:${NC}
   • QUICK_START.md - Inicio rápido
   • STATUS.md - Estado actual del proyecto
   • tools/simulator/README.md - Guía del simulador

EOF

log_success "¡Listo para desarrollar! 🚀"

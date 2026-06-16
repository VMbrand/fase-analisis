#!/usr/bin/env python3
"""
Event Simulator CLI - Python Implementation

Fast way to generate and send test events without hardware.

Usage:
    python simulator.py clap esp32_01 5
    python simulator.py motion sensor_01 3
    python simulator.py batch clap 50
    python simulator.py flood motion 100 500
    python simulator.py interactive
"""

import os
import sys
import json
import time
import argparse
import uuid
from datetime import datetime
import requests
from typing import Dict, Optional, Any

# Configuration
BACKEND_URL = os.getenv("BACKEND_URL", "http://localhost:8080")
API_KEY = os.getenv("API_KEY", "")

# Colors for terminal
class Colors:
    HEADER = '\033[95m'
    BLUE = '\033[94m'
    CYAN = '\033[96m'
    GREEN = '\033[92m'
    YELLOW = '\033[93m'
    RED = '\033[91m'
    ENDC = '\033[0m'
    BOLD = '\033[1m'
    UNDERLINE = '\033[4m'

def colored(text: str, color: str) -> str:
    """Return colored text for terminal output"""
    return f"{color}{text}{Colors.ENDC}"

class EventGenerator:
    """Generate simulated events"""
    
    @staticmethod
    def generate_clap_event(device_id: str) -> Dict[str, Any]:
        """Generate a clap detection event"""
        import random
        return {
            "eventId": f"evt_{int(time.time() * 1000)}_{uuid.uuid4().hex[:8]}",
            "deviceId": device_id,
            "deviceType": "clap_detector",
            "eventType": "sound.clap_detected",
            "payload": json.dumps({
                "confidence": round(0.7 + random.random() * 0.3, 2),
                "frequency": round(400 + random.random() * 200, 1),
                "amplitude": round(0.6 + random.random() * 0.4, 2),
                "patternDetected": "single_clap"
            }),
            "metadata": json.dumps({
                "location": "living_room",
                "batteryLevel": 85 + int(random.random() * 15),
                "signalStrength": -45 - int(random.random() * 30)
            }),
            "timestamp": datetime.utcnow().isoformat() + "Z",
            "source": "simulator_clap_generator"
        }
    
    @staticmethod
    def generate_motion_event(device_id: str) -> Dict[str, Any]:
        """Generate a motion detection event"""
        import random
        return {
            "eventId": f"evt_{int(time.time() * 1000)}_{uuid.uuid4().hex[:8]}",
            "deviceId": device_id,
            "deviceType": "motion_sensor",
            "eventType": "motion.detected",
            "payload": json.dumps({
                "motionDetected": random.random() > 0.3,
                "motionIndex": round(0.5 + random.random() * 0.5, 2),
                "durationMs": int(100 + random.random() * 5000)
            }),
            "metadata": json.dumps({
                "location": "bedroom",
                "sensitivity": "medium"
            }),
            "timestamp": datetime.utcnow().isoformat() + "Z",
            "source": "simulator_motion_generator"
        }
    
    @staticmethod
    def generate_temperature_event(device_id: str) -> Dict[str, Any]:
        """Generate a temperature reading event"""
        import random
        temp = round(15 + random.random() * 30, 1)
        humidity = round(30 + random.random() * 50, 1)
        
        return {
            "eventId": f"evt_{int(time.time() * 1000)}_{uuid.uuid4().hex[:8]}",
            "deviceId": device_id,
            "deviceType": "temp_sensor",
            "eventType": "temperature.changed",
            "payload": json.dumps({
                "temperature": temp,
                "humidity": humidity,
                "unit": "celsius"
            }),
            "metadata": json.dumps({
                "location": "kitchen",
                "sensorType": "DHT22"
            }),
            "timestamp": datetime.utcnow().isoformat() + "Z",
            "source": "simulator_temp_generator"
        }
    
    @staticmethod
    def generate_button_event(device_id: str) -> Dict[str, Any]:
        """Generate a button press event"""
        import random
        press_duration = int(100 + random.random() * 5000)
        press_type = "long_press" if press_duration > 1000 else "short_press"
        
        return {
            "eventId": f"evt_{int(time.time() * 1000)}_{uuid.uuid4().hex[:8]}",
            "deviceId": device_id,
            "deviceType": "button_controller",
            "eventType": "button.pressed",
            "payload": json.dumps({
                "button": "btn1",
                "pressType": press_type,
                "durationMs": press_duration
            }),
            "metadata": json.dumps({
                "location": "entrance"
            }),
            "timestamp": datetime.utcnow().isoformat() + "Z",
            "source": "simulator_button_generator"
        }

class EventClient:
    """Send events to backend"""
    
    def __init__(self, backend_url: str = BACKEND_URL, api_key: str = API_KEY):
        self.backend_url = backend_url
        self.api_key = api_key
        self.headers = {
            "Content-Type": "application/json"
        }
        if api_key:
            self.headers["Authorization"] = f"Bearer {api_key}"
    
    def send_event(self, event: Dict[str, Any]) -> bool:
        """Send event to backend"""
        try:
            response = requests.post(
                f"{self.backend_url}/api/v1/events",
                json=event,
                headers=self.headers,
                timeout=5
            )
            
            if response.status_code in [200, 201]:
                print(colored(f"  ✓ Event sent: {event['eventId']}", Colors.GREEN))
                return True
            else:
                print(colored(f"  ✗ Error: {response.status_code} - {response.text}", Colors.RED))
                return False
        except Exception as ex:
            print(colored(f"  ✗ Connection error: {str(ex)}", Colors.RED))
            return False
    
    def register_device(self, device_id: str, device_type: str, location: str) -> bool:
        """Register a device"""
        try:
            device_data = {
                "deviceId": device_id,
                "name": f"Simulated {device_type} #{device_id[-3:]}",
                "deviceType": device_type,
                "location": location,
                "firmwareVersion": "simulator_v1.0"
            }
            
            response = requests.post(
                f"{self.backend_url}/api/v1/devices",
                json=device_data,
                headers=self.headers,
                timeout=5
            )
            
            if response.status_code in [200, 201]:
                print(colored(f"  ✓ Device registered: {device_id}", Colors.GREEN))
                return True
            else:
                print(colored(f"  ✗ Error: {response.status_code}", Colors.RED))
                return False
        except Exception as ex:
            print(colored(f"  ✗ Error: {str(ex)}", Colors.RED))
            return False

def cmd_clap(args):
    """Send clap events"""
    device_id = args.device_id
    count = args.count or 1
    
    print(colored(f"\n🎯 Sending {count} clap event(s) from {device_id}", Colors.CYAN))
    
    client = EventClient()
    for i in range(count):
        event = EventGenerator.generate_clap_event(device_id)
        client.send_event(event)
        
        if i < count - 1:
            time.sleep(0.5)

def cmd_motion(args):
    """Send motion events"""
    device_id = args.device_id
    count = args.count or 1
    
    print(colored(f"\n🎯 Sending {count} motion event(s) from {device_id}", Colors.CYAN))
    
    client = EventClient()
    for i in range(count):
        event = EventGenerator.generate_motion_event(device_id)
        client.send_event(event)
        
        if i < count - 1:
            time.sleep(0.5)

def cmd_temp(args):
    """Send temperature events"""
    device_id = args.device_id
    count = args.count or 1
    
    print(colored(f"\n🎯 Sending {count} temperature event(s) from {device_id}", Colors.CYAN))
    
    client = EventClient()
    for i in range(count):
        event = EventGenerator.generate_temperature_event(device_id)
        client.send_event(event)
        
        if i < count - 1:
            time.sleep(0.5)

def cmd_button(args):
    """Send button events"""
    device_id = args.device_id
    count = args.count or 1
    
    print(colored(f"\n🎯 Sending {count} button event(s) from {device_id}", Colors.CYAN))
    
    client = EventClient()
    for i in range(count):
        event = EventGenerator.generate_button_event(device_id)
        client.send_event(event)
        
        if i < count - 1:
            time.sleep(0.5)

def cmd_batch(args):
    """Send batch of events"""
    event_type = args.type.lower()
    count = args.count
    device_id = f"sim_{event_type}_01"
    
    print(colored(f"\n📦 Sending batch of {count} {event_type} events", Colors.CYAN))
    
    client = EventClient()
    generator_map = {
        "clap": EventGenerator.generate_clap_event,
        "motion": EventGenerator.generate_motion_event,
        "temp": EventGenerator.generate_temperature_event,
        "button": EventGenerator.generate_button_event,
    }
    
    if event_type not in generator_map:
        print(colored(f"Unknown event type: {event_type}", Colors.RED))
        return
    
    generator = generator_map[event_type]
    for i in range(count):
        event = generator(device_id)
        client.send_event(event)
        print(f"  {i+1}/{count}", end="\r")
        
        if i < count - 1:
            time.sleep(0.2)
    
    print(colored(f"\n✅ Batch complete!", Colors.GREEN))

def cmd_flood(args):
    """Flood with rapid events"""
    event_type = args.type.lower()
    count = args.count
    interval = args.interval / 1000.0
    device_id = f"flood_{event_type}"
    
    print(colored(f"\n⚡ Flooding {count} {event_type} events every {args.interval}ms", Colors.CYAN))
    
    client = EventClient()
    generator_map = {
        "clap": EventGenerator.generate_clap_event,
        "motion": EventGenerator.generate_motion_event,
        "temp": EventGenerator.generate_temperature_event,
        "button": EventGenerator.generate_button_event,
    }
    
    if event_type not in generator_map:
        print(colored(f"Unknown event type: {event_type}", Colors.RED))
        return
    
    generator = generator_map[event_type]
    for i in range(count):
        event = generator(device_id)
        client.send_event(event)
        print(f"  Progress: {i+1}/{count}", end="\r")
        
        if i < count - 1:
            time.sleep(interval)
    
    print(colored(f"\n✅ Flood complete!", Colors.GREEN))

def cmd_register(args):
    """Register a device"""
    device_id = args.device_id
    device_type = args.device_type
    location = args.location
    
    print(colored(f"\n📝 Registering device: {device_id}", Colors.CYAN))
    
    client = EventClient()
    client.register_device(device_id, device_type, location)

def main():
    parser = argparse.ArgumentParser(
        prog="simulator.py",
        description=colored("🎯 Event Simulator - Test without ESP32", Colors.BOLD),
        formatter_class=argparse.RawDescriptionHelpFormatter,
        epilog="""
Examples:
  python simulator.py clap esp32_01            # Send 1 clap
  python simulator.py clap esp32_01 5          # Send 5 claps
  python simulator.py motion sensor_01 3       # Send 3 motion events
  python simulator.py batch clap 50            # Batch of 50 claps
  python simulator.py flood motion 100 500     # Flood 100 motion events every 500ms
  python simulator.py register esp32_01 clap_detector living_room

Environment Variables:
  BACKEND_URL  - Backend URL (default: http://localhost:8080)
  API_KEY      - API key (optional; no default)
        """
    )
    
    subparsers = parser.add_subparsers(dest="command", help="Commands")
    
    # clap
    clap_parser = subparsers.add_parser("clap", help="Send clap events")
    clap_parser.add_argument("device_id", help="Device ID")
    clap_parser.add_argument("count", type=int, nargs="?", default=1, help="Number of events")
    clap_parser.set_defaults(func=cmd_clap)
    
    # motion
    motion_parser = subparsers.add_parser("motion", help="Send motion events")
    motion_parser.add_argument("device_id", help="Device ID")
    motion_parser.add_argument("count", type=int, nargs="?", default=1, help="Number of events")
    motion_parser.set_defaults(func=cmd_motion)
    
    # temp
    temp_parser = subparsers.add_parser("temp", help="Send temperature events")
    temp_parser.add_argument("device_id", help="Device ID")
    temp_parser.add_argument("count", type=int, nargs="?", default=1, help="Number of events")
    temp_parser.set_defaults(func=cmd_temp)
    
    # button
    button_parser = subparsers.add_parser("button", help="Send button events")
    button_parser.add_argument("device_id", help="Device ID")
    button_parser.add_argument("count", type=int, nargs="?", default=1, help="Number of events")
    button_parser.set_defaults(func=cmd_button)
    
    # batch
    batch_parser = subparsers.add_parser("batch", help="Send batch of events")
    batch_parser.add_argument("type", help="Event type: clap, motion, temp, button")
    batch_parser.add_argument("count", type=int, help="Number of events")
    batch_parser.set_defaults(func=cmd_batch)
    
    # flood
    flood_parser = subparsers.add_parser("flood", help="Flood with rapid events")
    flood_parser.add_argument("type", help="Event type: clap, motion, temp, button")
    flood_parser.add_argument("count", type=int, help="Number of events")
    flood_parser.add_argument("interval", type=int, help="Interval in milliseconds")
    flood_parser.set_defaults(func=cmd_flood)
    
    # register
    register_parser = subparsers.add_parser("register", help="Register a device")
    register_parser.add_argument("device_id", help="Device ID")
    register_parser.add_argument("device_type", help="Device type (e.g., clap_detector)")
    register_parser.add_argument("location", help="Location (e.g., living_room)")
    register_parser.set_defaults(func=cmd_register)
    
    args = parser.parse_args()
    
    if not args.command:
        parser.print_help()
        return
    
    if hasattr(args, 'func'):
        args.func(args)

if __name__ == "__main__":
    main()

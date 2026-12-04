#!/usr/bin/env bash
# NEXUS REBOOT X — Script Opcional ADB / Shizuku (Sem Root)
# Alvo de referência: Moto E40 (Android 11+)
# Execute via PC com Depuração USB ou via Shizuku autorizado.

set -euo pipefail

echo "[1/4] Verificando dispositivo conectado..."
adb devices

echo "[2/4] Reduzindo duração de animações do sistema (0.5x para resposta mais rápida)..."
adb shell settings put global window_animation_scale 0.5
adb shell settings put global transition_animation_scale 0.5
adb shell settings put global animator_duration_scale 0.5

echo "[3/4] Lendo estado real de bateria e temperatura..."
adb shell dumpsys battery

echo "[4/4] Para restaurar animações originais (1.0x), execute:"
echo "adb shell settings put global window_animation_scale 1.0"

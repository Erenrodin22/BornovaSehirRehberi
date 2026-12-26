#!/usr/bin/env bash
# EgeDers Teslim Paketi Oluşturucu (Linux / macOS)
# Kullanım: ./scripts/paketle_egeders.sh 05210000111_05210000222

set -euo pipefail

ZIP_NAME="${1:-OgrenciNo1_OgrenciNo2}.zip"
ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

cd "$ROOT_DIR/.."
zip -r "$ROOT_DIR/$ZIP_NAME" "$(basename "$ROOT_DIR")" \
  -x "*/build/*" "*/.gradle/*" "*/.idea/*" "*/local.properties" "*/.git/*" "*.apk" "*.zip"

echo "Hazır! EgeDers'e yüklenmeye hazır temiz teslim dosyası: $ROOT_DIR/$ZIP_NAME"

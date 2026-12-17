#!/bin/bash
set -euo pipefail

bash "$(dirname "$0")/add_mono_repository.sh"
sudo apt-get install -y \
  mono-complete \
  mono-roslyn \
  msbuild

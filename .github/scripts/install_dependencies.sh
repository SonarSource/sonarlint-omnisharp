#!/bin/bash
set -euo pipefail

sudo apt-get update && \
  sudo apt-get install -y ca-certificates gnupg && \
  curl -fsSL "https://keyserver.ubuntu.com/pks/lookup?op=get&search=0x3FA7E0328081BFF6A14DA29AA6A19B38D3D831EF" | sudo gpg --batch --yes --dearmor -o /usr/share/keyrings/mono-official-archive-keyring.gpg && \
  sudo sh -c 'echo "deb [signed-by=/usr/share/keyrings/mono-official-archive-keyring.gpg] https://download.mono-project.com/repo/ubuntu stable-focal main" > /etc/apt/sources.list.d/mono-official-stable.list' && \
  sudo apt-get update && \
  sudo apt-get install -y \
    mono-complete \
    mono-roslyn \
    msbuild

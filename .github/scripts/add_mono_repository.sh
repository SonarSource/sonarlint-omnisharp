#!/bin/bash
set -euo pipefail

MONO_KEY_FINGERPRINT=3FA7E0328081BFF6A14DA29AA6A19B38D3D831EF
MONO_KEYRING=/usr/share/keyrings/mono-official-archive-keyring.gpg

curl -fsSL "https://keyserver.ubuntu.com/pks/lookup?op=get&search=0x${MONO_KEY_FINGERPRINT}" \
  | sudo gpg --batch --yes --dearmor -o "$MONO_KEYRING"

echo "deb [signed-by=${MONO_KEYRING}] https://download.mono-project.com/repo/ubuntu stable-focal main" \
  | sudo tee /etc/apt/sources.list.d/mono-official-stable.list

# Ubuntu 26.04 ships Mono 6.14 without MSBuild, so all Mono packages must come from mono-project.com,
# except libgdiplus: its mono-project.com build needs libtiff5, which Ubuntu 26.04 no longer has
sudo tee /etc/apt/preferences.d/mono-official-stable <<'EOF'
Package: libgdiplus
Pin: origin download.mono-project.com
Pin-Priority: -1

Package: *
Pin: origin download.mono-project.com
Pin-Priority: 1001
EOF

sudo apt-get update

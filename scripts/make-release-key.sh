#!/usr/bin/env bash
# Creates the release signing key for DroneSide and prints what to paste into the Forgejo secrets.
# Run it once. Keep the keystore somewhere safe and backed up: every future release must be signed
# with it, or the app's updater can't install the new version over the old one.
set -euo pipefail

out="${1:-$HOME/.droneside/release.jks}"
alias="droneside"
if [ -e "$out" ]; then
  echo "$out already exists; not overwriting it." >&2
  exit 1
fi
mkdir -p "$(dirname "$out")"
chmod 700 "$(dirname "$out")"

keytool=${JAVA_HOME:+$JAVA_HOME/bin/}keytool
# keytool prompts for the keystore and key passwords itself.
"$keytool" -genkeypair -v -keystore "$out" -alias "$alias" -keyalg RSA -keysize 4096 -validity 10000 \
  -dname "CN=DroneSide, O=DroneSide"
chmod 600 "$out"

cat <<EOF

Keystore: $out (back it up)

Add these repository secrets in Forgejo (funkynerd/droneside › Settings › Actions › Secrets):
  DRONESIDE_KEYSTORE_B64       the base64 below (one line)
  DRONESIDE_KEYSTORE_PASSWORD  the keystore password you just set
  DRONESIDE_KEY_ALIAS          $alias
  DRONESIDE_KEY_PASSWORD       the key password (same as the keystore password unless you set another)

DRONESIDE_KEYSTORE_B64:
$(base64 -w0 "$out")
EOF

#!/usr/bin/env bash
# Signs an official Tankobun release APK with the release key.
#
#   sign-release-apk.sh check-key
#       Confirms that the keystore holds the expected release key and prints its alias.
#   sign-release-apk.sh sign <unsigned.apk> <signed.apk>
#       Aligns, signs and verifies the APK.
#
# Environment:
#   KEYSTORE_PATH          keystore file (PKCS12 or JKS)
#   STORE_PASSWORD         keystore password
#   KEY_ALIAS              optional; defaults to the keystore's only private key
#   KEY_PASSWORD           optional; defaults to STORE_PASSWORD
#   EXPECTED_CERT_SHA256   SHA-256 of the release certificate; any other key is refused
#
# zipalign and apksigner from Android Build Tools 36, and keytool from Java 21, must be on PATH.
set -euo pipefail

: "${KEYSTORE_PATH:?KEYSTORE_PATH is required}"
: "${STORE_PASSWORD:?STORE_PASSWORD is required}"
KEY_ALIAS="${KEY_ALIAS:-}"
KEY_PASSWORD="${KEY_PASSWORD:-}"
export STORE_PASSWORD KEY_PASSWORD

# Messages go to stderr so they survive command substitution; Actions reads annotations there too.
error() {
  if [[ -n "${GITHUB_ACTIONS:-}" ]]; then
    echo "::error title=Release signing::$*" >&2
  else
    echo "error: $*" >&2
  fi
  exit 1
}

normalize_sha256() {
  tr -d ': ' <<<"$1" | tr 'A-F' 'a-f'
}

EXPECTED_CERT_SHA256="$(normalize_sha256 "${EXPECTED_CERT_SHA256:-}")"

keytool_en() {
  keytool -J-Duser.language=en -J-Duser.country=US "$@"
}

resolve_alias() {
  if [[ -n "$KEY_ALIAS" ]]; then
    echo "$KEY_ALIAS"
    return
  fi
  local listing aliases count
  if ! listing="$(keytool_en -list -keystore "$KEYSTORE_PATH" -storepass:env STORE_PASSWORD 2>&1)"; then
    error "Could not open the keystore: $(tail -n 1 <<<"$listing")"
  fi
  aliases="$(awk -F', ' '/PrivateKeyEntry/ { print $1 }' <<<"$listing")"
  count="$(grep -c . <<<"$aliases" || true)"
  [[ "$count" -eq 1 ]] || error "The keystore has $count private keys. Set the key alias secret to choose one."
  echo "$aliases"
}

cert_sha256() {
  local alias="$1" der
  der="$(mktemp)"
  if ! keytool_en -exportcert -keystore "$KEYSTORE_PATH" -storepass:env STORE_PASSWORD \
      -alias "$alias" -file "$der" >/dev/null 2>"$der.log"; then
    error "Could not read the certificate for alias '$alias': $(tail -n 1 "$der.log")"
  fi
  sha256sum "$der" | cut -d' ' -f1
  rm -f "$der" "$der.log"
}

check_key() {
  local alias digest
  alias="$(resolve_alias)"
  digest="$(cert_sha256 "$alias")"
  [[ -n "$EXPECTED_CERT_SHA256" ]] ||
    error "The release certificate is not pinned. The keystore certificate is $digest; save it as the TANKOBUN_RELEASE_CERT_SHA256 repository variable if this is the release key."
  [[ "$digest" == "$EXPECTED_CERT_SHA256" ]] ||
    error "The keystore certificate ($digest) is not the release certificate ($EXPECTED_CERT_SHA256)."
  echo "Keystore holds the release key (alias '$alias', SHA-256 $digest)." >&2
  echo "$alias"
}

sign_apk() {
  local unsigned="$1" signed="$2" alias work key_pass_env
  [[ -f "$unsigned" ]] || error "APK not found: $unsigned"
  alias="$(check_key)"
  key_pass_env="KEY_PASSWORD"
  [[ -n "$KEY_PASSWORD" ]] || key_pass_env="STORE_PASSWORD"

  work="$(mktemp -d)"
  zipalign -f -P 16 4 "$unsigned" "$work/aligned.apk"
  apksigner sign \
    --ks "$KEYSTORE_PATH" --ks-pass env:STORE_PASSWORD \
    --ks-key-alias "$alias" --key-pass "env:$key_pass_env" \
    --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true \
    --out "$signed" "$work/aligned.apk"
  rm -rf "$work"

  zipalign -c -P 16 4 "$signed" >/dev/null || error "Signed APK is not aligned."
  local range min max report
  for range in "29 32" "33 36"; do
    read -r min max <<<"$range"
    report="$(apksigner verify --min-sdk-version "$min" --max-sdk-version "$max" --print-certs "$signed" 2>/dev/null)" ||
      error "apksigner verify failed for API $min-$max."
    grep -q "Signer #1 certificate SHA-256 digest: $EXPECTED_CERT_SHA256" <<<"$report" ||
      error "API $min-$max: APK is not signed by the release key."
    [[ "$(grep -c '^Signer #[0-9]* certificate SHA-256' <<<"$report")" -eq 1 ]] ||
      error "API $min-$max: unexpected number of signers."
  done
  echo "Signed and verified $signed for API 29-36 with $EXPECTED_CERT_SHA256." >&2
}

case "${1:-}" in
  check-key) check_key ;;
  sign)
    [[ $# -eq 3 ]] || error "usage: $0 sign <unsigned.apk> <signed.apk>"
    sign_apk "$2" "$3"
    ;;
  *) error "usage: $0 check-key | sign <unsigned.apk> <signed.apk>" ;;
esac

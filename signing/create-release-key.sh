#!/usr/bin/env bash
# Creates the Tankobun release key on this computer and, optionally, stores it in the
# GitHub repository secrets used by the Release APK workflow.
#
#   signing/create-release-key.sh [--set-secrets]
#
#   --set-secrets   Save the keystore, password, alias and certificate fingerprint to GitHub
#                   with the gh CLI (repository: $TANKOBUN_REPO, default Tankobun/Tankobun).
#
# The private key never leaves this computer except through the gh upload. GitHub secrets
# cannot be read back, so keep the output folder in at least two safe places.
set -euo pipefail

repo="${TANKOBUN_REPO:-Tankobun/Tankobun}"
alias_name="tankobun-release"
set_secrets=false
while (( $# )); do
  case "$1" in
    --set-secrets) set_secrets=true ;;
    -h|--help) sed -n '2,11p' "$0"; exit 0 ;;
    *) echo "Unknown option: $1" >&2; exit 2 ;;
  esac
  shift
done

out_dir="${TANKOBUN_SIGNING_DIR:-$HOME/tankobun-signing/$(date +%Y-%m-%d)}"
keystore="$out_dir/tankobun-release.p12"
[[ ! -e "$keystore" ]] || { echo "$keystore already exists; refusing to overwrite it." >&2; exit 1; }
command -v keytool >/dev/null || { echo "keytool (Java 21) is required." >&2; exit 1; }
if $set_secrets; then
  command -v gh >/dev/null || { echo "gh is required for --set-secrets." >&2; exit 1; }
  gh auth status >/dev/null 2>&1 || { echo "Run 'gh auth login' first." >&2; exit 1; }
fi

umask 077
mkdir -p "$out_dir"
STORE_PASSWORD="$(od -An -N24 -tx1 /dev/urandom | tr -d ' \n')"
export STORE_PASSWORD
printf '%s' "$STORE_PASSWORD" > "$out_dir/store-password.txt"

keytool -J-Duser.language=en -genkeypair -storetype PKCS12 -keystore "$keystore" \
  -storepass:env STORE_PASSWORD -keypass:env STORE_PASSWORD -alias "$alias_name" \
  -keyalg RSA -keysize 4096 -validity 10950 -dname "CN=Tankobun, O=Tankobun" >/dev/null
cert_sha256="$(keytool -J-Duser.language=en -exportcert -keystore "$keystore" \
  -storepass:env STORE_PASSWORD -alias "$alias_name" 2>/dev/null | sha256sum | cut -d' ' -f1)"

cat > "$out_dir/README.txt" <<EOF
Tankobun release key, created $(date -u +%Y-%m-%dT%H:%MZ)
Keystore: tankobun-release.p12 (PKCS12)
Alias: $alias_name
Password: store-password.txt (key password is the same)
Certificate SHA-256: $cert_sha256

Every future release must be signed with this key. GitHub secrets cannot be read back,
so this folder is the only copy: keep it in a password manager and on a second device.
EOF

if $set_secrets; then
  base64 < "$keystore" | tr -d '\n' | gh secret set TANKOBUN_RELEASE_KEYSTORE_BASE64 -R "$repo"
  printf '%s' "$STORE_PASSWORD" | gh secret set TANKOBUN_RELEASE_STORE_PASSWORD -R "$repo"
  printf '%s' "$STORE_PASSWORD" | gh secret set TANKOBUN_RELEASE_KEY_PASSWORD -R "$repo"
  gh secret set TANKOBUN_RELEASE_KEY_ALIAS -R "$repo" --body "$alias_name"
  gh variable set TANKOBUN_RELEASE_CERT_SHA256 -R "$repo" --body "$cert_sha256"
  echo "Saved the signing secrets and the TANKOBUN_RELEASE_CERT_SHA256 variable to $repo."
  names="$(gh secret list -R "$repo"; gh variable list -R "$repo")"
  grep -q '^ANILIST_CLIENT_ID\b' <<<"$names" ||
    echo "Also add the AniList client id: gh secret set ANILIST_CLIENT_ID -R $repo"
fi

cat <<EOF

Release key created in $out_dir
Certificate SHA-256: $cert_sha256

Back up that folder now (password manager and a second device). Without it, a lost
GitHub repository or account means every user has to reinstall again.
EOF
if ! $set_secrets; then
  cat <<EOF
To save it in GitHub later:
  base64 < "$keystore" | tr -d '\n' | gh secret set TANKOBUN_RELEASE_KEYSTORE_BASE64 -R $repo
  gh secret set TANKOBUN_RELEASE_STORE_PASSWORD -R $repo < "$out_dir/store-password.txt"
  gh secret set TANKOBUN_RELEASE_KEY_ALIAS -R $repo --body $alias_name
  gh variable set TANKOBUN_RELEASE_CERT_SHA256 -R $repo --body $cert_sha256
EOF
fi

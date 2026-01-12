#!/usr/bin/env bash

# init-smocker-mocks.sh
# ---------------------
# Create a set of mocks inside a running Smocker instance (admin UI and mock API)
# - SMOCKER_URL is the admin/config UI (where we POST mocks)
# - MOCK_API_URL is the mock server address (where your app calls)
#
# The script will:
#  1. Wait for Smocker to be ready
#  2. Reset existing mocks
#  3. Upload mocks from the `smocker-data/mocks/` directory (one file per mock)
#  4. Verify registration and print a short summary
#
# Usage:
#   ./init-smocker-mocks.sh [mocks-directory]

set -euo pipefail

SMOCKER_URL="http://localhost:8181"   # Smocker admin/config UI
MOCK_API_URL="http://localhost:8180"  # Smocker mock server (where your app should call)
DEFAULT_MOCKS_DIR="smocker-data/mocks"

# Allow override of mocks directory via first CLI arg
MOCKS_DIR="${1:-$DEFAULT_MOCKS_DIR}"

if [ ! -d "${MOCKS_DIR}" ]; then
  echo "[ERR ] Mocks directory not found: ${MOCKS_DIR}"
  echo "Usage: $0 [mocks-directory]"
  exit 1
fi

# Timeouts / retries
WAIT_POLL_SECS=1
WAIT_MAX_SECS=30

# Helpers for colored output (optional)
info() { printf "\033[1;34m[INFO]\033[0m %s\n" "$*"; }
ok()   { printf "\033[1;32m[ OK ]\033[0m %s\n" "$*"; }
warn() { printf "\033[1;33m[WARN]\033[0m %s\n" "$*"; }
err()  { printf "\033[1;31m[ERR ]\033[0m %s\n" "$*"; }

wait_for_smocker() {
  info "Waiting up to ${WAIT_MAX_SECS}s for Smocker admin at ${SMOCKER_URL}..."
  local elapsed=0
  until curl -s "${SMOCKER_URL}/version" > /dev/null 2>&1; do
    sleep ${WAIT_POLL_SECS}
    elapsed=$((elapsed + WAIT_POLL_SECS))
    if [ ${elapsed} -ge ${WAIT_MAX_SECS} ]; then
      err "Smocker did not become ready within ${WAIT_MAX_SECS}s"
      return 1
    fi
  done
  ok "Smocker is ready"
}

reset_mocks() {
  info "Resetting existing mocks (admin: ${SMOCKER_URL}/reset)"
  curl -s -X POST "${SMOCKER_URL}/reset" > /dev/null || true
  ok "Reset complete"
}

post_mock_file() {
  local file="$1"
  local content_type
  case "${file##*.}" in
    json) content_type="application/json" ;;
    yaml|yml) content_type="application/yaml" ;;
    *) content_type="application/octet-stream" ;;
  esac

  info "Posting ${file} as ${content_type}"

  if [[ "${content_type}" == "application/yaml" ]]; then
    # Convert YAML to JSON and wrap into an array (Smocker expects JSON array)
    TMP_JSON=$(mktemp /tmp/smocker-json.XXXXXX)
    # Use python to convert YAML to JSON (most systems have python)
    if command -v python3 &> /dev/null; then
      python3 -c "import sys, yaml, json; json.dump([yaml.safe_load(sys.stdin)], sys.stdout)" < "${file}" > "${TMP_JSON}" 2>/dev/null || {
        warn "Failed to convert YAML to JSON for ${file} (python yaml module missing?)"
        rm -f "${TMP_JSON}" || true
        return 1
      }
    else
      warn "python3 not found, cannot convert YAML to JSON for ${file}"
      rm -f "${TMP_JSON}" || true
      return 1
    fi

    if curl -s -X POST "${SMOCKER_URL}/mocks" -H "Content-Type: application/json" --data-binary @"${TMP_JSON}" > /dev/null; then
      ok "Posted ${file} (converted YAML->JSON)"
      rm -f "${TMP_JSON}" || true
      return 0
    else
      warn "Failed posting ${file} (converted YAML->JSON)"
      rm -f "${TMP_JSON}" || true
      return 1
    fi
  elif [[ "${content_type}" == "application/json" ]]; then
    # Wrap single JSON object into an array for Smocker
    TMP_JSON_WRAP=$(mktemp /tmp/smocker-json.XXXXXX)
    echo -n '[' > "${TMP_JSON_WRAP}"
    cat "${file}" >> "${TMP_JSON_WRAP}"
    echo -n ']' >> "${TMP_JSON_WRAP}"
    if curl -s -X POST "${SMOCKER_URL}/mocks" -H "Content-Type: application/json" --data-binary @"${TMP_JSON_WRAP}" > /dev/null; then
      ok "Posted ${file} (wrapped as JSON array)"
      rm -f "${TMP_JSON_WRAP}" || true
      return 0
    else
      warn "Failed posting ${file} (wrapped as JSON array)"
      rm -f "${TMP_JSON_WRAP}" || true
      return 1
    fi
  else
    if curl -s -X POST "${SMOCKER_URL}/mocks" -H "Content-Type: ${content_type}" --data-binary @"${file}" > /dev/null; then
      ok "Posted ${file}"
      return 0
    else
      warn "Failed posting ${file}"
      return 1
    fi
  fi
}

post_mocks_from_dir() {
  info "Posting mocks from directory: ${MOCKS_DIR}"
  local count=0
  shopt -s nullglob
  for f in "${MOCKS_DIR}"/*; do
    if [ -f "${f}" ]; then
      post_mock_file "${f}"
      count=$((count+1))
    fi
  done
  shopt -u nullglob
  ok "Posted ${count} files from ${MOCKS_DIR}"
}

verify_mocks() {
  info "Retrieving registered mocks from ${SMOCKER_URL}/mocks"
  local raw
  raw=$(curl -s "${SMOCKER_URL}/mocks") || raw="[]"
  # print a short summary: count + first few entries (method + path)
  local count
  count=$(echo "$raw" | jq 'length' 2>/dev/null || echo 0)
  ok "${count} mock(s) registered"

  if [ "${count}" -gt 0 ]; then
    echo
    echo "Summary of registered mocks (method -> path):"
    echo "$raw" | jq -r '.[] | "- \(.request.method.value // .request.method) -> \(.request.path.value // .request.path)"' | sed -n '1,200p'
  fi
}

smoke_test() {
  info "Smoke test: GET ${MOCK_API_URL}/api/users/1"
  if curl -sS "${MOCK_API_URL}/api/users/1" > /dev/null 2>&1; then
    ok "Mock API responded to /api/users/1"
  else
    warn "Mock API did not respond to /api/users/1 -- check Smocker admin at ${SMOCKER_URL}"
  fi
}

main() {
  wait_for_smocker
  reset_mocks
  post_mocks_from_dir
  verify_mocks
  smoke_test

  echo
  ok "Initialization complete."
  echo "Manage mocks: ${SMOCKER_URL}"
  echo "Mock API base: ${MOCK_API_URL}"
}

main "$@"

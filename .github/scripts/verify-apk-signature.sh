#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo "Usage: ANDROID_PROD_CERT_SHA256=<sha256[,sha256...]> $0 [--any-signer] <apk> [expected-package]" >&2
    exit 2
}

require_allowed_signer=true
if [ "${1:-}" = "--any-signer" ]; then
    require_allowed_signer=false
    shift
fi

apk="${1:-}"
expected_package="${2:-}"
if [ -z "$apk" ] || [ $# -gt 2 ]; then
    usage
fi
if [ ! -f "$apk" ]; then
    echo "::error::APK not found: $apk"
    exit 1
fi

sdk_root="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [ -z "$sdk_root" ] || [ ! -d "$sdk_root/build-tools" ]; then
    echo "::error::Android SDK build-tools not found (ANDROID_HOME='$sdk_root')"
    exit 1
fi
build_tools_dir=""
fallback_dir=""
while IFS= read -r candidate; do
    if [ -x "$sdk_root/build-tools/$candidate/apksigner" ]; then
        fallback_dir="$sdk_root/build-tools/$candidate"
        if ! printf '%s' "$candidate" | grep -qiE 'rc|alpha|beta'; then
            build_tools_dir="$fallback_dir"
        fi
    fi
done < <(find "$sdk_root/build-tools" -mindepth 1 -maxdepth 1 -printf '%f\n' | sort -V)
if [ -z "$build_tools_dir" ]; then
    build_tools_dir="$fallback_dir"
fi
if [ -z "$build_tools_dir" ]; then
    echo "::error::apksigner not found under $sdk_root/build-tools"
    exit 1
fi
apksigner="$build_tools_dir/apksigner"

normalize() {
    printf '%s' "$1" | tr -d ': \t\r' | tr 'A-F' 'a-f'
}

allowed=()
if [ "$require_allowed_signer" = true ]; then
    allow_list="$(printf '%s' "${ANDROID_PROD_CERT_SHA256:-}" | tr -s ' \n\r\t' ',')"
    IFS=',' read -ra allowed_raw <<< "$allow_list"
    for entry in "${allowed_raw[@]}"; do
        normalized="$(normalize "$entry")"
        if [ -n "$normalized" ]; then
            allowed+=("$normalized")
        fi
    done
    if [ ${#allowed[@]} -eq 0 ]; then
        echo "::error::ANDROID_PROD_CERT_SHA256 contains no certificate fingerprints"
        exit 1
    fi
fi

if ! output="$("$apksigner" verify --verbose --print-certs "$apk" 2>&1)"; then
    echo "::error::APK is unsigned or its signature does not verify: $output"
    exit 1
fi

if ! grep -qF -e 'Verified using v2 scheme (APK Signature Scheme v2): true' -e 'Verified using v3 scheme (APK Signature Scheme v3): true' <<<"$output"; then
    echo "::error::APK is not verified with APK Signature Scheme v2 or v3 (required for minSdk 28)"
    exit 1
fi

mapfile -t signers < <(sed -n -E 's/^Signer (#[0-9]+|\(.*\)) certificate SHA-256 digest: *//p' <<<"$output" | sort -u)
if [ ${#signers[@]} -eq 0 ]; then
    echo "::error::No signer certificate found in APK"
    exit 1
fi
for signer in "${signers[@]}"; do
    echo "APK signer SHA-256: $signer"
done

if [ "$require_allowed_signer" = true ]; then
    for signer in "${signers[@]}"; do
        signer="$(normalize "$signer")"
        found=false
        for allowed_fingerprint in "${allowed[@]}"; do
            if [ "$signer" = "$allowed_fingerprint" ]; then
                found=true
            fi
        done
        if [ "$found" != true ]; then
            echo "::error::APK signer SHA-256 $signer is not in the allowed list (ANDROID_PROD_CERT_SHA256)"
            exit 1
        fi
    done
fi

if [ -n "$expected_package" ]; then
    if [ ! -x "$build_tools_dir/aapt2" ]; then
        echo "::error::aapt2 not found under $build_tools_dir, cannot verify the package name"
        exit 1
    fi
    if ! package="$("$build_tools_dir/aapt2" dump packagename "$apk" 2>&1)"; then
        echo "::error::aapt2 failed to read the package name: $package"
        exit 1
    fi
    if [ "$package" != "$expected_package" ]; then
        echo "::error::APK package is '$package', expected '$expected_package'"
        exit 1
    fi
    echo "APK package: $package"
fi

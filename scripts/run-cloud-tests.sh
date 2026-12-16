#!/usr/bin/env bash
# Executes Android instrumentation tests on Firebase Test Lab using the
# supported GA `gcloud firebase test android run` command and downloads
# test results, logcat logs, videos, and failure screenshots.
#
# NOTE (Lifecycle Awareness): Google has announced Firebase Test Lab shutdown on
# Sept 30, 2027, migrating to Google Cloud Developer Device Platform (DDP:
# `gcloud beta device-run sessions submit instrumentation`). Keep this script
# on `gcloud firebase test` while targeting the no-cost Firebase Spark plan.

set -uo pipefail

APP_APK="${APP_APK:-app/build/outputs/apk/debug/app-debug.apk}"
TEST_APK="${TEST_APK:-app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk}"
DEVICE_MODEL="${DEVICE_MODEL:-MediumPhone.arm}"
ANDROID_API_LEVEL="${ANDROID_API_LEVEL:-34}"
EXTRA_DEVICE_MATRIX="${EXTRA_DEVICE_MATRIX:-false}"
TEST_SUITE="${TEST_SUITE:-smoke}"
RESULTS_DIR="${RESULTS_DIR:-ftl-run-$(date -u +%Y%m%d-%H%M%S)}"
OUTPUT_DIR="${OUTPUT_DIR:-ftl-results}"
GCP_PROJECT_ID="${GCP_PROJECT_ID:-}"
FTL_RESULTS_BUCKET="${FTL_RESULTS_BUCKET:-}"

mkdir -p "${OUTPUT_DIR}/raw"

if [[ ! -f "${APP_APK}" ]]; then
  echo "ERROR: App APK not found at ${APP_APK}" >&2
  exit 1
fi

if [[ ! -f "${TEST_APK}" ]]; then
  echo "ERROR: Instrumentation Test APK not found at ${TEST_APK}" >&2
  exit 1
fi

# Build test target filter based on workflow input
case "${TEST_SUITE}" in
  smoke)
    TEST_TARGETS="annotation com.qa.mobileapp.utils.SmokeTest"
    ;;
  regression)
    TEST_TARGETS="class com.qa.mobileapp.tests.RegressionTests"
    ;;
  login)
    TEST_TARGETS="class com.qa.mobileapp.tests.LoginTests"
    ;;
  all)
    TEST_TARGETS="package com.qa.mobileapp.tests"
    ;;
  *)
    echo "ERROR: Unsupported TEST_SUITE '${TEST_SUITE}'. Use smoke|regression|login|all." >&2
    exit 1
    ;;
esac

GCLOUD_ARGS=(
  firebase test android run
  --type instrumentation
  --app "${APP_APK}"
  --test "${TEST_APK}"
  --device "model=${DEVICE_MODEL},version=${ANDROID_API_LEVEL},locale=en,orientation=portrait"
  --test-targets "${TEST_TARGETS}"
  --timeout 10m
  --directories-to-pull "/sdcard/Android/data/com.qa.mobileapp/files/Pictures"
  --results-dir "${RESULTS_DIR}"
)

if [[ "${EXTRA_DEVICE_MATRIX}" == "true" ]]; then
  GCLOUD_ARGS+=(--device "model=SmallPhone.arm,version=30,locale=en,orientation=portrait")
fi

if [[ -n "${GCP_PROJECT_ID}" ]]; then
  GCLOUD_ARGS+=(--project "${GCP_PROJECT_ID}")
fi

if [[ -n "${FTL_RESULTS_BUCKET}" ]]; then
  GCLOUD_ARGS+=(--results-bucket "${FTL_RESULTS_BUCKET}")
fi

echo "=================================================="
echo " Firebase Test Lab Execution"
echo " Suite:   ${TEST_SUITE} (${TEST_TARGETS})"
echo " Device:  model=${DEVICE_MODEL}, API=${ANDROID_API_LEVEL}"
echo " Matrix+: ${EXTRA_DEVICE_MATRIX}"
echo " Dir:     ${RESULTS_DIR}"
echo "=================================================="

LOG_FILE="${OUTPUT_DIR}/ftl_execution.log"
set +e
gcloud "${GCLOUD_ARGS[@]}" 2>&1 | tee "${LOG_FILE}"
FTL_EXIT_CODE=${PIPESTATUS[0]}
set -e

# Extract GCS storage path printed by gcloud so we can download XMLs, logcat, videos & screenshots
GCS_PATH=""
if [[ -n "${FTL_RESULTS_BUCKET}" ]]; then
  CLEAN_BUCKET="${FTL_RESULTS_BUCKET#gs://}"
  GCS_PATH="gs://${CLEAN_BUCKET}/${RESULTS_DIR}"
else
  STORAGE_BROWSER_PATH=$(grep -oE 'storage/browser/[^] ]+' "${LOG_FILE}" | head -n 1 | sed 's|storage/browser/||; s|/$||')
  if [[ -n "${STORAGE_BROWSER_PATH}" ]]; then
    GCS_PATH="gs://${STORAGE_BROWSER_PATH}"
  fi
fi

if [[ -n "${GCS_PATH}" ]]; then
  echo "Downloading Test Lab artifacts from ${GCS_PATH} ..."
  if command -v gcloud >/dev/null 2>&1; then
    gcloud storage cp --recursive "${GCS_PATH}/*" "${OUTPUT_DIR}/raw/" || \
      gsutil -m cp -r "${GCS_PATH}/*" "${OUTPUT_DIR}/raw/" || \
      echo "WARNING: Could not download all artifacts from ${GCS_PATH}" >&2
  fi
else
  echo "WARNING: Could not detect GCS results URI from gcloud output." >&2
fi

echo "Firebase Test Lab finished with exit code: ${FTL_EXIT_CODE}"
exit "${FTL_EXIT_CODE}"

#!/usr/bin/env bash
set -euo pipefail

readonly PROJECT_NAME="GreenSMDriver"
readonly PROJECT_DIR="${RUNNER_TEMP:-/tmp}/${PROJECT_NAME}"
readonly DRIVER_DIR="apps/driver-mobile"

if [[ -d "${DRIVER_DIR}/android" || -d "${DRIVER_DIR}/ios" ]]; then
  echo "Refusing to overwrite an existing Android or iOS project directory." >&2
  exit 1
fi

rm -rf "${PROJECT_DIR}"

npx --yes @react-native-community/cli@21.1.2 init "${PROJECT_NAME}" \
  --version 0.89.1 \
  --directory "${PROJECT_DIR}" \
  --title "Green SM Driver" \
  --package-name com.greensm.driver \
  --pm npm \
  --skip-install \
  --skip-git-init \
  --skip-spm \
  --install-pods false

mkdir -p "${DRIVER_DIR}"
cp -R "${PROJECT_DIR}/android" "${DRIVER_DIR}/android"
cp -R "${PROJECT_DIR}/ios" "${DRIVER_DIR}/ios"

for file in Gemfile .ruby-version .watchmanconfig react-native.config.js; do
  if [[ -f "${PROJECT_DIR}/${file}" ]]; then
    cp "${PROJECT_DIR}/${file}" "${DRIVER_DIR}/${file}"
  fi
done

echo "Generated Android and iOS native projects from the React Native 0.89.1 Community CLI template."

#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "${SCRIPT_DIR}/.." && pwd)"

if [[ -z "${JAVA_HOME:-}" && -d "${HOME}/.local/share/jdk/jdk-21.0.13.1+2" ]]; then
    export JAVA_HOME="${HOME}/.local/share/jdk/jdk-21.0.13.1+2"
fi

TMP_BASE="$(mktemp -d /tmp/title-bar-branch-ui-test.XXXXXX)"
TMP_REPO="${TMP_BASE}/repo"
IDE_LOG="${TMP_BASE}/ide.log"
XVFB_LOG="${TMP_BASE}/xvfb.log"

XVFB_PID=""
IDE_PID=""

cleanup() {
    local exit_code=$?
    set +e

    if [[ -n "${IDE_PID}" ]]; then
        kill -INT -- "-${IDE_PID}" 2>/dev/null || kill -INT "${IDE_PID}" 2>/dev/null || true
        for _ in $(seq 1 20); do
            if ! kill -0 -- "-${IDE_PID}" 2>/dev/null && ! kill -0 "${IDE_PID}" 2>/dev/null; then
                break
            fi
            sleep 0.5
        done
        kill -TERM -- "-${IDE_PID}" 2>/dev/null || kill -TERM "${IDE_PID}" 2>/dev/null || true
        for _ in $(seq 1 20); do
            if ! kill -0 -- "-${IDE_PID}" 2>/dev/null && ! kill -0 "${IDE_PID}" 2>/dev/null; then
                break
            fi
            sleep 0.5
        done
        kill -KILL -- "-${IDE_PID}" 2>/dev/null || kill -KILL "${IDE_PID}" 2>/dev/null || true
        wait "${IDE_PID}" 2>/dev/null || true
        for _ in $(seq 1 30); do
            if ! curl -s -o /dev/null --max-time 1 http://127.0.0.1:8082/ 2>/dev/null; then
                break
            fi
            sleep 0.5
        done
        sleep 2
    fi

    if [[ -n "${XVFB_PID}" ]]; then
        kill -TERM "${XVFB_PID}" 2>/dev/null || true
        for _ in $(seq 1 10); do
            if ! kill -0 "${XVFB_PID}" 2>/dev/null; then
                break
            fi
            sleep 0.2
        done
        kill -KILL "${XVFB_PID}" 2>/dev/null || true
        wait "${XVFB_PID}" 2>/dev/null || true
    fi

    rm -rf "${TMP_BASE}"
    exit "${exit_code}"
}
trap cleanup EXIT INT TERM

mkdir -p "${TMP_REPO}"
git -C "${TMP_REPO}" init -q -b feature/alpha
printf 'hello\n' > "${TMP_REPO}/README.md"
git -C "${TMP_REPO}" add README.md
git -C "${TMP_REPO}" \
    -c user.name=t \
    -c user.email=t@example.invalid \
    -c commit.gpgsign=false \
    commit -q -m "Initial commit"

unset WAYLAND_DISPLAY
Xvfb :99 -screen 0 1600x1000x24 > "${XVFB_LOG}" 2>&1 &
XVFB_PID=$!
sleep 1
if ! kill -0 "${XVFB_PID}" 2>/dev/null; then
    echo "ERROR: Xvfb failed to start:" >&2
    cat "${XVFB_LOG}" >&2
    exit 1
fi
export DISPLAY=:99

cd "${REPO_ROOT}"

# Pre-compile UI test and prepare IDE sandbox before launching IDE in the background
# so concurrent Gradle invocations do not contend on build/cache setup.
./gradlew --no-daemon prepareSandbox_runIdeForUiTests :ui-test:testClasses

setsid ./gradlew --no-daemon runIdeForUiTests -PuiTestProjectPath="${TMP_REPO}" > "${IDE_LOG}" 2>&1 &
IDE_PID=$!

# Wait up to 180s for Remote Robot server on 127.0.0.1:8082 to start accepting connections.
ROBOT_READY=0
for _ in $(seq 1 180); do
    if ! kill -0 "${IDE_PID}" 2>/dev/null; then
        echo "ERROR: runIdeForUiTests exited prematurely:" >&2
        tail -n 100 "${IDE_LOG}" >&2
        exit 1
    fi
    if curl -s -o /dev/null --max-time 2 http://127.0.0.1:8082/ 2>/dev/null; then
        ROBOT_READY=1
        break
    fi
    sleep 1
done

if [[ "${ROBOT_READY}" -ne 1 ]]; then
    echo "ERROR: Timed out waiting for Remote Robot server on 127.0.0.1:8082:" >&2
    tail -n 100 "${IDE_LOG}" >&2
    exit 1
fi

set +e
./gradlew --no-daemon :ui-test:test \
    -DuiTestRepoPath="${TMP_REPO}" \
    -DrobotServerUrl="http://127.0.0.1:8082"
TEST_RC=$?
set -e

if [[ "${TEST_RC}" -ne 0 ]]; then
    echo "ERROR: UI test failed (exit ${TEST_RC}). Tail of IDE log:" >&2
    tail -n 100 "${IDE_LOG}" >&2
    exit "${TEST_RC}"
fi

#!/usr/bin/env bash
# Publishes the latest final GitHub release on Zapstore and waits until it is listed. For .github/workflows/zapstore.yml;
# needs SIGN_WITH (the delegate's nsec). A release that is listed already counts as done.
set -euo pipefail
zapstore="$(dirname "$0")/zapstore.sh"
if [ -z "${SIGN_WITH:-}" ]; then echo "::error::Secret ZAPSTORE_SIGN_WITH is not set, see docs/stores.md"; exit 1; fi

# the key is only for publishing: checking does not need it
check() { env -u SIGN_WITH "$zapstore" check --json || true; }
wanted=$(check | jq -r '.apk.version_code // empty')
if [ -z "$wanted" ]; then echo "::error::Found no release to publish"; exit 1; fi

result=$("$zapstore" publish -q --json) || true
echo "$result" | jq .
if ! echo "$result" | jq -e '.ok == true or .error.code == "release_already_published"' > /dev/null; then
  echo "::error::Zapstore did not take version code $wanted: $(echo "$result" | jq -r '.error.detail // "no reason given"')"
  exit 1
fi

# the relay reads and checks the APK first, which usually takes a few minutes
for _ in $(seq "${ZAPSTORE_CHECKS:-20}"); do
  listed=$(check | jq -r '.published_version_code // 0')
  if [ "${listed:-0}" -ge "$wanted" ]; then echo "Version code $wanted is on Zapstore"; exit 0; fi
  sleep "${ZAPSTORE_WAIT:-60}"
done
echo "::error::Zapstore accepted version code $wanted but still lists ${listed:-none}"
exit 1

#!/usr/bin/env bash
# Builds the platform, then the pages module, then this site, so the site is tested against the current state of both.
# The three repositories are expected next to each other; AQUILA_CMS_DIR and AQUILA_PAGE_DIR override where.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
page="${AQUILA_PAGE_DIR:-$here/../aquila-page}"

"$page/build-with-platform.sh"
echo "== aquila-demo"
(cd "$here" && mvn -q clean install)

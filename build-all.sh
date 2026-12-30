#!/usr/bin/env bash
# Builds the platform, then the pages module, then this site. Use it the first time, and after a change to the
# platform's client package, which the front end reads from ../aquila-cms. The site's Java side uses the releases of
# the platform and of the pages module that pom.xml names, not what is built here.
# The three repositories are expected next to each other. AQUILA_CMS_DIR and AQUILA_PAGE_DIR override where this script
# builds the other two from; the front end still reads the client package from ../aquila-cms.
set -euo pipefail
here="$(cd "$(dirname "$0")" && pwd)"
page="${AQUILA_PAGE_DIR:-$here/../aquila-page}"

"$page/build-with-platform.sh"
echo "== aquila-demo"
(cd "$here" && mvn -q clean install)

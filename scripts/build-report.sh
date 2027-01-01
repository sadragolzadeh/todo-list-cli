#!/bin/sh
# Print docs/report/report.html to PDF with Chrome.
# Usage: scripts/build-report.sh [repository-url]
set -eu
cd "$(dirname "$0")/.."
chrome=${CHROME:-"/Applications/Google Chrome.app/Contents/MacOS/Google Chrome"}
[ -x "$chrome" ] || chrome=$(command -v google-chrome || command -v chromium)

page=docs/report/.report-build.html
profile=$(mktemp -d)
trap 'rm -rf "$page" "$profile"' EXIT
if [ $# -gt 0 ]; then
  link="<a dir=\"ltr\" href=\"$1\">$1</a>"
else
  link="<span dir=\"ltr\">todo-list-cli</span>"
fi
sed "s|{{REPOSITORY_LINK}}|$link|" docs/report/report.html > "$page"
"$chrome" --headless --disable-gpu --user-data-dir="$profile" --allow-file-access-from-files \
  --no-pdf-header-footer --print-to-pdf=docs/report/report.pdf "$page" 2> /dev/null
echo "docs/report/report.pdf is ready"

#!/usr/bin/env bash
# Lets 100 people try to book one seat at once. Usage: scripts/load-test.sh [seat]. Needs curl and jq.
set -euo pipefail

API=${API:-http://localhost:8080}
SEAT=${1:-5D}
PEOPLE=100
export API SEAT

for attempt in $(seq 60); do
  curl -sf -o /dev/null "$API/seats" && break
  [ "$attempt" = 60 ] && { echo "The application did not become ready" >&2; exit 1; }
  sleep 2
done

book() {
  curl -sf --retry 5 --retry-all-errors -X POST "$API/book" -H 'Content-Type: application/json' \
    -d "{\"seatId\": \"$SEAT\", \"userId\": \"person-$1\"}" | jq -r .bookingId
}
result() {
  curl -sf --retry 30 --retry-delay 1 --retry-all-errors "$API/book/$1" | jq -r .status
}
export -f book result

RESULTS=$(seq $PEOPLE | xargs -P 50 -I{} bash -c 'book {}' | xargs -P 20 -I{} bash -c 'result {}')
WON=$(grep -c SUCCESS <<< "$RESULTS" || true)
LOST=$(grep -c FAILED <<< "$RESULTS" || true)
echo "Seat $SEAT: $WON booked, $LOST refused"
[ "$WON" = 1 ] && [ "$LOST" = $((PEOPLE - 1)) ]

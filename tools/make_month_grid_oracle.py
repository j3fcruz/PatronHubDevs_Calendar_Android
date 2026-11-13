"""Independent oracle for month-grid alignment: Python's calendar module (not our Kotlin logic).

    python tools/make_month_grid_oracle.py app/src/test/resources/calendar/month_grid_oracle.json
Compact rows (only the weeks a month needs), Sunday-first and Monday-first, 2024-01 .. 2030-12.
"""
import calendar
import json
import sys

FIRST = {"SUNDAY": calendar.SUNDAY, "MONDAY": calendar.MONDAY}
out = {}
for year in range(2024, 2031):
    for month in range(1, 13):
        out[f"{year}-{month:02d}"] = {
            name: [[d.isoformat() for d in week] for week in calendar.Calendar(firstweekday=fw).monthdatescalendar(year, month)]
            for name, fw in FIRST.items()
        }
with open(sys.argv[1], "w", encoding="utf-8") as f:
    json.dump(out, f, separators=(",", ":"), sort_keys=True)
print(f"{len(out)} months x {len(FIRST)} week starts written to {sys.argv[1]}")

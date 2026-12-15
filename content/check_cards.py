"""Check content/cards.json before it goes into the app.

Run:  python content/check_cards.py
Needs: pip install jsonschema

It checks:
1. cards.json follows card.schema.json
2. card ids and orders are unique
3. every option set a card names exists
4. every "when" answer and "show_if" answer exists in that card's options
5. every "__" in an instruction has a nurse input
6. every video file exists (only if the videos/ folder is present)
"""
import json
import sys
from pathlib import Path

from jsonschema import Draft202012Validator

HERE = Path(__file__).parent
cards_file = json.loads((HERE / "cards.json").read_text(encoding="utf-8"))
schema = json.loads((HERE / "card.schema.json").read_text(encoding="utf-8"))

problems = []

for error in Draft202012Validator(schema).iter_errors(cards_file):
    where = "/".join(str(p) for p in error.absolute_path) or "top level"
    message = error.message
    if error.validator == "not":
        message = "this card type must not have 'options'"
    elif len(message) > 120:
        message = message[:120] + "..."
    problems.append(f"Schema: {where}: {message}")

sets = cards_file.get("option_sets", {})
cards = cards_file.get("cards", [])


def option_ids(options):
    if isinstance(options, str):
        if options not in sets:
            return None
        options = sets[options]
    return {o["id"] for o in options or []}


ids = [c["id"] for c in cards]
orders = [c["order"] for c in cards]
if len(ids) != len(set(ids)):
    problems.append("Two cards share the same id.")
if len(orders) != len(set(orders)):
    problems.append("Two cards share the same order.")

by_id = {c["id"]: c for c in cards}
videos_dir = HERE / "videos"

for card in cards:
    cid = card["id"]
    known = option_ids(card.get("options")) if "options" in card else set()
    if known is None:
        problems.append(f"{cid}: option set '{card['options']}' does not exist.")
        known = set()

    for part in ["action", "follow_up"]:
        for answer in card.get(part, {}).get("when", []):
            if answer not in known:
                problems.append(f"{cid}: {part} uses unknown answer '{answer}'.")
    for flag in card.get("flags", []):
        for answer in flag["when"]:
            if answer not in known:
                problems.append(f"{cid}: flag uses unknown answer '{answer}'.")

    if "show_if" in card:
        target = by_id.get(card["show_if"]["card"])
        if target is None:
            problems.append(f"{cid}: show_if points to a missing card.")
        else:
            target_ids = option_ids(target.get("options")) or set()
            for answer in card["show_if"]["answer_in"]:
                if answer not in target_ids:
                    problems.append(f"{cid}: show_if uses unknown answer '{answer}'.")

    blanks = card["text_pt"].count("__")
    if blanks != len(card.get("nurse_inputs", [])) and blanks > 0:
        problems.append(f"{cid}: {blanks} blanks (__) but {len(card.get('nurse_inputs', []))} nurse inputs.")

    if videos_dir.exists() and not (HERE / card["video"]).exists():
        problems.append(f"{cid}: video file {card['video']} is missing.")

if problems:
    print("cards.json has problems:")
    for p in problems:
        print(" -", p)
    sys.exit(1)

print(f"OK: {len(cards)} cards checked.")

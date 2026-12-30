import csv
import json
import sys
import urllib.request
import urllib.error

API_URL = "http://127.0.0.1:8080/api"


def read_matches(path):
    with open(path, encoding="utf-8", newline="") as csvfile:
        return list(csv.DictReader(csvfile))


def parse_sets(text):
    sets = []
    for score in text.split():
        points_a, points_b = score.split(":")
        sets.append({"pointsA": int(points_a), "pointsB": int(points_b)})
    return sets


def call_api(method, path, body=None):
    data = json.dumps(body).encode("utf-8") if body is not None else None
    request = urllib.request.Request(
        API_URL + path, data=data, method=method, headers={"Content-Type": "application/json"}
    )
    with urllib.request.urlopen(request) as response:
        return json.loads(response.read().decode("utf-8"))


def main():
    rows = read_matches(sys.argv[1])
    player_ids = {player["name"]: player["id"] for player in call_api("GET", "/rankings")}
    failed = 0

    for line, row in enumerate(rows, start=2):
        try:
            for name in (row["player_a"], row["player_b"]):
                if name not in player_ids:
                    player_ids[name] = call_api("POST", "/players", {"name": name})["id"]

            call_api("POST", "/matches", {
                "playerAId": player_ids[row["player_a"]],
                "playerBId": player_ids[row["player_b"]],
                "playedAt": row["played_at"],
                "sets": parse_sets(row["sets"]),
            })
        except urllib.error.HTTPError as error:
            failed += 1
            print(f"Line {line}: {json.load(error)['detail']}")

    print(f"Imported {len(rows) - failed} of {len(rows)} matches")


if __name__ == "__main__":
    main()

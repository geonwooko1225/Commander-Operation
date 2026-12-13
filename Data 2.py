 import os
import json
import time
import urllib.request
import urllib.parse

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
OUT_DB_FILE = os.path.join(BASE_DIR, "survivalist_database.json")

HEADERS = {"User-Agent": "CommanderOperation-SurvivalistDataCrawler/1.0"}

WIKI_ENDPOINTS = {
    "FORSAKEN": {
        "api": "https://fandom.com",
        "categories": ["Category:Survivors", "Category:Killers"]
    },
    "DIE_OF_DEATH": {
        "api": "https://fandom.com",
        "categories": ["Category:Abilities", "Category:Killers"]
    }
}

# 검증된 마스터 기본 데이터 (오프라인 및 초기 기준값)
MASTER_BASELINE = {
    "FORSAKEN": {
        "survivors": [
            {"name": "Guest 1337", "role_id": 0, "hp": 115, "tip": "살인마 M1 0.250s 이하 진입 시 즉시 가드(Block) 패링!"},
            {"name": "Shedletsky", "role_id": 0, "hp": 100, "tip": "살인마 헛스윙 직후 0.000s 타이밍에 검(Slash) 역습!"},
            {"name": "Elliot",     "role_id": 2, "hp": 80,  "tip": "추격당하는 아군 후방 피자 투척 거리 유지"},
            {"name": "Noob",       "role_id": 1, "hp": 100, "tip": "M1 헛스윙 유도 후 블록시 콜라로 시야 이탈"},
            {"name": "Two Time",   "role_id": 1, "hp": 80,  "tip": "부활 스택 관리 및 스태미나 보존 루프 동선 유지"},
            {"name": "007n7",      "role_id": 1, "hp": 100, "tip": "코너 시야 차단 직후 클론(분신) 발동 후 반대 방향 이탈"},
            {"name": "Chance",     "role_id": 1, "hp": 90,  "tip": "코인 스택 충전 후 살인마 돌진 선딜레이 타이밍 사격"},
            {"name": "Builderman", "role_id": 2, "hp": 90,  "tip": "추격 동선 코너에 센트리 배치 및 철수 타이밍 주시"},
            {"name": "Dusekkar",   "role_id": 2, "hp": 100, "tip": "원거리 보호막 지원 — 시야 확보를 위해 네온 원 최소화"},
            {"name": "Jane Doe",   "role_id": 1, "hp": 100, "tip": "유틸 스킬 쿨타임 교차 사용 및 안전 거리 유지"}
        ],
        "killers": {
            "Jason":    {"m1_cd": 1.800, "m1_dmg": 25},
            "c00lkidd": {"m1_cd": 1.700, "m1_dmg": 22},
            "John Doe": {"m1_cd": 2.000, "m1_dmg": 28},
            "1x1x1x1":  {"m1_cd": 1.900, "m1_dmg": 26}
        }
    },
    "DIE_OF_DEATH": {
        "abilities_15": [
            "Adrenaline", "Banana Peel", "Block", "Bugle", "BonusPad",
            "Caretaker", "Cloak", "Dash", "Flashlight", "Hotdog",
            "Pie", "Punch", "Reroll", "Revolver", "Taunt"
        ],
        "total_combinations": 105,
        "synergies_4": [
            {"id": 1, "name": "Loveshot",   "pair": ["Revolver", "Caretaker"], "hp": 80,  "sp": 100, "advice": "저체력(80 HP) 주의! 리볼버 사격 적중으로 자가 회복 유도"},
            {"id": 2, "name": "CarePad",    "pair": ["BonusPad", "Caretaker"], "hp": 70,  "sp": 100, "advice": "추격 루프 코너에 치유 패드(+1 HP/s) 설치 및 후방 지원"},
            {"id": 3, "name": "SweetTooth", "pair": ["Pie", "Hotdog"],         "hp": 100, "sp": 100, "advice": "고효율 회복 가능(사용 시 최대체력 -7) — 추격전 후반에 사용"},
            {"id": 4, "name": "Noisemaker", "pair": ["Taunt", "Bugle"],        "hp": 85,  "sp": 100, "advice": "팀원 집결 시 버프 발동 -> 아군 쿨타임 가속 및 피해 저항 6%"}
        ],
        "killers": {
            "Pursuer":   {"m1_cd": 1.000, "m1_dmg": 20},
            "Badware":   {"m1_cd": 1.200, "m1_dmg": 22},
            "Artful":    {"m1_cd": 1.300, "m1_dmg": 24},
            "Harken":    {"m1_cd": 1.150, "m1_dmg": 21},
            "Killdroid": {"m1_cd": 1.400, "m1_dmg": 25}
        }
    }
}


def fetch_wiki_category(api_url, category):
    try:
        params = urllib.parse.urlencode({
            "action": "query",
            "list": "categorymembers",
            "cmtitle": category,
            "cmlimit": "50",
            "format": "json"
        })
        req = urllib.request.Request(f"{api_url}?{params}", headers=HEADERS)
        with urllib.request.urlopen(req, timeout=6) as res:
            data = json.loads(res.read().decode("utf-8"))
            members = data.get("query", {}).get("categorymembers", [])
            return [m["title"] for m in members if not m["title"].startswith("Category:")]
    except Exception:
        return []


def sync_survivalist_database():
    print("==========================================================")
    print(" COMMANDER OPERATION // SURVIVALIST DATA 2.0 SYNC ENGINE")
    print("==========================================================")

    db = json.loads(json.dumps(MASTER_BASELINE))
    db["meta"] = {
        "updated_at_epoch": int(time.time()),
        "tos_safe": True,
        "esp_disabled": True
    }

    for game_key, cfg in WIKI_ENDPOINTS.items():
        print(f"\n[{game_key}] 공식 위키 메타데이터 동기화 시도 중...")
        synced_entries = {}
        for cat in cfg["categories"]:
            titles = fetch_wiki_category(cfg["api"], cat)
            synced_entries[cat] = titles
            if titles:
                print(f"  ✅ {cat}: {len(titles)}개 항목 확인 완료")
            else:
                print(f"  ⚠️ {cat}: 오프라인 마스터 데이터(Baseline) 유지")
        db[game_key]["wiki_live_index"] = synced_entries

    with open(OUT_DB_FILE, "w", encoding="utf-8") as f:
        json.dump(db, f, ensure_ascii=False, indent=2)

    print(f"\n🎯 서바이브리스트 통합 데이터베이스 생성 완료 -> '{OUT_DB_FILE}'")


if __name__ == "__main__":
    sync_survivalist_database()

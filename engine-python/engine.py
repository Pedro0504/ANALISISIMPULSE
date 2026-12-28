import sys
import json
import traceback

from handlers import carga, estadistica, regresion

STATE = {"df": None}

ACTIONS = {
    "load": carga.load,
    "describe": estadistica.describe,
    "correlation":estadistica.correlation,
    "groupby": estadistica.groupby,
    "regression": regresion.linear,
    "histogram": estadistica.histogram,
    "filters": estadistica.filters,
    "reset_filters": estadistica.reset_filters
}

def log(msg):
    print(msg, file= sys.stderr, flush=True)

def reply(obj):
    sys.stdout.write(json.dumps(obj, ensure_ascii=False)+ "\n")
    sys.stdout.flush()

def main():
    log("Motor Python listo")
    for line in sys.stdin:
        line = line.strip()
        if not line:
            continue
        req_id = None
        try:
            req = json.loads(line)
            req_id = req.get("id")
            action = req["action"]

            if action =="exit":
                reply({"id": req_id, "ok":True, "data": {}})
                break
            if action not in ACTIONS:
                raise ValueError(f"Acción desconocida: {action}")
            data = ACTIONS[action](STATE, req.get("params", {}))
            reply({"id": req_id, "ok": True, "data": data})
        except Exception as e:
            log(traceback.format_exc())
            reply({"id": req_id, "ok": False, "error": str(e)})

if __name__ == "__main__":
    main()
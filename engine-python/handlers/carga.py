from pathlib import Path
import pandas as pd
from handlers.comun import tabla

def _leer_csv(path):

    for enc in ("utf-8", "latin-1"):
        try:
            return pd.read_csv(path, sep=None, engine= "python", encoding = enc)
        except UnicodeDecodeError:
            continue
    raise ValueError("No se reconoce la codificación del CSV")

def load(state, params):
    path = Path(params["path"])
    if not path.exists():
        raise FileNotFoundError(f"No existe el archivo: {path}")

    ext = path.suffix.lower()
    if ext == ".csv":
        df = _leer_csv(path)
    elif ext == ".xlsx":
        df = pd.read_excel(path)
    else:
        raise ValueError("Formato no soportado.Usa .csv o .xlsx.")
    
    df.columns = df.columns.astype(str)

    state["df_original"] = df.copy()
    state["df"] = df.copy()

    return{
        "rows": len(df),
        "cols": df.shape[1],
        "columns":list(df.columns),
        "numeric": list(df.select_dtypes("number").columns),
        "preview": tabla(df.head(100)),
    }

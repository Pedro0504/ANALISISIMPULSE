import json

"""Esta parte del proceso se ocupará de la lectura del los json recibidos de
la página principal en java y revisar su contenido"""

def tabla(df):
    """Aquí  convertimos un Dataframe al formato split que entiende Java"""
    return json.loads(df.to_json(orient = 'split', date_format="iso", force_ascii=False))

def requiere_df(state):
    df = state.get("df")
    if df is None:
        raise ValueError("Primero carga un archivo")
    return df
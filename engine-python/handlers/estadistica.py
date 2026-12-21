import numpy as np
from pandas.api.types import is_numeric_dtype
from handlers.comun import tabla, requiere_df

FUNCIONES = {"mean", "sum", "count", "min", "max", "median"}
METODOS = {"pearson", "spearman", "kendall"}

def describe(state, params):
    df = requiere_df(state)
    num = df.select_dtypes("number")
    if num.empty:
        raise ValueError("No hay columnas numéricas")
    return tabla(num.describe().T.round(3))


def correlation(state, params):
    df = requiere_df(state)
    metodo = params.get("method", "pearson")
    if metodo not in METODOS:
        raise ValueError(f"Método no válido: {metodo}")
    num = df.select_dtypes("number")
    if(num.shape[1] < 2):
        raise ValueError("Hacen falta al menos 2 columnas numéricas para realizar la labor de correlación.")
    return tabla(num.corr(method= metodo).round(3))


def groupby(state, params):
    df = requiere_df(state)
    por, valor, func = params["by"], params["value"], params["func"]
    if func not in FUNCIONES:
        raise ValueError(f"La función propuesta no es válida: {func}")
    for col in (por, valor):
        if col not in df.columns:
            raise ValueError(f"No existe la columna: {col}")
    res = df.groupby(por)[valor].agg(func).round(3).reset_index()
    return tabla(res)


def histogram(state, params):
    df = requiere_df(state)
    col = params["column"]
    bins = int(params.get("bins", 10))
    if col not in df.columns or not is_numeric_dtype(df[col]):
        raise ValueError(f"la columna '{col}' no es numérica")

    valores = df[col].dropna()
    counts, edges = np.histogram(valores, bins=bins)
    labels = [f"{edges[i]: .1f}-{edges[i+1]:.1f}" for i in range(len(counts))]

    return{"column": col, "labels": labels, "counts": counts.tolist()}
    

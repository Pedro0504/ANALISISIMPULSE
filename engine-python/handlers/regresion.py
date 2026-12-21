import pandas as pd
from pandas.api.types import is_numeric_dtype
from sklearn.linear_model import LinearRegression
from sklearn.model_selection import train_test_split
from sklearn.metrics import r2_score, mean_absolute_error, mean_squared_error
from handlers.comun import tabla, requiere_df


def linear(state, params):
    df = requiere_df(state)
    objetivo = params["target"]
    predictoras = params.get("features", [])

    #Pondremos aquí las respuestas que entrega al usuario

    if not predictoras:
        raise ValueError("Elige al menos variable predictoras")
    if objetivo in predictoras:
        raise ValueError("La variable objetivo no puede ser también predictora.")

    for col in predictoras + [objetivo]:
        if not is_numeric_dtype(df[col]):
            raise ValueError(f"La columna '{col}' no es numérica")
    datos = df[predictoras + [objetivo]].dropna()
    if len(datos) < 10:
        raise ValueError("Hacen falta al menos 10 filas completas.")
    


    X, y = datos[predictoras], datos[objetivo]
    X_tr, X_te, y_tr, y_te = train_test_split(X, y, test_size = 0.2, random_state = 42)


    modelo = LinearRegression().fit(X_tr, y_tr)
    pred = modelo.predict(X_te)

    coef = pd.DataFrame({"variable":predictoras, "coeficiente": modelo.coef_}).round(4)

    pred_todo = modelo.predict(X)

    return {
        "r2": round(float(r2_score(y_te, pred)), 4),
        "mae": round(float(mean_absolute_error(y_te, pred)), 4),
        "rmse": round(float(mean_squared_error(y_te, pred)** 0.5), 4),
        "intercept": round(float(modelo.intercept_), 4),
        "rows_used": len(datos),
        "coefficients": tabla(coef),
        "plot":{
            "real": [round(float(v), 4) for v in y],
            "pred": [round(float(v), 4) for v in pred_todo]}
    }
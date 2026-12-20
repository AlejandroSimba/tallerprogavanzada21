"""Verifica las respuestas efectivas de la API en ejecución; Python 3 sin dependencias."""
import json
import time
from urllib.request import Request, urlopen
from urllib.error import HTTPError

BASE = "http://localhost:8080/api/pedidos"

def consultar(ruta, esperado, validar):
    url = BASE + ruta
    try:
        respuesta = urlopen(url, timeout=15)
    except HTTPError as error:
        respuesta = error
    with respuesta:
        codigo = respuesta.code
        datos = json.load(respuesta)
    print(f"GET {url}\nHTTP {codigo} (esperado {esperado})")
    print(json.dumps(datos, ensure_ascii=False, indent=2))
    assert codigo == esperado and validar(datos), "Respuesta inesperada"
    print("RESULTADO: CORRECTO\n")

consultar("", 200, lambda d: len(d) == 6)
consultar("/aprobados", 200, lambda d: [p["id"] for p in d] == [1,2,3,6]
          and all(p["estado"] == "APROBADO" and p["total"] >= 100 for p in d))
consultar("/2", 200, lambda d: d["id"] == 2 and d["total"] == 100)
consultar("/999", 404, lambda d: d["status"] == 404)
print(f"GET {BASE}/eventos\nAccept: text/event-stream")
inicio = time.monotonic()
ids, instantes = [], []
with urlopen(Request(BASE+"/eventos", headers={"Accept":"text/event-stream"}), timeout=15) as r:
    print(f"HTTP {r.code} | Content-Type: {r.headers.get('Content-Type')}")
    assert r.code == 200 and r.headers.get("Content-Type").startswith("text/event-stream")
    for linea in r:
        texto = linea.decode().strip()
        if texto.startswith("data:"):
            dato = json.loads(texto[5:].strip())
            tiempo = time.monotonic() - inicio
            ids.append(dato["id"])
            instantes.append(tiempo)
            print(f"+{tiempo:05.2f} s | {texto}", flush=True)
assert ids == [1,2,3,4,5,6], "Secuencia SSE inesperada"
assert all(b-a >= 0.8 for a,b in zip(instantes, instantes[1:])), "Eventos no progresivos"
print("RESULTADO: CORRECTO (6 eventos progresivos)\n")
print("5/5 casos HTTP verificados correctamente.")

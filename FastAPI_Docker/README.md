# Fase 5 — Maíz y otras plantas

Servicio de clasificación binaria mediante MobileNetV2 y TensorFlow Lite, con interfaz web y almacenamiento de diagnósticos en SQLite.

## Ejecución local

Abrir PowerShell en `FastAPI_Docker`, iniciar Docker Desktop y ejecutar:

```powershell
docker compose up -d --build
docker compose ps
```

- Interfaz: http://localhost:8000
- Documentación: http://localhost:8000/docs
- Estado: http://localhost:8000/salud

Consultar registros con `docker compose logs -f api`. Detener con `docker compose down`. No utilizar `down -v` si se desea conservar el historial.

## API

| Método | Ruta | Función |
|---|---|---|
| POST | `/predecir` | Imagen multipart (campo `imagen`); parámetro `modelo=float32` o `cuantizado`. |
| POST | `/resultados` | Guardar diagnóstico JSON: clase, confianza 0–1, parcela y fecha ISO opcional. |
| GET | `/resultados` | Consultar diagnósticos; filtros parcela y fecha YYYY-MM-DD. |
| GET | `/salud` | Consultar estado del servicio. |

La interfaz web permite guardar diagnósticos y Android permite enviarlos mediante POST. SQLite persiste en el volumen Docker local.

## Modelos actualizados

El subconjunto balanceado contiene 442 imágenes: 221 de maíz, 110 de trigo y 111 de bolsa de pastor. La entrada es RGB de 128 × 128, Float32 en rango 0–255, sin división externa entre 255. La normalización se realiza dentro de la red. La salida contiene dos probabilidades softmax (Maíz y Otras plantas). El umbral configurado es 0.50; no garantiza el acierto.

| Métrica | Estándar (float32) | Ahorrador (cuantizado) |
|---|---:|---:|
| Exactitud interna reportada | 92.54 % | 88.06 % |
| Exactitud externa | 92.86 % | 85.71 % |
| Aciertos externos | 13/14 | 12/14 |
| Inferencia externa CPU Colab | 3.95 ms | 8.16 ms |

La validación externa utiliza 14 fotografías; sus resultados son preliminares y no equivalen a mediciones en tablet ni a pruebas regionales representativas.

## Despliegue y seguridad

El servicio local fue probado con los modelos actualizados. Existe un despliegue remoto previo en https://proyecto-integrador-maiz.onrender.com; queda pendiente publicar y verificar la versión balanceada en Render. El servicio es de demostración, sin autenticación; no introducir datos personales ni información agrícola confidencial. El almacenamiento remoto puede perderse al reiniciar o redesplegar.

## Pruebas de campo

Registrar la clase real antes de clasificar, probar cada fotografía y completar `pruebas_campo.csv`. Registrar por separado primera inferencia y posteriores. El tiempo total web incluye procesamiento y red y no equivale a latencia de red aislada. Consultar `ficha_tecnica.md` para especificaciones y limitaciones.

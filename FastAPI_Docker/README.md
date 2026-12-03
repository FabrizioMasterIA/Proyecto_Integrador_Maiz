# Fase 5 — Maíz y otras plantas
Extraer ZIP, abrir PowerShell en la carpeta que contiene compose.yaml, iniciar Docker Desktop y ejecutar `docker compose up -d --build`. Abrir http://localhost:8000 y http://localhost:8000/docs. Verificar `docker compose ps` y `docker compose logs -f api`. Detener con `docker compose down` (conserva historial). No usar `down -v` si desea conservarlo.

API: POST /predecir (multipart, campo imagen; query modelo=float32 o cuantizado), POST /resultados (JSON clase, confianza 0–1, parcela, fecha ISO opcional), GET /resultados (filtros parcela y fecha YYYY-MM-DD), GET /salud. La interfaz permite guardar diagnósticos web; los móviles podrán enviar los suyos por POST. SQLite persiste en volumen Docker. Servicio de laboratorio sin autenticación: usar solo en red local de confianza, no publicar en Internet. 

Pruebas: tomar al menos 10 fotos regionales, registrar clase real antes de clasificar, probar cada foto y completar pruebas_campo.csv. Registrar tiempos de primera inferencia y posteriores; tiempo total web incluye procesamiento y red, no equivale a latencia de red aislada. El umbral 0.50 procede de config.json de fase 4; con dos clases softmax prácticamente todas las predicciones superan ese umbral. No representa garantía de acierto. Revisar con datos de campo.

Ficha técnica en ficha_tecnica.md. Pendiente ejecutar Docker y pruebas reales; no se incluyen resultados inventados.

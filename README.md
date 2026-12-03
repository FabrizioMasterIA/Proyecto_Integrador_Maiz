# Clasificación de maíz y otras plantas en etapa de plántula

Proyecto integrador académico. Clasificación binaria mediante CNN y MobileNetV2, despliegue FastAPI/Docker e inferencia local Android.

## Contenido
- `Proyecto_Integrador_Final.ipynb`: notebook integrado con resultados guardados.
- `Parte_A/`: ejercicios manuscritos.
- `Tutoriales_Fase3/`: tutoriales con atribuciones conservadas; verificar ejecución propia.
- `Modelos/`: modelos TFLite y configuración.
- `FastAPI_Docker/` y `Android/`: proyectos fuente con sus propios modelos para ejecución independiente.
- `APK/`: APK debug para demostración.
- `Validacion_Externa/`, `Evidencias/` y `Documentacion/`: registros y documentos disponibles.

## Ejecutar servidor
Desde `FastAPI_Docker` con Docker activo:
```sh
docker compose up -d --build
docker compose ps
```
Abrir http://localhost:8000 o http://localhost:8000/docs. Para detener: `docker compose stop`.

## Android
Abrir `Android/` en Android Studio, sincronizar Gradle y ejecutar en dispositivo compatible. SDK de compilación 35, Java 17. También se incluye el APK de depuración. Para sincronizar, usar la IP LAN del equipo servidor y puerto 8000; ambos equipos deben estar en la misma red. La clasificación funciona sin conexión. El historial local y la sincronización manual fueron probados por el equipo.

## Resultados
MobileNetV2: exactitud de prueba interna 97.19 % (float32) y 97.34 % (cuantizado). Validación externa: 70 % en Colab y FastAPI; tablet antes de corrección 50 %, después 77.78 % provisional sobre 18 registros visibles. No extrapolar a 20 registros. Se corrigió una discrepancia por perfiles ICC y redimensionamiento. Las diez fotografías externas proceden de Internet, no de campo regional propio.

## Limitaciones y pendientes
Dataset Plant Seedlings Classification (Aarhus University/Kaggle): verificar licencia exacta de la versión utilizada antes de redistribuir. No se incluye el dataset de entrenamiento. Verificar derechos de redistribución de las fotos externas y tutoriales antes de publicar. El notebook integrado no se ha reejecutado íntegramente tras los cambios Android. Pendientes: informe técnico, presentación, diagrama borde–niebla–nube, declaración de IA y revisión final de evidencias. El APK no es una versión comercial firmada. Mantener el repositorio privado mientras se revisan datos personales y permisos.

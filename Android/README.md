# Fase 6 — Maíz Edge

Aplicación Android para clasificación binaria de maíz y otras plantas mediante MobileNetV2 y TensorFlow Lite, con inferencia local sin conexión.

## Compilación e instalación

Abrir la carpeta `Android` en Android Studio (Open). SDK 35, JDK 17 y Gradle 8.11.1. Si falta el wrapper, recuperar los archivos `gradlew`, `gradlew.bat` y `gradle/wrapper` de un proyecto compatible, sin sustituir los archivos build.gradle del proyecto.

Desde PowerShell, dentro de `Android`:

```powershell
.\gradlew.bat assembleDebug
```

Activar depuración USB en la tablet, conectar y aceptar la autorización. Seleccionar el dispositivo y Run, o instalar el APK generado:

```powershell
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
& "$sdk\platform-tools\adb.exe" install -r ".\app\build\outputs\apk\debug\app-debug.apk"
```

## Uso de la aplicación

1. Seleccionar Estándar (Float32) o Ahorrador (cuantizado).
2. Capturar una fotografía o seleccionarla desde la galería. La cámara utiliza la miniatura del sistema; para resolución completa, tomar la foto con la aplicación Cámara y elegirla desde galería.
3. Consultar clasificación, modelo, confianza y tiempo de inferencia.
4. Registrar la parcela si corresponde; el valor predeterminado es Parcela general.
5. Sincronizar manualmente los diagnósticos pendientes cuando exista conexión.

El historial se conserva localmente. La inferencia no requiere conexión a Internet.

## Modelos balanceados

Los modelos se incluyen en los assets de la aplicación. Se entrenaron con 442 imágenes: 221 de maíz, 110 de trigo y 111 de bolsa de pastor. Entrada RGB 128 × 128, Float32 en rango 0–255; la normalización se realiza dentro de la red, sin dividir externamente entre 255. Salida softmax de dos clases y umbral configurado de 0.50.

| Métrica | Estándar | Ahorrador |
|---|---:|---:|
| Tamaño aproximado | 8.90 MB | 2.53 MB |
| Exactitud interna reportada | 92.54 % | 88.06 % |
| Exactitud externa (14 fotos) | 92.86 % | 85.71 % |
| Inferencia externa en CPU Colab | 3.95 ms | 8.16 ms |

Las latencias anteriores no corresponden a la tablet. La cuantización reduce el almacenamiento, pero no garantiza menor latencia.

## Sincronización con FastAPI

Para usar el servidor local, iniciar Docker, conectar PC y tablet a la misma Wi-Fi, obtener la IPv4 mediante `ipconfig` y configurar `http://IPv4:8000` en la aplicación. Permitir acceso al puerto 8000 únicamente en red privada si es necesario. HTTP local no está cifrado; no exponerlo a Internet.

La URL remota predeterminada es https://proyecto-integrador-maiz.onrender.com. La publicación y verificación de los modelos balanceados en Render están pendientes.

La aplicación envía diagnósticos JSON a `POST /resultados`, incluyendo clase, confianza, parcela, fecha, identificador local, origen, modelo y métricas de tiempo disponibles. No mostrar metadatos de depuración en el resultado no implica eliminarlos del registro interno.

## Pruebas y limitaciones

Se reportó compilación e instalación correctas y funcionamiento local de ambos modelos, incluso sin conexión. Para evaluar el rendimiento de la nueva versión en tablet, registrar al menos cinco fotografías regionales, sus etiquetas reales y mediciones repetidas de primera inferencia y posteriores; comparar con el servidor. No presentar las mediciones de modelos anteriores como resultados de la versión balanceada.

La validación externa en Colab es preliminar. El modelo no identifica individualmente todas las especies ni garantiza que otra planta sea maleza. No utilizar como única base de decisiones agrícolas. No enviar datos personales o confidenciales al servicio público de demostración.

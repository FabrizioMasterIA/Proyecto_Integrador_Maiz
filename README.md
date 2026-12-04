# Clasificación de maíz y otras plantas mediante inteligencia artificial

## Proyecto integrador — Agosto-Diciembre 2026

**Institución:** Tecnológico de Ciudad Valles  

**Carrera:** Ingeniería en Inteligencia Artificial

### Integrantes

- Juan Fabrizio Pañola Mancilla.
- Diocelyn Guadalupe Medellin Davila.

### Materias

- Cómputo Suave.
- Programación para Inteligencia Artificial.
- Arquitectura de Computadoras para IA.
- Modelos de Aprendizaje Automático.

## 1. Descripción del proyecto

Sistema de clasificación de imágenes agrícolas mediante redes neuronales convolucionales, orientado a identificar maíz y otras plantas en etapa de plántula.

El proyecto integra entrenamiento en Google Colab, transferencia de aprendizaje, cuantización de modelos, servicios web y ejecución de inteligencia artificial en dispositivos móviles sin conexión a Internet.

## 2. Aplicación web

- Aplicación: https://proyecto-integrador-maiz.onrender.com
- Documentación Swagger: https://proyecto-integrador-maiz.onrender.com/docs
- Estado de la API: https://proyecto-integrador-maiz.onrender.com/salud

## 3. Tecnologías utilizadas

- Python.
- TensorFlow y Keras.
- PyTorch.
- Scikit-learn.
- MobileNetV2.
- TensorFlow Lite.
- FastAPI.
- Docker y Docker Compose.
- SQLite.
- HTML, CSS y JavaScript.
- Kotlin y Android Studio.
- Google Colab.
- GitHub y Render.

## 4. Dataset

Se utilizó un subconjunto balanceado de Plant Seedlings Classification, distribuido mediante Kaggle.

| Especie | Imágenes |
|---|---:|
| Maíz | 221 |
| Trigo | 110 |
| Bolsa de pastor | 111 |
| Total | 442 |

- Clases: Maíz (221) y otras plantas (221).
- Entrenamiento: 309 imágenes; validación: 66; prueba: 67.
- Entrada: 128 × 128 × 3, RGB, Float32 en el rango 0–255.
- Normalización integrada en MobileNetV2: transformación al rango −1 a 1.
- Salida: dos probabilidades softmax; umbral configurado: 0.50.
- Licencia exacta del dataset pendiente de confirmar.

Fuente: https://www.kaggle.com/competitions/plant-seedlings-classification/data

La clase otras plantas no representa exclusivamente malezas. El dataset original de 4,752 imágenes corresponde a la etapa previa al balanceo.

## 5. Resultados principales

### Evaluación interna del modelo balanceado

| Indicador | Estándar (Float32) | Ahorrador (cuantizado) |
|---|---:|---:|
| Exactitud | 92.54% | 88.06% |
| F1 macro | 92.53% | 88.06% |
| Sensibilidad al maíz | 94.12% | 88.24% |
| Tamaño | 8.90 MB | 2.53 MB |
| Latencia media en Colab | 3.83 ms | 6.87 ms |

La cuantización redujo aproximadamente 71.55% el tamaño del modelo. No implica necesariamente una reducción del tiempo de inferencia.

### Validación externa

Se evaluaron 14 fotografías (8 de maíz y 6 de otras plantas: amaranto, maleza y pasto), mediante la clase de máxima probabilidad, sin rechazo por umbral.

| Indicador | Estándar | Ahorrador |
|---|---:|---:|
| Aciertos | 13/14 | 12/14 |
| Exactitud | 92.86% | 85.71% |
| Exactitud balanceada | 93.75% | 87.50% |
| F1 macro | 92.82% | 85.71% |
| Sensibilidad al maíz | 87.50% | 75.00% |
| Confianza media | 85.16% | 86.39% |
| Inferencia media en Colab | 3.95 ms | 8.16 ms |

Las evidencias se encuentran en `Validacion_Externa/Resultados_Balanceados/`. La muestra es exploratoria y no acredita desempeño regional ni rendimiento en tablet. Las métricas de la etapa anterior no son directamente comparables porque cambió el conjunto de prueba.

## 6. Arquitectura del sistema

### Nube

Google Colab para entrenamiento, evaluación y exportación de modelos. Render para el alojamiento remoto de FastAPI y la aplicación web.

### Niebla

Computadora con Docker, FastAPI y SQLite para procesamiento y almacenamiento local de diagnósticos.

### Borde

Samsung Galaxy Tab A9 con una aplicación Android desarrollada en Kotlin, capaz de realizar inferencias sin Internet, almacenar diagnósticos y sincronizarlos con el servidor.

## 7. Estructura del repositorio

- Android/: código fuente de la aplicación móvil.
- APK/: aplicación Android compilada.
- Documentacion/: investigaciones, informe técnico y presentación.
- Evidencias/: registros de pruebas realizadas.
- FastAPI_Docker/: servicio REST e interfaz web.
- Modelos/: modelos entrenados y archivos de configuración.
- Parte_A/: ejercicios matemáticos.
- Tutoriales_Fase3/: tutoriales de TensorFlow y PyTorch.
- Validacion_Externa/: fotografías y resultados de evaluación externa.
- Proyecto_Integrador_Final.ipynb: notebook integrado de las siete fases.

## 8. Ejecución local

Requisitos: Docker y Docker Compose.

Desde la raíz del repositorio:

```bash
cd FastAPI_Docker
docker compose up -d --build
docker compose ps
```

Direcciones locales:

- Aplicación web: http://localhost:8000
- Swagger: http://localhost:8000/docs
- Estado de la API: http://localhost:8000/salud

Para detener el servicio:

```bash
docker compose stop
```

## 9. Aplicación Android

Instalar el archivo APK/Maiz_Edge_Final.apk.

La aplicación permite:

- Capturar fotografías o seleccionar imágenes.
- Seleccionar el modelo Estándar (Float32) o Ahorrador (cuantizado).
- Clasificar imágenes sin Internet.
- Consultar la confianza y el tiempo de inferencia.
- Conservar el historial local.
- Sincronizar diagnósticos mediante FastAPI.

Para sincronizar remotamente, introducir la dirección del servicio Render en el campo del servidor.

## 10. Limitaciones y consideraciones éticas

- Diversidad limitada de especies de entrenamiento, aunque las clases están balanceadas.
- Sensibilidad a condiciones de iluminación y cambios de dominio.
- Validación externa limitada a 14 fotografías.
- Mediciones de rendimiento móvil incompletas.
- Persistencia del almacenamiento no garantizada en Render gratuito.
- Suspensión del servicio remoto durante periodos de inactividad.
- Ausencia de autenticación en la API pública.

El sistema es un prototipo académico de apoyo a la identificación de plantas. No sustituye la evaluación de un especialista agrícola.

No deben introducirse datos personales o información agrícola confidencial en el servicio público de demostración.

## 11. Uso de inteligencia artificial generativa

Se utilizó ChatGPT como herramienta de apoyo para la programación y la organización de resultados.

Los resultados experimentales corresponden a las ejecuciones registradas en los materiales del proyecto.

## 12. Estado del proyecto

Prototipo académico implementado, con aplicación móvil, servicio REST, interfaz web y despliegue remoto previo. La publicación y verificación remota de los modelos balanceados están pendientes.

Diciembre de 2026.

# \# Clasificación de maíz y otras plantas mediante inteligencia artificial

# 

# \## Proyecto integrador — Agosto-Diciembre 2026

# 

# \*\*Institución:\*\* Tecnológico de Ciudad Valles  

# \*\*Carrera:\*\* Ingeniería en Inteligencia Artificial

# 

# \### Integrantes

# 

# \- Juan Fabrizio Pañola Mancilla.

# \- Diocelyn Guadalupe Medellin Davila.

# 

# \### Materias

# 

# \- Cómputo Suave.

# \- Programación para Inteligencia Artificial.

# \- Arquitectura de Computadoras para IA.

# \- Modelos de Aprendizaje Automático.

# 

# \## 1. Descripción del proyecto

# 

# Sistema de clasificación de imágenes agrícolas mediante redes neuronales convolucionales, orientado a identificar maíz y otras plantas en etapa de plántula.

# 

# El proyecto integra entrenamiento en Google Colab, transferencia de aprendizaje, cuantización de modelos, servicios web y ejecución de inteligencia artificial en dispositivos móviles sin conexión a Internet.

# 

# \## 2. Aplicación web

# 

# \- Aplicación: https://proyecto-integrador-maiz.onrender.com

# \- Documentación Swagger: https://proyecto-integrador-maiz.onrender.com/docs

# \- Estado de la API: https://proyecto-integrador-maiz.onrender.com/salud

# 

# \## 3. Tecnologías utilizadas

# 

# \- Python.

# \- TensorFlow y Keras.

# \- PyTorch.

# \- Scikit-learn.

# \- MobileNetV2.

# \- TensorFlow Lite.

# \- FastAPI.

# \- Docker y Docker Compose.

# \- SQLite.

# \- HTML, CSS y JavaScript.

# \- Kotlin y Android Studio.

# \- Google Colab.

# \- GitHub y Render.

# 

# \## 4. Dataset

# 

# Se utilizó Plant Seedlings Classification, distribuido mediante Kaggle.

# 

# \- Total de imágenes: 4,752.

# \- Especies originales: 12.

# \- Imágenes de maíz: 221.

# \- Imágenes de otras plantas: 4,531.

# \- Entrenamiento: 3,326 imágenes.

# \- Validación: 713 imágenes.

# \- Prueba: 713 imágenes.

# \- Resolución de entrada: 128 × 128 × 3.

# \- Normalización: valores entre 0 y 1.

# \- Licencia: CC BY-SA 4.0.

# 

# Fuente: https://www.kaggle.com/competitions/plant-seedlings-classification/data

# 

# Licencia: https://creativecommons.org/licenses/by-sa/4.0/

# 

# Las especies originales fueron agrupadas en dos categorías. La clase otras plantas no representa exclusivamente malezas.

# 

# \## 5. Resultados principales

# 

# | Indicador | CNN base | MobileNetV2 |

# |---|---:|---:|

# | Exactitud | 75.60% | 97.19% |

# | F1 macro | 52.53% | 86.76% |

# | Exactitud balanceada | 69.91% | 94.20% |

# | Maíz correctamente identificado | 21/33 | 30/33 |

# 

# \### Optimización de modelos

# 

# | Característica | Float32 | Cuantizado |

# |---|---:|---:|

# | Exactitud | 97.19% | 97.34% |

# | Tamaño | 8.90 MB | 2.53 MB |

# | Latencia media en Colab | 2.96 ms | 8.21 ms |

# 

# La cuantización permitió reducir aproximadamente 71.55% el tamaño del modelo. Esto no implica necesariamente una reducción del tiempo de inferencia.

# 

# La validación externa con diez fotografías de Internet obtuvo una exactitud del 70% en Colab. Estos resultados son exploratorios y no representan una validación regional definitiva.

# 

# \## 6. Arquitectura del sistema

# 

# \### Nube

# 

# Google Colab para entrenamiento, evaluación y exportación de modelos. Render para el alojamiento remoto de FastAPI y la aplicación web.

# 

# \### Niebla

# 

# Computadora con Docker, FastAPI y SQLite para procesamiento y almacenamiento local de diagnósticos.

# 

# \### Borde

# 

# Samsung Galaxy Tab A9 con una aplicación Android desarrollada en Kotlin, capaz de realizar inferencias sin Internet, almacenar diagnósticos y sincronizarlos con el servidor.

# 

# \## 7. Estructura del repositorio

# 

# \- Android/: código fuente de la aplicación móvil.

# \- APK/: aplicación Android compilada.

# \- Documentacion/: investigaciones, informe técnico y presentación.

# \- Evidencias/: registros de pruebas realizadas.

# \- FastAPI\_Docker/: servicio REST e interfaz web.

# \- Modelos/: modelos entrenados y archivos de configuración.

# \- Parte\_A/: ejercicios matemáticos.

# \- Tutoriales\_Fase3/: tutoriales de TensorFlow y PyTorch.

# \- Validacion\_Externa/: fotografías y resultados de evaluación externa.

# \- Proyecto\_Integrador\_Final.ipynb: notebook integrado de las siete fases.

# 

# \## 8. Ejecución local

# 

# Requisitos: Docker y Docker Compose.

# 

# Desde la raíz del repositorio:

# 

# ```bash

# cd FastAPI\_Docker

# docker compose up -d --build

# docker compose ps

# ```

# 

# Direcciones locales:

# 

# \- Aplicación web: http://localhost:8000

# \- Swagger: http://localhost:8000/docs

# \- Estado de la API: http://localhost:8000/salud

# 

# Para detener el servicio:

# 

# ```bash

# docker compose stop

# ```

# 

# \## 9. Aplicación Android

# 

# Instalar el archivo APK/Maiz\_Edge\_Final.apk.

# 

# La aplicación permite:

# 

# \- Capturar fotografías o seleccionar imágenes.

# \- Seleccionar el modelo Float32 o cuantizado.

# \- Clasificar imágenes sin Internet.

# \- Consultar la confianza y el tiempo de inferencia.

# \- Conservar el historial local.

# \- Sincronizar diagnósticos mediante FastAPI.

# 

# Para sincronizar remotamente, introducir la dirección del servicio Render en el campo del servidor.

# 

# \## 10. Limitaciones y consideraciones éticas

# 

# \- Desbalance entre las clases del dataset.

# \- Sensibilidad a condiciones de iluminación y cambios de dominio.

# \- Validación externa limitada a fotografías de Internet.

# \- Mediciones de rendimiento móvil incompletas.

# \- Almacenamiento no persistente garantizado en Render gratuito.

# \- Suspensión del servicio remoto durante periodos de inactividad.

# \- Ausencia de autenticación en la API pública.

# 

# El sistema es un prototipo académico de apoyo a la identificación de plantas. No sustituye la evaluación de un especialista agrícola.

# 

# No deben introducirse datos personales o información agrícola confidencial en el servicio público de demostración.

# 

# \## 11. Uso de inteligencia artificial generativa

# 

# Se utilizó ChatGPT como herramienta de apoyo para la programación y la organización de resultados.

# 

# Los resultados experimentales corresponden a las ejecuciones registradas en los materiales del proyecto.

# 

# \## 12. Estado del proyecto

# 

# Prototipo académico implementado, con aplicación móvil, servicio REST, interfaz web y despliegue remoto funcional.

# 

# Diciembre de 2026.


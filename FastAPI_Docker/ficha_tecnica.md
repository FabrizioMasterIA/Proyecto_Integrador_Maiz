# Ficha técnica del modelo

## Información general

- Proyecto: Clasificación de maíz y otras plantas en etapa de plántula.
- Arquitectura: MobileNetV2 mediante transferencia de aprendizaje.
- Clasificación: Binaria.
- Clases: Maíz y otras plantas.

## Dataset

Se utilizó un subconjunto balanceado de Plant Seedlings Classification.

| Especie | Imágenes |
|---|---:|
| Maíz | 221 |
| Trigo | 110 |
| Bolsa de pastor | 111 |
| Total | 442 |

Distribución de clases: 50 % maíz y 50 % otras plantas.

Particiones: 309 imágenes de entrenamiento, 66 de validación y 67 de prueba.

Licencia exacta del dataset pendiente de confirmar.

## Especificaciones técnicas

- Entrada: 128 × 128 píxeles, RGB.
- Tipo de dato: Float32.
- Rango de entrada: 0–255.
- Normalización integrada: Rescaling(1/127.5, offset=-1).
- Salida: Dos probabilidades mediante Softmax.
- Formatos: TensorFlow Lite Float32 y cuantización dinámica.

## Resultados internos

| Métrica | Estándar | Ahorrador |
|---|---:|---:|
| Exactitud | 92.54 % | 88.06 % |
| F1 macro | 92.53 % | 88.06 % |
| Sensibilidad al maíz | 94.12 % | 88.24 % |
| Tamaño | 8.90 MB | 2.53 MB |
| Inferencia CPU Colab | 3.83 ms | 6.87 ms |

La cuantización permite reducir aproximadamente un 71.55 % el tamaño del modelo.

## Validación externa

Se evaluaron 14 fotografías de maíz, amaranto, maleza y pasto.

| Métrica | Estándar | Ahorrador |
|---|---:|---:|
| Aciertos | 13/14 | 12/14 |
| Exactitud | 92.86 % | 85.71 % |
| Exactitud balanceada | 93.75 % | 87.50 % |
| F1 macro | 92.82 % | 85.71 % |
| Sensibilidad al maíz | 87.50 % | 75.00 % |
| Confianza media | 85.16 % | 86.39 % |
| Inferencia CPU Colab | 3.95 ms | 8.16 ms |

## Implementación

- Android: Inferencia local sin conexión mediante TFLite.
- FastAPI: Servicio de clasificación y registro de diagnósticos.
- Docker: Contenerización del servicio.
- Render: Alojamiento remoto.
- SQLite: Almacenamiento de diagnósticos.

## Limitaciones

El modelo fue entrenado únicamente con tres especies agrupadas en dos clases. No identifica individualmente todas las especies ni garantiza que una planta distinta del maíz sea maleza.

La iluminación, el ruido, el fondo y las especies no representadas pueden afectar su rendimiento. La validación externa es preliminar debido al tamaño reducido de la muestra.

No debe utilizarse como única base para decisiones agrícolas.
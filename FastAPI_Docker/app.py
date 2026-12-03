import json, os, sqlite3, time, threading, io
from pathlib import Path
from typing import Literal
from datetime import datetime, timezone
import numpy as np
from PIL import Image, ImageOps, UnidentifiedImageError
from fastapi import FastAPI, UploadFile, File, HTTPException
from fastapi.responses import FileResponse
from pydantic import BaseModel, Field
import tensorflow as tf

Interpreter = tf.lite.Interpreter
ROOT=Path(__file__).parent
cfg=json.loads((ROOT/'modelos/config.json').read_text(encoding='utf-8'))
DB=Path(os.getenv('DB_PATH',str(ROOT/'datos/historial.db'))); DB.parent.mkdir(parents=True,exist_ok=True)
with sqlite3.connect(DB) as c:
    c.execute('CREATE TABLE IF NOT EXISTS resultados (id INTEGER PRIMARY KEY, clase TEXT, confianza REAL, parcela TEXT, fecha TEXT)')
    c.execute('BEGIN IMMEDIATE')
    existing = {row[1] for row in c.execute('PRAGMA table_info(resultados)')}
    for name, kind in [('modelo','TEXT'), ('origen','TEXT'), ('inferencia_ms','REAL'), ('total_ms','REAL'), ('primera_inferencia','INTEGER'), ('id_local','TEXT')]:
        if name not in existing:
            c.execute(f'ALTER TABLE resultados ADD COLUMN {name} {kind}')
    c.execute('CREATE UNIQUE INDEX IF NOT EXISTS resultados_id_local ON resultados(id_local)')
app=FastAPI(title='Diagnóstico agrícola')
lock=threading.Lock(); models={}
class Resultado(BaseModel):
    clase: str
    confianza: float=Field(ge=0,le=1)
    parcela: str=Field(default='',max_length=200)
    fecha: datetime | None=None
    modelo: Literal['float32','cuantizado'] | None=None
    origen: Literal['web','tablet'] | None=None
    inferencia_ms: float | None=Field(default=None,ge=0,allow_inf_nan=False)
    total_ms: float | None=Field(default=None,ge=0,allow_inf_nan=False)
    primera_inferencia: bool | None=None
    id_local: str | None=Field(default=None,min_length=1,max_length=100)
@app.get('/')
def home(): return FileResponse(ROOT/'web/index.html')
@app.get('/salud')
def salud(): return {'estado':'ok','modelo':cfg['modelo']}
@app.post('/predecir')
def predecir(imagen: UploadFile=File(...), modelo: str='float32'):
    if modelo not in ('float32','cuantizado'): raise HTTPException(400,'Modelo desconocido')
    raw=imagen.file.read(10*1024*1024+1)
    if len(raw)>10*1024*1024: raise HTTPException(413,'Máximo 10 MB')
    try:
        with Image.open(io.BytesIO(raw)) as im:
            if im.width*im.height>25000000: raise ValueError('Imagen demasiado grande')
            a=np.asarray(ImageOps.exif_transpose(im).convert('RGB').resize(tuple(cfg['tamano_imagen']),Image.Resampling.BILINEAR),dtype=np.float32)[None]/255
    except (OSError,ValueError,Image.DecompressionBombError): raise HTTPException(400,'Imagen inválida o demasiado grande')
    with lock:
        start=time.perf_counter(); primera=modelo not in models
        if primera:
            it=Interpreter(model_path=str(ROOT/'modelos'/f'modelo_{modelo}.tflite'),num_threads=1); it.allocate_tensors(); models[modelo]=it
        it=models[modelo]; i=it.get_input_details()[0]; o=it.get_output_details()[0]
        it.set_tensor(i['index'],a); it.invoke(); p=it.get_tensor(o['index'])[0].copy(); ms=(time.perf_counter()-start)*1000
    k=int(p.argmax()); conf=float(p[k]); clase=cfg['clases'][k] if conf>=cfg['umbral'] else 'No concluyente'
    return {'clase':clase,'confianza':conf,'probabilidad':conf,'modelo':modelo,'umbral':cfg['umbral'],'inferencia_ms':ms,'primera_inferencia':primera,'probabilidades':dict(zip(cfg['clases'],map(float,p)))}
@app.post('/resultados',status_code=201)
def guardar(r: Resultado):
    if r.clase not in cfg['clases']+['No concluyente']: raise HTTPException(400,'Clase inválida')
    fecha=(r.fecha or datetime.now(timezone.utc)).isoformat()
    with sqlite3.connect(DB) as c:
        c.row_factory=sqlite3.Row
        cur=c.execute('INSERT INTO resultados(clase,confianza,parcela,fecha,modelo,origen,inferencia_ms,total_ms,primera_inferencia,id_local) VALUES(?,?,?,?,?,?,?,?,?,?) ON CONFLICT(id_local) DO NOTHING', (r.clase,r.confianza,r.parcela,fecha,r.modelo,r.origen,r.inferencia_ms,r.total_ms,r.primera_inferencia,r.id_local))
        row=c.execute('SELECT * FROM resultados WHERE id_local=?',(r.id_local,)).fetchone() if r.id_local else c.execute('SELECT * FROM resultados WHERE id=?',(cur.lastrowid,)).fetchone()
    return dict(row)
@app.get('/resultados')
def resultados(parcela: str='',fecha: str=''):
    with sqlite3.connect(DB) as c:
        c.row_factory=sqlite3.Row
        return [dict(r) for r in c.execute('SELECT * FROM resultados WHERE (?="" OR parcela=?) AND (?="" OR substr(fecha,1,10)=?) ORDER BY fecha DESC',(parcela,parcela,fecha,fecha))]

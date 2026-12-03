package com.maiz.edge

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.ColorSpace
import java.io.ByteArrayOutputStream
import kotlin.math.abs
import kotlin.math.floor
import android.provider.MediaStore
import android.widget.*
import android.view.ViewGroup
import android.os.SystemClock
import org.tensorflow.lite.Interpreter
import org.tensorflow.lite.DataType
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.Locale

class MainActivity : Activity() {
    private val worker = Executors.newSingleThreadExecutor()
    private var photo: Bitmap? = null
    private var result: JSONObject? = null
    private lateinit var preview: ImageView
    private lateinit var status: TextView
    private lateinit var model: Spinner
    private lateinit var server: EditText
    private lateinit var parcel: EditText
    private lateinit var classify: Button
    private lateinit var send: Button
    private lateinit var camera: Button
    private lateinit var gallery: Button
    private val interpreters = mutableMapOf<String, Interpreter>()
    private lateinit var config: JSONObject
    private lateinit var history: TextView
    private lateinit var sync: Button
    private val prefs by lazy { getSharedPreferences("diagnosticos", MODE_PRIVATE) }
    private fun records() = org.json.JSONArray(prefs.getString("historial", "[]") ?: "[]")
    private fun saveRecords(a: org.json.JSONArray) {
        check(prefs.edit().putString("historial", a.toString()).commit()) { "No se pudo guardar el historial" }
    }
    private fun refreshHistory() {
        val a = records()
        val lines = (0 until a.length()).reversed().map { i ->
            val r = a.getJSONObject(i)
            String.format(Locale.US, "%s | %s | %s | %.2f%% | %s | red: %s ms", r.optString("fecha"), r.optString("parcela"), r.optString("clase"), r.optDouble("confianza")*100, if (r.optBoolean("enviado")) "Enviado" else "Pendiente", r.optString("red_ms", "—"))
        }
        history.text = if (lines.isEmpty()) "Sin diagnósticos" else lines.joinToString("\n\n")
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        config = JSONObject(assets.open("config.json").bufferedReader().use { it.readText() })
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24,48,24,32) }
        val scroll = ScrollView(this); scroll.addView(layout); setContentView(scroll)
        fun label(s: String) = TextView(this).apply { text=s; textSize=18f; layout.addView(this) }
        fun button(s: String, action: () -> Unit) = Button(this).apply { text=s; layout.addView(this); setOnClickListener { action() } }
        label("Maíz y otras plantas · Edge")
        label("Clasificación local sin Internet")
        preview=ImageView(this).apply { adjustViewBounds=true; scaleType=ImageView.ScaleType.FIT_CENTER; layout.addView(this, ViewGroup.LayoutParams(-1, 480)) }
        camera=button("Tomar fotografía") { try { startActivityForResult(Intent(MediaStore.ACTION_IMAGE_CAPTURE), 1) } catch(e: Exception) { status.text=e.message } }
        gallery=button("Elegir imagen") { startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type="image/*"; addCategory(Intent.CATEGORY_OPENABLE) },2) }
        model=Spinner(this).apply { adapter=ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, listOf("float32","cuantizado")); layout.addView(this) }
        classify=button("Clasificar en tablet") { predict() }
        status=label("Selecciona una fotografía")
        parcel=EditText(this).apply { hint="Parcela"; layout.addView(this) }
        server=EditText(this).apply { hint="http://IP-DE-PC:8000"; inputType=android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_URI; layout.addView(this) }
        send=button("Enviar diagnóstico a FastAPI") { upload() }; send.isEnabled=false
        sync=button("Sincronizar pendientes") { synchronize() }
        label("Historial local")
        history=label("")
        refreshHistory()
    }
    @Deprecated("Activity result legacy API")
    override fun onActivityResult(requestCode:Int,resultCode:Int,data:Intent?) {
        super.onActivityResult(requestCode,resultCode,data)
        if(resultCode!=RESULT_OK) return
        photo = null; result = null; send.isEnabled = false; preview.setImageDrawable(null)
        try {
            photo=if(requestCode==1) data?.extras?.get("data") as? Bitmap else data?.data?.let { uri ->
                val bytes = contentResolver.openInputStream(uri)?.use { stream ->
                    val out = ByteArrayOutputStream()
                    val block = ByteArray(8192)
                    while (true) {
                        val n = stream.read(block)
                        if (n < 0) break
                        require(out.size() + n <= 20 * 1024 * 1024) { "Imagen demasiado grande" }
                        out.write(block, 0, n)
                    }
                    out.toByteArray()
                } ?: error("No se pudo abrir la imagen")
                val clean = withoutColorProfile(bytes)
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(clean))) { decoder, info, _ ->
                    require(info.size.width.toLong() * info.size.height <= 25000000L) { "Imagen demasiado grande" }
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.setTargetColorSpace(ColorSpace.get(ColorSpace.Named.SRGB))
                }
            }
            preview.setImageBitmap(photo); result=null; send.isEnabled=false; status.text="Imagen lista"
        } catch(e:Exception) { status.text="Error: ${e.message}" }
    }
    // Preserve encoded RGB samples by removing color metadata before decoding.
    // EXIF orientation and compressed image data are retained.
    private fun withoutColorProfile(bytes: ByteArray): ByteArray {
        fun u(i: Int) = bytes[i].toInt() and 255
        val out = ByteArrayOutputStream(bytes.size)
        if (bytes.size >= 8 && bytes.copyOfRange(0, 8).contentEquals(
                byteArrayOf(-119, 80, 78, 71, 13, 10, 26, 10))) {
            out.write(bytes, 0, 8)
            var p = 8
            while (p + 12 <= bytes.size) {
                val n = (u(p).toLong() shl 24) or (u(p+1).toLong() shl 16) or (u(p+2).toLong() shl 8) or u(p+3).toLong()
                require(n <= bytes.size.toLong() - p - 12) { "PNG inválido" }
                val size = n.toInt() + 12
                val type = String(bytes, p+4, 4, Charsets.US_ASCII)
                if (type !in setOf("iCCP", "gAMA", "cHRM", "sRGB", "cICP")) out.write(bytes, p, size)
                p += size
                if (type == "IEND") return out.toByteArray()
            }
            error("PNG incompleto")
        }
        if (bytes.size >= 2 && u(0) == 255 && u(1) == 216) {
            out.write(bytes, 0, 2)
            var p = 2
            while (p < bytes.size) {
                val start = p
                require(u(p) == 255) { "JPEG inválido" }
                while (p < bytes.size && u(p) == 255) p++
                require(p < bytes.size) { "JPEG incompleto" }
                val marker = u(p++)
                if (marker == 218 || marker == 217) {
                    out.write(bytes, start, bytes.size-start)
                    return out.toByteArray()
                }
                if (marker == 1 || marker in 208..215) {
                    out.write(bytes, start, p-start); continue
                }
                require(p+2 <= bytes.size) { "JPEG incompleto" }
                val n = u(p)*256 + u(p+1)
                require(n >= 2 && n <= bytes.size-p) { "JPEG inválido" }
                val icc = marker == 226 && n >= 14 && String(bytes, p+2, 12, Charsets.US_ASCII) == "ICC_PROFILE\u0000"
                if (!icc) out.write(bytes, start, p+n-start)
                p += n
            }
            error("JPEG incompleto")
        }
        // Other formats use Android's normal decoder; exact parity is not guaranteed.
        return bytes
    }

    private data class Weights(val start: Int, val values: IntArray)
    private fun weights(source: Int, target: Int): Array<Weights> {
        val scale = source.toDouble() / target
        val support = maxOf(1.0, scale)
        return Array(target) { i ->
            val center = (i + 0.5) * scale
            val lo = maxOf(0, (center-support+0.5).toInt())
            val hi = minOf(source, (center+support+0.5).toInt())
            val w = DoubleArray(hi-lo) { j -> maxOf(0.0, 1.0-abs((lo+j-center+0.5)/support)) }
            val sum = w.sum()
            Weights(lo, IntArray(w.size) { j -> floor(w[j]/sum*4194304.0+0.5).toInt() })
        }
    }
    // Pillow-style separable bilinear filter with widened support for downsampling.
    private fun pillowBilinear(bitmap: Bitmap, width: Int, height: Int): IntArray {
        val sw = bitmap.width; val sh = bitmap.height
        val wx = weights(sw, width); val wy = weights(sh, height)
        val row = IntArray(sw)
        val tmp = IntArray(width*sh)
        fun filter(w: Weights, sample: (Int) -> Int): Int {
            var r = 2097152L; var g = 2097152L; var b = 2097152L
            for (j in w.values.indices) {
                val p = sample(w.start+j); val k = w.values[j].toLong()
                r += ((p ushr 16) and 255)*k
                g += ((p ushr 8) and 255)*k
                b += (p and 255)*k
            }
            return (0xff shl 24) or ((r shr 22).toInt().coerceIn(0,255) shl 16) or
                ((g shr 22).toInt().coerceIn(0,255) shl 8) or (b shr 22).toInt().coerceIn(0,255)
        }
        for (y in 0 until sh) {
            bitmap.getPixels(row, 0, sw, 0, y, sw, 1)
            for (x in 0 until width) tmp[y*width+x] = filter(wx[x]) { row[it] }
        }
        return IntArray(width*height) { i ->
            val x = i%width; val y = i/width
            filter(wy[y]) { tmp[it*width+x] }
        }
    }

    private fun busy(value:Boolean) { classify.isEnabled=!value; camera.isEnabled=!value; gallery.isEnabled=!value; model.isEnabled=!value; send.isEnabled=!value && result!=null; sync.isEnabled=!value }
    private fun predict() {
        val bitmap=photo ?: run { status.text="Selecciona una imagen"; return }
        val name=model.selectedItem.toString(); val plot=parcel.text.toString(); result=null; busy(true)
        worker.execute {
            try {
                val total=SystemClock.elapsedRealtimeNanos()
                val first=!interpreters.containsKey(name)
                val it=interpreters.getOrPut(name) { val bytes=assets.open("modelo_${name}.tflite").use { f->f.readBytes() }; val buffer=ByteBuffer.allocateDirect(bytes.size).order(ByteOrder.nativeOrder()); buffer.put(bytes); buffer.rewind(); Interpreter(buffer,Interpreter.Options().setNumThreads(1)) }
                val input=it.getInputTensor(0); val output=it.getOutputTensor(0)
                require(input.shape().contentEquals(intArrayOf(1,128,128,3))) { "Forma de entrada inesperada" }
                require(input.dataType()==DataType.FLOAT32 && output.dataType()==DataType.FLOAT32) { "Se esperaba entrada y salida float32" }
                val pixels = pillowBilinear(bitmap, 128, 128)
                val buf=ByteBuffer.allocateDirect(128*128*3*4).order(ByteOrder.nativeOrder())
                for(p in pixels) { buf.putFloat(((p shr 16) and 255)/255f); buf.putFloat(((p shr 8) and 255)/255f); buf.putFloat((p and 255)/255f) }; buf.rewind()
                val raw = ByteArray(buf.capacity())
                buf.duplicate().apply { rewind(); get(raw) }
                val hash = java.security.MessageDigest.getInstance("SHA-256").digest(raw).joinToString("") { "%02x".format(it.toInt() and 255) }
                val values = buf.duplicate().order(ByteOrder.nativeOrder()).asFloatBuffer()
                var min = 1f; var max = 0f; var sum = 0.0
                while (values.hasRemaining()) { val v = values.get(); min = minOf(min,v); max = maxOf(max,v); sum += v }
                val stats = String.format(Locale.US, "Imagen: %d x %d\nMin: %.8f Max: %.8f Media: %.8f\nSHA256: %s", bitmap.width, bitmap.height, min, max, sum/(128*128*3), hash)
                val out=Array(1){FloatArray(2)}; val start=SystemClock.elapsedRealtimeNanos(); it.run(buf,out); val ms=(SystemClock.elapsedRealtimeNanos()-start)/1e6
                val k=if(out[0][0]>=out[0][1]) 0 else 1; val conf=out[0][k].toDouble(); val cls=if(conf>=config.getDouble("umbral")) config.getJSONArray("clases").getString(k) else "No concluyente"
                val elapsed=(SystemClock.elapsedRealtimeNanos()-total)/1e6
                val r=JSONObject().put("clase",cls).put("confianza",conf)
                    .put("id_local",java.util.UUID.randomUUID().toString()).put("parcela",plot)
                    .put("fecha",java.time.Instant.now().toString()).put("modelo",name)
                    .put("inferencia_ms",ms).put("total_ms",elapsed).put("primera",first).put("enviado",false)
                val a=records(); a.put(r); saveRecords(a)
                runOnUiThread { result=r; status.text=String.format(Locale.US,"%s\nModelo: %s\nConfianza: %.2f%%\nInferencia: %.2f ms\nTotal: %.2f ms\nPrimera: %s",cls,name,conf*100,ms,elapsed,if(first) "Sí" else "No") + "\n" + stats + String.format(Locale.US, "\nMaíz: %.8f\nOtras plantas: %.8f", out[0][0], out[0][1]); refreshHistory(); busy(false) }
            } catch(e:Exception) { runOnUiThread { status.text="Error de inferencia: ${e.message}"; busy(false) } }
        }
    }
    private fun upload() {
        val r=result ?: return
        val a=records()
        for (i in 0 until a.length()) {
            val item=a.getJSONObject(i)
            if (item.optString("id_local")==r.optString("id_local") && !item.optBoolean("enviado")) {
                item.put("parcela",parcel.text.toString())
            }
        }
        try { saveRecords(a) } catch(e:Exception) { status.text=e.message; return }
        synchronize(r.optString("id_local"))
    }
    private fun synchronize(only: String? = null) {
        val address=server.text.toString().trim().trimEnd('/')
        if (address.isEmpty()) { Toast.makeText(this,"Introduce la dirección del servidor",Toast.LENGTH_LONG).show(); return }
        busy(true)
        worker.execute {
            var count=0
            var message=""
            try {
                val a=records()
                for (i in 0 until a.length()) {
                    val r=a.getJSONObject(i)
                    if (r.optBoolean("enviado") || (only!=null && r.optString("id_local")!=only)) continue
                    val payload=JSONObject().put("clase",r.getString("clase")).put("confianza",r.getDouble("confianza")).put("parcela",r.optString("parcela")).put("fecha",r.getString("fecha"))
                    val start=SystemClock.elapsedRealtimeNanos()
                    val conn=URL("$address/resultados").openConnection() as HttpURLConnection
                    try {
                        conn.requestMethod="POST"; conn.connectTimeout=5000; conn.readTimeout=5000; conn.doOutput=true
                        conn.setRequestProperty("Content-Type","application/json")
                        conn.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                        val code=conn.responseCode; require(code==201) { "HTTP $code" }
                        r.put("red_ms",(SystemClock.elapsedRealtimeNanos()-start)/1e6).put("enviado",true)
                        saveRecords(a); count++
                    } finally { conn.disconnect() }
                }
                message="Sincronizados: $count"
            } catch(e:Exception) { message="Sincronizados: $count. Pendientes conservados: ${e.message}" }
            runOnUiThread { refreshHistory(); Toast.makeText(this,message,Toast.LENGTH_LONG).show(); busy(false) }
        }
    }
    override fun onDestroy() { worker.execute { interpreters.values.forEach { it.close() } }; worker.shutdown(); super.onDestroy() }
}

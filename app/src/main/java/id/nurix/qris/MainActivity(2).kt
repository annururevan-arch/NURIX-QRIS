package id.nurix.qris

import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF08090C)
private val Panel = Color(0xFF12141A)
private val Red = Color(0xFFFF4B4B)
private val Muted = Color(0xFF9A9DA7)

private data class DesignTemplate(
    val name: String,
    val imageRes: Int,
    val aspectRatio: Float,
    val qrX: Float,
    val qrY: Float,
    val qrW: Float,
    val qrH: Float,
    val qrRotation: Float = 0f
)

private val templates = listOf(
    DesignTemplate("ANIME 01", R.drawable.q1, 0.777778f, 0.091983f, 0.314740f, 0.467076f, 0.367049f),
    DesignTemplate("ANIME 02", R.drawable.q2, 0.777778f, 0.218858f, 0.335784f, 0.516897f, 0.388038f),
    DesignTemplate("ANIME 03", R.drawable.q3, 0.777778f, 0.219524f, 0.336343f, 0.514821f, 0.387500f),
    DesignTemplate("ANIME 04", R.drawable.q4, 0.777778f, 0.223036f, 0.336181f, 0.509286f, 0.383194f),
    DesignTemplate("ANIME 05", R.drawable.q5, 1.000000f, 0.445637f, 0.317022f, 0.448725f, 0.419081f),
    DesignTemplate("ANIME 06", R.drawable.q6, 1.000000f, 0.043812f, 0.216884f, 0.499875f, 0.598106f),
    DesignTemplate("ANIME 07", R.drawable.q7, 1.000000f, 0.052838f, 0.352641f, 0.490575f, 0.485344f),
    DesignTemplate("ANIME 08", R.drawable.q8, 1.000000f, 0.039663f, 0.240241f, 0.555675f, 0.587644f),
    DesignTemplate("ANIME 09", R.drawable.q9, 1.000000f, 0.040856f, 0.100706f, 0.454537f, 0.649837f),
    DesignTemplate("ANIME 10", R.drawable.q10, 1.020202f, 0.035891f, 0.377525f, 0.460396f, 0.469697f),
    DesignTemplate("ANIME 11", R.drawable.q11, 1.000000f, 0.036469f, 0.240241f, 0.470813f, 0.587644f),
    DesignTemplate("ANIME 12", R.drawable.q12, 1.000000f, 0.036469f, 0.240844f, 0.470813f, 0.587063f),
    DesignTemplate("ANIME 13", R.drawable.q13, 1.000000f, 0.052794f, 0.351434f, 0.489413f, 0.486506f),
    DesignTemplate("ANIME 14", R.drawable.q14, 0.980198f, 0.093308f, 0.236699f, 0.399242f, 0.370043f),
    DesignTemplate("ANIME 15", R.drawable.q15, 1.000000f, 0.097903f, 0.247422f, 0.376069f, 0.363281f),
    DesignTemplate("ANIME 16", R.drawable.q16, 1.000000f, 0.491147f, 0.201769f, 0.395831f, 0.428963f),
    DesignTemplate("ANIME 17", R.drawable.q17, 1.000000f, 0.085456f, 0.243900f, 0.394088f, 0.385950f),
    DesignTemplate("ANIME 18", R.drawable.q18, 1.000000f, 0.080928f, 0.483450f, 0.390019f, 0.390600f),
    DesignTemplate("ANIME 19", R.drawable.q19, 1.000000f, 0.052884f, 0.306575f, 0.458606f, 0.506850f),
    DesignTemplate("ANIME 20", R.drawable.q20, 1.000000f, 0.070584f, 0.395497f, 0.430706f, 0.428381f),
    DesignTemplate("ANIME 21", R.drawable.q21, 1.000000f, 0.049462f, 0.431566f, 0.467325f, 0.489994f),
    DesignTemplate("ANIME 22", R.drawable.q22, 1.000000f, 0.101294f, 0.427631f, 0.349913f, 0.352238f),
    DesignTemplate("ANIME 23", R.drawable.q23, 1.000000f, 0.032016f, 0.281500f, 0.485344f, 0.604500f),
    DesignTemplate("ANIME 24", R.drawable.q24, 1.020202f, 0.561575f, 0.222973f, 0.370043f, 0.372235f),
    DesignTemplate("ANIME 25", R.drawable.q25, 1.045455f, 0.585577f, 0.230604f, 0.342432f, 0.352713f),
    DesignTemplate("ANIME 26", R.drawable.q26, 1.020202f, 0.582379f, 0.230442f, 0.330910f, 0.335833f),
    DesignTemplate("ANIME 27", R.drawable.q27, 1.020202f, 0.056154f, 0.331556f, 0.521974f, 0.523125f),
    DesignTemplate("ANIME 28", R.drawable.q28, 1.000000f, 0.045422f, 0.327834f, 0.526031f, 0.523706f),
    DesignTemplate("ANIME 29", R.drawable.q29, 1.020202f, 0.040282f, 0.324223f, 0.527729f, 0.529583f),
    DesignTemplate("ANIME 30", R.drawable.q30, 1.000000f, 0.056837f, 0.190050f, 0.513825f, 0.516150f),
    DesignTemplate("ANIME 31", R.drawable.q31, 1.000000f, 0.362994f, 0.139834f, 0.577763f, 0.477206f),
    DesignTemplate("ANIME 32", R.drawable.q32, 1.000000f, 0.563956f, 0.314769f, 0.370838f, 0.359212f),
    DesignTemplate("ANIME 33", R.drawable.q33, 1.000000f, 0.116431f, 0.276969f, 0.403388f, 0.401063f),
    DesignTemplate("ANIME 34", R.drawable.q34, 1.000000f, 0.174834f, 0.409803f, 0.593456f, 0.459769f),
    DesignTemplate("ANIME 35", R.drawable.q35, 1.000000f, 0.435081f, 0.185431f, 0.533587f, 0.542887f),

    // Koordinat q36-q45 adalah perkiraan awal dari gambar; cek hasil preview sebelum dipakai transaksi.
    DesignTemplate("ANIME 36", R.drawable.q36, 1.000000f, 0.475f, 0.285f, 0.385f, 0.370f),
    DesignTemplate("ANIME 37", R.drawable.q37, 1.000000f, 0.485f, 0.315f, 0.385f, 0.385f, 5f),
    DesignTemplate("ANIME 38", R.drawable.q38, 1.000000f, 0.045f, 0.270f, 0.370f, 0.385f, -5f),
    DesignTemplate("ANIME 39", R.drawable.q39, 1.000000f, 0.055f, 0.180f, 0.400f, 0.400f),
    DesignTemplate("ANIME 40", R.drawable.q40, 1.000000f, 0.025f, 0.075f, 0.350f, 0.350f),
    DesignTemplate("ANIME 41", R.drawable.q41, 1.000000f, 0.505f, 0.345f, 0.385f, 0.395f),
    DesignTemplate("ANIME 42", R.drawable.q42, 1.000000f, 0.465f, 0.285f, 0.410f, 0.410f),
    DesignTemplate("ANIME 43", R.drawable.q43, 1.030242f, 0.545f, 0.345f, 0.280f, 0.290f),
    DesignTemplate("ANIME 44", R.drawable.q44, 1.000000f, 0.045f, 0.055f, 0.320f, 0.320f),
    DesignTemplate("ANIME 45", R.drawable.q45, 1.000000f, 0.645f, 0.565f, 0.315f, 0.315f)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NurixApp() }
    }
}

@Composable
private fun NurixApp() {
    val context = LocalContext.current
    var page by remember { mutableStateOf("Studio") }
    var selected by remember { mutableIntStateOf(0) }
    var shop by remember { mutableStateOf("NURIX STORE") }
    var phone by remember { mutableStateOf("08xxxxxxxxxx") }
    var instagram by remember { mutableStateOf("@nurix.store") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var savedCount by remember { mutableIntStateOf(0) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            }.onSuccess { qrBitmap = it }
                .onFailure { Toast.makeText(context, "Gagal membaca gambar QRIS", Toast.LENGTH_SHORT).show() }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Red, background = Bg, surface = Panel)) {
        Column(Modifier.fillMaxSize().background(Bg)) {
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF101116)).padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Red), contentAlignment = Alignment.Center) {
                    Text("N", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                }
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text("NURIX QRIS", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                    Text("CREATIVE DESIGN STUDIO", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                }
                Text("PRO", color = Color(0xFFFFD46A), fontWeight = FontWeight.Bold, fontSize = 11.sp,
                    modifier = Modifier.border(1.dp, Color(0xFF65532D), RoundedCornerShape(20.dp)).padding(horizontal = 12.dp, vertical = 7.dp))
            }

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("STUDIO DESIGN", color = Muted, fontSize = 10.sp, letterSpacing = 2.sp)
                    Text("Buat desain yang beda.", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text("V1.0", color = Muted, fontSize = 11.sp)
            }

            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Studio", "QRIS", "Koleksi", "PRO").forEach { tab ->
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                            .background(if (page == tab) Red else Panel)
                            .clickable { page = tab }.padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tab, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            when (page) {
                "Studio" -> StudioPage(selected, { selected = it }, qrBitmap, { page = "QRIS" })
                "QRIS" -> QrisPage(
                    selected, { selected = it }, qrBitmap, { picker.launch("image/*") },
                    shop, { shop = it }, phone, { phone = it }, instagram, { instagram = it },
                    {
                        val result = exportDesign(context, templates[selected], qrBitmap)
                        if (result) {
                            savedCount++
                            Toast.makeText(context, "Desain berhasil disimpan ke Galeri", Toast.LENGTH_LONG).show()
                        } else Toast.makeText(context, "Gagal menyimpan desain", Toast.LENGTH_SHORT).show()
                    }
                )
                "Koleksi" -> CollectionPage(savedCount)
                else -> ProPage()
            }
        }
    }
}

@Composable
private fun StudioPage(selected: Int, onSelect: (Int) -> Unit, qr: Bitmap?, openEditor: () -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Text("45 TEMPLATE ANIME • HD EXPORT", color = Muted, fontSize = 10.sp, letterSpacing = 1.2.sp)
        DesignPreview(templates[selected], qr, Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Pilih Template QRIS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
            Text("${templates.size} TPL", color = Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            templates.forEachIndexed { index, t ->
                Column(
                    Modifier.width(112.dp).clip(RoundedCornerShape(14.dp)).background(Panel)
                        .border(if (selected == index) 2.dp else 1.dp, if (selected == index) Red else Color(0xFF30323A), RoundedCornerShape(14.dp))
                        .clickable { onSelect(index) }.padding(8.dp)
                ) {
                    Image(painterResource(t.imageRes), contentDescription = t.name,
                        modifier = Modifier.fillMaxWidth().aspectRatio(t.aspectRatio).clip(RoundedCornerShape(9.dp)),
                        contentScale = ContentScale.FillBounds)
                    Spacer(Modifier.height(7.dp))
                    Text(t.name, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("Anime QRIS", color = Muted, fontSize = 9.sp)
                }
            }
        }
        Button(onClick = openEditor, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red), shape = RoundedCornerShape(12.dp)) {
            Text("BUAT DESAIN QRIS", fontWeight = FontWeight.ExtraBold)
        }
        Text("Studio lainnya", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Nick FF", "Poster", "Logo", "Banner").forEach { MiniFeature(it) } }
        Text("Pilih salah satu desain anime, lalu masukkan QRIS milikmu.", color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun androidx.compose.foundation.layout.RowScope.MiniFeature(label: String) {
    Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(Panel).padding(vertical = 17.dp), contentAlignment = Alignment.Center) {
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun QrisPage(
    selected: Int, onSelect: (Int) -> Unit, qr: Bitmap?, pick: () -> Unit,
    shop: String, setShop: (String) -> Unit, phone: String, setPhone: (String) -> Unit,
    instagram: String, setInstagram: (String) -> Unit, save: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("QRIS DESIGN EDITOR", color = Muted, fontSize = 10.sp, letterSpacing = 1.5.sp)
        DesignPreview(templates[selected], qr, Modifier.fillMaxWidth())
        Button(onClick = pick, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF242832)), shape = RoundedCornerShape(12.dp)) {
            Text(if (qr == null) "+ PILIH GAMBAR QRIS" else "GANTI GAMBAR QRIS", color = Color.White)
        }
        if (qr == null) Text("Pilih gambar QRIS. Gambar akan ditempatkan di bidang putih pada desain.", color = Muted, fontSize = 11.sp)
        Field("Nama toko (untuk pengaturan)", shop, setShop)
        Field("WhatsApp", phone, setPhone)
        Field("Instagram", instagram, setInstagram)
        Text("Pilih template anime", color = Color.White, fontWeight = FontWeight.Bold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            templates.forEachIndexed { i, t ->
                Column(Modifier.width(92.dp).clickable { onSelect(i) }) {
                    Image(painterResource(t.imageRes), contentDescription = t.name,
                        modifier = Modifier.fillMaxWidth().aspectRatio(t.aspectRatio).clip(RoundedCornerShape(9.dp))
                            .border(if (i == selected) 2.dp else 1.dp, if (i == selected) Red else Color(0xFF30323A), RoundedCornerShape(9.dp)),
                        contentScale = ContentScale.FillBounds)
                    Text(t.name, color = if (i == selected) Red else Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Button(onClick = save, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Red), shape = RoundedCornerShape(12.dp)) {
            Text("SIMPAN DESAIN • PNG HD", fontWeight = FontWeight.ExtraBold)
        }
        Text("Catatan: selalu uji hasil QRIS dengan aplikasi pembayaran sebelum digunakan. Jangan mengubah, menutupi, atau memodifikasi pola QR.", color = Muted, fontSize = 10.sp)
    }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = Muted, fontSize = 11.sp)
        BasicTextField(
            value, onChange,
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Panel).padding(13.dp),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp)
        )
    }
}

@Composable
private fun DesignPreview(template: DesignTemplate, qr: Bitmap?, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.aspectRatio(template.aspectRatio).clip(RoundedCornerShape(16.dp)).background(Panel)) {
        Image(painterResource(template.imageRes), contentDescription = template.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        Box(
            Modifier.offset(x = maxWidth * template.qrX, y = maxHeight * template.qrY)
                .size(width = maxWidth * template.qrW, height = maxHeight * template.qrH)
                .graphicsLayer { rotationZ = template.qrRotation }
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            if (qr != null) {
                Image(qr.asImageBitmap(), contentDescription = "QRIS",
                    modifier = Modifier.fillMaxSize().padding(5.dp), contentScale = ContentScale.Fit)
            } else Text("UPLOAD QRIS", color = Color.DarkGray, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
    }
}

@Composable
private fun CollectionPage(saved: Int) {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("KOLEKSI DESAIN", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Panel).padding(20.dp)) {
            Column {
                Text("Desain tersimpan pada sesi ini", color = Muted, fontSize = 12.sp)
                Text("$saved", color = Red, fontSize = 36.sp, fontWeight = FontWeight.Black)
                Text("File PNG disimpan di Galeri perangkat.", color = Muted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun ProPage() {
    Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("NURIX PRO", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text("Buka kreativitas tanpa batas.", color = Muted)
        listOf("Template premium eksklusif", "Export resolusi tinggi", "Koleksi desain lebih banyak", "Studio desain tambahan").forEach {
            Text("✓  $it", color = Color.White, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Panel).padding(14.dp))
        }
        Text("Paket PRO dan pembayaran belum diaktifkan pada versi awal.", color = Muted, fontSize = 11.sp)
    }
}

private fun exportDesign(context: android.content.Context, t: DesignTemplate, qr: Bitmap?): Boolean {
    return runCatching {
        val source = BitmapFactory.decodeResource(context.resources, t.imageRes) ?: return false
        val width = 1200
        val height = (width / t.aspectRatio).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, null, RectF(0f, 0f, width.toFloat(), height.toFloat()), paint)

        if (qr != null) {
            val left = width * t.qrX
            val top = height * t.qrY
            val areaW = width * t.qrW
            val areaH = height * t.qrH
            val centerX = left + areaW / 2f
            val centerY = top + areaH / 2f
            canvas.save()
            canvas.rotate(t.qrRotation, centerX, centerY)
            canvas.drawRect(left, top, left + areaW, top + areaH, Paint().apply { color = android.graphics.Color.WHITE })
            val scale = minOf((areaW - 18f) / qr.width, (areaH - 18f) / qr.height)
            val drawW = qr.width * scale
            val drawH = qr.height * scale
            val dst = RectF(
                left + (areaW - drawW) / 2f,
                top + (areaH - drawH) / 2f,
                left + (areaW + drawW) / 2f,
                top + (areaH + drawH) / 2f
            )
            canvas.drawBitmap(qr, null, dst, paint)
            canvas.restore()
        }

        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "NURIX_QRIS_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/NURIX QRIS")
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        context.contentResolver.openOutputStream(uri)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) } ?: return false
        source.recycle()
        bitmap.recycle()
        true
    }.getOrDefault(false)
}

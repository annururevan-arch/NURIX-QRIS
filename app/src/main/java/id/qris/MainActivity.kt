
package id.nurix.qris

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AColor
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
    val subtitle: String,
    val color: Int,
    val accent: Int
)

private val templates = listOf(
    DesignTemplate(
        "NIGHT RED", "Neon • Gaming",
        AColor.rgb(24, 12, 19), AColor.rgb(255, 65, 82)
    ),
    DesignTemplate(
        "GOLD CLASSIC", "Premium • Store",
        AColor.rgb(63, 42, 8), AColor.rgb(255, 190, 49)
    ),
    DesignTemplate(
        "PURPLE STORM", "Anime • Electric",
        AColor.rgb(35, 15, 61), AColor.rgb(177, 93, 255)
    ),
    DesignTemplate(
        "CYBER BLUE", "Modern • Digital",
        AColor.rgb(8, 35, 58), AColor.rgb(58, 190, 255)
    ),
    DesignTemplate(
        "CLEAN WHITE", "Minimal • Simple",
        AColor.rgb(235, 237, 242), AColor.rgb(225, 55, 65)
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NurixApp()
        }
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

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val bitmap = runCatching {
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it)
                }
            }.getOrNull()

            if (bitmap != null) {
                qrBitmap = bitmap
            } else {
                Toast.makeText(
                    context,
                    "Gagal membaca gambar QRIS",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Red,
            background = Bg,
            surface = Panel
        )
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Bg)
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF101116))
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(Red),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "N",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(Modifier.width(11.dp))

                Column(Modifier.weight(1f)) {
                    Text(
                        "NURIX QRIS",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp
                    )
                    Text(
                        "CREATIVE DESIGN STUDIO",
                        color = Muted,
                        fontSize = 9.sp,
                        letterSpacing = 1.5.sp
                    )
                }

                Text(
                    "PRO",
                    color = Color(0xFFFFD46A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    modifier = Modifier
                        .border(
                            1.dp,
                            Color(0xFF65532D),
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "STUDIO DESIGN",
                        color = Muted,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp
                    )
                    Text(
                        "Buat desain yang beda.",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Text("V1.0.1", color = Muted, fontSize = 11.sp)
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Studio", "QRIS", "Koleksi", "PRO").forEach { tab ->
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (page == tab) Red else Panel)
                            .clickable { page = tab }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            tab,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            when (page) {
                "Studio" -> StudioPage(
                    selected, { selected = it },
                    qrBitmap, shop, phone, instagram,
                    { page = "QRIS" }
                )

                "QRIS" -> QrisPage(
                    selected,
                    { selected = it },
                    qrBitmap,
                    { picker.launch("image/*") },
                    shop, { shop = it },
                    phone, { phone = it },
                    instagram, { instagram = it }
                ) {
                    val result = exportDesign(
                        context,
                        templates[selected],
                        shop,
                        phone,
                        instagram,
                        qrBitmap
                    )

                    if (result) {
                        savedCount++
                        Toast.makeText(
                            context,
                            "Desain berhasil disimpan ke Galeri",
                            Toast.LENGTH_LONG
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            "Gagal menyimpan desain",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                "Koleksi" -> CollectionPage(savedCount)
                else -> ProPage()
            }
        }
    }
}

@Composable
private fun StudioPage(
    selected: Int,
    onSelect: (Int) -> Unit,
    qr: Bitmap?,
    shop: String,
    phone: String,
    instagram: String,
    openEditor: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text(
            "100+ TEMPLATE SIAP PAKAI • HD EXPORT",
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp
        )

        DesignPreview(
            templates[selected],
            shop,
            phone,
            instagram,
            qr,
            Modifier.fillMaxWidth().height(300.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Pilih Template QRIS",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                modifier = Modifier.weight(1f)
            )
            Text(
                "${templates.size} TPL",
                color = Red,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            templates.forEachIndexed { index, template ->
                Column(
                    Modifier
                        .width(112.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Panel)
                        .border(
                            if (selected == index) 2.dp else 1.dp,
                            if (selected == index) Red else Color(0xFF30323A),
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onSelect(index) }
                        .padding(8.dp)
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(115.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(template.color)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "NURIX\nQRIS",
                            color = Color(template.accent),
                            fontWeight = FontWeight.Black,
                            fontSize = 17.sp,
                            lineHeight = 19.sp
                        )
                    }

                    Spacer(Modifier.height(7.dp))
                    Text(
                        template.name,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        template.subtitle,
                        color = Muted,
                        fontSize = 9.sp
                    )
                }
            }
        }

        Button(
            onClick = openEditor,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Red),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("BUAT DESAIN QRIS", fontWeight = FontWeight.ExtraBold)
        }

        Text(
            "Studio lainnya",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 17.sp
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Nick FF", "Poster", "Logo", "Banner").forEach {
                MiniFeature(it)
            }
        }

        Text(
            "Fitur studio tambahan disiapkan untuk tahap pengembangan berikutnya.",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun RowScope.MiniFeature(label: String) {
    Box(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .background(Panel)
            .padding(vertical = 17.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun QrisPage(
    selected: Int,
    onSelect: (Int) -> Unit,
    qr: Bitmap?,
    pick: () -> Unit,
    shop: String,
    setShop: (String) -> Unit,
    phone: String,
    setPhone: (String) -> Unit,
    instagram: String,
    setInstagram: (String) -> Unit,
    save: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "QRIS DESIGN EDITOR",
            color = Muted,
            fontSize = 10.sp,
            letterSpacing = 1.5.sp
        )

        DesignPreview(
            templates[selected],
            shop,
            phone,
            instagram,
            qr,
            Modifier.fillMaxWidth().height(285.dp)
        )

        Button(
            onClick = pick,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF242832)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                if (qr == null) "+ PILIH GAMBAR QRIS"
                else "GANTI GAMBAR QRIS",
                color = Color.White
            )
        }

        if (qr == null) {
            Text(
                "Unggah gambar QRIS dari galeri. Pastikan pola QR tetap utuh.",
                color = Muted,
                fontSize = 11.sp
            )
        }

        Field("Nama toko", shop, setShop)
        Field("WhatsApp", phone, setPhone)
        Field("Instagram", instagram, setInstagram)

        Text(
            "Template",
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            templates.forEachIndexed { index, template ->
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (index == selected) Red else Panel)
                        .clickable { onSelect(index) }
                        .padding(horizontal = 13.dp, vertical = 10.dp)
                ) {
                    Text(
                        template.name,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Button(
            onClick = save,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Red),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "SIMPAN DESAIN • PNG HD",
                fontWeight = FontWeight.ExtraBold
            )
        }

        Text(
            "Uji QRIS dengan aplikasi pembayaran sebelum digunakan. Jangan mengubah atau menutupi pola QR.",
            color = Muted,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, color = Muted, fontSize = 11.sp)

        BasicTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Panel)
                .padding(13.dp),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(
                color = Color.White,
                fontSize = 14.sp
            )
        )
    }
}

@Composable
private fun DesignPreview(
    template: DesignTemplate,
    shop: String,
    phone: String,
    instagram: String,
    qr: Bitmap?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(Color(template.color))
            .border(
                1.dp,
                Color(template.accent).copy(alpha = .65f),
                RoundedCornerShape(18.dp)
            )
            .padding(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "NURIX QRIS",
            color = Color(template.accent),
            fontSize = 23.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )

        Text(
            shop.ifBlank { "NAMA TOKO" }.uppercase(),
            color = if (template.name == "CLEAN WHITE")
                Color.DarkGray else Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Box(
            Modifier
                .size(150.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(7.dp),
            contentAlignment = Alignment.Center
        ) {
            if (qr != null) {
                Image(
                    qr.asImageBitmap(),
                    contentDescription = "QRIS",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    "UPLOAD\nQRIS",
                    color = Color.DarkGray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    lineHeight = 22.sp
                )
            }
        }

        Text(
            "SCAN • BAYAR • SELESAI",
            color = Color(template.accent),
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 1.sp
        )

        Text(
            "WA $phone • IG $instagram",
            color = if (template.name == "CLEAN WHITE")
                Color.DarkGray else Color.White,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun CollectionPage(saved: Int) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "KOLEKSI DESAIN",
            color = Color.White,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold
        )

        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Panel)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    "Desain tersimpan pada sesi ini",
                    color = Muted,
                    fontSize = 12.sp
                )
                Text(
                    "$saved",
                    color = Red,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    "File PNG disimpan di Galeri perangkat.",
                    color = Muted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun ProPage() {
    Column(
        Modifier
            .fillMaxSize()
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "NURIX PRO",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black
        )

        Text(
            "Buka kreativitas tanpa batas.",
            color = Muted
        )

        listOf(
            "Template premium eksklusif",
            "Export resolusi tinggi",
            "Koleksi desain lebih banyak",
            "Studio desain tambahan"
        ).forEach {
            Text(
                "✓  $it",
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Panel)
                    .padding(14.dp)
            )
        }

        Text(
            "Paket PRO dan pembayaran belum diaktifkan pada versi awal.",
            color = Muted,
            fontSize = 11.sp
        )
    }
}

private fun exportDesign(
    context: android.content.Context,
    template: DesignTemplate,
    shop: String,
    phone: String,
    instagram: String,
    qr: Bitmap?
): Boolean {
    val bitmap = Bitmap.createBitmap(
        1200,
        1500,
        Bitmap.Config.ARGB_8888
    )

    return try {
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        paint.color = template.color
        canvas.drawRect(0f, 0f, 1200f, 1500f, paint)

        paint.color = template.accent
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 10f

        canvas.drawRoundRect(
            RectF(28f, 28f, 1172f, 1472f),
            48f,
            48f,
            paint
        )

        paint.style = Paint.Style.FILL
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = android.graphics.Typeface.create(
            "sans-serif-black",
            android.graphics.Typeface.BOLD
        )

        paint.color = template.accent
        paint.textSize = 92f
        canvas.drawText("NURIX QRIS", 600f, 175f, paint)

        paint.color = if (template.name == "CLEAN WHITE") {
            AColor.DKGRAY
        } else {
            AColor.WHITE
        }

        paint.textSize = 64f
        canvas.drawText(
            shop.ifBlank { "NAMA TOKO" }.uppercase().take(22),
            600f,
            300f,
            paint
        )

        val left = 200f
        val top = 430f
        val size = 800f

        paint.color = AColor.WHITE

        canvas.drawRoundRect(
            RectF(left, top, left + size, top + size),
            35f,
            35f,
            paint
        )

        if (qr != null) {
            val scale = minOf(
                (size - 55f) / qr.width,
                (size - 55f) / qr.height
            )

            val dw = qr.width * scale
            val dh = qr.height * scale

            canvas.drawBitmap(
                qr,
                null,
                RectF(
                    left + (size - dw) / 2,
                    top + (size - dh) / 2,
                    left + (size + dw) / 2,
                    top + (size + dh) / 2
                ),
                Paint(
                    Paint.ANTI_ALIAS_FLAG or
                        Paint.FILTER_BITMAP_FLAG
                )
            )
        } else {
            paint.color = AColor.DKGRAY
            paint.textSize = 64f
            canvas.drawText("UPLOAD QRIS", 600f, 850f, paint)
        }

        paint.color = template.accent
        paint.textSize = 48f
        canvas.drawText(
            "SCAN • BAYAR • SELESAI",
            600f,
            1330f,
            paint
        )

        paint.color = if (template.name == "CLEAN WHITE") {
            AColor.DKGRAY
        } else {
            AColor.WHITE
        }

        paint.textSize = 32f
        canvas.drawText(
            "WA $phone • IG $instagram",
            600f,
            1400f,
            paint
        )

        val values = ContentValues().apply {
            put(
                MediaStore.Images.Media.DISPLAY_NAME,
                "NURIX_QRIS_${System.currentTimeMillis()}.png"
            )
            put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/png"
            )
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "Pictures/NURIX QRIS"
            )
        }

        val uri = context.contentResolver.insert(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        ) ?: return false

        val output = context.contentResolver.openOutputStream(uri)

        val success = output?.use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        } ?: false

        if (!success) {
            context.contentResolver.delete(uri, null, null)
        }

        success
    } catch (e: Exception) {
        false
    } finally {
        bitmap.recycle()
    }
}

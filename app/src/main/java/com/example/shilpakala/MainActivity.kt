package com.example.shilpakala

import android.Manifest
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppScreen()
        }
    }
}

@Composable
fun AppScreen() {

    val context = LocalContext.current

    var imageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var name by remember { mutableStateOf("") }
    var wood by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    // 📸 CAMERA (SIMPLE + STABLE)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = TakePicturePreview()
    ) { bitmap ->
        bitmap?.let { imageBitmap = it }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) cameraLauncher.launch(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {

        Button(
            onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Open Camera")
        }

        Spacer(Modifier.height(10.dp))

        imageBitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Product Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = wood,
            onValueChange = { wood = it },
            label = { Text("material Type") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Price") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                imageBitmap?.let {
                    imageBitmap = addText(it, name, wood, price)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Generate Branding")
        }

        Spacer(Modifier.height(10.dp))

        Button(
            onClick = {
                imageBitmap?.let {
                    shareToWhatsApp(context, it)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Share to WhatsApp")
        }
    }
}
fun addText(
    bitmap: Bitmap,
    name: String,
    wood: String,
    price: String
): Bitmap {

    val result = Bitmap.createBitmap(
        bitmap.width,
        bitmap.height,
        Bitmap.Config.ARGB_8888
    )

    val canvas = Canvas(result)
    canvas.drawBitmap(bitmap, 0f, 0f, null)

    val w = bitmap.width.toFloat()
    val h = bitmap.height.toFloat()

    // 🟫 SAFE BOTTOM AREA (more height = no cut text)
    val boxHeight = h * 0.35f

    val bgPaint = Paint().apply {
        color = Color.argb(210, 0, 0, 0)
        isAntiAlias = true
    }

    canvas.drawRect(0f, h - boxHeight, w, h, bgPaint)

    // ⭐ SAFE TEXT SIZE (balanced)
    val titleSize = w / 16f
    val infoSize = w / 20f

    val titlePaint = Paint().apply {
        color = Color.WHITE
        textSize = titleSize
        isAntiAlias = true
        typeface = Typeface.DEFAULT_BOLD
    }

    val infoPaint = Paint().apply {
        color = Color.WHITE
        textSize = infoSize
        isAntiAlias = true
    }

    // 🏷 HEADER
    canvas.drawText(
        "Handmade in Karnataka",
        20f,
        titleSize + 25f,
        titlePaint
    )

    // 📌 SAFE START POSITION
    var y = h - boxHeight + titleSize + 50f
    val x = 20f

    // ✔ NAME
    canvas.drawText("Product: $name", x, y, titlePaint)
    y += titleSize + 20f

    // ✔ WOOD
    canvas.drawText("material type: $wood", x, y, infoPaint)
    y += infoSize + 20f

    // ✔ PRICE (FORCED LAST LINE - ALWAYS VISIBLE)
    canvas.drawText("Price: ₹$price", x, y, titlePaint)

    return result
}
fun shareToWhatsApp(context: Context, bitmap: Bitmap) {

    val path = MediaStore.Images.Media.insertImage(
        context.contentResolver,
        bitmap,
        "ShilpaKala",
        "Handmade Product"
    )

    val uri = Uri.parse(path)

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        setPackage("com.whatsapp")
    }

    context.startActivity(intent)
}
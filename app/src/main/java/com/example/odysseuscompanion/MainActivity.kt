package com.example.odysseuscompanion

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.tooling.preview.Preview
import org.json.JSONObject

class MainActivity : ComponentActivity() {
  private lateinit var prefs: SharedPreferences

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    prefs = getSharedPreferences("odysseus_companion_prefs", Context.MODE_PRIVATE)

    enableEdgeToEdge()
    setContent {
      MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
          background = Color(0xFF111216),
          surface = Color(0xFF16171C),
          primary = Color(0xFF6366F1),
          onBackground = Color(0xFFE2E8F0),
          onSurface = Color(0xFFE2E8F0)
        )
      ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF111216)) {
          CompanionAppFlow(prefs = prefs)
        }
      }
    }
  }
}

@Composable
fun CompanionAppFlow(prefs: SharedPreferences) {
  var host by remember { mutableStateOf(prefs.getString("host", "") ?: "") }
  var port by remember { mutableStateOf(prefs.getString("port", "7000") ?: "7000") }
  var token by remember { mutableStateOf(prefs.getString("token", "") ?: "") }
  var isPaired by remember {
    mutableStateOf(host.isNotEmpty() && port.isNotEmpty() && token.isNotEmpty())
  }

  if (isPaired) {
    WebViewScreen(
      host = host,
      port = port,
      token = token,
      onUnpair = {
        prefs.edit().clear().apply()
        host = ""
        port = "7000"
        token = ""
        isPaired = false
      }
    )
  } else {
    OnboardingScreen(
      onPair = { h, p, t ->
        prefs.edit().putString("host", h).putString("port", p).putString("token", t).apply()
        host = h
        port = p
        token = t
        isPaired = true
      }
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(onPair: (String, String, String) -> Unit) {
  val context = LocalContext.current
  var hostInput by remember { mutableStateOf("") }
  var portInput by remember { mutableStateOf("7000") }
  var tokenInput by remember { mutableStateOf("") }
  var showManualInput by remember { mutableStateOf(false) }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            "ODYSSEUS COMPANION",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFFE2E8F0)
          )
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111216))
      )
    },
    containerColor = Color(0xFF111216)
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .padding(24.dp)
        .verticalScroll(rememberScrollState()),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center
    ) {
      Spacer(modifier = Modifier.height(24.dp))
      
      Text(
        text = "📱",
        fontSize = 72.sp,
        modifier = Modifier.padding(bottom = 16.dp)
      )

      Text(
        text = "Pair Your Device",
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = TextAlign.Center
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Scan the pairing QR code displayed in the Odysseus settings or enter connection details manually to pair this companion device.",
        fontSize = 14.sp,
        color = Color(0xFF94A3B8),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(horizontal = 16.dp)
      )

      Spacer(modifier = Modifier.height(36.dp))

      // Scan QR Button
      Button(
        onClick = {
          /*
          val scanner = GmsBarcodeScanning.getClient(context)
          scanner.startScan()
            .addOnSuccessListener { barcode ->
              val rawValue = barcode.rawValue ?: ""
              try {
                // Parse pairing payload JSON
                val json = JSONObject(rawValue)
                val h = json.optString("host")
                val p = json.optString("port", "7000")
                val t = json.optString("token")
                
                if (h.isNotEmpty() && t.isNotEmpty()) {
                  onPair(h, p, t)
                  Toast.makeText(context, "Successfully paired!", Toast.LENGTH_SHORT).show()
                } else {
                  Toast.makeText(context, "Invalid QR code payload structure", Toast.LENGTH_LONG).show()
                }
              } catch (e: Exception) {
                Toast.makeText(context, "Failed to parse QR code: ${e.message}", Toast.LENGTH_LONG).show()
              }
            }
            .addOnFailureListener { e ->
              Toast.makeText(context, "Scanning failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
          */
          Toast.makeText(context, "QR Scanning not available in this test build", Toast.LENGTH_LONG).show()
        },
        modifier = Modifier
          .fillMaxWidth()
          .height(50.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
      ) {
        Text("Scan Pairing QR Code", fontWeight = FontWeight.Bold, fontSize = 16.sp)
      }

      Spacer(modifier = Modifier.height(16.dp))

      Button(
        onClick = { showManualInput = !showManualInput },
        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color(0xFF94A3B8)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(if (showManualInput) "Hide Manual Setup" else "Or Enter Details Manually")
      }

      if (showManualInput) {
        Spacer(modifier = Modifier.height(16.dp))
        Card(
          colors = CardDefaults.cardColors(containerColor = Color(0xFF16171C)),
          border = CardDefaults.outlinedCardBorder(),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            OutlinedTextField(
              value = hostInput,
              onValueChange = { hostInput = it },
              label = { Text("Server Host / IP Address") },
              colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF6366F1),
                unfocusedBorderColor = Color(0xFF2C2D35)
              ),
              modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = portInput,
              onValueChange = { portInput = it },
              label = { Text("Port") },
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF6366F1),
                unfocusedBorderColor = Color(0xFF2C2D35)
              ),
              modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
              value = tokenInput,
              onValueChange = { tokenInput = it },
              label = { Text("API Token") },
              colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFF6366F1),
                unfocusedBorderColor = Color(0xFF2C2D35)
              ),
              modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
              onClick = {
                if (hostInput.trim().isEmpty() || tokenInput.trim().isEmpty()) {
                  Toast.makeText(context, "Host and Token are required", Toast.LENGTH_SHORT).show()
                } else {
                  onPair(hostInput.trim(), portInput.trim(), tokenInput.trim())
                }
              },
              enabled = hostInput.trim().isNotEmpty() && tokenInput.trim().isNotEmpty(),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text("Save & Connect")
            }
          }
        }
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebViewScreen(
  host: String,
  port: String,
  token: String,
  onUnpair: () -> Unit
) {
  val targetUrl = "http://$host:$port/companion-ui?token=$token"

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            "ODYSSEUS COMPANION",
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color(0xFFE2E8F0)
          )
        },
        actions = {
          IconButton(onClick = onUnpair) {
            Icon(
              imageVector = Icons.Default.Settings,
              contentDescription = "Unpair / Setup",
              tint = Color(0xFF94A3B8)
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF111216))
      )
    },
    containerColor = Color(0xFF111216)
  ) { padding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .background(Color(0xFF111216))
    ) {
      AndroidView(
        factory = { context ->
          WebView(context).apply {
            settings.apply {
              javaScriptEnabled = true
              domStorageEnabled = true
              databaseEnabled = true
              mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
              loadWithOverviewMode = true
              useWideViewPort = true
            }
            webViewClient = object : WebViewClient() {
              @Deprecated("Deprecated in Java")
              override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean {
                if (url != null) {
                  view?.loadUrl(url)
                }
                return true
              }
            }
            loadUrl(targetUrl)
          }
        },
        modifier = Modifier.fillMaxSize()
      )
    }
  }
}

@Preview(showBackground = true)
@Composable
fun OnboardingPreview() {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(
            background = Color(0xFF111216),
            surface = Color(0xFF16171C),
            primary = Color(0xFF6366F1),
            onBackground = Color(0xFFE2E8F0),
            onSurface = Color(0xFFE2E8F0)
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF111216)) {
            OnboardingScreen(onPair = { _, _, _ -> })
        }
    }
}

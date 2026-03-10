package com.healthauto.screen

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.healthauto.ui.theme.MinimalColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmergencyScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Emergency",
                        style = MaterialTheme.typography.titleLarge,
                        color = MinimalColors.Coral
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Rounded.ArrowBackIosNew,
                            contentDescription = "Back",
                            tint = MinimalColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MinimalColors.Background
                )
            )
        },
        containerColor = MinimalColors.Background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Warning icon
            Surface(
                modifier = Modifier.size(80.dp),
                shape = RoundedCornerShape(24.dp),
                color = MinimalColors.CoralSubtle
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Warning,
                        contentDescription = null,
                        tint = MinimalColors.Coral,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                "Emergency SOS",
                fontSize = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = MinimalColors.TextPrimary
            )

            Spacer(Modifier.height(8.dp))

            Text(
                "Tap the button below to call\nemergency services immediately.",
                style = MaterialTheme.typography.bodyMedium,
                color = MinimalColors.TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(48.dp))

            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_CALL, Uri.parse("tel:112"))
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MinimalColors.Coral,
                    contentColor = Color.White
                )
            ) {
                Icon(
                    Icons.Rounded.Call,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Call Emergency (112)",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MinimalColors.TextSecondary
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, MinimalColors.Outline)
            ) {
                Text(
                    "Cancel — I'm OK",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(40.dp))

            Text(
                "If outside India, substitute 112 with your local emergency number.",
                style = MaterialTheme.typography.labelSmall,
                color = MinimalColors.TextTertiary,
                textAlign = TextAlign.Center
            )
        }
    }
}

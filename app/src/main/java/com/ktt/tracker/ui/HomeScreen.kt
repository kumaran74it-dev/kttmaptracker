@file:OptIn(ExperimentalMaterial3Api::class)

package com.ktt.tracker.ui

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import coil.compose.AsyncImage
import com.ktt.tracker.data.LocationEntry
import com.ktt.tracker.work.LocationRecorder

private fun hasBg(ctx: android.content.Context) =
    Build.VERSION.SDK_INT < 29 ||
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED

@Composable
fun HomeScreen(vm: MainViewModel, s: AppState.LoggedIn, onOpenMap: (String?) -> Unit) {
    val ctx = LocalContext.current
    val locs by vm.locations.collectAsState()
    var sheet by remember { mutableStateOf(false) }
    var fine by remember { mutableStateOf(LocationRecorder.hasPermission(ctx)) }
    var bg by remember { mutableStateOf(hasBg(ctx)) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        fine = LocationRecorder.hasPermission(ctx); bg = hasBg(ctx)
    }
    val bgLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { bg = it }
    val fineLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { r ->
        fine = r.values.any { it }
        if (fine && Build.VERSION.SDK_INT >= 29 && !bg) bgLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
    }

    Scaffold(
        containerColor = Mist,
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    vm.recordNow { ok ->
                        Toast.makeText(ctx, if (ok) "Location saved" else "Could not get location. Check permission & GPS.", Toast.LENGTH_SHORT).show()
                    }
                },
                containerColor = Amber, contentColor = Navy, modifier = Modifier.navigationBarsPadding(),
            ) { Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text("Record now", fontWeight = FontWeight.Bold) }
        },
    ) { pad ->
        LazyColumn(Modifier.padding(pad), contentPadding = PaddingValues(bottom = 110.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).background(HeaderBrush)
                        .statusBarsPadding().padding(horizontal = 20.dp, vertical = 18.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Hello, ${s.user.name.substringBefore(' ')} 👋", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Text("Your location history", color = Color.White.copy(alpha = .75f), fontSize = 13.sp)
                        }
                        Box(Modifier.clip(CircleShape).clickable { sheet = true }) { Avatar(s.user.name, 48.dp) }
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Stat("Saved points", locs.size.toString(), Modifier.weight(1f))
                        Stat("Last saved", locs.firstOrNull()?.let { fmtTime(it.time) } ?: "—", Modifier.weight(1f))
                        Stat("Interval", "15 min", Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { onOpenMap(null) }, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Navy),
                    ) { Icon(Icons.Default.LocationOn, null); Spacer(Modifier.width(8.dp)); Text("Open map & playback", fontWeight = FontWeight.Bold) }
                }
            }
            item {
                val ok = fine && bg
                Row(
                    Modifier.padding(horizontal = 16.dp).fillMaxWidth().clip(RoundedCornerShape(18.dp))
                        .background(if (ok) Color(0xFFD9F7EE) else Color(0xFFFFF1D6)).padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(if (ok) "Background tracking is on" else "Allow location \"All the time\"", fontWeight = FontWeight.Bold, color = Navy)
                        Text(if (ok) "A new point is saved every 15 minutes." else "Needed to save your location every 15 minutes in the background.", fontSize = 12.sp, color = Slate)
                    }
                    if (!ok) Button(
                        onClick = {
                            if (!fine) fineLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                            else bgLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Navy),
                    ) { Text("Enable") } else Icon(Icons.Default.Check, null, tint = DeepTeal)
                }
            }
            if (locs.isEmpty()) item {
                Text("No locations saved yet.\nTap \"Record now\" or wait for the next 15-minute save.", color = Slate, modifier = Modifier.padding(32.dp))
            }
            items(locs, key = { it.id }) { e -> LocationCard(e) { onOpenMap(e.id) } }
        }
    }

    if (sheet) ModalBottomSheet(onDismissRequest = { sheet = false }, containerColor = Color.White) {
        Column(Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp).navigationBarsPadding()) {
            Text("Accounts on this device", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.height(10.dp))
            s.accounts.forEach { u ->
                val cur = u.id == s.user.id
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(if (cur) Color(0xFFE6F8F4) else Color.Transparent)
                        .clickable { if (!cur) vm.switchTo(u.id); sheet = false }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Avatar(u.name)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) { Text(u.name, fontWeight = FontWeight.SemiBold); Text(u.email, fontSize = 12.sp, color = Slate) }
                    if (cur) Icon(Icons.Default.Check, null, tint = DeepTeal)
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 10.dp))
            SheetAction(Icons.Default.Add, "Add another account") { sheet = false; vm.addingAccount.value = true }
            SheetAction(Icons.AutoMirrored.Filled.ExitToApp, "Sign out ${s.user.name.substringBefore(' ')}") { sheet = false; vm.removeAccount(s.user.id) }
        }
    }
}

@Composable
private fun SheetAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = DeepTeal); Spacer(Modifier.width(14.dp)); Text(label, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier) {
    Column(modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = .13f)).padding(12.dp)) {
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1)
        Text(label, color = Color.White.copy(alpha = .7f), fontSize = 11.sp)
    }
}

@Composable
fun LocationCard(e: LocationEntry, onClick: () -> Unit) {
    Card(
        onClick = onClick, modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp),
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(92.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Teal, Navy)))) {
                AsyncImage(e.imageUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(fmtDateTime(e.time), fontWeight = FontWeight.Bold, color = DeepTeal, fontSize = 13.sp)
                Text(e.address, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = Ink)
                Text("%.5f, %.5f".format(e.lat, e.lng), fontSize = 11.sp, color = Slate)
                Spacer(Modifier.height(4.dp))
                Text("View on map ›", fontSize = 12.sp, color = Amber, fontWeight = FontWeight.Bold)
            }
        }
    }
}

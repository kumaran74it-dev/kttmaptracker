package com.ktt.tracker.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.*
import com.ktt.tracker.data.LocationEntry
import com.ktt.tracker.data.latLng
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MapScreen(vm: MainViewModel, selectedId: String?, onBack: () -> Unit) {
    val locs by vm.locations.collectAsState()
    val pts = remember(locs) { locs.sortedBy { it.time } }          // oldest -> newest
    val camera = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(LatLng(13.0827, 80.2707), 11f) }
    val markerStates = remember(pts) { pts.associate { it.id to MarkerState(it.latLng) } }
    var selected by remember(pts) { mutableStateOf(pts.find { it.id == selectedId }) }

    var playing by remember { mutableStateOf(false) }
    var playIdx by remember { mutableIntStateOf(0) }
    var playPos by remember { mutableStateOf<LatLng?>(null) }
    var trail by remember { mutableStateOf(listOf<LatLng>()) }
    val playMarker = rememberMarkerState()

    // Initial framing / jump to the item that was tapped in the list
    LaunchedEffect(pts) {
        if (pts.isEmpty()) return@LaunchedEffect
        val target = pts.find { it.id == selectedId }
        if (target != null) {
            camera.animate(CameraUpdateFactory.newLatLngZoom(target.latLng, 15f), 900)
            delay(300)
            markerStates[target.id]?.showInfoWindow()
        } else if (pts.size == 1) {
            camera.move(CameraUpdateFactory.newLatLngZoom(pts[0].latLng, 15f))
        } else runCatching {
            val b = LatLngBounds.builder().apply { pts.forEach { include(it.latLng) } }.build()
            camera.animate(CameraUpdateFactory.newLatLngBounds(b, 140), 900)
        }
    }

    // Playback animation of the saved history
    LaunchedEffect(playing) {
        if (!playing) return@LaunchedEffect
        selected = null
        markerStates.values.forEach { it.hideInfoWindow() }
        val first = pts.first().latLng
        trail = listOf(first); playPos = first; playMarker.position = first; playIdx = 0
        camera.animate(CameraUpdateFactory.newLatLngZoom(first, 14f), 700)
        for (i in 1 until pts.size) {
            playIdx = i
            val a = pts[i - 1].latLng
            val b = pts[i].latLng
            launch { camera.animate(CameraUpdateFactory.newLatLng(b), 1400) }
            Animatable(0f).animateTo(1f, tween(1600, easing = LinearEasing)) {
                val p = LatLng(a.latitude + (b.latitude - a.latitude) * value, a.longitude + (b.longitude - a.longitude) * value)
                playPos = p; playMarker.position = p
            }
            trail = trail + b
        }
        playing = false
    }

    Box(Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(), cameraPositionState = camera,
            uiSettings = MapUiSettings(zoomControlsEnabled = false, mapToolbarEnabled = false),
            onMapClick = { selected = null },
        ) {
            if (pts.size > 1) Polyline(pts.map { it.latLng }, color = Teal.copy(alpha = .55f), width = 10f)
            pts.forEachIndexed { i, e ->
                val hue = when (i) { 0 -> BitmapDescriptorFactory.HUE_GREEN; pts.lastIndex -> BitmapDescriptorFactory.HUE_RED; else -> BitmapDescriptorFactory.HUE_AZURE }
                MarkerInfoWindow(
                    state = markerStates.getValue(e.id), icon = BitmapDescriptorFactory.defaultMarker(hue),
                    onClick = { selected = e; false },
                ) { InfoWindow(e, i + 1) }
            }
            playPos?.let { p ->
                if (trail.isNotEmpty()) Polyline(trail + p, color = Amber, width = 16f, zIndex = 2f)
                Marker(state = playMarker, icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE), zIndex = 3f)
            }
        }

        // Top bar
        Row(Modifier.statusBarsPadding().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).shadowCircle().clickable(onClick = onBack), Alignment.Center) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Navy) }
            Spacer(Modifier.width(10.dp))
            Box(Modifier.clip(RoundedCornerShape(22.dp)).background(Navy).padding(horizontal = 16.dp, vertical = 10.dp)) {
                Text("${pts.size} saved locations", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            }
        }

        // Bottom: playback button + selected card
        Column(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                if (playing) Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 8.dp)) {
                    Column {
                        Text("Stop ${playIdx + 1} of ${pts.size}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Navy)
                        Text(pts.getOrNull(playIdx)?.let { fmtDateTime(it.time) } ?: "", fontSize = 11.sp, color = Slate)
                    }
                }
                Spacer(Modifier.weight(1f))
                ExtendedFloatingActionButton(
                    onClick = { if (playing) playing = false else if (pts.size >= 2) playing = true },
                    containerColor = if (playing) Navy else Amber, contentColor = if (playing) Color.White else Navy,
                ) {
                    Icon(if (playing) Icons.Default.Close else Icons.Default.PlayArrow, null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (playing) "Stop" else if (pts.size >= 2) "Playback" else "Need 2+ points", fontWeight = FontWeight.Bold)
                }
            }
            AnimatedVisibility(selected != null && !playing) {
                selected?.let { e ->
                    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(8.dp)) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(84.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(listOf(Teal, Navy)))) {
                                AsyncImage(e.imageUrl, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(fmtDateTime(e.time), fontWeight = FontWeight.Bold, color = DeepTeal, fontSize = 13.sp)
                                Text(e.address, fontSize = 14.sp, maxLines = 2, fontWeight = FontWeight.Medium)
                                Text("%.5f, %.5f".format(e.lat, e.lng), fontSize = 11.sp, color = Slate)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.shadowCircle() = this.clip(CircleShape).background(Color.White)

/** Custom marker info window (rendered from Compose). */
@Composable
private fun InfoWindow(e: LocationEntry, n: Int) {
    Column(Modifier.width(240.dp).clip(RoundedCornerShape(16.dp)).background(Color.White)) {
        Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Navy, DeepTeal))).padding(horizontal = 14.dp, vertical = 9.dp)) {
            Text("Stop #$n  ·  ${fmtTime(e.time)}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(e.address, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Ink, maxLines = 3)
            Text(fmtDateTime(e.time), fontSize = 11.sp, color = DeepTeal, fontWeight = FontWeight.SemiBold)
            Text("Lat %.5f  ·  Lng %.5f".format(e.lat, e.lng), fontSize = 11.sp, color = Slate)
        }
    }
}

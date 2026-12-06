package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.R
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = hiltViewModel(),
    onNavigateToPerfil: () -> Unit = {},
    onNavigateToCatalogo: () -> Unit = {},
    onNavigateToEnsamble: () -> Unit = {},
    onNavigateToCarrito: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargarEnsambles()
    }

    Scaffold(
        containerColor = Fondo,
        bottomBar = {
            MenuInferior(
                rutaActual = "home",
                onInicioClick = {},
                onCatalogoClick = onNavigateToCatalogo,
                onArmarClick = onNavigateToEnsamble,
                onCarritoClick = onNavigateToCarrito
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            CabeceraInicio(
                nombre = uiState.nombreUsuario,
                onPerfilClick = onNavigateToPerfil
            )

            Spacer(modifier = Modifier.height(12.dp))

            BuscadorInicio(
                valor = uiState.busqueda,
                onValueChange = viewModel::onBusquedaChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            EnsambleDestacado(
                onVerEnsamble = onNavigateToEnsamble
            )

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = "Mis ensambles",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            if (uiState.misEnsambles.isEmpty()) {
                EnsambleItem(
                    imagen = R.drawable.placa_madre,
                    titulo = "Ensamble sin nombre",
                    descripcion = "5 de 8 piezas, $1,901",
                    onClick = onNavigateToEnsamble
                )

                HorizontalDivider(color = Color.LightGray)

                EnsambleItem(
                    imagen = R.drawable.pc_oficina,
                    titulo = "Compacto para oficina",
                    descripcion = "Completo, $1,240",
                    onClick = onNavigateToEnsamble
                )
            } else {
                uiState.misEnsambles.forEachIndexed { index, ensamble ->
                    EnsambleItem(
                        imagen = R.drawable.placa_madre,
                        titulo = ensamble.nombre,
                        descripcion = "${ensamble.cantidadPiezas} de 8 piezas, $${String.format("%.0f", ensamble.total)}",
                        onClick = onNavigateToEnsamble
                    )
                    if (index < uiState.misEnsambles.lastIndex) {
                        HorizontalDivider(color = Color.LightGray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "De la comunidad",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            if (uiState.ensamblesComunidad.isEmpty()) {
                EnsambleItem(
                    imagen = R.drawable.tarjeta_grafica,
                    titulo = "Frostbyte Protocol v3",
                    descripcion = "@KaelenMod, 1,284 votos",
                    precio = "$2,410",
                    onClick = onNavigateToEnsamble
                )

                HorizontalDivider(color = Color.LightGray)

                EnsambleItem(
                    imagen = R.drawable.pc_oficina,
                    titulo = "Viper SFF",
                    descripcion = "@Rhea, 849 votos",
                    precio = "$1,980",
                    onClick = onNavigateToEnsamble
                )
            } else {
                uiState.ensamblesComunidad.forEachIndexed { index, ensamble ->
                    EnsambleItem(
                        imagen = R.drawable.tarjeta_grafica,
                        titulo = ensamble.nombre,
                        descripcion = "@${ensamble.autorNombre}, ${ensamble.votos} votos",
                        precio = "$${String.format("%.0f", ensamble.total)}",
                        onClick = onNavigateToEnsamble
                    )
                    if (index < uiState.ensamblesComunidad.lastIndex) {
                        HorizontalDivider(color = Color.LightGray)
                    }
                }
            }
        }
    }
}

@Composable
fun CabeceraInicio(
    nombre: String,
    onPerfilClick: () -> Unit
) {
    val inicial = nombre.firstOrNull()?.uppercase() ?: "V"

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Hola, $nombre",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Negro
        )

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Negro)
                .clickable { onPerfilClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = inicial,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun BuscadorInicio(
    valor: String,
    onValueChange: (String) -> Unit
) {
    TextField(
        value = valor,
        onValueChange = onValueChange,
        placeholder = {
            Text("Buscar piezas o ensambles", color = Gris)
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Buscar",
                tint = Gris
            )
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Blanco,
            unfocusedContainerColor = Blanco,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = Negro,
            unfocusedTextColor = Negro
        )
    )
}

@Composable
fun EnsambleDestacado(
    onVerEnsamble: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        )
    ) {
        Image(
            painter = painterResource(R.drawable.pc_gamer),
            contentDescription = "Computadora gamer",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
        )

        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Ensamble del mes",
                color = Gris,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Neon Overkill",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Ryzen 9 9950X, RTX 5090 y 64 GB DDR5. 240 FPS en 4K.",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = Gris
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "$3,850",
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Negro
            )

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onVerEnsamble,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(30.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Negro
                )
            ) {
                Text(
                    text = "Ver ensamble",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun EnsambleItem(
    imagen: Int,
    titulo: String,
    descripcion: String,
    precio: String = "",
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(imagen),
            contentDescription = titulo,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(12.dp))
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = titulo,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Negro
            )

            Text(
                text = descripcion,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Gris
            )
        }

        if (precio.isNotEmpty()) {
            Text(
                text = precio,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Negro
            )
        } else {
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Ver detalle",
                modifier = Modifier.size(20.dp),
                tint = Gris
            )
        }
    }
}

@Composable
fun MenuInferior(
    rutaActual: String = "home",
    onInicioClick: () -> Unit = {},
    onCatalogoClick: () -> Unit = {},
    onArmarClick: () -> Unit = {},
    onCarritoClick: () -> Unit = {}
) {
    NavigationBar(
        containerColor = Color(0xFFEBEDF0),
        tonalElevation = 0.dp
    ) {
        MenuItem(
            icono = Icons.Outlined.Home,
            titulo = "Inicio",
            seleccionado = rutaActual == "home",
            onClick = onInicioClick
        )

        MenuItem(
            icono = Icons.Outlined.GridView,
            titulo = "Catálogo",
            seleccionado = rutaActual == "catalogo",
            onClick = onCatalogoClick
        )

        MenuItem(
            icono = Icons.Outlined.Layers,
            titulo = "Armar",
            seleccionado = rutaActual == "ensamble",
            onClick = onArmarClick
        )

        MenuItem(
            icono = Icons.Outlined.ShoppingBag,
            titulo = "Carrito",
            seleccionado = rutaActual == "carrito",
            onClick = onCarritoClick
        )
    }
}

@Composable
fun RowScope.MenuItem(
    icono: ImageVector,
    titulo: String,
    seleccionado: Boolean = false,
    onClick: () -> Unit = {}
) {
    NavigationBarItem(
        selected = seleccionado,
        onClick = onClick,
        icon = {
            Icon(
                imageVector = icono,
                contentDescription = titulo
            )
        },
        label = {
            Text(text = titulo, fontSize = 12.sp)
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Negro,
            selectedTextColor = Negro,
            unselectedIconColor = Gris,
            unselectedTextColor = Gris,
            indicatorColor = Color(0xFFD2D6DD)
        )
    )
}
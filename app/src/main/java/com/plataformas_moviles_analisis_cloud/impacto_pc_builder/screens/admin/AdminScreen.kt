package com.plataformas_moviles_analisis_cloud.impacto_pc_builder.screens.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.R
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.common.*
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Componente
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Pedido
import com.plataformas_moviles_analisis_cloud.impacto_pc_builder.data.domain.model.Usuario

@Composable
fun AdminScreen(
    viewModel: AdminViewModel = hiltViewModel(),
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var componenteEditando by remember { mutableStateOf<Componente?>(null) }
    var mostrarNuevoComponente by remember { mutableStateOf(false) }
    var usuarioAEliminar by remember { mutableStateOf<Usuario?>(null) }
    val moneda by viewModel.moneda.collectAsState()

    if (componenteEditando != null) {
        DialogoEditarComponente(
            componente = componenteEditando!!,
            onDismiss = { componenteEditando = null },
            onGuardar = { nuevoStock, nuevoPrecio ->
                viewModel.actualizarStockYPrecio(componenteEditando!!, nuevoStock, nuevoPrecio)
                componenteEditando = null
            }
        )
    }

    if (mostrarNuevoComponente) {
        DialogoNuevoComponente(
            onDismiss = { mostrarNuevoComponente = false },
            onCrear = { nombre, cat, marca, espec, precio, stock, img ->
                viewModel.crearNuevoComponente(nombre, cat, marca, espec, precio, stock, img)
                mostrarNuevoComponente = false
            }
        )
    }

    if (usuarioAEliminar != null) {
        AlertDialog(
            onDismissRequest = { usuarioAEliminar = null },
            containerColor = Blanco,
            title = { Text("Eliminar cuenta", fontWeight = FontWeight.Black, color = Negro) },
            text = {
                Text(
                    "¿Seguro que deseas eliminar permanentemente la cuenta de ${usuarioAEliminar!!.nombre} (${usuarioAEliminar!!.correo}) de AWS DynamoDB?",
                    color = Gris
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.eliminarUsuario(usuarioAEliminar!!)
                        usuarioAEliminar = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD93025))
                ) {
                    Text("Eliminar", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioAEliminar = null }) {
                    Text("Cancelar", color = Gris)
                }
            }
        )
    }

    Scaffold(
        containerColor = Fondo,
        floatingActionButton = {
            if (uiState.tabSeleccionado == 0) {
                FloatingActionButton(
                    onClick = { mostrarNuevoComponente = true },
                    containerColor = Negro,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Nuevo componente")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Cabecera Admin
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                ) {
                    Text(
                        text = "PANEL ADMIN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp,
                        color = Gris,
                        maxLines = 1
                    )
                    Text(
                        text = "Importaciones Impacto",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Black,
                        color = Negro,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { viewModel.alternarMoneda() },
                        shape = RoundedCornerShape(10.dp),
                        color = Blanco,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Gris.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = if (moneda.esMonedaSoles()) "S/ PEN" else "$ USD",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Negro,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.cargarTodo() },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = "Recargar AWS",
                            tint = Negro,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { viewModel.cerrarSesionAdmin(onLogout) },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Cerrar sesión",
                            tint = Color(0xFFD93025),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Resumen rápido en tarjetas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResumenAdminChip(
                    titulo = "Piezas",
                    valor = "${uiState.componentes.size}",
                    modifier = Modifier.weight(1f)
                )
                ResumenAdminChip(
                    titulo = "Usuarios",
                    valor = "${uiState.usuarios.size}",
                    modifier = Modifier.weight(1f)
                )
                ResumenAdminChip(
                    titulo = "Pedidos",
                    valor = "${uiState.pedidos.size}",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Pestañas de navegación Admin
            val tabs = listOf("Inventario", "Usuarios", "Pedidos")
            TabRow(
                selectedTabIndex = uiState.tabSeleccionado,
                containerColor = Blanco,
                contentColor = Negro,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                tabs.forEachIndexed { index, titulo ->
                    Tab(
                        selected = uiState.tabSeleccionado == index,
                        onClick = { viewModel.seleccionarTab(index) },
                        text = {
                            Text(
                                text = titulo,
                                fontWeight = if (uiState.tabSeleccionado == index) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 13.sp
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Buscador contextual
            TextField(
                value = uiState.busqueda,
                onValueChange = viewModel::onBusquedaChange,
                placeholder = {
                    Text(
                        when (uiState.tabSeleccionado) {
                            0 -> "Buscar pieza por nombre o marca..."
                            1 -> "Buscar usuario por nombre o correo..."
                            else -> "Buscar pedido por ID o estado..."
                        },
                        color = Gris
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Gris) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Blanco,
                    unfocusedContainerColor = Blanco,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Negro,
                    unfocusedTextColor = Negro
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Negro)
                }
            } else {
                when (uiState.tabSeleccionado) {
                    0 -> ListaInventarioAdmin(
                        componentes = uiState.componentes.filter {
                            uiState.busqueda.isBlank() ||
                                    it.nombre.contains(uiState.busqueda, true) ||
                                    it.marca.contains(uiState.busqueda, true)
                        },
                        onSincronizarCatalogo = { viewModel.sincronizarCatalogoInicialAWS() },
                        onSumarStock = { viewModel.actualizarStockYPrecio(it, it.stock + 1, it.precio) },
                        onRestarStock = { viewModel.actualizarStockYPrecio(it, it.stock - 1, it.precio) },
                        onAgotarStock = { viewModel.actualizarStockYPrecio(it, 0, it.precio) },
                        onEditarClick = { componenteEditando = it }
                    )

                    1 -> ListaUsuariosAdmin(
                        usuarios = uiState.usuarios.filter {
                            uiState.busqueda.isBlank() ||
                                    it.nombre.contains(uiState.busqueda, true) ||
                                    it.correo.contains(uiState.busqueda, true)
                        },
                        onEliminarClick = { usuarioAEliminar = it }
                    )

                    2 -> ListaPedidosAdmin(
                        pedidos = uiState.pedidos.filter {
                            uiState.busqueda.isBlank() ||
                                    it.id.contains(uiState.busqueda, true) ||
                                    it.estado.contains(uiState.busqueda, true)
                        },
                        onCambiarEstado = { pedido, estado ->
                            viewModel.cambiarEstadoPedido(pedido, estado)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ResumenAdminChip(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = valor, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Negro)
            Text(text = titulo, fontSize = 11.sp, color = Gris)
        }
    }
}

@Composable
private fun ListaInventarioAdmin(
    componentes: List<Componente>,
    onSincronizarCatalogo: () -> Unit,
    onSumarStock: (Componente) -> Unit,
    onRestarStock: (Componente) -> Unit,
    onAgotarStock: (Componente) -> Unit,
    onEditarClick: (Componente) -> Unit
) {
    if (componentes.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Tu tabla 'componentes' en AWS DynamoDB está vacía.",
                color = Gris,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onSincronizarCatalogo,
                colors = ButtonDefaults.buttonColors(containerColor = Negro),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Subir catálogo de 28 piezas a AWS", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 72.dp)
    ) {
        items(componentes, key = { it.id }) { comp ->
            val sinStock = comp.stock <= 0
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = comp.imagenUrl,
                        contentDescription = comp.nombre,
                        placeholder = painterResource(R.drawable.pc_gamer),
                        error = painterResource(R.drawable.pc_gamer),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .padding(4.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${comp.categoria} • ${comp.marca}",
                            fontSize = 11.sp,
                            color = Gris,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = comp.nombre,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Negro,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = comp.precio.enMonedaActual(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Negro
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (sinStock) "AGOTADO" else "Stock: ${comp.stock}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (sinStock) Color(0xFFD93025) else Color(0xFF1E7E34),
                                modifier = Modifier
                                    .background(
                                        if (sinStock) Color(0xFFFDECEA) else Color(0xFFE6F4EA),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedIconButton(
                                onClick = { onRestarStock(comp) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Restar", modifier = Modifier.size(16.dp))
                            }
                            OutlinedIconButton(
                                onClick = { onSumarStock(comp) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Sumar", modifier = Modifier.size(16.dp))
                            }
                            TextButton(
                                onClick = { onAgotarStock(comp) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Agotar", fontSize = 11.sp, color = Color(0xFFD93025))
                            }
                            TextButton(
                                onClick = { onEditarClick(comp) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text("Editar", fontSize = 11.sp, color = Negro, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaUsuariosAdmin(
    usuarios: List<Usuario>,
    onEliminarClick: (Usuario) -> Unit
) {
    if (usuarios.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No hay usuarios registrados en DynamoDB", color = Gris)
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(usuarios, key = { it.id }) { usuario ->
            val esAdmin = usuario.correo.equals("admin@impacto.com.pe", ignoreCase = true)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (esAdmin) Negro else Fondo),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = usuario.nombre.take(1).uppercase().ifBlank { "U" },
                            fontWeight = FontWeight.Black,
                            color = if (esAdmin) Color.White else Negro
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = usuario.nombre.ifBlank { "Sin nombre" },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = Negro
                            )
                            if (esAdmin) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ADMIN",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .background(Negro, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                )
                            }
                        }
                        Text(text = usuario.correo, fontSize = 13.sp, color = Gris)
                        Text(text = "ID: ${usuario.id}", fontSize = 11.sp, color = Gris)
                    }

                    if (!esAdmin) {
                        IconButton(onClick = { onEliminarClick(usuario) }) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = "Eliminar cuenta",
                                tint = Color(0xFFD93025)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ListaPedidosAdmin(
    pedidos: List<Pedido>,
    onCambiarEstado: (Pedido, String) -> Unit
) {
    if (pedidos.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Aún no hay pedidos registrados", color = Gris)
        }
        return
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        items(pedidos, key = { it.id }) { pedido ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Pedido #${pedido.id.takeLast(6)}",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = Negro
                        )
                        Text(
                            text = pedido.total.enMonedaActual(),
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            color = Negro
                        )
                    }

                    Text(text = "Cliente ID: ${pedido.idUsuario}", fontSize = 12.sp, color = Gris)
                    Text(text = "Entrega: ${pedido.metodoEntrega} • ${pedido.direccion}", fontSize = 12.sp, color = Gris)

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Confirmado", "En camino", "Entregado").forEach { estado ->
                            val activo = pedido.estado.equals(estado, ignoreCase = true)
                            FilterChip(
                                selected = activo,
                                onClick = { onCambiarEstado(pedido, estado) },
                                label = { Text(estado, fontSize = 11.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Negro,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogoEditarComponente(
    componente: Componente,
    onDismiss: () -> Unit,
    onGuardar: (Int, Double) -> Unit
) {
    var stockTexto by remember { mutableStateOf(componente.stock.toString()) }
    var precioTexto by remember { mutableStateOf(componente.precio.toString()) }
    val precioPreview = precioTexto.toDoubleOrNull() ?: componente.precio

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Blanco,
        title = { Text("Editar ${componente.nombre}", fontWeight = FontWeight.Black, color = Negro, fontSize = 18.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = stockTexto,
                    onValueChange = { stockTexto = it.filter { c -> c.isDigit() } },
                    label = { Text("Stock disponible (0 = Agotado)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = precioTexto,
                    onValueChange = { precioTexto = it },
                    label = { Text("Precio base en AWS (USD $)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Equivalente en tienda: ${precioPreview.formatearMoneda("PEN")} (TC ${String.format("%.2f", TIPO_CAMBIO_USD_PEN)})",
                    fontSize = 12.sp,
                    color = Gris
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val s = stockTexto.toIntOrNull() ?: componente.stock
                    val p = precioTexto.toDoubleOrNull() ?: componente.precio
                    onGuardar(s, p)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Negro)
            ) {
                Text("Guardar en AWS", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = Gris) }
        }
    )
}

@Composable
private fun DialogoNuevoComponente(
    onDismiss: () -> Unit,
    onCrear: (String, String, String, String, Double, Int, String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("RAM") }
    var marca by remember { mutableStateOf("") }
    var especificacion by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("10") }
    var imagenUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Blanco,
        title = { Text("Nuevo componente AWS", fontWeight = FontWeight.Black, color = Negro) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre del modelo") }, singleLine = true)
                OutlinedTextField(value = categoria, onValueChange = { categoria = it }, label = { Text("Categoría (CPU, RAM, GPU, STORAGE...)") }, singleLine = true)
                OutlinedTextField(value = marca, onValueChange = { marca = it }, label = { Text("Marca") }, singleLine = true)
                OutlinedTextField(value = especificacion, onValueChange = { especificacion = it }, label = { Text("Especificación técnica") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = precio,
                        onValueChange = { precio = it },
                        label = { Text("Precio USD $") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = stock,
                        onValueChange = { stock = it.filter { c -> c.isDigit() } },
                        label = { Text("Stock") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(value = imagenUrl, onValueChange = { imagenUrl = it }, label = { Text("URL de imagen (opcional)") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onCrear(
                        nombre,
                        categoria,
                        marca,
                        especificacion,
                        precio.toDoubleOrNull() ?: 99.0,
                        stock.toIntOrNull() ?: 10,
                        imagenUrl
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Negro)
            ) {
                Text("Crear", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar", color = Gris) }
        }
    )
}
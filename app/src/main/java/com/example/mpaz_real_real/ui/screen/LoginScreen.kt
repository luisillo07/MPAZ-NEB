package com.example.mpaz_real_real.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.mpaz_real_real.R
import com.example.mpaz_real_real.model.LoginErrores
import com.example.mpaz_real_real.model.LoginUiState
import com.example.mpaz_real_real.navigation.Screen
import com.example.mpaz_real_real.ui.theme.Beige
import com.example.mpaz_real_real.ui.theme.BotonLogin
import com.example.mpaz_real_real.ui.theme.FondoLogin
import com.example.mpaz_real_real.ui.theme.Mpaz_real_realTheme
import com.example.mpaz_real_real.ui.utils.obtenerWindowSizeClass
import com.example.mpaz_real_real.viewmodel.LoginViewModel
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.TextButton
import com.example.mpaz_real_real.ui.components.DialogoAviso
import com.example.mpaz_real_real.ui.components.DialogoRecuperarContrasenia
import com.example.mpaz_real_real.ui.utils.colorFondoEstado
import com.example.mpaz_real_real.ui.utils.colorTextoEstado
import com.example.mpaz_real_real.ui.components.DialogoCrearCuenta
import androidx.compose.foundation.clickable
import com.example.mpaz_real_real.ui.theme.BotonLoginSuave
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.text.style.TextAlign
import com.example.mpaz_real_real.ui.components.FondoMateriasLogin
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel
) {
    val estado by viewModel.state.collectAsState()

    val windowSizeClass = obtenerWindowSizeClass()
    val horizontal = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded ||
            windowSizeClass.heightSizeClass == WindowHeightSizeClass.Compact

    LaunchedEffect(estado.ingresoCorrecto) {
        if (estado.ingresoCorrecto) {
            val destino = when (estado.tipoUsuario) {
                "estudiante" -> Screen.MisActividades.route
                "docente" -> Screen.Catalogo.route
                "administrador" -> Screen.Administrador.route
                else -> Screen.Asignaciones.route
            }
            navController.navigate(destino)
            viewModel.ingresoProcesado()
        }
    }

    LoginContenido(
        estado = estado,
        horizontal = horizontal,
        onUsuarioChange = viewModel::usuarioChanged,
        onContraseniaChange = viewModel::contraseniaChanged,
        onIngresar = viewModel::ingresar,
        onOlvidaste = viewModel::abrirRecuperar,
        onCrearCuenta = viewModel::abrirRegistro
    )

    val recuperar = estado.recuperar
    if (recuperar != null) {
        DialogoRecuperarContrasenia(
            recuperar = recuperar,
            onUsuarioChange = viewModel::recuperarUsuarioChanged,
            onNuevaChange = viewModel::recuperarNuevaChanged,
            onRepetirChange = viewModel::recuperarRepetirChanged,
            onEnviar = viewModel::enviarSolicitud,
            onCancelar = viewModel::cerrarRecuperar,
            horizontal = horizontal
        )
    }

    if (estado.solicitudEnviada) {
        DialogoAviso(
            titulo = "Solicitud enviada",
            mensaje = "El administrador debe aprobar tu nueva contraseña. Mientras tanto, sigue usando la actual.",
            fondo = colorFondoEstado("finalizada"),
            onCerrar = viewModel::cerrarAvisoSolicitud,
            etiqueta = "Listo",
            colorEtiqueta = colorTextoEstado("finalizada")
        )
    }

    val registro = estado.registro
    if (registro != null) {
        DialogoCrearCuenta(
            registro = registro,
            onUsuarioChange = viewModel::registroUsuarioChanged,
            onAliasChange = viewModel::registroAliasChanged,
            onContraseniaChange = viewModel::registroContraseniaChanged,
            onRepetirChange = viewModel::registroRepetirChanged,
            onNombreChange = viewModel::registroNombreChanged,
            onCursoChange = viewModel::registroCursoChanged,
            onEnviar = viewModel::enviarRegistro,
            onCancelar = viewModel::cerrarRegistro,
            horizontal = horizontal
        )
    }

    if (estado.cuentaSolicitada) {
        DialogoAviso(
            titulo = "Solicitud enviada",
            mensaje = "El administrador debe aceptar tu cuenta y asignarte un rol. Podrás ingresar cuando la acepte.",
            fondo = colorFondoEstado("finalizada"),
            onCerrar = viewModel::cerrarAvisoCuenta,
            etiqueta = "Listo",
            colorEtiqueta = colorTextoEstado("finalizada")
        )
    }
}

@Composable
fun LoginContenido(
    estado: LoginUiState,
    horizontal: Boolean,
    onUsuarioChange: (String) -> Unit,
    onContraseniaChange: (String) -> Unit,
    onIngresar: () -> Unit,
    onOlvidaste: () -> Unit,
    onCrearCuenta: () -> Unit
) {
    Scaffold { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            FondoMateriasLogin()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TarjetaLogin(
                    estado = estado,
                    horizontal = horizontal,
                    onUsuarioChange = onUsuarioChange,
                    onContraseniaChange = onContraseniaChange,
                    onIngresar = onIngresar,
                    onOlvidaste = onOlvidaste,
                    onCrearCuenta = onCrearCuenta
                )
            }
        }
    }
}

@Composable
private fun TarjetaLogin(
    estado: LoginUiState,
    horizontal: Boolean,
    onUsuarioChange: (String) -> Unit,
    onContraseniaChange: (String) -> Unit,
    onIngresar: () -> Unit,
    onOlvidaste: () -> Unit,
    onCrearCuenta: () -> Unit
) {
    val forma = RoundedCornerShape(32.dp)
    val anchoTarjeta = if (horizontal) 400.dp else 280.dp
    val altoCabecera = if (horizontal) 90.dp else 120.dp
    val tamanioLogo = if (horizontal) 72.dp else 96.dp

    Column(
        modifier = Modifier
            .width(anchoTarjeta)
            .clip(forma)
            .border(width = 2.dp, color = Color.Black, shape = forma)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(altoCabecera)
                .background(Beige),
            contentAlignment = Alignment.Center
        ) {
            val formaLogo = RoundedCornerShape(20.dp)
            Image(
                painter = painterResource(id = R.drawable.logo_escuela),
                contentDescription = "Logo de la Escuela Escritora Marcela Paz",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(tamanioLogo)
                    .clip(formaLogo)
                    .background(FondoLogin)
                    .border(width = 2.dp, color = Color.Black, shape = formaLogo)
                    .padding(6.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(Color.Black)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
        ) {
            CampoLoginPildora(
                valor = estado.usuario,
                onCambio = onUsuarioChange,
                indicador = "Usuario",
                icono = Icons.Default.Person,
                error = estado.errores.usuario,
                imeAction = ImeAction.Next,
                marcarError = estado.errores.usuarioIncorrecto
            )

            CampoLoginPildora(
                valor = estado.contrasenia,
                onCambio = onContraseniaChange,
                indicador = "Contraseña",
                icono = Icons.Default.Lock,
                error = estado.errores.contrasenia,
                imeAction = ImeAction.Done,
                esContrasenia = true
            )

            Button(
                onClick = onIngresar,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BotonLogin,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(50),
                border = BorderStroke(2.dp, Color.Black),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Ingresar",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (horizontal) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BotonOlvidaste(onClick = onOlvidaste, modifier = Modifier.weight(1f))
                    BotonCrearCuenta(onClick = onCrearCuenta, modifier = Modifier.weight(1f))
                }
            } else {
                BotonOlvidaste(onClick = onOlvidaste, modifier = Modifier.fillMaxWidth())
                BotonCrearCuenta(
                    onClick = onCrearCuenta,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .fillMaxWidth(0.5f)
                )
            }
        }
    }
}

@Composable
private fun BotonOlvidaste(
    onClick: () -> Unit,
    modifier: Modifier
) {
    TextButton(
        onClick = onClick,
        modifier = modifier
    ) {
        Text(
            text = "¿Olvidaste tu contraseña?",
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BotonCrearCuenta(
    onClick: () -> Unit,
    modifier: Modifier
) {
    val forma = RoundedCornerShape(50)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(forma)
            .background(BotonLoginSuave)
            .border(width = 1.dp, color = Color.Black, shape = forma)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = "Crear cuenta",
            color = Color.Black,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun CampoLoginPildora(
    valor: String,
    onCambio: (String) -> Unit,
    indicador: String,
    icono: ImageVector,
    error: String?,
    imeAction: ImeAction,
    marcarError: Boolean = false,
    esContrasenia: Boolean = false
) {
    var contraseniaVisible by remember { mutableStateOf(false) }
    val conError = error != null || marcarError

    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        placeholder = { Text(text = indicador) },
        leadingIcon = {
            Icon(imageVector = icono, contentDescription = null)
        },
        trailingIcon = if (conError || esContrasenia) {
            {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (conError) {
                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Error")
                    }
                    if (esContrasenia) {
                        IconButton(onClick = { contraseniaVisible = !contraseniaVisible }) {
                            Icon(
                                painter = painterResource(
                                    id = if (contraseniaVisible) R.drawable.ic_ojo_abierto else R.drawable.ic_ojo_tachado
                                ),
                                contentDescription = if (contraseniaVisible) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    }
                }
            }
        } else {
            null
        },
        visualTransformation = if (esContrasenia && !contraseniaVisible) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        isError = conError,
        supportingText = error?.let { mensaje ->
            { Text(text = mensaje, color = MaterialTheme.colorScheme.error) }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = imeAction),
        shape = RoundedCornerShape(50),
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
fun LoginContenidoPreview() {
    Mpaz_real_realTheme {
        LoginContenido(
            estado = LoginUiState(),
            horizontal = false,
            onUsuarioChange = {},
            onContraseniaChange = {},
            onIngresar = {},
            onOlvidaste = {},
            onCrearCuenta = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 411, heightDp = 891)
@Composable
fun LoginContenidoConErrorPreview() {
    Mpaz_real_realTheme {
        LoginContenido(
            estado = LoginUiState(
                usuario = "docente",
                contrasenia = "abc",
                errores = LoginErrores(contrasenia = "Usuario o contraseña incorrectos")
            ),
            horizontal = false,
            onUsuarioChange = {},
            onContraseniaChange = {},
            onIngresar = {},
            onOlvidaste = {},
            onCrearCuenta = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 891, heightDp = 411)
@Composable
fun LoginContenidoHorizontalPreview() {
    Mpaz_real_realTheme {
        LoginContenido(
            estado = LoginUiState(),
            horizontal = true,
            onUsuarioChange = {},
            onContraseniaChange = {},
            onIngresar = {},
            onOlvidaste = {},
            onCrearCuenta = {}
        )
    }
}
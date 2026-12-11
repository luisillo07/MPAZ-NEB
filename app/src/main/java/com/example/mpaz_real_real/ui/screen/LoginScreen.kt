package com.example.mpaz_real_real.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.IconButton
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.example.mpaz_real_real.ui.components.FondoMateriasLogin
import com.example.mpaz_real_real.ui.theme.Beige
import com.example.mpaz_real_real.ui.theme.BotonLogin
import com.example.mpaz_real_real.ui.theme.FondoLogin
import com.example.mpaz_real_real.ui.theme.Mpaz_real_realTheme
import com.example.mpaz_real_real.ui.utils.obtenerWindowSizeClass
import com.example.mpaz_real_real.viewmodel.LoginViewModel

// Pantalla "con lógica": observa el ViewModel y decide a dónde navegar.
// El dibujo en sí está en LoginContenido, que no sabe nada del ViewModel.
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun LoginScreen(
    navController: NavController,
    viewModel: LoginViewModel
) {
    val estado by viewModel.state.collectAsState()

    // Vista horizontal: un celular girado tiene poco alto (clase Compact en altura) y una
    // tablet horizontal tiene mucho ancho (clase Expanded). Se usa para elegir la imagen de fondo.
    val windowSizeClass = obtenerWindowSizeClass()
    val horizontal = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded ||
            windowSizeClass.heightSizeClass == WindowHeightSizeClass.Compact

    // Cuando el login es correcto, vamos a la sección que le corresponde a ese usuario.
    // No usamos popUpTo: así el login queda debajo y "Salir sesión" / atrás vuelve a él.
    // Apenas navega, avisa al ViewModel para que baje la marca ingresoCorrecto; si no, al
    // volver al login la pantalla volvería a navegar sola. (El ViewModel vacía los campos
    // un momento después, ver LoginViewModel.ingresar.)
    LaunchedEffect(estado.ingresoCorrecto) {
        if (estado.ingresoCorrecto) {
            val destino = when (estado.tipoUsuario) {
                "estudiante" -> Screen.MisActividades.route
                "docente" -> Screen.Catalogo.route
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
        onIngresar = viewModel::ingresar
    )
}

// Pantalla "de dibujo": recibe datos y avisa con funciones. Sirve también para la vista previa.
@Composable
fun LoginContenido(
    estado: LoginUiState,
    horizontal: Boolean,
    onUsuarioChange: (String) -> Unit,
    onContraseniaChange: (String) -> Unit,
    onIngresar: () -> Unit
) {
    Scaffold { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            // Capa de atrás: el fondo con las esquinas azules (Matemática) y rojas (Lenguaje) y
            // sus figuras, que se balancean muy despacio. Está dibujado por código (ver
            // FondoMateriasLogin) y ocupa toda la pantalla, incluso detrás de las barras del
            // sistema. Se adapta solo a vertical y horizontal.
            FondoMateriasLogin()

            // Capa de adelante: la tarjeta, centrada. innerPadding aparta el contenido de las
            // barras del sistema, e imePadding del teclado. Si el contenido no cabe (pantalla
            // girada, teclado abierto) la pantalla se puede desplazar.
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
                    onIngresar = onIngresar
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
    onIngresar: () -> Unit
) {
    val forma = RoundedCornerShape(32.dp)

    // La tarjeta se ve siempre clara, tanto en modo claro como en modo oscuro (igual que el
    // fondo y que las demás tarjetas de colores fijos de la app). Para lograrlo, todo lo que va
    // dentro usa el esquema de colores claro: campos, textos, íconos y mensajes de error.
    MaterialTheme(colorScheme = lightColorScheme()) {
        if (horizontal) {
            // Vista horizontal: la tarjeta es ancha y se divide en dos columnas, porque a lo alto
            // no hay espacio para apilar todo. A la izquierda va la parte beige (logo y nombre de
            // la escuela), después una línea negra vertical y a la derecha el saludo, los campos
            // y el botón. Tiene un alto fijo para que las dos columnas midan lo mismo.
            Row(
                modifier = Modifier
                    .width(540.dp)
                    .height(320.dp)
                    .clip(forma)
                    .border(width = 2.dp, color = Color.Black, shape = forma)
            ) {
                // width(220) va antes de fillMaxSize: así la columna ocupa todo el alto pero
                // conserva su ancho de 220 dp.
                Column(
                    modifier = Modifier
                        .width(220.dp)
                        .fillMaxSize()
                        .background(Beige),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LogoYNombreEscuela()
                }

                // Línea negra vertical (2 dp de ancho) que separa las dos columnas.
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxSize()
                        .background(Color.Black)
                )

                // weight(1f): esta columna se queda con todo el ancho que sobra.
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                ) {
                    FormularioLogin(
                        estado = estado,
                        onUsuarioChange = onUsuarioChange,
                        onContraseniaChange = onContraseniaChange,
                        onIngresar = onIngresar
                    )
                }
            }
        } else {
            // Vista vertical: la tarjeta es angosta y todo va apilado. Arriba la parte beige,
            // una línea negra horizontal y abajo el saludo, los campos y el botón.
            Column(
                modifier = Modifier
                    .width(280.dp)
                    .clip(forma)
                    .border(width = 2.dp, color = Color.Black, shape = forma)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Beige)
                        .padding(vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LogoYNombreEscuela()
                }

                // Línea negra delgada (2 dp) que separa la parte beige de la de abajo.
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
                    FormularioLogin(
                        estado = estado,
                        onUsuarioChange = onUsuarioChange,
                        onContraseniaChange = onContraseniaChange,
                        onIngresar = onIngresar
                    )
                }
            }
        }
    }
}

// El logo dentro de un cuadrado blanco redondeado y, debajo, el nombre de la escuela. Se usa igual
// en vertical (arriba de la tarjeta) y en horizontal (columna izquierda). Va dentro de una
// Column que centra su contenido.
@Composable
private fun LogoYNombreEscuela() {
    val formaLogo = RoundedCornerShape(20.dp)
    Image(
        painter = painterResource(id = R.drawable.logo_escuela),
        contentDescription = "Logo de la Escuela Escritora Marcela Paz",
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .size(96.dp)
            .clip(formaLogo)
            .background(FondoLogin)
            .border(width = 2.dp, color = Color.Black, shape = formaLogo)
            .padding(6.dp)
    )
    Text(
        text = "ESCUELA ESCRITORA MARCELA PAZ",
        color = Color.Black, // el fondo beige es fijo: el texto también
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 10.dp, start = 12.dp, end = 12.dp)
    )
}

// Saludo, usuario, contraseña y botón Ingresar. Es lo mismo en vertical y en horizontal; solo
// cambia el lugar donde lo pone TarjetaLogin. Va dentro de una Column que da el espacio entre
// elementos.
@Composable
private fun FormularioLogin(
    estado: LoginUiState,
    onUsuarioChange: (String) -> Unit,
    onContraseniaChange: (String) -> Unit,
    onIngresar: () -> Unit
) {
    Text(
        text = "¡Bienvenido/a!",
        color = MaterialTheme.colorScheme.onSurface, // texto oscuro del esquema claro
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
    Text(
        text = "Ingresa con tu usuario y contraseña",
        color = MaterialTheme.colorScheme.onSurface,
        style = MaterialTheme.typography.bodySmall,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )

    CampoLoginPildora(
        valor = estado.usuario,
        onCambio = onUsuarioChange,
        indicador = "Usuario",
        icono = Icons.Default.Person,
        error = estado.errores.usuario,
        imeAction = ImeAction.Next,
        // Si las credenciales no coinciden, Usuario también se pinta de rojo, pero sin
        // mensaje (el mensaje aparece solo bajo Contraseña).
        marcarError = estado.errores.usuarioIncorrecto
    )

    CampoLoginPildora(
        valor = estado.contrasenia,
        onCambio = onContraseniaChange,
        indicador = "Contraseña",
        icono = Icons.Default.Lock,
        error = estado.errores.contrasenia,
        imeAction = ImeAction.Done,
        esContrasena = true
    )

    // Excepción: ButtonDefaults.buttonColors y BorderStroke no aparecen en el material
    // del profe, pero dan el botón beige con borde negro de la app.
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
}

// Campo de texto con forma de píldora y un ícono a la izquierda. Lo usan tanto "Usuario"
// como "Contraseña", así el estilo vive en un solo lugar. Usa los colores del tema.
// - Si es una contraseña (esContrasena), sus letras se ven como "********" y al costado derecho
//   hay un botón con forma de ojo: al tocarlo se muestra o se oculta lo escrito. El ojo está
//   abierto cuando la contraseña se ve y tachado cuando está oculta.
// - El mensaje de error aparece debajo del campo deslizándose (AnimatedVisibility, cap. 34 del
//   profe) y se va igual de suave cuando el error desaparece.
@Composable
private fun CampoLoginPildora(
    valor: String,
    onCambio: (String) -> Unit,
    indicador: String,
    icono: ImageVector,
    error: String?,
    imeAction: ImeAction,
    marcarError: Boolean = false,
    esContrasena: Boolean = false
) {
    // Si la contraseña se está viendo. Empieza oculta, y vuelve a ocultarse sola si se gira el
    // celular o se vuelve a esta pantalla (por eso es remember y no rememberSaveable).
    var contrasenaVisible by remember { mutableStateOf(false) }

    // Guarda el último mensaje para que no desaparezca de golpe mientras se ve la animación de salida.
    var ultimoError by remember { mutableStateOf("") }
    if (error != null) {
        ultimoError = error
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = valor,
            onValueChange = onCambio,
            placeholder = { Text(text = indicador) },
            leadingIcon = {
                Icon(imageVector = icono, contentDescription = null)
            },
            // Solo la contraseña lleva el botón del ojo; en el usuario no hay nada.
            trailingIcon = if (esContrasena) {
                {
                    IconButton(onClick = { contrasenaVisible = !contrasenaVisible }) {
                        Icon(
                            painter = painterResource(
                                id = if (contrasenaVisible) R.drawable.ic_ojo_abierto else R.drawable.ic_ojo_tachado
                            ),
                            contentDescription = if (contrasenaVisible) "Ocultar contraseña" else "Mostrar contraseña"
                        )
                    }
                }
            } else {
                null
            },
            // Excepción: PasswordVisualTransformation no aparece en el material del profe; es la
            // forma estándar de mostrar "*" en vez de lo escrito.
            visualTransformation = if (esContrasena && !contrasenaVisible) {
                PasswordVisualTransformation(mask = '*')
            } else {
                VisualTransformation.None
            },
            // El campo se pinta de rojo si tiene un mensaje de error o si se pidió marcarlo.
            isError = error != null || marcarError,
            singleLine = true,
            // "Siguiente" pasa solo al campo de abajo; "Listo" cierra el teclado.
            keyboardOptions = KeyboardOptions(imeAction = imeAction),
            shape = RoundedCornerShape(50),
            modifier = Modifier.fillMaxWidth()
        )
        AnimatedVisibility(
            visible = error != null,
            enter = slideInVertically() + fadeIn()
        ) {
            Text(
                text = ultimoError,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp, top = 4.dp)
            )
        }
    }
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
            onIngresar = {}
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
            onIngresar = {}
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
            onIngresar = {}
        )
    }
}

package br.edu.ifsp.scl.sc3043894.intentscompose

import android.Manifest.permission.CALL_PHONE
import android.app.Activity
import android.content.Intent
import android.content.Intent.ACTION_CALL
import android.content.Intent.ACTION_DIAL
import android.content.pm.PackageManager.PERMISSION_GRANTED
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.net.toUri
import br.edu.ifsp.scl.sc3043894.intentscompose.ui.theme.IntentsComposeTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IntentsComposeTheme {
                IntentsComposeScreen()
            }
        }
    }
}


@Composable
fun IntentsComposeScreen() {
    val context = LocalContext.current

    var parameter by rememberSaveable { mutableStateOf("Not set yet!!!") }

    val parameterLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.getStringExtra("EXTRA_PARAMETER")?.let {
                parameter = it
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.getOrDefault(CALL_PHONE, false)) {
            callOrDial(context, parameter, call = true)
        } else {
            Toast.makeText(context,
                context.getString(R.string.permission_required), Toast.LENGTH_SHORT).show()
        }
    }
    var pickedImageUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    val pickImageLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let { pickedImageUri = it }
    }

    Scaffold(
        topBar = {
            IntentsComposeTopBar(
                onSetParameter = {
                    val intent = Intent(context, ParameterActivity::class.java)
                    intent.putExtra("EXTRA_PARAMETER", parameter)
                    parameterLauncher.launch(intent)
                },
                onView = {
                    context.startActivity(Intent(Intent.ACTION_VIEW,
                        parameter.toUri()))
                },
                onDial = {
                    callOrDial(context, parameter, call = false)
                },
                onCall = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        if (context.checkSelfPermission(CALL_PHONE) ==
                            PERMISSION_GRANTED) {
                            callOrDial(context, parameter, call = true)
                        } else {
                            permissionLauncher.launch(arrayOf(CALL_PHONE))
                        }
                    } else {
                        callOrDial(context, parameter, call = true)
                    }
                },
                onPickImage = {
                    pickImageLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        IntentsComposeContent(innerPadding, parameter,pickedImageUri)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IntentsComposeTopBar(
    onSetParameter: () -> Unit,
    onView: () -> Unit,
    onDial: () -> Unit,
    onCall: () -> Unit,
    onPickImage: () -> Unit


) {
    var menuExpanded by rememberSaveable { mutableStateOf(false) }

    TopAppBar(
        title = { Text(text = stringResource(R.string.intents)) },
        modifier = Modifier.fillMaxWidth(),
        colors = topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        actions = {
            IconButton(onClick = onSetParameter) {
                Icon(
                    painter = painterResource(R.drawable.ic_set_parameter),
                    contentDescription = stringResource(R.string.set_parameter)
                )
            }

            IconButton(onClick = { menuExpanded = true }) {
                Icon(Icons.Default.MoreVert, contentDescription =
                    stringResource(R.string.menu))}
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false }
            ) {

                DropdownMenuItem(
                    text = { Text(stringResource(R.string.view)) },
                    onClick = { menuExpanded = false; onView() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.dial)) },
                    onClick = { menuExpanded = false; onDial() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.call)) },
                    onClick = { menuExpanded = false; onCall() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.image)) },
                    onClick = { menuExpanded = false; onPickImage() }

                )
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun IntentsComposeTopBarPreview() {
    IntentsComposeTopBar(
        onSetParameter = {},
        onView = {},
        onDial = {},
        onCall = {},
        onPickImage = {}
    )
}


@Composable
fun IntentsComposeContent(padding: PaddingValues, parameter: String,pickedImageUri: Uri?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(paddingValues = padding)
    ) {
        Text(
            text = parameter,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        if (pickedImageUri != null) {

            val context = LocalContext.current
            val bitmap = remember(pickedImageUri) {
                context.contentResolver.openInputStream(pickedImageUri)?.use { stream ->
                    BitmapFactory.decodeStream(stream)
                }
            }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = stringResource(R.string.image),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }


        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IntentsComposeContentPreview() {
    IntentsComposeContent(
        padding = PaddingValues(all = 5.dp),
        parameter = stringResource(R.string.not_set_yet),
        pickedImageUri = null
    )
}

private fun callOrDial(context: android.content.Context, number: String, call:
Boolean) {
    Intent(if (call) ACTION_CALL else ACTION_DIAL).apply {
        data = "tel:$number".toUri()
        context.startActivity(this)
    }
}
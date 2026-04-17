package br.edu.ifsp.scl.sc3043894.intentscompose

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults.topAppBarColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.edu.ifsp.scl.sc3043894.intentscompose.ui.theme.IntentsComposeTheme

class ParameterActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val receivedParameter = intent.getStringExtra("EXTRA_PARAMETER") ?: ""

        setContent {
            IntentsComposeTheme {
                Scaffold(
                    topBar = { ParameterActivityTopBar() },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    ParameterActivityContent(
                        padding = innerPadding,
                        initialParameter = receivedParameter,
                        onSaveAndQuit = { value ->
                            val returnIntent = Intent()
                            returnIntent.putExtra("EXTRA_PARAMETER", value)
                            setResult(Activity.RESULT_OK, returnIntent)
                            finish()
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ParameterActivityTopBar() {
    TopAppBar(
        title = { Text(text = stringResource(R.string.parameter_activity)) },
        modifier = Modifier.fillMaxWidth(),
        colors = topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    )
}

@Preview(showBackground = true)
@Composable
private fun ParameterActivityTopBarPreview() {
    ParameterActivityTopBar()
}

@Composable
fun ParameterActivityContent(
    padding: PaddingValues,
    initialParameter: String,
    onSaveAndQuit: (String) -> Unit
) {
    // Estado do campo de texto
    var text by rememberSaveable { mutableStateOf(initialParameter) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(paddingValues = padding)
            .padding(horizontal = 16.dp)
    ) {
        TextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.fillMaxWidth(),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 24.sp)
        )
        Button(
            onClick = { onSaveAndQuit(text) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.save_and_quit),
                fontSize = 20.sp
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ParameterActivityContentPreview() {
    ParameterActivityContent(
        padding = PaddingValues(all = 5.dp),
        initialParameter = stringResource(R.string.set_parameter),
        onSaveAndQuit = {}
    )
}
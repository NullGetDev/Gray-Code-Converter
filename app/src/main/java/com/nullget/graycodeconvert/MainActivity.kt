package com.nullget.graycodeconvert

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.nullget.graycodeconvert.ui.theme.GrayCodeConvertTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GrayCodeConvertTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
                    Column(
                        modifier = Modifier
                            .padding(paddingValues)
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp))
                    {
                        var input by rememberSaveable { mutableStateOf("") }
                        var binaryToGrayMode by rememberSaveable { mutableStateOf(true) }
                        val output = if (binaryToGrayMode) binaryToGray(input) else grayToBinary(input)

                        BinaryInputField(
                            label = if (binaryToGrayMode) "Binary" else "Gray code",
                            readonly = false,
                            value = input,
                            onValueChanged = { input = it },
                            modifier = Modifier.fillMaxWidth()
                        )

                        IconButton(
                            onClick = {
                                binaryToGrayMode = !binaryToGrayMode
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentWidth(align = Alignment.CenterHorizontally)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.swap_vert_24px),
                                contentDescription = "Swap fields"
                            )
                        }

                        BinaryInputField(
                            label = if (binaryToGrayMode) "Gray code" else "Binary",
                            readonly = true,
                            value = output,
                            onValueChanged = {},
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BinaryInputField(label: String, readonly: Boolean, value: String, onValueChanged: (String) -> Unit, modifier: Modifier)
{
    val fieldState = rememberTextFieldState()

    fieldState.edit {
        replace(0, length, value)
    }

    OutlinedTextField(
        state = fieldState,
        modifier = modifier,
        label = { Text(label) },
        readOnly = readonly,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        inputTransformation = InputTransformation {
            if (!asCharSequence().all{ it == '0' || it == '1' })
                revertAllChanges()
        },
    )

    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }
            .collect { currentText ->
                onValueChanged(currentText)
            }
    }
}

fun binaryToGray(binary: String): String
{
    val binaryChars: List<Char> = binary.toList()
    val grayChars: MutableList<Char> = mutableListOf()

    if (binaryChars.count() <= 1)
        return binary

    grayChars.add(binaryChars[0])

    for (i in 1..<binaryChars.count())
    {
        val xor = binaryChars[i-1] != binaryChars[i]
        grayChars.add(if (xor) '1' else '0')
    }

    return grayChars.toCharArray().concatToString()
}

fun grayToBinary(gray: String): String
{
    val grayChars: List<Char> = gray.toList()
    val binaryChars: MutableList<Char> = mutableListOf()

    if (grayChars.count() <= 1)
        return gray

    binaryChars.add(grayChars[0])

    for (i in 1..<grayChars.count())
    {
        val xor = binaryChars[i-1] != grayChars[i]
        binaryChars.add(if (xor) '1' else '0')
    }

    return binaryChars.toCharArray().concatToString()
}
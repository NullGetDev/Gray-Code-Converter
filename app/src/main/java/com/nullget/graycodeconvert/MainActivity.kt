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
                    // Composable which sorts children vertically
                    Column(
                        modifier = Modifier
                            // Add padding from the Scaffold composable
                            .padding(paddingValues)
                            // Make sure it expands to the whole screen
                            .fillMaxSize()
                            // Add additional padding so input fields don't touch sides
                            .padding(horizontal = 16.dp, vertical = 12.dp),

                        // Add space between every child
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Declare variables:
                        // Remember input and conversion mode across activity recreations and screen rotations
                        var input by rememberSaveable { mutableStateOf("") }
                        var binaryToGrayMode by rememberSaveable { mutableStateOf(true) }
                        // Set the output to a converted input based on the conversion mode
                        val output = if (binaryToGrayMode) binaryToGray(input) else grayToBinary(input)

                        // Input field (binary or gray code)
                        BinaryInputField(
                            // Set label based on conversion mode
                            label = if (binaryToGrayMode) "Binary" else "Gray code",
                            readonly = false,
                            value = input,
                            // Update 'input' while the user types
                            onValueChanged = { input = it },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Swap button
                        IconButton(
                            onClick = {
                                // Toggle conversion mode
                                binaryToGrayMode = !binaryToGrayMode
                            },
                            // Center button horizontally (needs to fill the max width first)
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentWidth(align = Alignment.CenterHorizontally)
                        ) {
                            // Insert vector icon
                            Icon(
                                painter = painterResource(R.drawable.swap_vert_24px),
                                contentDescription = "Swap fields"
                            )
                        }

                        // Output field (binary or gray code)
                        BinaryInputField(
                            // Set label based on conversion mode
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
fun BinaryInputField(
    label: String,
    readonly: Boolean,
    value: String,
    onValueChanged: (String) -> Unit,
    modifier: Modifier
) {
    // Remember the text field state even after redraws
    val fieldState = rememberTextFieldState()

    // Update the text value if it differs
    LaunchedEffect(value) {
        if (value != fieldState.text.toString()) {
            fieldState.edit {
                replace(0, length, value)
            }
        }
    }

    OutlinedTextField(
        state = fieldState,
        modifier = modifier,
        label = { Text(label) },
        readOnly = readonly,

        // Automatically show the numeric keyboard on focus
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),

        // Allow only '0' and '1' characters
        inputTransformation = InputTransformation {
            if (!asCharSequence().all { it == '0' || it == '1' }) revertAllChanges()
        },
    )

    // Call onValueChanged on any change
    LaunchedEffect(fieldState) {
        snapshotFlow { fieldState.text.toString() }.collect { currentText ->
                onValueChanged(currentText)
            }
    }
}

fun binaryToGray(binary: String): String {
    // Initialize lists
    val binaryChars: List<Char> = binary.toList()
    val grayChars: MutableList<Char> = mutableListOf()

    // Return if 1 bit or none (MSB always stays the same so no need for any modification)
    if (binaryChars.count() <= 1) return binary

    // Add the MSB which is the same as in binary
    grayChars.add(binaryChars[0])

    // Loop through all characters except the first one (already handled)
    for (i in 1..<binaryChars.count()) {
        // XOR operation with the previous and current binary bit
        val xor = binaryChars[i - 1] != binaryChars[i]

        // Add 1 if XOR is true and 0 if XOR is false
        grayChars.add(if (xor) '1' else '0')
    }

    // Convert character list to a string
    return grayChars.toCharArray().concatToString()
}

fun grayToBinary(gray: String): String {
    // Initialize lists
    val grayChars: List<Char> = gray.toList()
    val binaryChars: MutableList<Char> = mutableListOf()

    // Return if 1 bit or none (MSB always stays the same so no need for any modification)
    if (grayChars.count() <= 1) return gray

    // Add the MSB which is the same as in gray
    binaryChars.add(grayChars[0])

    // Loop through all characters except the first one (already handled)
    for (i in 1..<grayChars.count()) {
        // XOR operation with the previous binary and current gray bit
        val xor = binaryChars[i - 1] != grayChars[i]

        // Add 1 if XOR is true and 0 if XOR is false
        binaryChars.add(if (xor) '1' else '0')
    }

    // Convert character list to a string
    return binaryChars.toCharArray().concatToString()
}
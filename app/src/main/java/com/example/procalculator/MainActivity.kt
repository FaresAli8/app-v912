package com.example.procalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.Backspace
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.procalculator.ui.theme.ProCalculatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ProCalculatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalculatorScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen() {
    val viewModel = viewModel<CalculatorViewModel>()
    val expression = viewModel.expression
    val resultPreview = viewModel.resultPreview
    var showHistory by remember { mutableStateOf(false) }

    if (showHistory) {
        ModalBottomSheet(onDismissRequest = { showHistory = false }) {
            HistorySheet(
                history = viewModel.history,
                onClear = { viewModel.onAction(CalculatorAction.ClearHistory) },
                onItemClick = { item -> 
                    // Optional: Load history item back to expression
                    viewModel.onAction(CalculatorAction.Clear)
                    viewModel.onAction(CalculatorAction.CustomText(item.result))
                    showHistory = false
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- Top Bar (History) ---
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.TopStart
        ) {
            IconButton(onClick = { showHistory = true }) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = stringResource(id = R.string.history_title),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // --- Display Area ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression.ifEmpty { "0" },
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.End,
                maxLines = 2,
                lineHeight = 50.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (resultPreview.isNotEmpty()) {
                Text(
                    text = resultPreview,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.End
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Keypad ---
        val buttonSpacing = 12.dp
        
        // Row 1: Advanced
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalcButton(symbol = "C", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.errorContainer, textColor = MaterialTheme.colorScheme.onErrorContainer) { viewModel.onAction(CalculatorAction.Clear) }
            CalcButton(symbol = "√", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.secondaryContainer) { viewModel.onAction(CalculatorAction.CustomText("√")) }
            CalcButton(symbol = "^", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.secondaryContainer) { viewModel.onAction(CalculatorAction.Operator("^")) }
            CalcButton(symbol = "÷", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.tertiaryContainer) { viewModel.onAction(CalculatorAction.Operator("/")) }
        }
        Spacer(modifier = Modifier.height(buttonSpacing))

        // Row 2
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalcButton(symbol = "7", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("7")) }
            CalcButton(symbol = "8", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("8")) }
            CalcButton(symbol = "9", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("9")) }
            CalcButton(symbol = "×", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.tertiaryContainer) { viewModel.onAction(CalculatorAction.Operator("*")) }
        }
        Spacer(modifier = Modifier.height(buttonSpacing))

        // Row 3
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalcButton(symbol = "4", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("4")) }
            CalcButton(symbol = "5", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("5")) }
            CalcButton(symbol = "6", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("6")) }
            CalcButton(symbol = "-", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.tertiaryContainer) { viewModel.onAction(CalculatorAction.Operator("-")) }
        }
        Spacer(modifier = Modifier.height(buttonSpacing))

        // Row 4
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalcButton(symbol = "1", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("1")) }
            CalcButton(symbol = "2", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("2")) }
            CalcButton(symbol = "3", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("3")) }
            CalcButton(symbol = "+", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.tertiaryContainer) { viewModel.onAction(CalculatorAction.Operator("+")) }
        }
        Spacer(modifier = Modifier.height(buttonSpacing))

        // Row 5
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalcButton(symbol = ".", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Decimal) }
            CalcButton(symbol = "0", modifier = Modifier.weight(1f)) { viewModel.onAction(CalculatorAction.Number("0")) }
            
            // Delete Button
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .clickable { viewModel.onAction(CalculatorAction.Delete) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Backspace, contentDescription = "Delete", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            
            CalcButton(symbol = "=", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, textColor = MaterialTheme.colorScheme.onPrimary) { viewModel.onAction(CalculatorAction.Calculate) }
        }
        
        // Row 6: Extras
         Spacer(modifier = Modifier.height(buttonSpacing))
         Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(buttonSpacing)) {
            CalcButton(symbol = "(", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.secondaryContainer) { viewModel.onAction(CalculatorAction.CustomText("(")) }
            CalcButton(symbol = ")", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.secondaryContainer) { viewModel.onAction(CalculatorAction.CustomText(")")) }
            CalcButton(symbol = "%", modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.secondaryContainer) { viewModel.onAction(CalculatorAction.Operator("%")) }
            Spacer(modifier = Modifier.weight(1f)) // Empty slot filler
        }
    }
}

@Composable
fun CalcButton(
    symbol: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surfaceVariant,
    textColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(1f) // Makes it square
            .clip(RoundedCornerShape(24.dp))
            .background(color)
            .clickable { onClick() }
    ) {
        Text(
            text = symbol,
            fontSize = 28.sp,
            color = textColor,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun HistorySheet(
    history: List<HistoryItem>,
    onClear: () -> Unit,
    onItemClick: (HistoryItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .heightIn(min = 200.dp, max = 500.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.history_title),
                style = MaterialTheme.typography.titleLarge
            )
            TextButton(onClick = onClear) {
                Text(stringResource(R.string.clear_history))
            }
        }
        
        Divider(modifier = Modifier.padding(vertical = 8.dp))

        if (history.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.no_history), color = Color.Gray)
            }
        } else {
            LazyColumn {
                items(history) { item ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onItemClick(item) }
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = item.expression,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "= ${item.result}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }
        }
    }
}
package com.eatme.app

import android.app.DatePickerDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

private val dateFormat: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)

@Composable
fun EatMeApp(model: InventoryViewModel) {
    val navigation = rememberNavController()
    NavHost(navigation, startDestination = "inventory") {
        composable("inventory") {
            val inventory by model.inventory.collectAsStateWithLifecycle()
            InventoryScreen(inventory, model::retry) {
                model.resetForm()
                navigation.navigate("add") { launchSingleTop = true }
            }
        }
        composable("add") {
            LaunchedEffect(model.saveCompleted) {
                if (model.saveCompleted) {
                    navigation.popBackStack()
                    model.resetForm()
                }
            }
            BackHandler(enabled = model.isSaving) { /* Finish the pending database write. */ }
            AddFoodScreen(model) { navigation.popBackStack() }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InventoryScreen(state: InventoryState, retry: () -> Unit, addFood: () -> Unit) {
    // Refresh date-derived groups while the app stays open, including across midnight.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val today by produceState(LocalDate.now(), lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                value = LocalDate.now()
                delay(30_000)
            }
        }
    }
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.inventory)) }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = addFood) { Text(stringResource(R.string.add_food)) }
        },
    ) { padding ->
        when (state) {
            InventoryState.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            InventoryState.Error -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.load_error))
                TextButton(onClick = retry) { Text(stringResource(R.string.retry)) }
            }
            is InventoryState.Ready -> if (state.foods.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(stringResource(R.string.empty_title), style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.empty_message))
                }
            } else {
                val groups = state.foods.groupBy { ExpiryGroup.forFood(it, today) }
                LazyColumn(
                    Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExpiryGroup.entries.forEach { group ->
                        val foods = groups[group].orEmpty()
                        if (foods.isNotEmpty()) {
                            item(key = group.name) {
                                Text(
                                    stringResource(group.title),
                                    Modifier.padding(top = 16.dp, bottom = 4.dp),
                                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                )
                            }
                            items(foods, key = { it.id }) { food ->
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(food.name, style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
                                        Text(stringResource(R.string.expires_on, LocalDate.ofEpochDay(food.expiryEpochDay).format(dateFormat)))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddFoodScreen(model: InventoryViewModel, cancel: () -> Unit) {
    val name by model.name.collectAsStateWithLifecycle()
    val expiryDate by model.expiryDate.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val date = expiryDate.takeIf { it.isNotEmpty() }?.let(LocalDate::parse)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.add_food)) },
                navigationIcon = {
                    TextButton(onClick = cancel, enabled = !model.isSaving) { Text(stringResource(R.string.cancel)) }
                },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(stringResource(R.string.required_fields))
            OutlinedTextField(
                value = name,
                onValueChange = model::setName,
                modifier = Modifier.fillMaxWidth(),
                enabled = !model.isSaving,
                label = { Text(stringResource(R.string.food_name)) },
                placeholder = { Text(stringResource(R.string.name_example)) },
                singleLine = true,
                isError = model.attemptedSave && name.isBlank(),
                supportingText = {
                    if (model.attemptedSave && name.isBlank()) Text(stringResource(R.string.name_required))
                },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { model.save() }),
            )
            OutlinedTextField(
                value = date?.format(dateFormat).orEmpty(),
                onValueChange = {},
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
                label = { Text(stringResource(R.string.expiry_date)) },
                isError = model.attemptedSave && date == null,
                supportingText = {
                    if (model.attemptedSave && date == null) Text(stringResource(R.string.date_required))
                },
            )
            TextButton(enabled = !model.isSaving, onClick = {
                val initial = date ?: LocalDate.now()
                DatePickerDialog(context, { _, year, month, day ->
                    model.setExpiryDate(LocalDate.of(year, month + 1, day))
                }, initial.year, initial.monthValue - 1, initial.dayOfMonth).show()
            }) { Text(stringResource(R.string.choose_date)) }
            if (model.saveFailed) Text(
                stringResource(R.string.save_error),
                color = androidx.compose.material3.MaterialTheme.colorScheme.error,
            )
            Button(onClick = model::save, enabled = !model.isSaving, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(if (model.isSaving) R.string.saving else R.string.save_food))
            }
        }
    }
}

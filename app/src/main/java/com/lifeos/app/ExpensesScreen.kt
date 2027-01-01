
package com.lifeos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val expenseCategories = listOf(
    "Food",
    "Transport",
    "Shopping",
    "Bills",
    "Education",
    "Health",
    "Entertainment",
    "Salary",
    "Business",
    "Investment",
    "Other"
)

@Composable
fun ExpensesScreen(
    viewModel: ExpenseViewModel,
    initialSelectedId: Int? = null
) {
    val balance by viewModel.balance.collectAsStateWithLifecycle()
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val totalExpenses by viewModel.totalExpenses.collectAsStateWithLifecycle()
    val transactions by viewModel.allTransactions.collectAsStateWithLifecycle()

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf("All") }

    var editingTransaction by remember {
        mutableStateOf<ExpenseEntity?>(null)
    }

    var transactionToDelete by remember {
        mutableStateOf<ExpenseEntity?>(null)
    }

    LaunchedEffect(initialSelectedId, transactions) {
        val id = initialSelectedId

        if (id != null && id >= 0) {
            val matchingTransaction = transactions.firstOrNull {
                it.id == id
            }

            if (matchingTransaction != null) {
                editingTransaction = matchingTransaction
                showAddDialog = true
            }
        }
    }

    val filteredTransactions = transactions.filter {
        when (selectedFilter) {
            "Income" -> it.type == "Income"
            "Expense" -> it.type == "Expense"
            else -> true
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(NavyBackground),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Expense Tracker",
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "Manage your money smarter.",
                color = TextSecondary,
                fontSize = 14.sp
            )
        }

        item {
            BalanceCard(balance)
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MoneySummaryCard(
                    title = "Income",
                    amount = totalIncome,
                    isIncome = true,
                    modifier = Modifier.weight(1f)
                )

                MoneySummaryCard(
                    title = "Expenses",
                    amount = totalExpenses,
                    isIncome = false,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Button(
                onClick = {
                    editingTransaction = null
                    showAddDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Add Transaction",
                    fontWeight = FontWeight.Bold
                )
            }
        }

        item {
            Text(
                text = "TRANSACTION HISTORY",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Income", "Expense").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) }
                    )
                }
            }
        }

        if (filteredTransactions.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 35.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.AccountBalanceWallet,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "No transactions yet",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        "Add your first income or expense.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        } else {
            items(
                items = filteredTransactions,
                key = { it.id }
            ) { transaction ->
                TransactionCard(
                    transaction = transaction,
                    onClick = {
                        editingTransaction = transaction
                        showAddDialog = true
                    },
                    onDelete = {
                        transactionToDelete = transaction
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        AddTransactionDialog(
            transaction = editingTransaction,
            onDismiss = {
                showAddDialog = false
                editingTransaction = null
            },
            onSave = { title, type, amount, category, description ->
                val existing = editingTransaction

                if (existing == null) {
                    viewModel.addTransaction(
                        title = title,
                        type = type,
                        amountPaise = amount,
                        category = category,
                        description = description,
                        transactionDate = System.currentTimeMillis()
                    )
                } else {
                    viewModel.updateTransaction(
                        existing.copy(
                            title = title,
                            type = type,
                            amountPaise = amount,
                            category = category,
                            description = description,
                            transactionDate = existing.transactionDate,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                }

                showAddDialog = false
                editingTransaction = null
            }
        )
    }

    transactionToDelete?.let { transaction ->
        AlertDialog(
            onDismissRequest = {
                transactionToDelete = null
            },
            title = {
                Text("Delete Transaction?")
            },
            text = {
                Text("This transaction will be permanently deleted.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTransaction(transaction)
                        transactionToDelete = null
                    }
                ) {
                    Text("Delete", color = AccentPink)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        transactionToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            },
            containerColor = NavySurface,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary
        )
    }
}

@Composable
private fun BalanceCard(balance: Long) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavyCard, RoundedCornerShape(22.dp))
            .padding(22.dp)
    ) {
        Text(
            "TOTAL BALANCE",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            formatMoney(balance),
            color = TextPrimary,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "Your overall financial balance",
            color = TextSecondary,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun MoneySummaryCard(
    title: String,
    amount: Long,
    isIncome: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(NavySurface, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (isIncome) {
                    Icons.Default.ArrowDownward
                } else {
                    Icons.Default.ArrowUpward
                },
                contentDescription = null,
                tint = if (isIncome) SuccessGreen else AccentPink,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                title,
                color = TextSecondary,
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            formatMoney(amount),
            color = TextPrimary,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TransactionCard(
    transaction: ExpenseEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val isIncome = transaction.type == "Income"

    val date = SimpleDateFormat(
        "dd MMM yyyy",
        Locale.getDefault()
    ).format(Date(transaction.transactionDate))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(NavySurface, RoundedCornerShape(17.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                transaction.title,
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                "${transaction.category} • $date",
                color = TextSecondary,
                fontSize = 11.sp
            )

            if (transaction.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    transaction.description,
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${if (isIncome) "+" else "-"}${formatMoney(transaction.amountPaise)}",
                color = if (isIncome) SuccessGreen else AccentPink,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete transaction",
                    tint = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun AddTransactionDialog(
    transaction: ExpenseEntity?,
    onDismiss: () -> Unit,
    onSave: (
        String,
        String,
        Long,
        String,
        String
    ) -> Unit
) {
    var title by remember(transaction?.id) {
        mutableStateOf(transaction?.title ?: "")
    }

    var amount by remember(transaction?.id) {
        mutableStateOf(
            transaction?.let {
                BigDecimal.valueOf(it.amountPaise, 2).toPlainString()
            } ?: ""
        )
    }

    var description by remember(transaction?.id) {
        mutableStateOf(transaction?.description ?: "")
    }

    var type by remember(transaction?.id) {
        mutableStateOf(transaction?.type ?: "Expense")
    }

    var category by remember(transaction?.id) {
        mutableStateOf(transaction?.category ?: "Other")
    }

    var categoryExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (transaction == null) "Add Transaction" else "Edit Transaction",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == "Expense",
                        onClick = { type = "Expense" },
                        label = { Text("Expense") }
                    )

                    FilterChip(
                        selected = type == "Income",
                        onClick = { type = "Income" },
                        label = { Text("Income") }
                    )
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Transaction title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        if (it.matches(Regex("^\\d{0,10}(\\.\\d{0,2})?$"))) {
                            amount = it
                        }
                    },
                    label = { Text("Amount (₹)") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Box {
                    OutlinedButton(
                        onClick = {
                            categoryExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Category: $category")
                    }

                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = {
                            categoryExpanded = false
                        }
                    ) {
                        expenseCategories.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    category = item
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3
                )

                if (transaction != null) {
                    Text(
                        "Transaction date: ${
                            SimpleDateFormat(
                                "dd MMM yyyy",
                                Locale.getDefault()
                            ).format(Date(transaction.transactionDate))
                        }",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }

                if (errorMessage.isNotBlank()) {
                    Text(
                        errorMessage,
                        color = AccentPink,
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amountPaise = try {
                        BigDecimal(amount)
                            .setScale(2, RoundingMode.UNNECESSARY)
                            .movePointRight(2)
                            .longValueExact()
                    } catch (_: Exception) {
                        0L
                    }

                    if (title.isBlank()) {
                        errorMessage = "Please enter a title."
                    } else if (amountPaise <= 0L) {
                        errorMessage = "Please enter a valid amount."
                    } else {
                        onSave(
                            title.trim(),
                            type,
                            amountPaise,
                            category,
                            description.trim()
                        )
                    }
                }
            ) {
                Text(
                    if (transaction == null) "Save" else "Update"
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = NavySurface,
        titleContentColor = TextPrimary,
        textContentColor = TextPrimary
    )
}

private fun formatMoney(amountPaise: Long): String {
    val rupees = BigDecimal.valueOf(amountPaise, 2)
    return "₹${String.format(Locale.US, "%,.2f", rupees)}"
}

package com.paymentreminder.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.compose.ui.graphics.Color
import com.paymentreminder.ui.components.DashboardSummaryCards
import com.paymentreminder.ui.components.GlassCard
import com.paymentreminder.ui.components.GlassSectionTitle
import com.paymentreminder.ui.components.LocalNavBarInset
import com.paymentreminder.ui.components.PaymentCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(viewModel: DashboardViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Dashboard",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = Color.Transparent
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp + LocalNavBarInset.current),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DashboardSummaryCards(
                totalPending = uiState.totalUnpaidAmount,
                totalCount = uiState.totalCount,
                overdueCount = uiState.overdueCount,
                dueSoonCount = uiState.dueSoonCount,
                paidCount = uiState.paidCount
            )

            if (uiState.urgentPayments.isNotEmpty()) {
                GlassSectionTitle("Needs attention", Modifier.padding(top = 4.dp))
                uiState.urgentPayments.forEach { payment ->
                    PaymentCard(
                        payment = payment,
                        onMarkPaid = { viewModel.markAsPaid(payment.id) }
                    )
                }
            }

            if (uiState.urgentPayments.isEmpty() && uiState.totalCount == 0) {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "No payments yet.\nAdd your first payment from the Payments tab.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 40.dp)
                    )
                }
            }
        }
    }
}

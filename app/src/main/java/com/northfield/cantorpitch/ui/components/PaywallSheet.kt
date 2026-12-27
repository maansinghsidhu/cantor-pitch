package com.northfield.cantorpitch.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.cantorpitch.R
import com.northfield.cantorpitch.data.billing.BillingNotice
import com.northfield.cantorpitch.data.billing.BillingUiState
import com.northfield.cantorpitch.data.billing.PRODUCT_MONTHLY
import com.northfield.cantorpitch.data.billing.PRODUCT_YEARLY
import com.northfield.cantorpitch.ui.theme.TabularTelemetryStyle

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PaywallBottomSheet(
    billing: BillingUiState,
    onSelectAndPurchase: (String) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedProductId by rememberSaveable { mutableStateOf(PRODUCT_YEARLY) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .semantics { testTagsAsResourceId = true }
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            billing.offers.forEach { offer ->
                val title = when (offer.productId) {
                    PRODUCT_MONTHLY -> stringResource(R.string.paywall_plan_monthly)
                    PRODUCT_YEARLY -> stringResource(R.string.paywall_plan_yearly)
                    else -> stringResource(R.string.paywall_plan_lifetime)
                }
                val fallbackPrice = when (offer.productId) {
                    PRODUCT_MONTHLY -> stringResource(R.string.paywall_price_monthly_fallback)
                    PRODUCT_YEARLY -> stringResource(R.string.paywall_price_yearly_fallback)
                    else -> stringResource(R.string.paywall_price_lifetime_fallback)
                }
                val tag = when (offer.productId) {
                    PRODUCT_MONTHLY -> "paywall_plan_monthly"
                    PRODUCT_YEARLY -> "paywall_plan_yearly"
                    else -> "paywall_plan_lifetime"
                }
                val isSelected = selectedProductId == offer.productId
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(tag)
                        .clickable { selectedProductId = offer.productId },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                        },
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            val badgeStyle = TabularTelemetryStyle.copy(
                                fontSize = MaterialTheme.typography.labelLarge.fontSize,
                            )
                            Text(
                                text = offer.formattedPrice ?: fallbackPrice,
                                style = badgeStyle,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            if (billing.notice == BillingNotice.PENDING_CONFIRMATION) {
                Text(
                    text = stringResource(R.string.paywall_billing_pending),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.tertiary,
                )
            } else if (billing.notice == BillingNotice.BILLING_UNAVAILABLE) {
                Text(
                    text = stringResource(R.string.paywall_billing_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }

            Button(
                onClick = { onSelectAndPurchase(selectedProductId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 50.dp)
                    .testTag("btn_paywall_subscribe"),
            ) {
                Text(text = stringResource(R.string.paywall_subscribe_cta))
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier.testTag("btn_paywall_restore"),
                ) {
                    Text(text = stringResource(R.string.studio_restore_purchases))
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("btn_paywall_close"),
                ) {
                    Text(text = stringResource(R.string.action_close))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

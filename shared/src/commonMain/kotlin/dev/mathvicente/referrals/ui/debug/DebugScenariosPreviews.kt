package dev.mathvicente.referrals.ui.debug

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.mathvicente.referrals.ui.theme.ReferralsTheme

@Preview
@Composable
private fun DebugScenariosPreview() {
    ReferralsTheme {
        DebugScenariosContent(onSelect = {})
    }
}

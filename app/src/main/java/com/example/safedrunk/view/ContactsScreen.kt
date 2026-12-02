package com.example.safedrunk.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.safedrunk.R
import com.example.safedrunk.model.TrustedContact
import com.example.safedrunk.ui.theme.SafeDrunkTheme

@Composable
fun ContactsScreen(
    contacts: List<TrustedContact> = emptyList(),
    selected: TrustedContact? = null,
    onContactSelected: (TrustedContact) -> Unit = {},
    onAddContactClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF080B12))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.contacts_title),
                color = Color.White,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.contacts_subtitle),
                color = Color.White.copy(alpha = 0.5f),
                fontSize = 14.sp
            )

            Spacer(Modifier.height(28.dp))
            Text(
                text = stringResource(R.string.contacts_current_label),
                color = Color(0xFF00AEFF),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp
            )
            Spacer(Modifier.height(8.dp))
            if (selected != null) {
                Text(
                    text = selected.name,
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = stringResource(R.string.contacts_current_description),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 13.sp
                )
            } else {
                Text(
                    text = stringResource(R.string.contacts_none),
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 15.sp
                )
            }

            Spacer(Modifier.height(28.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.contacts_all_label),
                    color = Color.White.copy(alpha = 0.5f),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(R.string.contacts_add_button),
                    color = Color(0xFF00AEFF),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable(onClick = onAddContactClick)
                )
            }
            Spacer(Modifier.height(14.dp))

            if (contacts.isEmpty()) {
                Text(
                    text = stringResource(R.string.contacts_empty),
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 13.sp
                )
            } else {
                contacts.forEach { contact ->
                    val isSelected = contact.phone == selected?.phone
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = contact.name,
                                color = if (isSelected) Color(0xFF00AEFF) else Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = contact.phone,
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = if (isSelected) stringResource(R.string.contacts_current_tag)
                                   else stringResource(R.string.contacts_change_tag),
                            color = if (isSelected) Color(0xFF00AEFF) else Color.White.copy(alpha = 0.4f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = if (isSelected) Modifier
                                       else Modifier.clickable { onContactSelected(contact) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
        }
    }
}

@Preview(
    name = "ContactsScreen",
    showBackground = true,
    showSystemUi = true,
    backgroundColor = 0xFF080B12
)
@Composable
fun ContactsScreenPreview() {
    SafeDrunkTheme(darkTheme = true, dynamicColor = false) {
        ContactsScreen()
    }
}

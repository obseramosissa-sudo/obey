package com.example.ethiospot.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.ethiospot.data.model.BusinessClaimRequest
import com.example.ethiospot.data.model.VerificationMethod
import com.example.ethiospot.data.repository.EthioSpotRepository
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimRequestScreen(navController: NavController, businessId: String, businessName: String) {
    val coroutineScope = rememberCoroutineScope()
    var claimantName by remember { mutableStateOf("") }
    var claimantPhone by remember { mutableStateOf("") }
    var claimantEmail by remember { mutableStateOf("") }
    var verificationMethod by remember { mutableStateOf(VerificationMethod.TRADE_LICENSE_TIN) }
    var proofDocumentNumber by remember { mutableStateOf("") }
    var additionalNotes by remember { mutableStateOf("") }
    
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Claim Business") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("Request to claim: $businessName", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(value = claimantName, onValueChange = { claimantName = it }, label = { Text("Your Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = claimantPhone, onValueChange = { claimantPhone = it }, label = { Text("Your Phone") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = claimantEmail, onValueChange = { claimantEmail = it }, label = { Text("Your Email") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            
            Text("Verification Method", style = MaterialTheme.typography.labelMedium)
            VerificationMethod.values().forEach { method ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = (verificationMethod == method), onClick = { verificationMethod = method })
                    Text(method.label)
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = proofDocumentNumber, onValueChange = { proofDocumentNumber = it }, label = { Text("Document/ID Number") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = additionalNotes, onValueChange = { additionalNotes = it }, label = { Text("Additional Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
            
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val request = BusinessClaimRequest(
                        id = "claim_" + UUID.randomUUID().toString().take(8),
                        businessId = businessId,
                        businessName = businessName,
                        claimantName = claimantName,
                        claimantPhone = claimantPhone,
                        claimantEmail = claimantEmail,
                        verificationMethod = verificationMethod,
                        proofDocumentNumber = proofDocumentNumber,
                        additionalNotes = additionalNotes,
                        submittedAt = "Just now"
                    )
                    EthioSpotRepository.submitClaimRequest(request)
                    navController.popBackStack()
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Submit Claim Request")
            }
        }
    }
}

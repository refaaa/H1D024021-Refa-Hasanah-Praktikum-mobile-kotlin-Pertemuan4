package com.pemmob.refahasanah.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import com.pemmob.refahasanah.R
import com.pemmob.refahasanah.data.model.Product
import com.pemmob.refahasanah.ui.viewmodel.ProductViewModel
import com.pemmob.refahasanah.ui.viewmodel.ProductViewModel.ProductUiState
import com.pemmob.refahasanah.util.JualanConstants.BASE_URL


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailProductScreen(
    productId: Int,
    navController: NavController?,
    viewModel: ProductViewModel
) {
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsState()

    var quantity by remember {
        mutableStateOf(1)
    }

    when (val state = uiState) {

        // =========================
        // LOADING
        // =========================
        is ProductUiState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        // =========================
        // ERROR
        // =========================
        is ProductUiState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Error: ${state.message}",
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        // =========================
        // SUCCESS
        // =========================
        is ProductUiState.Success -> {

            val product = state.products.find {
                it.id == productId
            }

            if (product == null) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Produk tidak ditemukan.")
                }

            } else {

                StatelessDetailProduct(
                    product = product,
                    quantity = quantity,
                    onQuantityChange = { newQuantity ->
                        quantity = newQuantity
                    },
                    onBackClick = {
                        navController?.popBackStack()
                    },
                    onAddToCartClick = {
                        Toast.makeText(
                            context,
                            "Membeli sebanyak $quantity",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatelessDetailProduct(
    product: Product?,
    quantity: Int,
    onQuantityChange: (Int) -> Unit,
    onBackClick: () -> Unit,
    onAddToCartClick: () -> Unit
) {

    Scaffold(

        // =========================
        // TOP BAR
        // =========================
        topBar = {

            TopAppBar(
                title = {
                    Text("Detail Produk", color = Color.White)
                },

                navigationIcon = {

                    IconButton(
                        onClick = onBackClick
                    ) {

                        Icon(
                            painter = painterResource(
                                id = R.drawable.back_icon
                            ),
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF3CAA50)
                )
            )
        }

    ) { paddingValues ->

        // =========================
        // PRODUCT
        // =========================

        if (product != null) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(
                        rememberScrollState()
                    )
            ) {

                // =========================
                // IMAGE
                // =========================

                val imageModel: Any =
                    if (product.img == "dummy_product") {

                        R.drawable.dummy_product

                    } else {

                        "$BASE_URL/img/${product.img}"
                    }

                AsyncImage(
                    model = imageModel,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentScale = ContentScale.Crop
                )


                // =========================
                // DETAIL
                // =========================

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    if (product.category != null) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color(0xFFF3E8FF),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = product.category?.name ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF3B0099)
                            )
                        }
                        
                        Spacer(
                            modifier = Modifier.height(8.dp)
                        )
                    }

                    Text(
                        text = product.name ?: "",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = "Rp ${product.price}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color(0xFF3CAA50),
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text(
                        text = "Deskripsi",
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(4.dp)
                    )

                    Text(
                        text = product.description ?: "",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "Stok Tersedia: ${product.stock}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )

                    Spacer(
                        modifier = Modifier.height(24.dp)
                    )


                    // =========================
                    // JUMLAH BELI
                    // =========================

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.SpaceBetween,
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text = "Jumlah Beli"
                        )

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            FilledTonalIconButton(

                                onClick = {

                                    if (quantity > 1) {

                                        onQuantityChange(
                                            quantity - 1
                                        )
                                    }
                                },

                                enabled = quantity > 1

                            ) {

                                Text("-")
                            }


                            Text(
                                text = quantity.toString(),
                                modifier = Modifier.padding(
                                    horizontal = 16.dp
                                )
                            )


                            FilledTonalIconButton(

                                onClick = {

                                    if (
                                        quantity < product.stock
                                    ) {

                                        onQuantityChange(
                                            quantity + 1
                                        )
                                    }
                                },

                                enabled =
                                    quantity < product.stock

                            ) {

                                Text("+")
                            }
                        }
                    }


                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )


                    // =========================
                    // BUTTON
                    // =========================

                    Button(

                        onClick = onAddToCartClick,

                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),

                        enabled =
                            product.stock > 0 &&
                                    quantity > 0,
                                    
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF3CAA50)
                        )

                    ) {

                        Text(
                            "Tambah ke Keranjang"
                        )
                    }
                }
            }
        }
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun PreviewDetailProductScreen() {

    MaterialTheme {

        var quantity by remember {
            mutableStateOf(1)
        }

        StatelessDetailProduct(

            product = null,

            quantity = quantity,

            onQuantityChange = {
                quantity = it
            },

            onBackClick = {},

            onAddToCartClick = {}
        )
    }
}
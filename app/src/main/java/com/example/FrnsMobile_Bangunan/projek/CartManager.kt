package com.example.FrnsMobile_Bangunan.projek

data class CartItemModel(
    val produk: ProdukModel,
    var jumlah: Int = 1
)

object CartManager {
    val daftarKeranjang = mutableListOf<CartItemModel>()
    fun tambahProduk(produk: ProdukModel, jumlah: Int = 1) {
        require(jumlah > 0)
        val itemAda = daftarKeranjang.find { it.produk.nama == produk.nama }
        if (itemAda != null) {
            itemAda.jumlah += jumlah
        } else {
            daftarKeranjang.add(CartItemModel(produk, jumlah))
        }
    }

    fun hitungTotalHarga(items: List<CartItemModel> = daftarKeranjang): Int {
        var total = 0
        for (item in items) {
            val angkaHarga = item.produk.harga.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
            total += angkaHarga * item.jumlah
        }
        return total
    }
}
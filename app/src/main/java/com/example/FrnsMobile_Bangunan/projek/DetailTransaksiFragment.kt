package com.example.FrnsMobile_Bangunan.projek

import android.graphics.Bitmap
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.FrnsMobile_Bangunan.R
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetailTransaksiFragment : Fragment() {

    companion object {
        fun dariKeranjang() = DetailTransaksiFragment().apply {
            arguments = Bundle().apply {
                putInt("JUMLAH_BARIS", CartManager.daftarKeranjang.size)
                CartManager.daftarKeranjang.forEachIndexed { i, item ->
                    putString("nama$i", item.produk.nama)
                    putString("harga$i", item.produk.harga)
                    putInt("gambar$i", item.produk.gambarResId)
                    putInt("jumlah$i", item.jumlah)
                }
            }
        }

        fun dariRiwayat(data: TransaksiFragment.TransModel) = DetailTransaksiFragment().apply {
            data.rincian?.let {
                arguments = Bundle(it).apply { putString("STATUS", data.status) }
                return@apply
            }
            val item = data.itemPesanan()
            arguments = Bundle().apply {
                putString("ID_TRANSAKSI", data.id)
                putString("NAMA_PRODUK", data.namaProduk)
                putString("HARGA_PRODUK", item.produk.harga)
                putInt("GAMBAR_PRODUK", data.gambarRes)
                putInt("JUMLAH", item.jumlah)
                putString("VARIAN", data.varian)
                putString("STATUS", data.status)
                putString("TANGGAL", data.tanggal)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_detail_transaksi, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val formatRupiah = NumberFormat.getNumberInstance(Locale("in", "ID"))

        val namaLangsung = arguments?.getString("NAMA_PRODUK")
        val hargaLangsungStr = arguments?.getString("HARGA_PRODUK")

        val args = requireArguments()
        val daftar = if (namaLangsung != null && hargaLangsungStr != null) {
            val produk = ProdukModel(namaLangsung, hargaLangsungStr,
                gambarResId = args.getInt("GAMBAR_PRODUK", android.R.drawable.ic_menu_gallery))
            listOf(CartItemModel(produk, args.getInt("JUMLAH", 1)))
        } else {
            List(args.getInt("JUMLAH_BARIS")) { i ->
                val produk = ProdukModel(args.getString("nama$i").orEmpty(),
                    args.getString("harga$i").orEmpty(), gambarResId = args.getInt("gambar$i"))
                CartItemModel(produk, args.getInt("jumlah$i"))
            }
        }
        val subtotal = CartManager.hitungTotalHarga(daftar)
        val namaTampil: String
        val subKeterangan: String
        val rincianQty: String

        if (namaLangsung != null && hargaLangsungStr != null) {
            namaTampil = namaLangsung
            subKeterangan = args.getString("VARIAN") ?: "Material Konstruksi SNI • WestBuild"
            rincianQty = daftar.first().jumlah.toString() + " unit × $hargaLangsungStr"
        } else {
            if (daftar.isNotEmpty()) {
                val itemPertama = daftar[0]
                namaTampil = if (daftar.size > 1) {
                    "${itemPertama.produk.nama} (+${daftar.size - 1} produk lainnya)"
                } else {
                    itemPertama.produk.nama
                }
                subKeterangan = "Total ${daftar.sumOf { it.jumlah }} barang dari Keranjang Belanja"
                rincianQty = "${daftar.size} jenis material bangunan"
            } else {
                namaTampil = "Pesanan Material WestBuild"
                subKeterangan = "Tipe 1 PCC - Kualitas Tinggi"
                rincianQty = "1 paket"
            }
        }

        val status = args.getString("STATUS")
        if (status != null) {
            view.findViewById<TextView>(R.id.tvRiwayatTanggal).text = args.getString("TANGGAL")
            view.findViewById<TextView>(R.id.tvRiwayatProses).text =
                if (status == "Diproses") "Sedang berjalan" else "Selesai"
            view.findViewById<TextView>(R.id.tvRiwayatKirim).text = when (status) {
                "Selesai" -> "Barang sudah sampai di lokasi proyek"
                "Dikirim" -> "Dalam perjalanan ke lokasi proyek"
                else -> "Menunggu pengiriman"
            }
            view.findViewById<TextView>(R.id.tvRiwayatInfo).text = "Status pesanan: $status"
        }
        // Total riwayat sudah mencakup pembayaran. Jangan menambah biaya checkout lagi.
        val ongkir = if (args.containsKey("BIAYA_CHECKOUT") || status == null) 75000 else 0
        val asuransi = if (args.containsKey("BIAYA_CHECKOUT") || status == null) 2000 else 0
        val totalAkhir = subtotal + ongkir + asuransi

        // Buat Nomor Transaksi Dinamis
        val kodeTransaksi = arguments?.getString("ID_TRANSAKSI")
            ?: "TRX-${SimpleDateFormat("yyyyMMdd-HHmmssSSS", Locale.getDefault()).format(Date())}"


        view.findViewById<TextView>(R.id.tvNomorTransaksiHeader)?.text = kodeTransaksi
        view.findViewById<TextView>(R.id.tvKodeQrTransaksi)?.text = kodeTransaksi

        // Generate QR Code Bukti Transaksi
        val isiQr = "INVOICE:$kodeTransaksi|ITEM:$namaTampil|TOTAL:Rp${formatRupiah.format(totalAkhir)}"
        tampilkanQrCode(isiQr, view.findViewById(R.id.ivQrTransaksi))

        // Masukkan data dinamis ke tampilan struk
        view.findViewById<TextView>(R.id.tvNamaProdukTransaksi)?.text = namaTampil
        view.findViewById<TextView>(R.id.tvSubProdukTransaksi)?.text = subKeterangan
        view.findViewById<TextView>(R.id.tvQtyHargaTransaksi)?.text = rincianQty
        view.findViewById<TextView>(R.id.tvHargaItemTransaksi)?.text =
            "Rp ${formatRupiah.format(subtotal)}"

        view.findViewById<TextView>(R.id.tvSubtotalTransaksi)?.text =
            "Rp ${formatRupiah.format(subtotal)}"
        view.findViewById<TextView>(R.id.tvOngkirTransaksi)?.text =
            "Rp ${formatRupiah.format(ongkir)}"
        view.findViewById<TextView>(R.id.tvAsuransiTransaksi)?.text =
            "Rp ${formatRupiah.format(asuransi)}"
        view.findViewById<TextView>(R.id.tvTotalBayarTransaksi)?.text =
            "Rp ${formatRupiah.format(totalAkhir)}"

        // Tombol Back
        view.findViewById<View>(R.id.btnBack)?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Tombol Chat Penjual
        view.findViewById<View>(R.id.btnChatPenjual)?.setOnClickListener {
            val chat = RuangChatFragment().apply {
                arguments = Bundle().apply {
                    putString("INFO_PESANAN", "$namaTampil ($kodeTransaksi)")
                }
            }
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, chat)
                .addToBackStack(null)
                .commit()
        }

        // Tombol Beli Lagi
        view.findViewById<View>(R.id.btnBeliLagi)?.setOnClickListener {
            konfirmasiBeliLagi(daftar)
        }
    }

    private fun tampilkanQrCode(teks: String, imageView: ImageView?) {
        if (imageView == null) return
        try {
            val barcodeEncoder = BarcodeEncoder()
            val bitmap: Bitmap = barcodeEncoder.encodeBitmap(teks, BarcodeFormat.QR_CODE, 500, 500)
            imageView.setImageBitmap(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

internal fun Fragment.konfirmasiBeliLagi(items: List<CartItemModel>) {
    val rincian = items.joinToString("\n") { it.jumlah.toString() + " ? " + it.produk.nama }
    AlertDialog.Builder(requireContext())
        .setTitle("Tambahkan ke keranjang?")
        .setMessage(rincian)
        .setNegativeButton("Batal", null)
        .setPositiveButton("Tambahkan") { _, _ ->
            items.forEach { CartManager.tambahProduk(it.produk, it.jumlah) }
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, KeranjangFragment())
                .addToBackStack(null)
                .commit()
        }
        .show()
}

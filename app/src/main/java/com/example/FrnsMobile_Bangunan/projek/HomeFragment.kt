package com.example.FrnsMobile_Bangunan.projek

import android.Manifest
import android.content.Context
import android.widget.Button
import android.content.pm.PackageManager
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.FrnsMobile_Bangunan.R
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlin.math.ceil

class HomeFragment : Fragment() {

    private lateinit var rvKategori: RecyclerView
    private lateinit var rvFlashSale: RecyclerView
    private lateinit var rvProduk: RecyclerView

    private var daftarFlashSale = emptyList<ProdukModel>()
    private var daftarProdukReguler = emptyList<ProdukModel>()
    private val requestCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                mulaiScanQr()
            } else {
                Toast.makeText(
                    requireContext(),
                    "Izin kamera dibutuhkan untuk memindai QR Code produk",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    private val barcodeLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents == null) {
            Toast.makeText(requireContext(), "Scan dibatalkan", Toast.LENGTH_SHORT).show()
        } else {
            prosesHasilScan(result.contents.trim())
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvKategori  = view.findViewById(R.id.rvKategori)
        rvFlashSale = view.findViewById(R.id.rvFlashSale)
        rvProduk    = view.findViewById(R.id.rvProduk)

        val etSearch = view.findViewById<EditText>(R.id.etSearch)
        etSearch.setOnEditorActionListener { _, _, _ ->
            Toast.makeText(requireContext(), "Mencari: ${etSearch.text}", Toast.LENGTH_SHORT).show()
            false
        }

        view.findViewById<View>(R.id.btnScanQrHome).setOnClickListener {
            cekIzinKameraDanScan()
        }

        view.findViewById<ImageView>(R.id.ivCart).setOnClickListener {
            pindahKeFragment(KeranjangFragment())
        }

        val prefs = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val voucherKey = "promo_semen_202701_" + prefs.getString("USERNAME", "tamu")
        val klaim = view.findViewById<Button>(R.id.btnKlaim)
        fun updateVoucher() {
            val diklaim = prefs.getBoolean(voucherKey, false)
            klaim.isEnabled = !diklaim
            if (diklaim) klaim.text = "Sudah diklaim"
        }
        updateVoucher()
        view.findViewById<ImageView>(R.id.ivNotif).setOnClickListener {
            val promo = if (prefs.getBoolean(voucherKey, false)) "Sudah diklaim" else "Tersedia"
            val jumlah = CartManager.daftarKeranjang.sumOf { it.jumlah }
            AlertDialog.Builder(requireContext())
                .setTitle("Notifikasi")
                .setMessage("Promo semen & baja ringan hingga 25%: $promo\n\nKeranjang: $jumlah barang")
                .setPositiveButton("Lihat keranjang") { _, _ ->
                    view.findViewById<View>(R.id.ivCart).performClick()
                }
                .setNegativeButton("Tutup", null)
                .show()
        }

        // Tombol Banner Klaim Promo
        klaim.setOnClickListener {
            prefs.edit().putBoolean(voucherKey, true).apply()
            updateVoucher()
        }

        // 3 Tombol Layanan Konstruksi Cepat
        view.findViewById<View>(R.id.cardKalkulator)?.setOnClickListener {
            tampilkanKalkulatorMaterial()
        }

        view.findViewById<View>(R.id.cardTukang)?.setOnClickListener {
            tampilkanPencarianTukang()
        }

        view.findViewById<View>(R.id.cardBengkel)?.setOnClickListener {
            tampilkanTerhubungBengkel()
        }

        // Teks "Semua Kategori >"
        view.findViewById<TextView>(R.id.tvSemuaKategori)?.setOnClickListener {
            val bundle = Bundle().apply { putString("NAMA_KATEGORI", "Semen") }
            val fragmentTujuan = ProdukKategoriFragment().apply { arguments = bundle }
            pindahKeFragment(fragmentTujuan)
        }

        val app = requireContext().applicationContext
        Supabase.run({ Supabase.catalog(app) }) { result ->
            if (this.view !== view) return@run
            result.onSuccess { groups ->
                val products = groups.values.flatten().sortedBy { it.kodeProduk }
                daftarFlashSale = products.filter { it.isFlashSale }
                daftarProdukReguler = products.filterNot { it.isFlashSale }
                setupKategori(groups.map { (name, items) -> KategoriModel(name, items.first().gambarResId) })
                setupFlashSale()
                setupProduk()
            }.onFailure { Toast.makeText(app, Supabase.error(it), Toast.LENGTH_LONG).show() }
        }
    }

    private fun tampilkanKalkulatorMaterial() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 32, 56, 16)
        }

        val etPanjang = EditText(requireContext()).apply {
            hint = "Panjang dinding (meter), misal: 5"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val etTinggi = EditText(requireContext()).apply {
            hint = "Tinggi dinding (meter), misal: 3"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }

        layout.addView(etPanjang)
        layout.addView(etTinggi)

        AlertDialog.Builder(requireContext())
            .setTitle("Kalkulator Kebutuhan Material")
            .setMessage("Hitung estimasi kebutuhan Bata Merah & Semen untuk pemasangan dinding:")
            .setView(layout)
            .setPositiveButton("Hitung") { _, _ ->
                val p = etPanjang.text.toString().toDoubleOrNull() ?: 0.0
                val t = etTinggi.text.toString().toDoubleOrNull() ?: 0.0
                if (p <= 0 || t <= 0) {
                    Toast.makeText(requireContext(), "Masukkan panjang dan tinggi dengan benar", Toast.LENGTH_SHORT).show()
                } else {
                    val luas = p * t
                    val jumlahBata = ceil(luas * 70).toInt()
                    val sakSemen = ceil(luas * 0.25).toInt()
                    val kubikPasir = String.format("%.2f", luas * 0.045)

                    AlertDialog.Builder(requireContext())
                        .setTitle("Hasil Estimasi (${String.format("%.1f", luas)} m²)")
                        .setMessage(
                            "• Bata Merah: ± $jumlahBata buah\n" +
                                    "• Semen (50kg): ± $sakSemen sak\n" +
                                    "• Pasir Pasang: ± $kubikPasir m³\n\n" +
                                    "Ingin langsung melihat produk Semen?"
                        )
                        .setPositiveButton("Lihat Semen") { _, _ ->
                            val bundle = Bundle().apply { putString("NAMA_KATEGORI", "Semen") }
                            pindahKeFragment(ProdukKategoriFragment().apply { arguments = bundle })
                        }
                        .setNegativeButton("Tutup", null)
                        .show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun tampilkanPencarianTukang() {
        val daftarTukang = arrayOf(
            "Pak Hendra — Tukang Batu & Pondasi (★ 4.9 | Rp 150rb/hari)",
            "Pak Slamet — Spesialis Cat & Plafon (★ 4.8 | Rp 140rb/hari)",
            "Mas Budi — Instalasi Pipa & Keramik (★ 4.9 | Rp 160rb/hari)",
            "Pak Dedi — Mandor Renovasi Rumah (★ 5.0 | Borongan/Harian)"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Pencarian Tukang Terdekat")
            .setItems(daftarTukang) { _, which ->
                val terpilih = daftarTukang[which].substringBefore(" —")
                Toast.makeText(
                    requireContext(),
                    "Permintaan hubungi $terpilih terkirim! Tim WestBuild akan segera menyambungkan.",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun tampilkanTerhubungBengkel() {
        val daftarBengkel = arrayOf(
            "Bengkel Las Jaya Abadi — Pagar, Kanopi & Baja Ringan (1.2 km)",
            "Bengkel Konstruksi Mitra Karya — Potong & Tekuk Besi Beton (2.4 km)",
            "Workshop Kusen & Kayu Sejahtera — Pintu & Kusen Custom (3.1 km)"
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Bengkel Konstruksi Mitra")
            .setItems(daftarBengkel) { _, which ->
                val bengkel = daftarBengkel[which].substringBefore(" —")
                Toast.makeText(
                    requireContext(),
                    "Terhubung dengan $bengkel. Siap menerima pesanan fabrikasi!",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    private fun cekIzinKameraDanScan() {
        when {
            ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                mulaiScanQr()
            }
            else -> {
                requestCameraPermission.launch(Manifest.permission.CAMERA)
            }
        }
    }

    private fun mulaiScanQr() {
        val options = ScanOptions().apply {
            setDesiredBarcodeFormats(ScanOptions.QR_CODE)
            setPrompt("Arahkan kamera ke QR Code label material")
            setCameraId(0)
            setBeepEnabled(true)
            setBarcodeImageEnabled(false)
            setOrientationLocked(true)
        }
        barcodeLauncher.launch(options)
    }

    private fun prosesHasilScan(hasil: String) {
        val semuaProduk = daftarFlashSale + daftarProdukReguler

        val produkCocok = semuaProduk.find {
            it.kodeProduk.equals(hasil, ignoreCase = true) ||
                    it.nama.contains(hasil, ignoreCase = true)
        }

        if (produkCocok != null) {
            Toast.makeText(
                requireContext(),
                "Material ditemukan: ${produkCocok.nama}",
                Toast.LENGTH_SHORT
            ).show()
            bukaDetailProduk(produkCocok)
        } else {
            AlertDialog.Builder(requireContext())
                .setTitle("Hasil Scan QR Code")
                .setMessage("Data terbaca:\n$hasil\n\n(Gunakan kode PRD-001 s/d PRD-010 untuk langsung membuka produk)")
                .setPositiveButton("Tutup", null)
                .show()
        }
    }

    private fun setupKategori(listKategori: List<KategoriModel>) {
        rvKategori.layoutManager = GridLayoutManager(requireContext(), 4)
        rvKategori.adapter = KategoriAdapter(listKategori) { kategori ->
            val bundle = Bundle().apply {
                putString("NAMA_KATEGORI", kategori.nama)
            }
            val fragmentTujuan = ProdukKategoriFragment().apply {
                arguments = bundle
            }
            pindahKeFragment(fragmentTujuan)
        }
    }

    private fun setupFlashSale() {
        rvFlashSale.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        rvFlashSale.adapter = ProdukAdapter(daftarFlashSale) { produk ->
            bukaDetailProduk(produk)
        }
    }

    private fun setupProduk() {
        rvProduk.layoutManager = GridLayoutManager(requireContext(), 2)
        rvProduk.adapter = ProdukAdapter(daftarProdukReguler) { produk ->
            bukaDetailProduk(produk)
        }
    }

    private fun bukaDetailProduk(produk: ProdukModel) {
        val bundle = Bundle().apply {
            putString("NAMA_PRODUK", produk.nama)
            putString("HARGA_PRODUK", produk.harga)
            putString("RATING_PRODUK", produk.rating)
            putString("TERJUAL_PRODUK", produk.terjual)
            putInt("GAMBAR_PRODUK", produk.gambarResId)
        }

        val fragmentDetail = DetailProdukFragment().apply {
            arguments = bundle
        }
        pindahKeFragment(fragmentDetail)
    }

    private fun pindahKeFragment(fragmentTujuan: Fragment) {
        val parentId = (view?.parent as? ViewGroup)?.id ?: View.NO_ID
        val targetContainerId = if (parentId != View.NO_ID) parentId else android.R.id.content

        parentFragmentManager.beginTransaction()
            .replace(targetContainerId, fragmentTujuan)
            .addToBackStack(null)
            .commit()
    }
}
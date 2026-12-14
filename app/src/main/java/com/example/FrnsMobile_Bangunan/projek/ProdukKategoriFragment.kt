package com.example.FrnsMobile_Bangunan.projek

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.FrnsMobile_Bangunan.R

class ProdukKategoriFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_produk_kategori, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val namaKategori = arguments?.getString("NAMA_KATEGORI") ?: "Semua Material"

        val tvJudul = view.findViewById<TextView>(R.id.tvJudulKategori)
        val tvSubInfo = view.findViewById<TextView>(R.id.tvSubInfo)
        val rvProduk = view.findViewById<RecyclerView>(R.id.rvProdukKategori)

        tvJudul.text = "Kategori: $namaKategori"

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<ImageView>(R.id.ivCartKategori)?.setOnClickListener {
            pindahKeFragment(KeranjangFragment())
        }

        val daftarProduk = ambilProdukByKategori(namaKategori)
        tvSubInfo.text = "Menampilkan ${daftarProduk.size} produk untuk kategori$namaKategori"

        rvProduk.layoutManager = GridLayoutManager(requireContext(), 2)
        rvProduk.adapter = ProdukAdapter(daftarProduk) { produk ->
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

    private fun ambilProdukByKategori(kategori: String): List<ProdukModel> {
        return when (kategori.lowercase()) {
            "semen" -> listOf(
                ProdukModel("Semen Tiga Roda 50kg", "Rp 65.000", gambarResId = R.drawable.semen, rating = "4.9", terjual = "850+"),
                ProdukModel("Semen Gresik 40kg", "Rp 58.000", gambarResId = R.drawable.semengresik, rating = "4.9", terjual = "500+"),
                ProdukModel("Semen Padang 50kg", "Rp 63.000", gambarResId = R.drawable.semenpadang, rating = "4.8", terjual = "420+"),
                ProdukModel("Semen Putih Tiga Roda 40kg", "Rp 92.000", gambarResId = R.drawable.semenputih, rating = "4.7", terjual = "190+")
            )
            "besi" -> listOf(
                ProdukModel("Besi Beton 10mm SNI", "Rp 85.000", gambarResId = R.drawable.besi10mm, rating = "4.8", terjual = "320+"),
                ProdukModel("Besi Ulir 12mm SNI", "Rp 95.000", gambarResId = R.drawable.besi12, rating = "4.9", terjual = "410+"),
                ProdukModel("Baja Ringan Kanal C75", "Rp 78.000", gambarResId = R.drawable.besiringan, rating = "4.8", terjual = "600+")
            )
            "cat" -> listOf(
                ProdukModel("Cat Tembok Dulux 5kg", "Rp 120.000", gambarResId = R.drawable.cat, rating = "4.9", terjual = "310+"),
                ProdukModel("Cat Avian Kayu & Besi 1kg", "Rp 45.000", gambarResId = R.drawable.catavian, rating = "4.7", terjual = "280+"),
                ProdukModel("Cat Pelapis Anti Bocor 4kg", "Rp 165.000", gambarResId = R.drawable.catantibocor, rating = "4.8", terjual = "240+")
            )
            "kayu" -> listOf(
                ProdukModel("Triplek Meranti 9mm", "Rp 110.000", gambarResId = R.drawable.triplekmeranti9mm, rating = "4.8", terjual = "220+"),
                ProdukModel("Kayu Kaso Borneo 4x6", "Rp 32.000", gambarResId = R.drawable.kayuborneo, rating = "4.7", terjual = "450+")
            )
            "pipa" -> listOf(
                ProdukModel("Pipa PVC Rucika 3 inch", "Rp 45.000", gambarResId = R.drawable.pipa3inch, rating = "4.9", terjual = "510+"),
                ProdukModel("Pipa Paralon 2 inch", "Rp 35.000", gambarResId = R.drawable.paralon2inch, rating = "4.6", terjual = "150+")
            )
            "keramik" -> listOf(
                ProdukModel("Keramik Roman 40x40 Putih", "Rp 55.000", gambarResId = R.drawable.keramikroman, rating = "4.9", terjual = "410+"),
                ProdukModel("Granit Lantai 60x60 Glossy", "Rp 135.000", gambarResId = R.drawable.granit60x60, rating = "4.8", terjual = "290+")
            )
            "pasir" -> listOf(
                ProdukModel("Pasir Pasang Bangka 1 Pick Up", "Rp 320.000", gambarResId = R.drawable.pasirbangka, rating = "4.9", terjual = "340+"),
                ProdukModel("Pasir Cor Beton 1 Kubik", "Rp 290.000", gambarResId = R.drawable.pasircor, rating = "4.8", terjual = "210+")
            )
            "bata" -> listOf(
                ProdukModel("Bata Merah Press (1000 pcs)", "Rp 750.000", gambarResId = R.drawable.bata, rating = "4.9", terjual = "480+"),
                ProdukModel("Batako Semen Press (100 pcs)", "Rp 350.000", gambarResId = R.drawable.batakosemen, rating = "4.7", terjual = "260+")
            )
            else -> listOf(
                ProdukModel("$kategori Standar Proyek", "Rp 55.000", gambarResId = R.drawable.semen, rating = "4.8", terjual = "200+"),
                ProdukModel("$kategori Kualitas Premium", "Rp 85.000", gambarResId = R.drawable.besi, rating = "4.9", terjual = "150+")
            )
        }
    }
}
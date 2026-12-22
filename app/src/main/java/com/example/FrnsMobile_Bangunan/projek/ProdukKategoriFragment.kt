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

        tvSubInfo.text = "Memuat produk..."
        rvProduk.layoutManager = GridLayoutManager(requireContext(), 2)
        val app = requireContext().applicationContext
        Supabase.run({ Supabase.catalog(app) }) { result ->
            if (this.view !== view) return@run
            result.onSuccess { groups ->
                val products = groups[namaKategori].orEmpty()
                tvSubInfo.text = "${products.size} produk untuk kategori $namaKategori"
                rvProduk.adapter = ProdukAdapter(products) { bukaDetailProduk(it) }
            }.onFailure { tvSubInfo.text = Supabase.error(it) }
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

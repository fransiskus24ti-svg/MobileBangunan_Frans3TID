package com.example.FrnsMobile_Bangunan.projek

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.FrnsMobile_Bangunan.R
import com.google.android.material.card.MaterialCardView

class KategoriFragment : Fragment() {

    private lateinit var rvKategoriGrid: RecyclerView
    private var daftarTampil = mutableListOf<KategoriGridModel>()

    private val semuaDepartemen = listOf(
        KategoriGridModel("Semen & Mortar", "Semen", R.drawable.semen, "120 Produk", "bangunan"),
        KategoriGridModel("Besi & Baja Ringan", "Besi", R.drawable.besi, "85 Produk", "bangunan"),
        KategoriGridModel("Bata & Paving", "Bata", R.drawable.bata, "40 Produk", "bangunan"),
        KategoriGridModel("Cat & Anti Bocor", "Cat", R.drawable.cat, "110 Produk", "pengecatan"),
        KategoriGridModel("Keramik & Granit", "Keramik", R.drawable.keramik, "75 Produk", "pengecatan"),
        KategoriGridModel("Kayu & Triplek", "Kayu", R.drawable.kayu, "50 Produk", "bangunan"),
        KategoriGridModel("Pasir & Agregat", "Pasir", R.drawable.pasir, "35 Produk", "bangunan"),
        KategoriGridModel("Pipa & Sanitari", "Pipa", R.drawable.pipa, "60 Produk", "perkakas"),
        KategoriGridModel("Atap & Spandek", "Besi", R.drawable.besiringan, "45 Produk", "bangunan"),
        KategoriGridModel("Pintu & Kusen Kayu", "Kayu", R.drawable.kayuborneo, "30 Produk", "perkakas")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_kategori, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvKategoriGrid = view.findViewById(R.id.rvKategoriGrid)
        daftarTampil.clear()
        daftarTampil.addAll(semuaDepartemen)

        setupGridKategori()

        // Tombol Keranjang di pojok kanan atas
        view.findViewById<View>(R.id.btnCartKategori)?.setOnClickListener {
            pindahKeFragment(KeranjangFragment())
        }

        // Tombol Minta Penawaran Proyek (Dialog interaktif)
        view.findViewById<View>(R.id.btnMintaPenawaran)?.setOnClickListener {
            tampilkanFormPenawaranProyek()
        }

        // Pencarian kategori real-time saat mengetik
        val etSearch = view.findViewById<EditText>(R.id.etSearchKategori)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val kataKunci = s.toString().trim().lowercase()
                daftarTampil.clear()
                if (kataKunci.isEmpty()) {
                    daftarTampil.addAll(semuaDepartemen)
                } else {
                    daftarTampil.addAll(semuaDepartemen.filter {
                        it.nama.lowercase().contains(kataKunci) || it.kodeKategori.lowercase().contains(kataKunci)
                    })
                }
                rvKategoriGrid.adapter?.notifyDataSetChanged()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Filter kapsul di atas
        setupFilterChips(view)
    }

    private fun setupFilterChips(view: View) {
        val chipSemua = view.findViewById<MaterialCardView>(R.id.chipSemua)
        val chipBangunan = view.findViewById<MaterialCardView>(R.id.chipBangunan)
        val chipPerkakas = view.findViewById<MaterialCardView>(R.id.chipPerkakas)
        val chipPengecatan = view.findViewById<MaterialCardView>(R.id.chipPengecatan)

        val tvSemua = view.findViewById<TextView>(R.id.tvChipSemua)
        val tvBangunan = view.findViewById<TextView>(R.id.tvChipBangunan)
        val tvPerkakas = view.findViewById<TextView>(R.id.tvChipPerkakas)
        val tvPengecatan = view.findViewById<TextView>(R.id.tvChipPengecatan)

        val semuaChip = listOf(chipSemua to tvSemua, chipBangunan to tvBangunan, chipPerkakas to tvPerkakas, chipPengecatan to tvPengecatan)

        fun pilihChip(aktif: MaterialCardView?, teksAktif: TextView?, grupFilter: String) {
            semuaChip.forEach { (card, tv) ->
                if (card == aktif) {
                    card?.setCardBackgroundColor(Color.parseColor("#0A192F"))
                    card?.strokeWidth = 0
                    tv?.setTextColor(Color.WHITE)
                } else {
                    card?.setCardBackgroundColor(Color.WHITE)
                    card?.strokeWidth = 2
                    tv?.setTextColor(Color.parseColor("#475569"))
                }
            }
            daftarTampil.clear()
            if (grupFilter == "semua") {
                daftarTampil.addAll(semuaDepartemen)
            } else {
                daftarTampil.addAll(semuaDepartemen.filter { it.grup == grupFilter })
            }
            rvKategoriGrid.adapter?.notifyDataSetChanged()
        }

        chipSemua?.setOnClickListener { pilihChip(chipSemua, tvSemua, "semua") }
        chipBangunan?.setOnClickListener { pilihChip(chipBangunan, tvBangunan, "bangunan") }
        chipPerkakas?.setOnClickListener { pilihChip(chipPerkakas, tvPerkakas, "perkakas") }
        chipPengecatan?.setOnClickListener { pilihChip(chipPengecatan, tvPengecatan, "pengecatan") }
    }

    private fun tampilkanFormPenawaranProyek() {
        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(56, 32, 56, 16)
        }
        val etNamaProyek = EditText(requireContext()).apply { hint = "Nama Proyek / Kontraktor" }
        val etKebutuhan = EditText(requireContext()).apply { hint = "Kebutuhan Utama (misal: 200 Sak Semen)" }
        val etKontak = EditText(requireContext()).apply { hint = "Nomor WhatsApp Aktif" }

        layout.addView(etNamaProyek)
        layout.addView(etKebutuhan)
        layout.addView(etKontak)

        AlertDialog.Builder(requireContext())
            .setTitle("Pengadaan Skala Proyek (B2B)")
            .setMessage("Isi data singkat untuk mendapatkan harga grosir khusus proyek:")
            .setView(layout)
            .setPositiveButton("Kirim Permintaan") { _, _ ->
                Toast.makeText(
                    requireContext(),
                    "Permintaan penawaran grosir terkirim! Tim Sales WestBuild segera menghubungi Anda.",
                    Toast.LENGTH_LONG
                ).show()
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun setupGridKategori() {
        rvKategoriGrid.layoutManager = GridLayoutManager(requireContext(), 2)
        rvKategoriGrid.adapter = object : RecyclerView.Adapter<KategoriGridVH>() {
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): KategoriGridVH {
                val v = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_kategori_grid, parent, false)
                return KategoriGridVH(v)
            }

            override fun onBindViewHolder(holder: KategoriGridVH, position: Int) {
                holder.bind(daftarTampil[position])
            }

            override fun getItemCount() = daftarTampil.size
        }
    }

    private fun bukaProdukKategori(kodeKategori: String) {
        val bundle = Bundle().apply {
            putString("NAMA_KATEGORI", kodeKategori)
        }
        val fragmentTujuan = ProdukKategoriFragment().apply {
            arguments = bundle
        }
        pindahKeFragment(fragmentTujuan)
    }

    private fun pindahKeFragment(fragmentTujuan: Fragment) {
        val parentId = (view?.parent as? ViewGroup)?.id ?: View.NO_ID
        val targetContainerId = if (parentId != View.NO_ID) parentId else android.R.id.content

        parentFragmentManager.beginTransaction()
            .replace(targetContainerId, fragmentTujuan)
            .addToBackStack(null)
            .commit()
    }

    data class KategoriGridModel(
        val nama: String,
        val kodeKategori: String,
        val gambar: Int,
        val jumlah: String,
        val grup: String
    )

    inner class KategoriGridVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivKat: ImageView = itemView.findViewById(R.id.ivKatGrid)
        private val tvNama: TextView = itemView.findViewById(R.id.tvNamaKatGrid)
        private val tvJumlah: TextView = itemView.findViewById(R.id.tvJumlahKatGrid)
        private val tvLihat: TextView = itemView.findViewById(R.id.tvLihatKatGrid)

        fun bind(data: KategoriGridModel) {
            ivKat.setImageResource(data.gambar)
            tvNama.text = data.nama
            tvJumlah.text = data.jumlah

            itemView.setOnClickListener {
                bukaProdukKategori(data.kodeKategori)
            }
            tvLihat.setOnClickListener {
                bukaProdukKategori(data.kodeKategori)
            }
        }
    }
}
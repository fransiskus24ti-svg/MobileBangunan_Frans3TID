package com.example.FrnsMobile_Bangunan.projek

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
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
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.FrnsMobile_Bangunan.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.text.NumberFormat
import java.util.Locale

class TransaksiFragment : Fragment() {

    private lateinit var rvTransaksiList: RecyclerView
    private lateinit var adapter: TransAdapter

    private var allData = listOf<TransModel>()
    private var selectedStatus = "Semua"
    private var searchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_transaksi, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvTransaksiList = view.findViewById(R.id.rvTransaksiList)
        val fabAdd = view.findViewById<FloatingActionButton>(R.id.fabAdd)

        allData = emptyList()
        // 2. Setup RecyclerView
        adapter = TransAdapter(allData)
        rvTransaksiList.layoutManager = LinearLayoutManager(requireContext())
        rvTransaksiList.adapter = adapter

        Supabase.run({ Supabase.history() }) { result ->
            if (this.view !== view) return@run
            result.onSuccess {
                allData = it
                filterData()
            }.onFailure { Toast.makeText(requireContext(), Supabase.error(it), Toast.LENGTH_LONG).show() }
        }
        rvTransaksiList.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                if (dy > 10 && fabAdd.isShown) fabAdd.hide()
                else if (dy < -10 && !fabAdd.isShown) fabAdd.show()
            }
        })

        // 3. Setup Filter Chips
        setupFilterChips(view)

        // 4. Setup Pencarian Real-time
        val etSearch = view.findViewById<EditText>(R.id.etSearchTrans)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString().trim()
                filterData()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // 5. Setup FAB
        fabAdd.setOnClickListener {
            Toast.makeText(requireContext(), "Buat Pesanan Baru...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupFilterChips(view: View) {
        val chips = listOf(
            view.findViewById<TextView>(R.id.chipSemua) to "Semua",
            view.findViewById<TextView>(R.id.chipDiproses) to "Diproses",
            view.findViewById<TextView>(R.id.chipDikirim) to "Dikirim",
            view.findViewById<TextView>(R.id.chipSelesai) to "Selesai"
        )

        chips.forEach { (chipView, statusLabel) ->
            chipView.setOnClickListener {
                selectedStatus = statusLabel
                chips.forEach { (otherView, _) ->
                    val isSelected = otherView == chipView
                    otherView.backgroundTintList = ColorStateList.valueOf(
                        Color.parseColor(if (isSelected) "#0A192F" else "#FFFFFF")
                    )
                    otherView.setTextColor(
                        Color.parseColor(if (isSelected) "#FFFFFF" else "#475569")
                    )
                    otherView.setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
                }
                filterData()
            }
        }
    }

    private fun filterData() {
        val filtered = allData.filter { item ->
            val matchStatus = (selectedStatus == "Semua") || item.status.equals(selectedStatus, ignoreCase = true)
            val matchSearch = searchQuery.isEmpty() ||
                    item.id.contains(searchQuery, ignoreCase = true) ||
                    item.namaProduk.contains(searchQuery, ignoreCase = true)
            matchStatus && matchSearch
        }
        adapter.updateList(filtered)
    }

    data class TransModel(
        val id: String,
        val tanggal: String,
        val status: String,
        val namaProduk: String,
        val varian: String,
        val qty: String,
        val total: String,
        val showFaktur: Boolean,
        val warnaBg: String,
        val warnaText: String,
        val gambarRes: Int,
        val rincian: Bundle? = null
    ) {
        fun itemPesanan(): CartItemModel {
            val jumlah = qty.replace(Regex("[^0-9]"), "").toIntOrNull()?.takeIf { it > 0 } ?: 1
            val totalAngka = total.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
            val hargaSatuan = if (jumlah > 0) totalAngka / jumlah else totalAngka
            val formatRupiah = NumberFormat.getNumberInstance(Locale("in", "ID"))

            return CartItemModel(
                produk = ProdukModel(
                    nama = namaProduk,
                    harga = "Rp ${formatRupiah.format(hargaSatuan)}",
                    gambarResId = gambarRes
                ),
                jumlah = jumlah
            )
        }
    }

    inner class TransAdapter(private var list: List<TransModel>) :
        RecyclerView.Adapter<TransAdapter.TransVH>() {

        fun updateList(newList: List<TransModel>) {
            list = newList
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransVH {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_transaksi_card, parent, false)
            return TransVH(v)
        }

        override fun onBindViewHolder(holder: TransVH, position: Int) {
            holder.bind(list[position])
        }

        override fun getItemCount() = list.size

        inner class TransVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            fun bind(data: TransModel) {
                itemView.findViewById<TextView>(R.id.tvTrxId).text = data.id
                itemView.findViewById<TextView>(R.id.tvTrxDate).text = data.tanggal

                val tvStatus = itemView.findViewById<TextView>(R.id.tvStatus)
                tvStatus.text = data.status
                tvStatus.setTextColor(Color.parseColor(data.warnaText))

                val bgDrawable = when (data.warnaBg) {
                    "#E3F2FD" -> R.drawable.bg_status_blue
                    "#E8F5E9" -> R.drawable.bg_status_green
                    else -> R.drawable.bg_status_gray
                }
                tvStatus.setBackgroundResource(bgDrawable)

                val layoutFaktur = itemView.findViewById<LinearLayout>(R.id.layoutFaktur)
                layoutFaktur.visibility = if (data.showFaktur) View.VISIBLE else View.GONE

                // Pasang Gambar Produk
                itemView.findViewById<ImageView>(R.id.ivProduk).setImageResource(data.gambarRes)

                // Set Data Produk
                itemView.findViewById<TextView>(R.id.tvNamaProduk).text = data.namaProduk
                itemView.findViewById<TextView>(R.id.tvVarian).text = data.varian
                itemView.findViewById<TextView>(R.id.tvQty).text = data.qty
                itemView.findViewById<TextView>(R.id.tvTotal).text = data.total

                // Tombol Detail
                itemView.findViewById<MaterialButton>(R.id.btnDetail).setOnClickListener {
                    val fragment = DetailTransaksiFragment.dariRiwayat(data)
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, fragment)
                        .addToBackStack(null)
                        .commit()
                }

                // Logika Tombol Dinamis
                val btnUtama = itemView.findViewById<MaterialButton>(R.id.btnAksiUtama)
                if (data.status == "Selesai" || data.status == "Dibatalkan") {
                    btnUtama.text = "Beli Lagi"
                    btnUtama.setIconResource(R.drawable.ic_cart)
                } else {
                    btnUtama.text = "Lacak Pesanan"
                    btnUtama.setIconResource(R.drawable.ic_location)
                }

                btnUtama.setOnClickListener {
                    Toast.makeText(requireContext(), "${btnUtama.text} untuk ${data.id}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
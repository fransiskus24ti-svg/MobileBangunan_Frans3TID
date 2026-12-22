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
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.FrnsMobile_Bangunan.R

class ChatFragment : Fragment() {

    private lateinit var rvChatList: RecyclerView
    private lateinit var adapter: ChatAdapter

    private var allChatData = listOf<ChatModel>()
    private var selectedFilter = "Semua"
    private var searchQuery = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_chat, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvChatList = view.findViewById(R.id.rvChatList)

        // 1. Setup Data Chat (Typo sudah dirapikan)
        allChatData = listOf(
            ChatModel(
                nama = "TB Jaya Mandiri",
                label = "Pusat",
                pesan = "Siap Pak, armada dump truk siap diberangkatkan",
                waktu = "10:21",
                badge = "2",
                isTeknis = true
            ),
            ChatModel(
                nama = "Mitra Bangunan Sukma",
                label = "Supplier",
                pesan = "Kabel Roling BRC D10 Full sudah laku ya",
                waktu = "09:15",
                badge = "",
                isTeknis = false
            ),
            ChatModel(
                nama = "Depo Semen Gresik & Holcim",
                label = "Supplier",
                pesan = "Stok semen PCC 50kg ready 800 sak",
                waktu = "Kemarin",
                badge = "",
                isTeknis = false
            ),
            ChatModel(
                nama = "Baja Ringan & Spandek Cilegon",
                label = "Supplier",
                pesan = "Untuk harga PO 2025/2026 ada di note",
                waktu = "Kemarin",
                badge = "",
                isTeknis = false
            ),
            ChatModel(
                nama = "CS Logistik Proyek",
                label = "Dispatcher",
                pesan = "Siap Pak, jalan sudah bisa dilewati",
                waktu = "2 hari",
                badge = "",
                isTeknis = true
            )
        )

        // 2. Setup RecyclerView
        adapter = ChatAdapter(allChatData)
        rvChatList.layoutManager = LinearLayoutManager(requireContext())
        rvChatList.adapter = adapter

        // 3. Setup Pencarian Real-time
        val etSearch = view.findViewById<EditText>(R.id.etSearchChat)
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString().trim()
                filterChatList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // 4. Setup Filter Pills
        setupFilterPills(view)
        view.findViewById<View>(R.id.btnProfileChat).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ProfilDeveloperFragment())
                .addToBackStack(null)
                .commit()
        }

        // 5. Tombol Konsultasi B2B -> Langsung buka RuangChatFragment
        view.findViewById<View>(R.id.btnTanyaB2B).setOnClickListener {
            bukaRuangChat("Konsultasi Grosir & RAB", "Layanan 24 Jam")
        }
    }

    private fun setupFilterPills(view: View) {
        val pills = listOf(
            view.findViewById<TextView>(R.id.chipSemuaChat) to "Semua",
            view.findViewById<TextView>(R.id.chipBelumDibaca) to "Belum Dibaca",
            view.findViewById<TextView>(R.id.chipTeknis) to "Teknis"
        )

        view.findViewById<View>(R.id.btnFilterChat).setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Filter percakapan")
                .setSingleChoiceItems(
                    pills.map { it.second }.toTypedArray(),
                    pills.indexOfFirst { it.second == selectedFilter }
                ) { dialog, index ->
                    pills[index].first.performClick()
                    dialog.dismiss()
                }
                .setNegativeButton("Batal", null)
                .show()
        }

        pills.forEach { (pillView, filterLabel) ->
            pillView.setOnClickListener {
                selectedFilter = filterLabel
                pills.forEach { (otherView, _) ->
                    val isSelected = otherView == pillView
                    otherView.backgroundTintList = ColorStateList.valueOf(
                        Color.parseColor(if (isSelected) "#0A192F" else "#FFFFFF")
                    )
                    otherView.setTextColor(
                        Color.parseColor(if (isSelected) "#FFFFFF" else "#475569")
                    )
                    otherView.setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
                }
                filterChatList()
            }
        }
        pills.first { it.second == selectedFilter }.first.performClick()
    }

    private fun filterChatList() {
        val filtered = allChatData.filter { item ->
            val matchFilter = when (selectedFilter) {
                "Belum Dibaca" -> item.badge.isNotEmpty()
                "Teknis" -> item.isTeknis
                else -> true
            }
            val matchSearch = searchQuery.isEmpty() ||
                    item.nama.contains(searchQuery, ignoreCase = true) ||
                    item.pesan.contains(searchQuery, ignoreCase = true) ||
                    item.label.contains(searchQuery, ignoreCase = true)

            matchFilter && matchSearch
        }
        adapter.updateList(filtered)
    }

    private fun bukaRuangChat(namaKontak: String, labelKontak: String) {
        val fragment = RuangChatFragment().apply {
            arguments = Bundle().apply {
                putString("NAMA_TOKO", namaKontak)
                putString("LABEL_TOKO", labelKontak)
            }
        }
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    data class ChatModel(
        val nama: String,
        val label: String,
        val pesan: String,
        val waktu: String,
        val badge: String,
        val isTeknis: Boolean = false
    )

    inner class ChatAdapter(private var list: List<ChatModel>) :
        RecyclerView.Adapter<ChatAdapter.ChatVH>() {

        fun updateList(newList: List<ChatModel>) {
            list = newList
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChatVH {
            val v = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_chat, parent, false)
            return ChatVH(v)
        }

        override fun onBindViewHolder(holder: ChatVH, position: Int) {
            holder.bind(list[position])
        }

        override fun getItemCount() = list.size

        inner class ChatVH(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvNama: TextView = itemView.findViewById(R.id.tvNamaChat)
            private val tvLabel: TextView = itemView.findViewById(R.id.tvLabelPusat)
            private val tvPesan: TextView = itemView.findViewById(R.id.tvPesanTerakhir)
            private val tvWaktu: TextView = itemView.findViewById(R.id.tvWaktuChat)
            private val tvBadge: TextView = itemView.findViewById(R.id.tvBadgeChat)
            private val ivAvatar: ImageView = itemView.findViewById(R.id.ivAvatarChat)

            fun bind(data: ChatModel) {
                tvNama.text = data.nama
                tvLabel.text = data.label
                tvPesan.text = data.pesan
                tvWaktu.text = data.waktu

                if (data.badge.isEmpty()) {
                    tvBadge.visibility = View.GONE
                    tvPesan.setTypeface(null, Typeface.NORMAL)
                    tvPesan.setTextColor(Color.parseColor("#64748B"))
                } else {
                    tvBadge.visibility = View.VISIBLE
                    tvBadge.text = data.badge
                    tvPesan.setTypeface(null, Typeface.BOLD)
                    tvPesan.setTextColor(Color.parseColor("#0F172A"))
                }

                itemView.setOnClickListener {
                    bukaRuangChat(data.nama, data.label)
                }
            }
        }
    }
}
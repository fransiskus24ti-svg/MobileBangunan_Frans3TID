package com.example.FrnsMobile_Bangunan.projek

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.FrnsMobile_Bangunan.R
import com.google.android.material.card.MaterialCardView

class RuangChatFragment : Fragment() {

    private lateinit var containerBubble: LinearLayout
    private lateinit var scrollChat: ScrollView

    // Launcher Kamera (mengembalikan Bitmap langsung)
    private val takePictureLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
            if (bitmap != null) {
                tambahBubbleGambar(bitmap = bitmap, uri = null, keterangan = "Foto dari Kamera")
                balasOtomatisFoto()
            }
        }

    // Launcher Izin Kamera
    private val requestCameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                takePictureLauncher.launch(null)
            } else {
                Toast.makeText(requireContext(), "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
            }
        }

    // Launcher Galeri (Photo Picker modern, tanpa perlu izin READ_EXTERNAL_STORAGE)
    private val pickMediaLauncher =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
            if (uri != null) {
                tambahBubbleGambar(bitmap = null, uri = uri, keterangan = "Foto dari Galeri")
                balasOtomatisFoto()
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? = inflater.inflate(R.layout.fragment_ruang_chat, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        containerBubble = view.findViewById(R.id.containerBubbleChat)
        scrollChat      = view.findViewById(R.id.scrollChat)
        val etPesan     = view.findViewById<EditText>(R.id.etPesanBaru)

        val infoPesanan = arguments?.getString("INFO_PESANAN") ?: "Pesanan Material WestBuild"

        view.findViewById<View>(R.id.btnBackRuangChat).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Tombol Lampirkan Foto -> Dialog pilihan Kamera atau Galeri
        view.findViewById<View>(R.id.btnLampirkanFoto).setOnClickListener {
            tampilkanPilihanSumberFoto()
        }

        // Sambutan otomatis dari Admin Toko
        tambahBubble(
            pengirimAdmin = true,
            teks = "Halo Mandor! Terima kasih telah memesan $infoPesanan di TB WestBuild (Pusat). Ada yang bisa kami bantu terkait pengiriman ke lokasi proyek?"
        )

        view.findViewById<View>(R.id.btnKirimPesanSekarang).setOnClickListener {
            val isi = etPesan.text.toString().trim()
            if (isi.isNotEmpty()) {
                tambahBubble(pengirimAdmin = false, teks = isi)
                etPesan.setText("")

                tambahBubble(
                    pengirimAdmin = true,
                    teks = "Baik, pesan sudah kami terima dan diteruskan ke tim armada pengiriman gudang. Estimasi tiba hari ini."
                )
            }
        }
    }

    private fun tampilkanPilihanSumberFoto() {
        val opsi = arrayOf("Ambil Foto (Kamera)", "Pilih dari Galeri")
        AlertDialog.Builder(requireContext())
            .setTitle("Kirim Foto Material / Proyek")
            .setItems(opsi) { _, which ->
                when (which) {
                    0 -> cekIzinDanBukaKamera()
                    1 -> pickMediaLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            }
            .show()
    }

    private fun cekIzinDanBukaKamera() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            takePictureLauncher.launch(null)
        } else {
            requestCameraPermission.launch(Manifest.permission.CAMERA)
        }
    }

    private fun balasOtomatisFoto() {
        tambahBubble(
            pengirimAdmin = true,
            teks = "Foto lampiran sudah kami terima! Tim teknis gudang akan segera mengecek kecocokan spesifikasi materialnya."
        )
    }

    private fun tambahBubble(pengirimAdmin: Boolean, teks: String) {
        val wrapper = LinearLayout(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
            gravity = if (pengirimAdmin) Gravity.START else Gravity.END
        }

        val card = MaterialCardView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            radius = 32f
            cardElevation = 2f
            setCardBackgroundColor(if (pengirimAdmin) Color.WHITE else Color.parseColor("#0038A8"))
            strokeColor = Color.parseColor("#E2E8F0")
            strokeWidth = if (pengirimAdmin) 2 else 0
        }

        val tvPesan = TextView(requireContext()).apply {
            text = teks
            textSize = 13f
            maxWidth = 720
            setTextColor(if (pengirimAdmin) Color.parseColor("#0F172A") else Color.WHITE)
            setPadding(36, 26, 36, 26)
        }

        card.addView(tvPesan)
        wrapper.addView(card)
        containerBubble.addView(wrapper)

        scrollChat.post { scrollChat.fullScroll(View.FOCUS_DOWN) }
    }

    private fun tambahBubbleGambar(bitmap: Bitmap?, uri: Uri?, keterangan: String) {
        val wrapper = LinearLayout(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 20 }
            gravity = Gravity.END
        }

        val card = MaterialCardView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            radius = 32f
            cardElevation = 2f
            setCardBackgroundColor(Color.parseColor("#0038A8"))
            strokeWidth = 0
        }

        val innerLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(16, 16, 16, 16)
        }

        val ivFoto = ImageView(requireContext()).apply {
            layoutParams = LinearLayout.LayoutParams(520, 380)
            scaleType = ImageView.ScaleType.CENTER_CROP
            if (bitmap != null) {
                setImageBitmap(bitmap)
            } else if (uri != null) {
                setImageURI(uri)
            }
        }

        val tvKet = TextView(requireContext()).apply {
            text = keterangan
            textSize = 11f
            setTextColor(Color.parseColor("#DBEAFE"))
            setPadding(8, 12, 8, 4)
        }

        innerLayout.addView(ivFoto)
        innerLayout.addView(tvKet)
        card.addView(innerLayout)
        wrapper.addView(card)
        containerBubble.addView(wrapper)

        scrollChat.post { scrollChat.fullScroll(View.FOCUS_DOWN) }
    }
}
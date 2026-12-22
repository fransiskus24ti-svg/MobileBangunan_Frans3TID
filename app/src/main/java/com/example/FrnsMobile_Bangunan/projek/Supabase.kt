package com.example.FrnsMobile_Bangunan.projek

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.FrnsMobile_Bangunan.R
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.Executors

object Supabase {
    private const val base = "https://odggotehzwlhumidofoo.supabase.co"
    private const val key = "sb_publishable_Plkb5Oq_UnctlEpHd0X6Ow_YBCsSWzk"
    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var token: String? = null
    private class ApiError(message: String) : Exception(message)

    fun <T> run(task: () -> T, done: (Result<T>) -> Unit) {
        worker.execute {
            val result = runCatching(task)
            main.post { done(result) }
        }
    }

    private val authWorker = Executors.newFixedThreadPool(2)

    fun <T> authenticate(task: () -> T, done: (Result<T>) -> Unit) {
        var pending = true
        val future = authWorker.submit {
            val result = runCatching(task)
            main.post {
                if (pending) {
                    pending = false
                    done(result)
                }
            }
        }
        main.postDelayed({
            if (pending) {
                pending = false
                future.cancel(true)
                done(Result.failure(ApiError("Belum ada jawaban dari Supabase. Periksa internet dan cek email sebelum mencoba lagi.")))
            }
        }, 20000L)
    }

    fun error(e: Throwable) = when (e) {
        is ApiError -> e.message.orEmpty()
        is java.net.UnknownHostException -> "Alamat Supabase tidak ditemukan. Periksa internet atau DNS perangkat."
        is java.net.SocketTimeoutException -> "Koneksi habis waktu. Periksa internet dan coba lagi."
        else -> "Gagal terhubung ke Supabase. Periksa koneksi."
    }

    fun catalog(context: android.content.Context): Map<String, List<ProdukModel>> {
        val rows = JSONArray(request("/rest/v1/produk?select=kode_produk,nama,harga,harga_coret,gambar,rating,terjual,kategori(nama)&order=kode_produk"))
        val format = NumberFormat.getNumberInstance(locale)
        val groups = linkedMapOf<String, MutableList<ProdukModel>>()
        for (i in 0 until rows.length()) {
            val row = rows.getJSONObject(i)
            val category = row.optJSONObject("kategori")?.optString("nama") ?: "Lainnya"
            val price = row.getLong("harga")
            val old = row.optLong("harga_coret")
            val image = context.resources.getIdentifier(row.optString("gambar"), "drawable", context.packageName)
            groups.getOrPut(category) { mutableListOf() }.add(ProdukModel(
                nama = row.getString("nama"),
                harga = "Rp " + format.format(price),
                hargaCoret = if (old > price) "Rp " + format.format(old) else "",
                gambarResId = image.takeIf { it != 0 } ?: android.R.drawable.ic_menu_gallery,
                rating = row.optString("rating", "-"),
                terjual = row.optString("terjual", "0"),
                isFlashSale = old > price,
                kodeProduk = row.optString("kode_produk", "")
            ))
        }
        return groups
    }


    private fun request(path: String, body: JSONObject? = null): String {
        val session = if (path.startsWith("/rest/") && !path.startsWith("/rest/v1/produk?"))
            token ?: throw ApiError("Silakan login dahulu.") else null
        val c = URL(base + path).openConnection() as HttpURLConnection
        try {
            c.connectTimeout = 12000
            c.readTimeout = 15000
            c.instanceFollowRedirects = false
            c.setRequestProperty("apikey", key)
            session?.let { c.setRequestProperty("Authorization", "Bearer $it") }
            if (body != null) {
                c.requestMethod = "POST"
                c.doOutput = true
                c.setRequestProperty("Content-Type", "application/json")
                c.outputStream.use { it.write(body.toString().toByteArray()) }
            }
            val code = c.responseCode
            if (code !in 200..299) throw ApiError(when {
                code == 429 -> "Terlalu banyak permintaan. Coba lagi nanti."
                path.contains("signup") -> "Pendaftaran gagal. Periksa email dan kata sandi."
                path.contains("token") -> "Periksa email, kata sandi, dan konfirmasi email."
                code == 401 -> "Sesi berakhir. Silakan login ulang."
                code == 404 -> "Tabel transaksi belum tersedia di Supabase."
                else -> "Permintaan gagal (HTTP $code)."
            })
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally { c.disconnect() }
    }

    fun signup(email: String, password: String, nama: String, hp: String) {
        request("/auth/v1/signup", JSONObject().put("email",email).put("password",password)
            .put("data",JSONObject().put("nama",nama).put("no_hp",hp)))
    }

    fun login(email: String, password: String): String = JSONObject(request(
        "/auth/v1/token?grant_type=password", JSONObject().put("email",email).put("password",password)
    )).getString("access_token")

    fun startSession(value: String) {
        token = value
        CartManager.daftarKeranjang.clear()
    }

    private val locale = Locale("id","ID")

    fun history(): List<TransaksiFragment.TransModel> {
        val rows = JSONArray(request("/rest/v1/transaksi?select=id,status,total,rincian&order=created_at.desc"))
        return List(rows.length()) { i ->
            val row = rows.getJSONObject(i)
            val json = row.getJSONObject("rincian")
            val args = Bundle()
            for (k in json.keys()) when(val v = json.get(k)) {
                is String -> args.putString(k,v)
                is Int -> args.putInt(k,v)
                is Boolean -> args.putBoolean(k,v)
            }
            args.putString("ID_TRANSAKSI",row.getString("id"))
            TransaksiFragment.TransModel(
                row.getString("id"), json.getString("TANGGAL"), row.getString("status"),
                json.getString("judul"), "Material Bangunan", "x ${json.getInt("qty")} Item",
                "Rp " + NumberFormat.getNumberInstance(locale).format(row.getLong("total")),
                true, "#E3F2FD", "#0D47A1", json.getInt("GAMBAR_PRODUK"), args
            )
        }
    }

    fun checkout(source: Fragment, button: View, detail: DetailTransaksiFragment, items: List<CartItemModel>, cart: Boolean) {
        val args = detail.requireArguments()
        val id = "TRX-" + UUID.randomUUID()
        args.putString("ID_TRANSAKSI",id)
        args.putString("TANGGAL",SimpleDateFormat("d MMM yyyy",locale).format(Date()))
        args.putBoolean("BIAYA_CHECKOUT",true)
        val json = JSONObject()
        for (k in args.keySet()) json.put(k,args.get(k))
        json.put("judul",items.first().produk.nama + if(items.size>1) " (+${items.size-1} lainnya)" else "")
        json.put("qty",items.sumOf { it.jumlah })
        val body = JSONObject().put("id",id).put("rincian",json)
            .put("total",CartManager.hitungTotalHarga(items) + 77000)
        val session = token
        val original = source.view
        button.isEnabled = false
        run({ request("/rest/v1/transaksi",body) }) { result ->
            button.isEnabled = true
            if (session != token) return@run
            if (result.isSuccess && cart) {
                items.forEach { bought ->
                    CartManager.daftarKeranjang.find { it.produk == bought.produk }?.let {
                        it.jumlah -= bought.jumlah
                        if (it.jumlah <= 0) CartManager.daftarKeranjang.remove(it)
                    }
                }
            }
            if (source.view !== original || !source.isAdded || source.parentFragmentManager.isStateSaved) return@run
            result.onSuccess {
                source.parentFragmentManager.beginTransaction().replace(R.id.fragment_container,detail)
                    .addToBackStack(null).commit()
            }.onFailure { Toast.makeText(button.context,error(it),Toast.LENGTH_LONG).show() }
        }
    }
}

package com.example.datawarga

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.datawarga.data.Warga
import com.example.datawarga.data.WargaDatabase
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: WargaDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        db = WargaDatabase.getDatabase(this)

        val etNama = findViewById<EditText>(R.id.etNama)
        val etNIK = findViewById<EditText>(R.id.etNIK)
        val etKab = findViewById<EditText>(R.id.etKabupaten)
        val etKec = findViewById<EditText>(R.id.etKecamatan)
        val etDesa = findViewById<EditText>(R.id.etDesa)
        val etRT = findViewById<EditText>(R.id.etRT)
        val etRW = findViewById<EditText>(R.id.etRW)
        val rgGender = findViewById<RadioGroup>(R.id.rgGender)
        val spStatus = findViewById<Spinner>(R.id.spStatus)
        val btnSimpan = findViewById<Button>(R.id.btnSimpan)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val tvOutput = findViewById<TextView>(R.id.tvOutput)

        // Spinner isi status
        val statusList = listOf("Belum Menikah", "Menikah", "Cerai")
        spStatus.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, statusList)

        // Validasi nama & nik
        etNama.setOnKeyListener { _, _, _ ->
            val regex = Regex("^[a-zA-Z\\s]*$")
            if (!regex.matches(etNama.text)) etNama.error = "Nama hanya boleh huruf!"
            false
        }

        etNIK.setOnKeyListener { _, _, _ ->
            val regex = Regex("^[0-9]*$")
            if (!regex.matches(etNIK.text)) etNIK.error = "NIK hanya boleh angka!"
            false
        }

        // Tampilkan data awal
        showData(tvOutput)

        btnSimpan.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val nik = etNIK.text.toString().trim()
            val kab = etKab.text.toString().trim()
            val kec = etKec.text.toString().trim()
            val desa = etDesa.text.toString().trim()
            val rt = etRT.text.toString().trim()
            val rw = etRW.text.toString().trim()
            val gender = if (rgGender.checkedRadioButtonId == R.id.rbLaki) "Laki-Laki" else "Perempuan"
            val status = spStatus.selectedItem.toString()

            if (nama.isEmpty() || nik.isEmpty() || kab.isEmpty() || kec.isEmpty() || desa.isEmpty() || rt.isEmpty() || rw.isEmpty()) {
                Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                db.wargaDao().insert(
                    Warga(nama = nama, nik = nik, kabupaten = kab, kecamatan = kec, desa = desa, rt = rt, rw = rw, gender = gender, status = status)
                )
                showData(tvOutput)
            }
        }

        btnReset.setOnClickListener {
            lifecycleScope.launch {
                db.wargaDao().deleteAll()
                showData(tvOutput)
            }
        }
    }

    private fun showData(tv: TextView) {
        lifecycleScope.launch {
            val data = db.wargaDao().getAll()
            if (data.isEmpty()) {
                tv.text = "Belum ada data tersimpan."
            } else {
                val sb = StringBuilder()
                data.forEachIndexed { index, w ->
                    sb.append("${index + 1}. ${w.nama} (${w.gender}) - ${w.status}\n")
                    sb.append("NIK: ${w.nik}\n")
                    sb.append("Alamat: RT ${w.rt}/RW ${w.rw}, ${w.desa}, ${w.kecamatan}, ${w.kabupaten}\n\n")
                }
                tv.text = sb.toString()
            }
        }
    }
}

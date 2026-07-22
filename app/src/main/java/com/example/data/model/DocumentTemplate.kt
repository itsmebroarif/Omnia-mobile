package com.example.data.model

enum class TemplateCategory {
    INVITATION,        // Surat Undangan
    FINANCIAL_REPORT,  // Laporan Keuangan
    POPULATION         // Surat Kependudukan / RT / RW
}

data class TemplateField(
    val id: String,
    val label: String,
    val defaultValue: String = "",
    val isMultiline: Boolean = false
)

data class DocumentTemplate(
    val id: String,
    val title: String,
    val description: String,
    val category: TemplateCategory,
    val fields: List<TemplateField>,
    val generateContent: (Map<String, String>) -> String
)

object DocumentTemplateRegistry {
    val templates = listOf(
        // --- 1. SURAT PENGANTAR KEPENDUDUKAN (RT/RW) ---
        DocumentTemplate(
            id = "pop_pengantar_umum",
            title = "Surat Pengantar Kependudukan",
            description = "Syarat pembuatan e-KTP, KK, Akta Kelahiran, atau Akta Kematian di Kelurahan.",
            category = TemplateCategory.POPULATION,
            fields = listOf(
                TemplateField("rt_rw", "RT / RW", "RT 03 / RW 05"),
                TemplateField("village", "Kelurahan / Desa", "Sukasari"),
                TemplateField("district", "Kecamatan", "Coblong"),
                TemplateField("letter_no", "Nomor Surat Pengantar", "045/RT03-RW05/VII/2026"),
                TemplateField("name", "Nama Lengkap Warga", "Ahmad Rivai"),
                TemplateField("nik", "NIK / No. KTP", "3273012345670001"),
                TemplateField("ttl", "Tempat, Tanggal Lahir", "Bandung, 12 Mei 1995"),
                TemplateField("address", "Alamat Domisili", "Jl. Mawar No. 15, Sukasari"),
                TemplateField("purpose", "Keperluan Pengurusan", "Pembuatan e-KTP dan Pembaharuan Kartu Keluarga (KK)"),
                TemplateField("head_rt", "Nama Ketua RT", "Bpk. Bambang"),
                TemplateField("head_rw", "Nama Ketua RW", "Bpk. Hendra")
            ),
            generateContent = { p ->
                """
                RUKUN TETANGGA ${p["rt_rw"] ?: "-"}
                KELURAHAN ${p["village"]?.uppercase() ?: "-"}, KECAMATAN ${p["district"]?.uppercase() ?: "-"}
                ====================================================
                SURAT PENGANTAR KEPENDUDUKAN
                Nomor: ${p["letter_no"] ?: "-"}

                Yang bertanda tangan di bawah ini Ketua RT/RW menerangkan bahwa:
                Nama Lengkap   : ${p["name"] ?: "-"}
                NIK            : ${p["nik"] ?: "-"}
                Tempat/Tgl Lhr : ${p["ttl"] ?: "-"}
                Alamat         : ${p["address"] ?: "-"}

                Adalah benar warga kami yang bertempat tinggal di alamat tersebut di atas. Surat pengantar ini dibuat untuk keperluan:
                >>> ${p["purpose"] ?: "-"} <<<

                Demikian surat pengantar ini dibuat agar dapat dipergunakan sebagaimana mestinya.

                Mengetahui,
                Ketua RW ${p["rt_rw"]?.split("/")?.getOrNull(1) ?: ""}          Ketua RT ${p["rt_rw"]?.split("/")?.getOrNull(0) ?: ""}


                (${p["head_rw"] ?: "-"})          (${p["head_rt"] ?: "-"})
                """.trimIndent()
            }
        ),

        // --- 2. SURAT KETERANGAN DOMISILI ---
        DocumentTemplate(
            id = "pop_domisili",
            title = "Surat Keterangan Domisili",
            description = "Bukti tempat tinggal/alamat menetap untuk pendaftaran sekolah, kerja, atau bank.",
            category = TemplateCategory.POPULATION,
            fields = listOf(
                TemplateField("rt_rw", "RT / RW", "RT 01 / RW 02"),
                TemplateField("village", "Kelurahan / Desa", "Cipadung"),
                TemplateField("district", "Kecamatan", "Cibiru"),
                TemplateField("name", "Nama Pemohon", "Siti Nurhaliza"),
                TemplateField("nik", "NIK", "3273025678900002"),
                TemplateField("occupation", "Pekerjaan", "Karyawan Swasta"),
                TemplateField("address", "Alamat Sesuai KTP", "Jl. Anggrek No. 8"),
                TemplateField("purpose", "Tujuan Surat Domisili", "Persyaratan Pendaftaran Kerja & Pembukaan Rekening Bank"),
                TemplateField("head_rt", "Nama Ketua RT", "Bpk. Supriadi")
            ),
            generateContent = { p ->
                """
                SURAT KETERANGAN DOMISILI TEMPAT TINGGAL
                ====================================================
                Pemerintah Desa/Kelurahan: ${p["village"] ?: "-"}
                Kecamatan: ${p["district"] ?: "-"} | ${p["rt_rw"] ?: "-"}

                Yang bertanda tangan di bawah ini Pengurus RT menerangkan dengan sebenarnya bahwa:
                Nama Lengkap   : ${p["name"] ?: "-"}
                NIK            : ${p["nik"] ?: "-"}
                Pekerjaan      : ${p["occupation"] ?: "-"}
                Alamat KTP     : ${p["address"] ?: "-"}

                Bahwa orang tersebut di atas saat ini benar-benar berdomisili dan bertempat tinggal di wilayah lingkungan warga kami.

                Surat Keterangan Domisili ini diberikan untuk keperluan:
                ${p["purpose"] ?: "-"}

                Demikian Surat Keterangan Domisili ini dibuat untuk dapat dipergunakan sebagaimana mestinya.


                Pengurus RT,

                
                (${p["head_rt"] ?: "-"})
                """.trimIndent()
            }
        ),

        // --- 3. SURAT KETERANGAN USAHA (SKU) ---
        DocumentTemplate(
            id = "pop_sku",
            title = "Surat Keterangan Usaha (SKU)",
            description = "Syarat pengajuan pinjaman bank (KUR), izin edar, atau bantuan usaha pemerintah.",
            category = TemplateCategory.POPULATION,
            fields = listOf(
                TemplateField("rt_rw", "RT / RW", "RT 02 / RW 04"),
                TemplateField("village", "Kelurahan / Desa", "Mekar Jaya"),
                TemplateField("name", "Nama Pemilik Usaha", "Budi Santoso"),
                TemplateField("nik", "NIK", "3273031122330003"),
                TemplateField("business_name", "Nama Usaha / Toko", "Toko Sembako Berkah Jaya"),
                TemplateField("business_type", "Bidang / Jenis Usaha", "Perdagangan Sembako & Kelontong"),
                TemplateField("business_address", "Lokasi / Alamat Usaha", "Jl. Raya Timur No. 42"),
                TemplateField("purpose", "Keperluan SKU", "Pengajuan Pinjaman Modal Usaha (KUR)"),
                TemplateField("head_rt", "Ketua RT", "Bpk. Anwar")
            ),
            generateContent = { p ->
                """
                SURAT KETERANGAN USAHA (SKU)
                ====================================================
                RUKUN TETANGGA ${p["rt_rw"] ?: "-"} KELURAHAN ${p["village"]?.uppercase() ?: "-"}

                Pengurus RT menerangkan dengan sebenarnya bahwa:
                Nama Pemilik   : ${p["name"] ?: "-"}
                NIK            : ${p["nik"] ?: "-"}

                Memang benar yang bersangkutan memiliki dan menjalankan unit usaha sebagai berikut:
                • Nama Usaha   : ${p["business_name"] ?: "-"}
                • Jenis Usaha  : ${p["business_type"] ?: "-"}
                • Alamat Usaha : ${p["business_address"] ?: "-"}

                Usaha tersebut masih aktif berjalan dan tidak dalam sengketa. Surat Keterangan Usaha ini dibuat untuk keperluan:
                ${p["purpose"] ?: "-"}

                Demikian surat keterangan usaha ini dibuat untuk digunakan sesuai peruntukannya.


                Ketua RT,

                
                (${p["head_rt"] ?: "-"})
                """.trimIndent()
            }
        ),

        // --- 4. SURAT PENGANTAR SKCK ---
        DocumentTemplate(
            id = "pop_skck",
            title = "Surat Pengantar SKCK",
            description = "Surat rujukan RT/RW untuk penerbitan SKCK di Polsek atau Polres setempat.",
            category = TemplateCategory.POPULATION,
            fields = listOf(
                TemplateField("rt_rw", "RT / RW", "RT 04 / RW 01"),
                TemplateField("village", "Kelurahan / Desa", "Sukamaju"),
                TemplateField("name", "Nama Pemohon", "Rian Hidayat"),
                TemplateField("nik", "NIK", "3273049988770004"),
                TemplateField("ttl", "Tempat/Tgl Lahir", "Jakarta, 20 Agustus 1998"),
                TemplateField("address", "Alamat Tinggal", "Jl. Kenanga No. 5"),
                TemplateField("purpose", "Tujuan SKCK", "Persyaratan Melamar Pekerjaan di BUMN / Swasta"),
                TemplateField("head_rt", "Ketua RT", "Bpk. Sugeng")
            ),
            generateContent = { p ->
                """
                SURAT REKOMENDASI / PENGANTAR SKCK
                ====================================================
                RT/RW: ${p["rt_rw"] ?: "-"} | Kelurahan: ${p["village"] ?: "-"}

                Ketua RT menerangkan bahwa warga di bawah ini:
                Nama Lengkap   : ${p["name"] ?: "-"}
                NIK            : ${p["nik"] ?: "-"}
                Tempat/Tgl Lhr : ${p["ttl"] ?: "-"}
                Alamat         : ${p["address"] ?: "-"}

                Selama bertempat tinggal di wilayah kami, bersangkutan dikenal BERKELAKUAN BAIK, sopan, serta belum pernah terlibat tindak kriminalitas/kejahatan apapun.

                Surat pengantar ini diterbitkan sebagai rujukan pengurusan SKCK di Polsek / Polres setempat untuk keperluan:
                ${p["purpose"] ?: "-"}

                Demikian surat pengantar ini dibuat dengan sebenarnya.


                Pengurus RT,

                
                (${p["head_rt"] ?: "-"})
                """.trimIndent()
            }
        ),

        // --- 5. SURAT KETERANGAN TIDAK MAMPU (SKTM) ---
        DocumentTemplate(
            id = "pop_sktm",
            title = "Surat Keterangan Tidak Mampu (SKTM)",
            description = "Persyaratan keringanan biaya sekolah, beasiswa, BPJS Kesehatan, atau bantuan sosial.",
            category = TemplateCategory.POPULATION,
            fields = listOf(
                TemplateField("rt_rw", "RT / RW", "RT 02 / RW 03"),
                TemplateField("village", "Kelurahan / Desa", "Bojongsoang"),
                TemplateField("head_of_family", "Nama Kepala Keluarga / Orang Tua", "Bpk. Slamet"),
                TemplateField("student_name", "Nama Anak / Pemohon", "Dewi Lestari"),
                TemplateField("nik", "NIK Pemohon", "3273054433220005"),
                TemplateField("address", "Alamat", "Jl. Babakan No. 19"),
                TemplateField("purpose", "Keperluan SKTM", "Pengajuan Keringanan Biaya Kuliah & Beasiswa Pendidikan"),
                TemplateField("head_rt", "Ketua RT", "Bpk. Mulyadi")
            ),
            generateContent = { p ->
                """
                SURAT KETERANGAN TIDAK MAMPU (SKTM)
                ====================================================
                Rukun Tetangga ${p["rt_rw"] ?: "-"} | Desa/Kelurahan: ${p["village"] ?: "-"}

                Yang bertanda tangan di bawah ini Pengurus RT menerangkan bahwa:
                Nama Orang Tua/KK : ${p["head_of_family"] ?: "-"}
                Nama Anak/Pemohon : ${p["student_name"] ?: "-"}
                NIK               : ${p["nik"] ?: "-"}
                Alamat            : ${p["address"] ?: "-"}

                Berdasarkan pengamatan kami, keluarga tersebut di atas termasuk kategori KELUARGA KURANG MAMPU secara ekonomi di lingkungan kami.

                Surat Keterangan ini dibuat khusus untuk keperluan:
                ${p["purpose"] ?: "-"}

                Demikian surat keterangan ini kami buat agar dipergunakan sebagaimana mestinya.


                Ketua RT,

                
                (${p["head_rt"] ?: "-"})
                """.trimIndent()
            }
        ),

        // --- 6. SURAT PENGANTAR NIKAH (N1-N4) ---
        DocumentTemplate(
            id = "pop_nikah",
            title = "Surat Pengantar Nikah (N1-N4)",
            description = "Surat pengantar resmi RT/RW untuk mendaftarkan pernikahan ke KUA atau Catatan Sipil.",
            category = TemplateCategory.POPULATION,
            fields = listOf(
                TemplateField("rt_rw", "RT / RW", "RT 05 / RW 06"),
                TemplateField("village", "Kelurahan / Desa", "Padalarang"),
                TemplateField("groom_bride", "Nama Mempelai Pemohon", "Aditya Pratama"),
                TemplateField("nik", "NIK", "3273068877660006"),
                TemplateField("status", "Status Pernikahan", "Jejaka / Perawan"),
                TemplateField("partner_name", "Nama Calon Pasangan", "Nadia Salsabila"),
                TemplateField("wedding_date", "Rencana Tanggal Pernikahan", "12 September 2026"),
                TemplateField("kua_office", "Tujuan KUA / Catatan Sipil", "KUA Kecamatan Padalarang"),
                TemplateField("head_rt", "Ketua RT", "Bpk. Dede")
            ),
            generateContent = { p ->
                """
                SURAT PENGANTAR PERNIKAHAN (N1-N4)
                ====================================================
                RT/RW: ${p["rt_rw"] ?: "-"} Kelurahan: ${p["village"] ?: "-"}

                Pengurus RT memberikan rekomendasi pernikahan bagi warga di bawah ini:
                Nama Pemohon   : ${p["groom_bride"] ?: "-"}
                NIK            : ${p["nik"] ?: "-"}
                Status Perkawinan: ${p["status"] ?: "-"}

                Akan melangsungkan pernikahan dengan:
                Calon Pasangan : ${p["partner_name"] ?: "-"}
                Rencana Tgl    : ${p["wedding_date"] ?: "-"}
                Tujuan KUA/CS  : ${p["kua_office"] ?: "-"}

                Bahwa sepanjang pengetahuan kami, bersangkutan tidak memiliki halangan atau hambatan administratif untuk menikah.

                Demikian pengantar ini dibuat untuk pendaftaran nikah selanjutnya.


                Ketua RT,

                
                (${p["head_rt"] ?: "-"})
                """.trimIndent()
            }
        ),

        // --- 7. SURAT IZIN TETANGGA / HAJATAN ---
        DocumentTemplate(
            id = "pop_izin_tetangga",
            title = "Surat Izin Tetangga & Hajatan",
            description = "Persetujuan tetangga sekitar untuk perayaan, keramaian, atau renovasi rumah.",
            category = TemplateCategory.POPULATION,
            fields = listOf(
                TemplateField("rt_rw", "RT / RW", "RT 03 / RW 02"),
                TemplateField("host", "Nama Penyelenggara / Pemilik", "Bpk. Rahmat Supriyanto"),
                TemplateField("event_type", "Jenis Acara / Kegiatan", "Resepsi Pernikahan & Pemasangan Tenda"),
                TemplateField("event_date", "Hari / Tanggal Acara", "Sabtu & Minggu, 15 - 16 Agustus 2026"),
                TemplateField("location", "Lokasi Acara / Renovasi", "Jl. Terusan No. 88 (RT 03)"),
                TemplateField("head_rt", "Ketua RT", "Bpk. Karyo")
            ),
            generateContent = { p ->
                """
                SURAT IZIN TETANGGA / HAJATAN KERAMAIAN
                ====================================================
                Lingkungan Warga ${p["rt_rw"] ?: "-"}

                Yang bertanda tangan di bawah ini warga & tetangga sekitar memberikan izin dan persetujuan kepada:
                Nama           : ${p["host"] ?: "-"}
                Jenis Kegiatan : ${p["event_type"] ?: "-"}
                Waktu Pelaksanaan: ${p["event_date"] ?: "-"}
                Lokasi         : ${p["location"] ?: "-"}

                Pernyataan Warga Tetangga:
                Kami tetangga terdekat memaklumi dan menyetujui pelaksanaan kegiatan/hajatan tersebut dengan catatan tetap menjaga ketertiban, kebersihan, serta akses jalan warga.

                Daftar Persetujuan Tetangga Sekitar:
                1. Bpk. Agus (Samping Kiri)   : [ Setuju ]
                2. Bpk. Yudi (Samping Kanan)  : [ Setuju ]
                3. Bpk. Tommy (Depan Rumah)   : [ Setuju ]

                Mengetahui Pengurus RT,


                (${p["head_rt"] ?: "-"})
                """.trimIndent()
            }
        ),

        // --- 8. SURAT UNDANGAN RAPAT RESMI ---
        DocumentTemplate(
            id = "inv_meeting",
            title = "Surat Undangan Rapat Resmi",
            description = "Template resmi undangan rapat organisasi, perusahaan, atau komunitas.",
            category = TemplateCategory.INVITATION,
            fields = listOf(
                TemplateField("organization", "Nama Perusahaan / Organisasi", "PT. Teknologi Nusantara"),
                TemplateField("letter_no", "Nomor Surat", "001/UND/TN/2026"),
                TemplateField("date", "Tanggal Surat", "22 Juli 2026"),
                TemplateField("recipient", "Kepada Yth.", "Bapak/Ibu Anggota Tim"),
                TemplateField("subject", "Perihal", "Undangan Rapat Evaluasi & Perencanaan"),
                TemplateField("event_date", "Hari/Tanggal Rapat", "Kamis, 25 Juli 2026"),
                TemplateField("event_time", "Waktu Rapat", "09.00 - 11.30 WIB"),
                TemplateField("venue", "Tempat / Link Meeting", "Ruang Rapat Utama / Google Meet"),
                TemplateField("agenda", "Agenda / Pembahasan", "1. Evaluasi Kinerja\n2. Perencanaan Proyek Q3\n3. Tanya Jawab", isMultiline = true),
                TemplateField("sender", "Penanggung Jawab / Pengirim", "Ahmad Rivai (Ketua Tim)")
            ),
            generateContent = { params ->
                """
                ${params["organization"]?.uppercase() ?: ""}
                ====================================================
                Nomor   : ${params["letter_no"] ?: "-"}
                Tanggal : ${params["date"] ?: "-"}
                Perihal : ${params["subject"] ?: "-"}

                Kepada Yth.
                ${params["recipient"] ?: "-"}
                Di Tempat

                Dengan hormat,
                Sehubungan dengan pelaksanaan agenda kegiatan organisasi, kami mengundang Bapak/Ibu untuk dapat hadir pada rapat yang akan dilaksanakan pada:

                Hari / Tanggal : ${params["event_date"] ?: "-"}
                Waktu          : ${params["event_time"] ?: "-"}
                Tempat         : ${params["venue"] ?: "-"}
                Agenda         :
                ${params["agenda"] ?: "-"}

                Mengingat pentingnya rapat ini, kehadiran Bapak/Ibu tepat pada waktunya sangat kami harapkan.

                Demikian surat undangan ini kami sampaikan. Atas perhatian dan kerjasamanya, kami ucapkan terima kasih.


                Hormat kami,

                ${params["sender"] ?: "-"}
                """.trimIndent()
            }
        ),

        // --- 9. SURAT UNDANGAN ACARA & SYUKURAN ---
        DocumentTemplate(
            id = "inv_event",
            title = "Surat Undangan Acara Syukuran",
            description = "Undangan perayaan, syukuran, atau pembukaan acara resmi.",
            category = TemplateCategory.INVITATION,
            fields = listOf(
                TemplateField("host", "Penyelenggara / Sahibul Hajat", "Keluarga Besar Bpk. Ahmad"),
                TemplateField("event_name", "Nama Acara / Perayaan", "Acara Syukuran & Doa Bersama"),
                TemplateField("event_date", "Hari / Tanggal", "Sabtu, 28 Juli 2026"),
                TemplateField("event_time", "Waktu Acara", "18.30 WIB (Bada Maghrib)"),
                TemplateField("venue", "Lokasi Acara", "Kediaman Bpk. Ahmad, Jl. Melati No. 12"),
                TemplateField("notes", "Catatan Tambahan", "Mohon konfirmasi kehadiran demi kelancaran acara.", isMultiline = true)
            ),
            generateContent = { params ->
                """
                SURAT UNDANGAN ACARA
                ----------------------------------------------------

                Salam Sejahtera,

                Dengan memohon rahmat dan ridho Tuhan Yang Maha Esa, kami mengharapkan kehadiran Bapak/Ibu/Saudara/i dalam acara:

                ${params["event_name"]?.uppercase() ?: ""}

                Yang insya Allah akan dilaksanakan pada:
                Hari / Tanggal : ${params["event_date"] ?: "-"}
                Pukul          : ${params["event_time"] ?: "-"}
                Tempat         : ${params["venue"] ?: "-"}

                ${params["notes"] ?: ""}

                Merupakan suatu kehormatan dan kebahagiaan bagi kami apabila Bapak/Ibu/Saudara/i berkenan hadir untuk memberikan doa dan restu.

                Terima kasih atas perhatian dan kehadirannya.


                Salam Hangat,

                ${params["host"] ?: "-"}
                """.trimIndent()
            }
        ),

        // --- 10. LAPORAN ARUS KAS BULANAN ---
        DocumentTemplate(
            id = "rep_cashflow",
            title = "Laporan Arus Kas Bulanan",
            description = "Ringkasan penerimaan, pengeluaran, dan saldo kas akhir periode.",
            category = TemplateCategory.FINANCIAL_REPORT,
            fields = listOf(
                TemplateField("company", "Nama Usaha / Perusahaan", "Omnia Digital Studio"),
                TemplateField("period", "Periode Laporan", "Juli 2026"),
                TemplateField("opening_balance", "Saldo Awal Kas", "Rp 15.000.000"),
                TemplateField("total_income", "Total Pemasukan (Inflow)", "Rp 28.500.000"),
                TemplateField("total_expense", "Total Pengeluaran (Outflow)", "Rp 12.300.000"),
                TemplateField("ending_balance", "Saldo Akhir Kas", "Rp 31.200.000"),
                TemplateField("highlights", "Catatan Analisis & Evaluasi", "Arus kas surplus. Operasional berjalan efisien tanpa pembengkakan biaya.", isMultiline = true),
                TemplateField("prepared_by", "Penyusun Laporan", "Tim Keuangan Omnia")
            ),
            generateContent = { params ->
                """
                LAPORAN ARUS KAS (CASH FLOW STATEMENT)
                ====================================================
                Entitas : ${params["company"] ?: "-"}
                Periode : ${params["period"] ?: "-"}

                1. RINGKASAN ARUS KAS
                ----------------------------------------------------
                (+) Saldo Awal Kas       : ${params["opening_balance"] ?: "-"}
                (+) Total Pemasukan      : ${params["total_income"] ?: "-"}
                (-) Total Pengeluaran    : ${params["total_expense"] ?: "-"}
                ----------------------------------------------------
                (=) SALDO AKHIR KAS      : ${params["ending_balance"] ?: "-"}

                2. CATATAN & ANALISIS EVALUASI
                ----------------------------------------------------
                ${params["highlights"] ?: "-"}

                Demikian laporan arus kas ini disusun dengan sebenarnya untuk dipergunakan sebagaimana mestinya.

                Disusun Oleh:
                ${params["prepared_by"] ?: "-"}
                Tanggal Dibuat: 22 Juli 2026
                """.trimIndent()
            }
        ),

        // --- 11. LAPORAN PERTANGGUNGJAWABAN (LPJ) KEUANGAN ---
        DocumentTemplate(
            id = "rep_lpj",
            title = "Laporan LPJ Keuangan",
            description = "Laporan pertanggungjawaban penggunaan dana proyek atau kegiatan.",
            category = TemplateCategory.FINANCIAL_REPORT,
            fields = listOf(
                TemplateField("project_name", "Nama Proyek / Kegiatan", "Kegiatan Bakti Sosial & Pelatihan"),
                TemplateField("organization", "Organisasi / Panitia", "Panitia Pelaksana Omnia Cares"),
                TemplateField("budget_received", "Total Anggaran Diterima", "Rp 20.000.000"),
                TemplateField("budget_used", "Total Dana Terpakai", "Rp 18.750.000"),
                TemplateField("remaining_balance", "Sisa Dana / Saldo Kas", "Rp 1.250.000"),
                TemplateField("summary", "Rincian Penggunaan Utama", "1. Konsumsi & Logistik: Rp 8.000.000\n2. Peralatan & Modul: Rp 6.750.000\n3. Operasional & Transport: Rp 4.000.000", isMultiline = true),
                TemplateField("prepared_by", "Ketua Panitia / Bendahara", "Ahmad Rivai (Bendahara)")
            ),
            generateContent = { params ->
                """
                LAPORAN PERTANGGUNGJAWABAN (LPJ) KEUANGAN
                ====================================================
                Kegiatan    : ${params["project_name"] ?: "-"}
                Penyelenggara: ${params["organization"] ?: "-"}

                RINGKASAN REALISASI DANA:
                • Dana Terkumpul / Diterima : ${params["budget_received"] ?: "-"}
                • Total Pengeluaran          : ${params["budget_used"] ?: "-"}
                • Sisa Saldo / Pengembalian  : ${params["remaining_balance"] ?: "-"}

                RINCIAN PENGGUNAAN DANA:
                ${params["summary"] ?: "-"}

                Pernyataan:
                Seluruh transaksi yang dicatatkan di atas dilandasi kuitansi dan bukti pembayaran sah.

                Disahkan Oleh:

                (${params["prepared_by"] ?: "-"})
                """.trimIndent()
            }
        )
    )
}

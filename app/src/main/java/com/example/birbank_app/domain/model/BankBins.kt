package com.example.birbank_app.domain.model

data class BankInfo(
    val code: String,
    val name: String,
    val country: String = "AZERBAIJAN"
)

object BankBins {
    private val table: List<Pair<BankInfo, List<String>>> = listOf(
        BankInfo("kapital", "KapitalBank") to listOf("415402", "416973", "416974", "416975", "417211", "417212", "417358", "426087", "427276", "510307", "523915", "540408"),
        BankInfo("pasha", "PASHA Bank") to listOf("412520", "418249", "444994", "464635", "486022"),
        BankInfo("abb", "International Bank of Azerbaijan") to listOf("375119", "401862", "402116", "410511", "410662", "412720", "412721", "412722", "427745", "427746", "450037", "452052", "461371", "464149"),
        BankInfo("unibank", "Unibank") to listOf("402865", "409809", "409858", "409859", "409860", "409861", "409989", "433324", "435160", "440553", "459254"),
        BankInfo("rabita", "Rabitabank") to listOf("418980", "418981", "418982", "418983", "435109", "444466"),
        BankInfo("respublika", "Bank Respublika") to listOf("405623", "424448", "424449", "424450", "424451", "446512", "446513", "462816"),
        BankInfo("xalq", "Xalq Bank") to listOf("419841", "419842", "419843", "419844", "419845", "419846"),
        BankInfo("afb", "AFB Bank") to listOf("410660", "488940"),
        BankInfo("access", "Accessbank") to listOf("426863", "426864", "426865", "428652", "428653", "430296", "537462"),
        BankInfo("yapikredi", "Yapı Kredi Bank Azerbaijan") to listOf("429840", "429842"),
        BankInfo("mugan", "Muganbank") to listOf("407142", "417424", "417425", "417426", "417427", "428613", "534191"),
        BankInfo("express", "Expressbank") to listOf("420459", "457838"),
        BankInfo("bankofbaku", "Bank of Baku") to listOf("409862", "420382", "420383", "420384", "420385"),
        BankInfo("vtb", "Bank VTB Azerbaijan") to listOf("407606", "417889", "465473", "465491", "465492", "465493"),
        BankInfo("yelo", "Yelo Bank") to listOf("400447", "417385", "417386", "417387", "430850"),
        BankInfo("azerigaz", "Azerigazbank") to listOf("417459", "444053", "444807", "450564", "458772"),
        BankInfo("azerturk", "Azer-Turk Bank") to listOf("461386"),
        BankInfo("ata", "AtaBank") to listOf("401873", "408163", "413858", "413859", "413860", "430276"),
        BankInfo("industry", "Azerbaijan Industry Bank") to listOf("400624", "402118", "413436", "417061", "447855", "447856", "447857", "447858"),
        BankInfo("bankofazerbaijan", "Bank of Azerbaijan") to listOf("420553", "427857", "427858", "427859", "427860"),
        BankInfo("btb", "BTB Bank") to listOf("437486", "437487", "438836", "446677", "458586"),
        BankInfo("ziraat", "Ziraat Bank Azerbaijan") to listOf("409313", "451762"),
        BankInfo("nakhchivan", "Nakhchivanbank") to listOf("411976", "430160", "430170", "457703"),
        BankInfo("premium", "Premium Bank") to listOf("419255", "419256", "419257"),
        BankInfo("turan", "Turanbank") to listOf("419277", "429961"),
        BankInfo("kredo", "Kredobank") to listOf("402122", "419278", "419279"),
        BankInfo("demir", "Demirbank") to listOf("410661", "419281", "419282", "419283", "421070"),
        BankInfo("royal", "Royal Bank") to listOf("420370", "447852", "447853", "447854"),
        BankInfo("amrah", "Amrahbank") to listOf("417443", "417444", "417445", "417446"),
        BankInfo("ganja", "Ganjabank") to listOf("450036", "450038"),
        BankInfo("nbc", "NBC Bank") to listOf("408346", "408347", "408348", "408349", "408350"),
        BankInfo("para", "Parabank") to listOf("443889", "445126", "445127"),
        BankInfo("technique", "Bank Technique") to listOf("406984", "410694", "411785"),
        BankInfo("gunay", "Gunaybank") to listOf("421188"),
        BankInfo("atra", "Atra Bank") to listOf("429789"),
        BankInfo("unitedcredit", "United Credit Bank") to listOf("426861"),
        BankInfo("standard", "Bank Standard") to listOf("427317"),
        BankInfo("azerpost", "Azerpost") to listOf("537609"),
    )
    private val index: Map<String, BankInfo> = buildMap {
        table.forEach { (bank, prefixes) -> prefixes.forEach { put(it, bank) } }
    }
    private const val MIN_LENGTH = 6
    private const val MAX_LENGTH = 8
    fun find(cardNumber: String): BankInfo? {
        val digits = cardNumber.filter(Char::isDigit)
        if (digits.length < MIN_LENGTH) return null
        for (len in minOf(digits.length, MAX_LENGTH) downTo MIN_LENGTH) {
            index[digits.take(len)]?.let { return it }
        }
        return null
    }
}
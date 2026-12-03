package com.soumit.lavishly.data.auth

data class CountryCode(
    val isoCode: String,
    val name: String,
    val dialCode: String,
    val flagEmoji: String,
    val formatHint: String = "000 000 0000"
)

object CountryCodes {
    val all: List<CountryCode> = listOf(
        CountryCode("US", "United States", "+1", "🇺🇸", "202 555 0143"),
        CountryCode("IN", "India", "+91", "🇮🇳", "98765 43210"),
        CountryCode("GB", "United Kingdom", "+44", "🇬🇧", "7911 123456"),
        CountryCode("CA", "Canada", "+1", "🇨🇦", "416 555 0198"),
        CountryCode("DE", "Germany", "+49", "🇩🇪", "1512 3456789"),
        CountryCode("FR", "France", "+33", "🇫🇷", "6 12 34 56 78"),
        CountryCode("IT", "Italy", "+39", "🇮🇹", "312 345 6789"),
        CountryCode("ES", "Spain", "+34", "🇪🇸", "612 34 56 78"),
        CountryCode("NL", "Netherlands", "+31", "🇳🇱", "6 12345678"),
        CountryCode("CH", "Switzerland", "+41", "🇨🇭", "79 123 45 67"),
        CountryCode("SE", "Sweden", "+46", "🇸🇪", "70 123 45 67"),
        CountryCode("NO", "Norway", "+47", "🇳🇴", "412 34 567"),
        CountryCode("PL", "Poland", "+48", "🇵🇱", "512 345 678"),
        CountryCode("UA", "Ukraine", "+380", "🇺🇦", "50 123 4567"),
        CountryCode("TR", "Turkey", "+90", "🇹🇷", "532 123 45 67"),
        CountryCode("AE", "United Arab Emirates", "+971", "🇦🇪", "50 123 4567"),
        CountryCode("SA", "Saudi Arabia", "+966", "🇸🇦", "50 123 4567"),
        CountryCode("IL", "Israel", "+972", "🇮🇱", "50 123 4567"),
        CountryCode("SG", "Singapore", "+65", "🇸🇬", "8123 4567"),
        CountryCode("JP", "Japan", "+81", "🇯🇵", "90 1234 5678"),
        CountryCode("KR", "South Korea", "+82", "🇰🇷", "10 1234 5678"),
        CountryCode("AU", "Australia", "+61", "🇦🇺", "412 345 678"),
        CountryCode("NZ", "New Zealand", "+64", "🇳🇿", "21 123 4567"),
        CountryCode("BR", "Brazil", "+55", "🇧🇷", "11 91234 5678"),
        CountryCode("MX", "Mexico", "+52", "🇲🇽", "55 1234 5678"),
        CountryCode("AR", "Argentina", "+54", "🇦🇷", "11 1234 5678"),
        CountryCode("ID", "Indonesia", "+62", "🇮🇩", "812 3456 7890"),
        CountryCode("MY", "Malaysia", "+60", "🇲🇾", "12 345 6789"),
        CountryCode("TH", "Thailand", "+66", "🇹🇭", "81 234 5678"),
        CountryCode("VN", "Vietnam", "+84", "🇻🇳", "91 234 56 78"),
        CountryCode("PH", "Philippines", "+63", "🇵🇭", "917 123 4567"),
        CountryCode("PK", "Pakistan", "+92", "🇵🇰", "300 1234567"),
        CountryCode("BD", "Bangladesh", "+880", "🇧🇩", "1712 345678"),
        CountryCode("NG", "Nigeria", "+234", "🇳🇬", "802 123 4567"),
        CountryCode("ZA", "South Africa", "+27", "🇿🇦", "71 123 4567"),
        CountryCode("EG", "Egypt", "+20", "🇪🇬", "100 123 4567")
    )

    val defaultCountry: CountryCode = all.first()

    fun findByDialPrefix(rawInput: String): CountryCode? {
        val normalized = rawInput.trim().let { if (it.startsWith("+")) it else "+$it" }
        return all
            .sortedByDescending { it.dialCode.length }
            .firstOrNull { normalized.startsWith(it.dialCode) }
    }
}

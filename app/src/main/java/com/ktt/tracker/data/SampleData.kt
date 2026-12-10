package com.ktt.tracker.data

object SampleData {
    private class P(val addr: String, val lat: Double, val lng: Double)

    private val chennai = listOf(
        P("Chennai Central Railway Station, Park Town", 13.0827, 80.2707),
        P("Marina Beach Promenade, Triplicane", 13.0500, 80.2824),
        P("Kapaleeshwarar Temple, Mylapore", 13.0343, 80.2698),
        P("Santhome Basilica, Mylapore", 13.0336, 80.2785),
        P("Panagal Park, T. Nagar", 13.0418, 80.2341),
        P("Theosophical Society, Adyar", 13.0012, 80.2565),
        P("Elliot's Beach, Besant Nagar", 13.0003, 80.2667),
        P("Guindy National Park, Guindy", 13.0067, 80.2206),
        P("Phoenix Marketcity, Velachery", 12.9941, 80.2180),
        P("Tidel Park, Taramani", 12.9876, 80.2467),
    )

    private val madurai = listOf(
        P("Meenakshi Amman Temple, Madurai", 9.9195, 78.1193),
        P("Thirumalai Nayakkar Mahal, Madurai", 9.9150, 78.1260),
        P("Gandhi Memorial Museum, Madurai", 9.9400, 78.1400),
        P("Vandiyur Mariamman Teppakulam, Madurai", 9.9300, 78.1470),
        P("Alagar Koil Foothills, Madurai", 10.0780, 78.2100),
        P("Madurai Junction Railway Station", 9.9177, 78.1119),
    )

    fun img(seed: String) = "https://picsum.photos/seed/$seed/480/300"

    /** Two demo accounts (so the switch-user flow can be shown) with a saved 15-minute trail each. */
    fun build(): Pair<List<User>, List<LocationEntry>> {
        val a = makeUser("Kumar Demo", "demo@ktt.com", "demo123")
        val b = makeUser("Priya Lakshmi", "priya@ktt.com", "priya123")
        val now = System.currentTimeMillis()
        fun trail(u: User, pts: List<P>, tag: String) = pts.mapIndexed { i, p ->
            LocationEntry(
                id = "${tag}_$i", userId = u.id, lat = p.lat, lng = p.lng,
                time = now - (pts.size - i) * 15 * 60_000L, address = p.addr, imageUrl = img("$tag$i"),
            )
        }
        return listOf(a, b) to (trail(a, chennai, "chn") + trail(b, madurai, "mdu"))
    }
}

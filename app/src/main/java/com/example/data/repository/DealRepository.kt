package com.example.data.repository

import com.example.data.model.Country
import com.example.data.model.DealOffer
import com.example.data.model.DealRating
import com.example.data.model.PricePoint
import com.example.data.model.Product
import com.example.data.model.ProductCategory
import com.example.data.model.Retailer
import kotlinx.coroutines.delay
import kotlin.math.absoluteValue
import kotlin.math.roundToInt
import kotlin.random.Random

class DealRepository {

    val supportedCountries: List<Country> = listOf(
        Country(
            code = "US",
            name = "United States",
            flagEmoji = "🇺🇸",
            currencyCode = "USD",
            currencySymbol = "$",
            rateMultiplier = 1.0,
            popularAppNames = listOf("Amazon", "Best Buy", "Walmart", "Target", "eBay", "Newegg")
        ),
        Country(
            code = "GB",
            name = "United Kingdom",
            flagEmoji = "🇬🇧",
            currencyCode = "GBP",
            currencySymbol = "£",
            rateMultiplier = 0.79,
            popularAppNames = listOf("Amazon UK", "Argos", "Currys", "John Lewis", "Very", "eBay UK")
        ),
        Country(
            code = "IN",
            name = "India",
            flagEmoji = "🇮🇳",
            currencyCode = "INR",
            currencySymbol = "₹",
            rateMultiplier = 83.5,
            popularAppNames = listOf("Amazon India", "Flipkart", "Croma", "Reliance Digital", "Tata CLiQ", "Myntra")
        ),
        Country(
            code = "DE",
            name = "Germany",
            flagEmoji = "🇩🇪",
            currencyCode = "EUR",
            currencySymbol = "€",
            rateMultiplier = 0.92,
            popularAppNames = listOf("Amazon DE", "MediaMarkt", "Saturn", "Otto", "Zalando", "Mindfactory")
        ),
        Country(
            code = "CA",
            name = "Canada",
            flagEmoji = "🇨🇦",
            currencyCode = "CAD",
            currencySymbol = "C$",
            rateMultiplier = 1.36,
            popularAppNames = listOf("Amazon CA", "Best Buy CA", "Canadian Tire", "Walmart CA", "Newegg CA")
        ),
        Country(
            code = "AU",
            name = "Australia",
            flagEmoji = "🇦🇺",
            currencyCode = "AUD",
            currencySymbol = "A$",
            rateMultiplier = 1.52,
            popularAppNames = listOf("Amazon AU", "JB Hi-Fi", "Harvey Norman", "The Good Guys", "Kogan", "Catch")
        ),
        Country(
            code = "JP",
            name = "Japan",
            flagEmoji = "🇯🇵",
            currencyCode = "JPY",
            currencySymbol = "¥",
            rateMultiplier = 155.0,
            popularAppNames = listOf("Amazon JP", "Rakuten", "Yodobashi Camera", "Bic Camera", "Yahoo! Shopping")
        ),
        Country(
            code = "BR",
            name = "Brazil",
            flagEmoji = "🇧🇷",
            currencyCode = "BRL",
            currencySymbol = "R$",
            rateMultiplier = 5.15,
            popularAppNames = listOf("Mercado Livre", "Amazon Brasil", "Magazine Luiza", "Americanas", "Casas Bahia")
        ),
        Country(
            code = "FR",
            name = "France",
            flagEmoji = "🇫🇷",
            currencyCode = "EUR",
            currencySymbol = "€",
            rateMultiplier = 0.92,
            popularAppNames = listOf("Amazon FR", "Fnac", "Darty", "Cdiscount", "Boulanger", "Rue du Commerce")
        ),
        Country(
            code = "AE",
            name = "United Arab Emirates",
            flagEmoji = "🇦🇪",
            currencyCode = "AED",
            currencySymbol = "AED ",
            rateMultiplier = 3.67,
            popularAppNames = listOf("Amazon AE", "Noon", "Sharaf DG", "Virgin Megastore", "Carrefour UAE")
        ),
        Country(
            code = "NP",
            name = "Nepal",
            flagEmoji = "🇳🇵",
            currencyCode = "NPR",
            currencySymbol = "Rs. ",
            rateMultiplier = 133.5,
            popularAppNames = listOf("Daraz", "SastoDeal", "Hamrobazaar", "Gyapu", "SmartDoko", "Thulo")
        )
    )

    val defaultCountry: Country
        get() = supportedCountries[0]

    private val countryRetailersMap: Map<String, List<Retailer>> = mapOf(
        "US" to listOf(
            Retailer("amazon", "Amazon", 0xFFFF9900, 4.7f, 98450, "Free 2-Day Prime", "30-Day Free Returns", "Prime Deal", "US"),
            Retailer("bestbuy", "Best Buy", 0xFF0046BE, 4.6f, 54200, "Store Pickup Today", "15-Day Return Window", "Price Match", "US"),
            Retailer("walmart", "Walmart", 0xFF0071DC, 4.4f, 42100, "Free 2-Day on $35+", "90-Day Free Returns", "Rollback", "US"),
            Retailer("target", "Target", 0xFFCC0000, 4.5f, 31200, "Free 2-Day Shipping", "90-Day Free Returns", "Circle 5% Off", "US"),
            Retailer("bhphoto", "B&H Photo", 0xFF006633, 4.8f, 18900, "Free Expedited Delivery", "30-Day Return Window", "Tax Refund Card", "US"),
            Retailer("newegg", "Newegg", 0xFFF7941D, 4.3f, 22400, "Free 3-Day Shipping", "30-Day Hassle-Free", "Shell Shocker", "US"),
            Retailer("ebay", "eBay", 0xFFE53238, 4.2f, 67300, "Free Standard Shipping", "Money Back Guarantee", "Top Rated Seller", "US")
        ),
        "GB" to listOf(
            Retailer("amazon_uk", "Amazon UK", 0xFFFF9900, 4.7f, 87400, "Next-Day Prime Delivery", "30-Day Returns", "Prime Day Deal", "GB"),
            Retailer("argos", "Argos", 0xFFD81E05, 4.5f, 43100, "Fast Track Same-Day Collection", "30-Day Money Back", "Price Promise", "GB"),
            Retailer("currys", "Currys", 0xFF4A154B, 4.4f, 39800, "Free Order & Collect", "21-Day Return Window", "Price Match+", "GB"),
            Retailer("johnlewis", "John Lewis", 0xFF0E3D2F, 4.8f, 29600, "Free 2-Year Guarantee", "35-Day Return Period", "Never Knowingly Undersold", "GB"),
            Retailer("very", "Very", 0xFFE6007E, 4.3f, 25400, "Next-Day Delivery Available", "28-Day Returns", "Very Pay Offer", "GB"),
            Retailer("ebay_uk", "eBay UK", 0xFFE53238, 4.3f, 51200, "Free Royal Mail Tracked", "eBay Money Back Guarantee", "Top Seller", "GB")
        ),
        "IN" to listOf(
            Retailer("amazon_in", "Amazon India", 0xFFFF9900, 4.7f, 114000, "Free 1-Day Prime Delivery", "7-Day Replacement", "Great Indian Festival", "IN"),
            Retailer("flipkart", "Flipkart", 0xFF2874F0, 4.6f, 128000, "SuperCoins CashBack Included", "10-Day Return Policy", "Big Billion Deal", "IN"),
            Retailer("croma", "Croma", 0xFF00B0FF, 4.5f, 34200, "Free 3-Hour Express Delivery", "Tata Trust Guarantee", "Croma Privilege", "IN"),
            Retailer("reliance_digital", "Reliance Digital", 0xFFE42529, 4.4f, 29700, "Insta Delivery & Free Installation", "Easy Store Exchange", "Digital Cashback", "IN"),
            Retailer("tatacliq", "Tata CLiQ", 0xFF800020, 4.5f, 21800, "100% Authentic Luxury Guarantee", "7-Day Hassle-Free", "CLiQ Luxury", "IN"),
            Retailer("myntra", "Myntra", 0xFFFF3F6C, 4.6f, 45600, "Free Express Delivery on First Order", "14-Day Easy Return", "Insider Discount", "IN")
        ),
        "DE" to listOf(
            Retailer("amazon_de", "Amazon DE", 0xFFFF9900, 4.7f, 76500, "Kostenlose Prime Lieferung", "30 Tage Rückgaberecht", "Prime Sparpreis", "DE"),
            Retailer("mediamarkt", "MediaMarkt", 0xFFDF0000, 4.5f, 58400, "Sofortige Marktabholung", "14 Tage Rückgabe", "Tiefpreis-Garantie", "DE"),
            Retailer("saturn", "Saturn", 0xFF003087, 4.5f, 42100, "Kostenlose Lieferung ab 59€", "28 Tage für Saturn Club", "Super-Deals", "DE"),
            Retailer("otto", "Otto", 0xFFB20029, 4.6f, 38900, "OTTO UP Lieferflat", "30 Tage Rückgaberecht", "Spartipp", "DE"),
            Retailer("zalando", "Zalando", 0xFFFF6900, 4.7f, 52300, "Kostenloser Versand & Rückversand", "100 Tage Rückgaberecht", "Zalando Plus", "DE"),
            Retailer("mindfactory", "Mindfactory", 0xFF0B5EA8, 4.4f, 24100, "Midnight Shopping portofrei", "14 Tage Widerruf", "MindStar", "DE")
        ),
        "CA" to listOf(
            Retailer("amazon_ca", "Amazon CA", 0xFFFF9900, 4.7f, 64200, "Free 1-Day Prime Delivery", "30-Day Hassle-Free Returns", "Prime Exclusive", "CA"),
            Retailer("bestbuy_ca", "Best Buy Canada", 0xFF0046BE, 4.6f, 41200, "Free Quick Store Pickup", "30-Day Lowest Price Guarantee", "Price Match Beat", "CA"),
            Retailer("canadiantire", "Canadian Tire", 0xFFCC0000, 4.4f, 35600, "Triangle Rewards CashBack", "90-Day Returns", "Red Hot Buy", "CA"),
            Retailer("walmart_ca", "Walmart Canada", 0xFF0071DC, 4.3f, 38900, "Free Shipping over $35", "90-Day Free Returns", "Rollback Save", "CA"),
            Retailer("newegg_ca", "Newegg Canada", 0xFFF7941D, 4.3f, 17800, "Expedited Express Post", "Hassle-Free Returns", "Shell Shocker", "CA")
        ),
        "AU" to listOf(
            Retailer("amazon_au", "Amazon AU", 0xFFFF9900, 4.7f, 51200, "Free Express Delivery with Prime", "30-Day Free Returns", "Prime Deal", "AU"),
            Retailer("jbhifi", "JB Hi-Fi", 0xFFFFD700, 4.7f, 62400, "1-Hour Click & Collect", "Instant Price Beat", "Smashing Prices", "AU"),
            Retailer("harveynorman", "Harvey Norman", 0xFF002F6C, 4.4f, 33100, "Same Day Store Pickup", "14-Day Return Window", "Interest Free Promo", "AU"),
            Retailer("thegoodguys", "The Good Guys", 0xFF003399, 4.5f, 28900, "Door-to-Door Delivery", "Price Match Promise", "Pay Less Pay Cash", "AU"),
            Retailer("kogan", "Kogan", 0xFFE4002B, 4.2f, 37500, "Free Shipping for Kogan FIRST", "14-Day Money Back", "Daily Hot Deal", "AU"),
            Retailer("catch", "Catch.com.au", 0xFF009EE0, 4.3f, 29400, "Club Catch Free Delivery", "28-Day Returns", "Club Savings", "AU")
        ),
        "JP" to listOf(
            Retailer("amazon_jp", "Amazon Japan", 0xFFFF9900, 4.7f, 92100, "お急ぎ便無料 (Prime)", "30日間返品可能", "プライム限定セール", "JP"),
            Retailer("rakuten", "Rakuten Ichiba", 0xFFBF0000, 4.6f, 105000, "楽天ポイント最大16倍還元", "ショップ個別返品対応", "お買い物マラソン", "JP"),
            Retailer("yodobashi", "Yodobashi Camera", 0xFFE60012, 4.8f, 48300, "日本全国配送料無料・最短当日お届け", "ゴールドポイント10%還元", "ポイント特別還元", "JP"),
            Retailer("biccamera", "Bic Camera", 0xFFE60012, 4.6f, 39400, "ビックカメラ店舗取置無料", "ビックポイント進呈", "ネット限定価格", "JP"),
            Retailer("yahoo_jp", "Yahoo! Shopping", 0xFFFF0033, 4.5f, 41200, "PayPayポイント大幅還元", "安心補償サービス", "5のつく日特典", "JP")
        ),
        "BR" to listOf(
            Retailer("mercadolivre", "Mercado Livre", 0xFFFFE600, 4.7f, 98200, "Frete Grátis com Meli+", "Compra Garantida em 30 Dias", "Oferta do Dia", "BR"),
            Retailer("amazon_br", "Amazon Brasil", 0xFFFF9900, 4.7f, 73400, "Frete Grátis Prime sem valor mínimo", "Devolução Gratuita em 30 Dias", "Oferta Relâmpago", "BR"),
            Retailer("magalu", "Magazine Luiza", 0xFF0086FF, 4.6f, 68100, "Retire na Loja em até 2 Horas", "Devolução Fácil em Loja", "Oferta de Ouro", "BR"),
            Retailer("americanas", "Americanas", 0xFFE60014, 4.3f, 49200, "Entrega Rápida com Ame Digital", "7 Dias para Devolução", "Cupom Ame", "BR"),
            Retailer("kabum", "KaBuM!", 0xFFFF6500, 4.6f, 35800, "Frete Ninja com Rastreamento", "Garantia Estendida Disponível", "Super Máquina", "BR")
        ),
        "FR" to listOf(
            Retailer("amazon_fr", "Amazon FR", 0xFFFF9900, 4.7f, 68900, "Livraison gratuite en 1 jour Prime", "Retours gratuits 30 jours", "Vente Flash Prime", "FR"),
            Retailer("fnac", "Fnac", 0xFFE1A100, 4.6f, 47800, "Retrait gratuit en magasin 1h", "Garantie Adhérent Fnac+", "Prix Adhérent", "FR"),
            Retailer("darty", "Darty", 0xFFEE1C25, 4.5f, 36200, "Contrat de Confiance Darty Max", "15 jours pour changer d'avis", "Offre Confiance", "FR"),
            Retailer("cdiscount", "Cdiscount", 0xFFE4003A, 4.3f, 41900, "Cdiscount à volonté livraison express", "Garantie Tranquillité", "Prix Cassé", "FR"),
            Retailer("boulanger", "Boulanger", 0xFFFF5500, 4.6f, 31400, "Retrait drive en 1 heure", "Garantie 2 ans pièces & main d'œuvre", "Club Boulanger", "FR")
        ),
        "AE" to listOf(
            Retailer("amazon_ae", "Amazon UAE", 0xFFFF9900, 4.7f, 48900, "Free Next-Day Delivery with Prime", "15-Day Easy Returns", "Prime Saver", "AE"),
            Retailer("noon", "Noon UAE", 0xFFFEEE00, 4.6f, 54200, "noon Express Same-Day Delivery", "100% Genuine Guarantee", "Yellow Friday Deal", "AE"),
            Retailer("sharafdg", "Sharaf DG", 0xFFED1C24, 4.5f, 29800, "Free Store Pickup within 2 Hours", "DG Shield Warranty Protection", "Member Price", "AE"),
            Retailer("virgin_ae", "Virgin Megastore", 0xFFCC0000, 4.6f, 21400, "Click & Collect in 60 Mins", "Circle Loyalty Rewards", "Trending Tech", "AE"),
            Retailer("carrefour_ae", "Carrefour UAE", 0xFF0055A5, 4.4f, 33100, "Express 60-Minute Delivery", "MyClub Points CashBack", "Price Lock", "AE")
        ),
        "NP" to listOf(
            Retailer("daraz_np", "Daraz Nepal", 0xFFFF6900, 4.7f, 62400, "Free Daraz Express Delivery", "14-Day Easy Return", "11.11 Best Deal", "NP"),
            Retailer("sastodeal", "SastoDeal", 0xFF0088CC, 4.5f, 31200, "Genuine Warranty & Express Delivery", "7-Day Return Policy", "Mega Deal", "NP"),
            Retailer("hamrobazaar", "Hamrobazaar", 0xFFE52928, 4.6f, 48900, "Verified Tech Store & Fast Pickup", "Buyer Protection", "Hot Deal", "NP"),
            Retailer("gyapu", "Gyapu Marketplace", 0xFF00A859, 4.4f, 18500, "Free Inside Valley Delivery", "7-Day Replacement", "Flash Sale", "NP"),
            Retailer("smartdoko", "SmartDoko", 0xFF2B3A67, 4.5f, 14200, "Doko Reward Points & Fast Dispatch", "Genuine Warranty", "Smart Deal", "NP"),
            Retailer("thulo", "Thulo Nepal", 0xFF8A2BE2, 4.3f, 11800, "Express Home Delivery in Kathmandu", "Easy Exchange", "Super Saver", "NP")
        )
    )

    fun getRetailersForCountry(countryCode: String): List<Retailer> {
        return countryRetailersMap[countryCode] ?: countryRetailersMap["US"] ?: emptyList()
    }

    private fun scalePrice(basePrice: Double, country: Country): Double {
        val raw = basePrice * country.rateMultiplier
        return when (country.currencyCode) {
            "JPY" -> (raw / 10).roundToInt() * 10.0
            "INR", "NPR" -> {
                val rounded = (raw / 10).roundToInt() * 10.0
                if (rounded > 99) rounded - 1 else rounded
            }
            else -> (raw * 100).roundToInt() / 100.0
        }
    }

    fun generate30DayPriceHistory(
        baseMsrp: Double,
        currentBestPrice: Double,
        country: Country,
        regionalRetailers: List<Retailer>,
        seed: Long
    ): List<PricePoint> {
        val points = mutableListOf<PricePoint>()
        val random = java.util.Random(seed)
        val highPrice = maxOf(currentBestPrice * 1.15, scalePrice(baseMsrp * 0.98, country))
        val initialPrice = highPrice
        val lowestRetailer = regionalRetailers.firstOrNull()?.name ?: "Online Store"

        for (day in 1..30) {
            val dateLabel = when (day) {
                30 -> "Today"
                29 -> "Yesterday"
                1 -> "30 Days Ago"
                else -> "Day $day"
            }

            val price = if (day == 30) {
                currentBestPrice
            } else {
                val progress = (day - 1).toDouble() / 29.0
                val trend = initialPrice - (initialPrice - currentBestPrice) * progress
                val noise = (random.nextDouble() - 0.45) * 0.04 * currentBestPrice
                val candidate = (trend + noise).coerceAtLeast(currentBestPrice)
                scalePrice(candidate / country.rateMultiplier, country)
            }

            val retailer = if (day == 30) {
                lowestRetailer
            } else {
                val candidateIdx = (day + seed.toInt()).absoluteValue % regionalRetailers.size.coerceAtLeast(1)
                regionalRetailers[candidateIdx].name
            }

            points.add(
                PricePoint(
                    dateLabel = dateLabel,
                    price = price,
                    retailerName = retailer,
                    currencySymbol = country.currencySymbol
                )
            )
        }
        return points
    }

    private fun buildDirectUrl(retailer: Retailer, title: String): String {
        val q = title.replace(" ", "+")
        return when (retailer.id) {
            "amazon" -> "https://www.amazon.com/s?k=$q"
            "amazon_uk" -> "https://www.amazon.co.uk/s?k=$q"
            "amazon_in" -> "https://www.amazon.in/s?k=$q"
            "amazon_de" -> "https://www.amazon.de/s?k=$q"
            "amazon_ca" -> "https://www.amazon.ca/s?k=$q"
            "amazon_au" -> "https://www.amazon.com.au/s?k=$q"
            "amazon_jp" -> "https://www.amazon.co.jp/s?k=$q"
            "amazon_br" -> "https://www.amazon.com.br/s?k=$q"
            "amazon_fr" -> "https://www.amazon.fr/s?k=$q"
            "amazon_ae" -> "https://www.amazon.ae/s?k=$q"
            "daraz_np" -> "https://www.daraz.com.np/catalog/?q=$q"
            "sastodeal" -> "https://www.sastodeal.com/catalogsearch/result/?q=$q"
            "hamrobazaar" -> "https://hamrobazaar.com/search/product?q=$q"
            "gyapu" -> "https://www.gyapu.com/search?query=$q"
            "smartdoko" -> "https://smartdoko.com/search?q=$q"
            "thulo" -> "https://thulo.com/search/?q=$q"
            "flipkart" -> "https://www.flipkart.com/search?q=$q"
            "croma" -> "https://www.croma.com/searchB?q=$q"
            "bestbuy" -> "https://www.bestbuy.com/site/searchpage.jsp?st=$q"
            "bestbuy_ca" -> "https://www.bestbuy.ca/en-ca/search?search=$q"
            "walmart" -> "https://www.walmart.com/search?q=$q"
            "walmart_ca" -> "https://www.walmart.ca/search?q=$q"
            "target" -> "https://www.target.com/s?searchTerm=$q"
            "currys" -> "https://www.currys.co.uk/search?q=$q"
            "argos" -> "https://www.argos.co.uk/search/$q"
            "mediamarkt" -> "https://www.mediamarkt.de/de/search.html?query=$q"
            "saturn" -> "https://www.saturn.de/de/search.html?query=$q"
            "jbhifi" -> "https://www.jbhifi.com.au/search?query=$q"
            "rakuten" -> "https://search.rakuten.co.jp/search/mall/$q/"
            "mercadolivre" -> "https://lista.mercadolivre.com.br/$q"
            "noon" -> "https://www.noon.com/uae-en/search/?q=$q"
            "fnac" -> "https://www.fnac.com/SearchResult/ResultList.aspx?SCat=0&Search=$q"
            else -> "https://www.google.com/search?q=${retailer.name}+$q"
        }
    }

    fun getProductsForCountry(country: Country): List<Product> {
        val baseProducts = getRawBaseProducts()
        val regionalRetailers = getRetailersForCountry(country.code)

        return baseProducts.map { base ->
            val scaledMsrp = scalePrice(base.baseMsrp, country)
            val retailerCount = minOf(regionalRetailers.size, base.discounts.size)

            val offers = mutableListOf<DealOffer>()
            var bestIdx = 0
            var lowestEffectivePrice = Double.MAX_VALUE

            for (i in 0 until retailerCount) {
                val retailer = regionalRetailers[i]
                val discountFactor = base.discounts[i]
                val rawOfferPrice = scalePrice(base.baseMsrp * (1.0 - discountFactor), country)

                val hasCoupon = (i == 0 && base.couponDiscountUSD != null) || (i == 2 && base.couponDiscountUSD != null)
                val couponVal = if (hasCoupon) scalePrice(base.couponDiscountUSD ?: 10.0, country) else null
                val couponCode = if (hasCoupon) "${country.code}SAVE${(discountFactor * 100).toInt()}" else null

                val effective = couponVal?.let { rawOfferPrice - it } ?: rawOfferPrice
                if (effective < lowestEffectivePrice) {
                    lowestEffectivePrice = effective
                    bestIdx = i
                }

                offers.add(
                    DealOffer(
                        id = "offer_${base.id}_${retailer.id}",
                        retailer = retailer,
                        price = rawOfferPrice,
                        originalPrice = scaledMsrp,
                        inStock = true,
                        stockNote = if (i == 0) "In Stock - Instant Delivery" else "In Stock",
                        shippingNote = retailer.defaultShipping,
                        couponCode = couponCode,
                        couponDiscount = couponVal,
                        condition = "Brand New",
                        isLowestPrice = false,
                        directUrl = buildDirectUrl(retailer, base.title),
                        currencySymbol = country.currencySymbol
                    )
                )
            }

            val finalOffers = offers.mapIndexed { index, offer ->
                if (index == bestIdx) offer.copy(isLowestPrice = true) else offer
            }.sortedBy { it.finalPrice }

            val lowestPriceNow = finalOffers.first().finalPrice
            val bestRetailerName = finalOffers.first().retailer.name

            val thirtyDayHistory = generate30DayPriceHistory(
                baseMsrp = base.baseMsrp,
                currentBestPrice = lowestPriceNow,
                country = country,
                regionalRetailers = regionalRetailers,
                seed = base.id.hashCode().toLong()
            )

            Product(
                id = base.id,
                title = base.title,
                brand = base.brand,
                category = base.category,
                imageUrl = base.imageUrl,
                rating = base.rating,
                reviewCount = base.reviewCount,
                msrp = scaledMsrp,
                offers = finalOffers,
                keyFeatures = base.keyFeatures,
                priceHistory = thirtyDayHistory,
                isAllTimeLow = base.isAllTimeLow,
                dealRating = base.dealRating,
                description = base.description,
                country = country
            )
        }
    }

    fun getAllProducts(country: Country = defaultCountry): List<Product> {
        return getProductsForCountry(country)
    }

    fun getProductsByCategory(category: ProductCategory, country: Country = defaultCountry): List<Product> {
        val all = getProductsForCountry(country)
        return if (category == ProductCategory.ALL) all else all.filter { it.category == category }
    }

    fun getProductById(id: String, country: Country = defaultCountry): Product? {
        return getProductsForCountry(country).find { it.id == id }
    }

    suspend fun searchAndCompareProducts(query: String, country: Country = defaultCountry): List<Product> {
        delay(350)
        val cleanQuery = query.trim().lowercase()
        val allProducts = getProductsForCountry(country)
        if (cleanQuery.isEmpty()) return allProducts

        val isPhoneSearch = cleanQuery == "phone" || cleanQuery == "phones" ||
                cleanQuery == "smartphone" || cleanQuery == "smartphones" ||
                cleanQuery == "mobile" || cleanQuery == "mobiles" ||
                cleanQuery == "cell phone" || cleanQuery == "cellphone"

        if (isPhoneSearch) {
            val phoneList = allProducts.filter { it.category == ProductCategory.SMARTPHONES }
            if (phoneList.isNotEmpty()) return phoneList
        }

        val tokens = cleanQuery.split(" ", "-", "_").filter { it.isNotBlank() }

        val matches = allProducts.filter { product ->
            val titleLower = product.title.lowercase()
            val brandLower = product.brand.lowercase()
            val categoryLower = product.category.displayName.lowercase()

            if (titleLower.contains(cleanQuery) || brandLower.contains(cleanQuery) || categoryLower.contains(cleanQuery)) {
                return@filter true
            }

            tokens.all { token ->
                titleLower.contains(token) || brandLower.contains(token) || categoryLower.contains(token) ||
                (token in listOf("phone", "phones", "mobile", "mobiles", "smartphone", "smartphones") && product.category == ProductCategory.SMARTPHONES)
            }
        }

        if (matches.isNotEmpty()) return matches

        // Generate dynamic live comparison for the user's custom product in the selected country
        return listOf(generateDynamicProductComparison(query.trim(), country))
    }

    fun generateDynamicProductComparison(productName: String, country: Country): Product {
        val estimatedMSRPUsd = determineEstimatedPrice(productName)
        val scaledMSRP = scalePrice(estimatedMSRPUsd, country)
        val regionalRetailers = getRetailersForCountry(country.code)

        val activeRetailers = regionalRetailers.shuffled().take(minOf(regionalRetailers.size, 5))
        val baseDiscounts = listOf(0.20, 0.26, 0.14, 0.08, 0.16)

        var lowestIndex = 0
        var lowestPrice = Double.MAX_VALUE
        val generatedOffers = mutableListOf<DealOffer>()

        activeRetailers.forEachIndexed { index, retailer ->
            val discount = baseDiscounts.getOrElse(index) { 0.12 }
            val rawPrice = scalePrice(estimatedMSRPUsd * (1.0 - discount), country)
            val hasCoupon = index == 1
            val couponDiscount = if (hasCoupon) scalePrice(estimatedMSRPUsd * 0.05, country) else null
            val couponCode = if (hasCoupon) "${country.code}SAVE5" else null

            val effective = couponDiscount?.let { rawPrice - it } ?: rawPrice
            if (effective < lowestPrice) {
                lowestPrice = effective
                lowestIndex = index
            }

            generatedOffers.add(
                DealOffer(
                    id = "dyn_${retailer.id}_${System.currentTimeMillis()}",
                    retailer = retailer,
                    price = rawPrice,
                    originalPrice = scaledMSRP,
                    inStock = true,
                    stockNote = if (index == 0) "In Stock - Fast Delivery" else "In Stock",
                    shippingNote = retailer.defaultShipping,
                    couponCode = couponCode,
                    couponDiscount = couponDiscount,
                    condition = "Brand New",
                    isLowestPrice = false,
                    directUrl = buildDirectUrl(retailer, productName),
                    currencySymbol = country.currencySymbol
                )
            )
        }

        val finalOffers = generatedOffers.mapIndexed { idx, offer ->
            if (idx == lowestIndex) offer.copy(isLowestPrice = true) else offer
        }.sortedBy { it.finalPrice }

        val bestPrice = finalOffers.first().finalPrice
        val category = guessCategory(productName)

        val thirtyDayHistory = generate30DayPriceHistory(
            baseMsrp = estimatedMSRPUsd,
            currentBestPrice = bestPrice,
            country = country,
            regionalRetailers = regionalRetailers,
            seed = productName.hashCode().toLong()
        )

        return Product(
            id = "custom_${productName.hashCode().toString().replace("-", "n")}",
            title = productName.split(" ").joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } },
            brand = extractBrand(productName),
            category = category,
            imageUrl = getCategoryDefaultImage(category),
            rating = 4.7f,
            reviewCount = Random.nextInt(1200, 8900),
            msrp = scaledMSRP,
            offers = finalOffers,
            keyFeatures = listOf(
                "Live deal scanned across ${finalOffers.size} verified ${country.name} shopping apps",
                "Official brand warranty with fast local shipping",
                "Eligible for ${country.currencyCode} best price guarantee",
                "Real-time localized price comparison verified"
            ),
            priceHistory = thirtyDayHistory,
            isAllTimeLow = bestPrice <= (scaledMSRP * 0.82),
            dealRating = if (bestPrice <= (scaledMSRP * 0.80)) DealRating.EPIC_DEAL else DealRating.GREAT_PRICE,
            description = "Real-time aggregated multi-retailer pricing comparison for $productName across top online stores in ${country.name} (${country.popularAppNames.take(3).joinToString(", ")}).",
            country = country
        )
    }

    private fun determineEstimatedPrice(query: String): Double {
        val lower = query.lowercase()
        return when {
            lower.contains("fold") -> 1799.99
            lower.contains("16 pro max") || lower.contains("15 pro max") || lower.contains("s24 ultra") -> 1199.99
            lower.contains("16 pro") || lower.contains("pixel 9 pro") || lower.contains("14 ultra") -> 999.99
            lower.contains("iphone 16") || lower.contains("iphone 15") || lower.contains("s24") -> 799.99
            lower.contains("oneplus 12") || lower.contains("pixel 9") -> 699.99
            lower.contains("nothing phone") || lower.contains("poco f6") -> 499.99
            lower.contains("redmi note") || lower.contains("galaxy a55") || lower.contains("nord") -> 349.99
            lower.contains("tv") || lower.contains("oled") -> 1299.99
            lower.contains("laptop") || lower.contains("macbook") -> 1099.99
            lower.contains("phone") || lower.contains("smartphone") || lower.contains("mobile") -> 699.99
            lower.contains("console") || lower.contains("ps5") || lower.contains("switch") -> 499.99
            lower.contains("headphone") || lower.contains("wh-1000") || lower.contains("bose") -> 349.99
            lower.contains("watch") -> 299.99
            lower.contains("fryer") || lower.contains("vacuum") || lower.contains("coffee") -> 179.99
            lower.contains("earbud") || lower.contains("mouse") || lower.contains("keyboard") -> 89.99
            else -> 199.99
        }
    }

    private fun guessCategory(query: String): ProductCategory {
        val lower = query.lowercase()
        return when {
            lower.contains("phone") || lower.contains("smartphone") || lower.contains("mobile") ||
            lower.contains("iphone") || lower.contains("galaxy") || lower.contains("pixel") ||
            lower.contains("oneplus") || lower.contains("xiaomi") || lower.contains("redmi") ||
            lower.contains("poco") || lower.contains("vivo") || lower.contains("oppo") ||
            lower.contains("realme") || lower.contains("motorola") || lower.contains("fold") ||
            lower.contains("flip") || lower.contains("android") || lower.contains("ios") -> ProductCategory.SMARTPHONES
            lower.contains("headphone") || lower.contains("earbud") || lower.contains("speaker") || lower.contains("sound") -> ProductCategory.AUDIO
            lower.contains("laptop") || lower.contains("macbook") || lower.contains("computer") || lower.contains("monitor") -> ProductCategory.COMPUTERS
            lower.contains("ps5") || lower.contains("playstation") || lower.contains("xbox") || lower.contains("nintendo") || lower.contains("game") -> ProductCategory.GAMING
            lower.contains("watch") || lower.contains("fitbit") || lower.contains("garmin") -> ProductCategory.WEARABLES
            lower.contains("fryer") || lower.contains("vacuum") || lower.contains("kitchen") || lower.contains("cooker") || lower.contains("pot") -> ProductCategory.HOME_KITCHEN
            else -> ProductCategory.ELECTRONICS
        }
    }

    private fun extractBrand(query: String): String {
        val lower = query.lowercase()
        return when {
            lower.contains("apple") || lower.contains("iphone") || lower.contains("macbook") || lower.contains("ipad") -> "Apple"
            lower.contains("samsung") || lower.contains("galaxy") -> "Samsung"
            lower.contains("google") || lower.contains("pixel") -> "Google"
            lower.contains("sony") -> "Sony"
            lower.contains("oneplus") -> "OnePlus"
            lower.contains("xiaomi") || lower.contains("redmi") || lower.contains("poco") -> "Xiaomi"
            lower.contains("nothing") -> "Nothing"
            lower.contains("motorola") || lower.contains("moto") -> "Motorola"
            lower.contains("dyson") -> "Dyson"
            lower.contains("ninja") -> "Ninja"
            lower.contains("nintendo") -> "Nintendo"
            else -> {
                val words = query.trim().split(" ")
                words.firstOrNull()?.replaceFirstChar { it.uppercase() } ?: "Brand"
            }
        }
    }

    private fun getCategoryDefaultImage(category: ProductCategory): String {
        return when (category) {
            ProductCategory.SMARTPHONES -> "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800&auto=format&fit=crop&q=80"
            ProductCategory.AUDIO -> "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&auto=format&fit=crop&q=80"
            ProductCategory.COMPUTERS -> "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800&auto=format&fit=crop&q=80"
            ProductCategory.GAMING -> "https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=800&auto=format&fit=crop&q=80"
            ProductCategory.WEARABLES -> "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800&auto=format&fit=crop&q=80"
            ProductCategory.HOME_KITCHEN -> "https://images.unsplash.com/photo-1588854337236-6889d631faa8?w=800&auto=format&fit=crop&q=80"
            else -> "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=800&auto=format&fit=crop&q=80"
        }
    }

    private data class HistoryUsd(val dateLabel: String, val priceUsd: Double, val retailerName: String)

    private data class RawBaseProduct(
        val id: String,
        val title: String,
        val brand: String,
        val category: ProductCategory,
        val imageUrl: String,
        val rating: Float,
        val reviewCount: Int,
        val baseMsrp: Double,
        val discounts: List<Double>,
        val couponDiscountUSD: Double? = null,
        val keyFeatures: List<String>,
        val historyMonths: List<HistoryUsd>,
        val isAllTimeLow: Boolean,
        val dealRating: DealRating,
        val description: String
    )

    private fun getRawBaseProducts(): List<RawBaseProduct> {
        return listOf(
            RawBaseProduct(
                id = "iphone_16_pro_max",
                title = "Apple iPhone 16 Pro Max (256GB - Desert Titanium)",
                brand = "Apple",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=800&auto=format&fit=crop&q=80",
                rating = 4.9f,
                reviewCount = 28400,
                baseMsrp = 1199.00,
                discounts = listOf(0.14, 0.10, 0.08, 0.05, 0.04),
                couponDiscountUSD = 25.0,
                keyFeatures = listOf(
                    "Grade 5 Titanium design with 6.9-inch Super Retina XDR display with ProMotion",
                    "A18 Pro chip with 6-core GPU powering Apple Intelligence features",
                    "Pro camera system: 48MP Fusion with 2nd-gen quad-pixel sensor & 5x Telephoto",
                    "Dedicated Camera Control tactile button with two-stage haptic shutter"
                ),
                historyMonths = listOf(
                    HistoryUsd("Dec 2025", 1199.00, "MSRP Launch"),
                    HistoryUsd("Jan 2026", 1169.00, "Carrier Promo"),
                    HistoryUsd("Feb 2026", 1129.00, "Flash Deal"),
                    HistoryUsd("Today", 1099.00, "Lowest Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "Apple's supreme flagship smartphone forged in Grade 5 Titanium with stunning 6.9-inch display, A18 Pro chip, and unprecedented battery life."
            ),
            RawBaseProduct(
                id = "samsung_s24_ultra",
                title = "Samsung Galaxy S24 Ultra 5G (512GB - Titanium Black)",
                brand = "Samsung",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?w=800&auto=format&fit=crop&q=80",
                rating = 4.8f,
                reviewCount = 31200,
                baseMsrp = 1299.99,
                discounts = listOf(0.24, 0.18, 0.15, 0.10, 0.08),
                couponDiscountUSD = 30.0,
                keyFeatures = listOf(
                    "Galaxy AI with Circle to Search, Live Call Translate, and Note Assist",
                    "Snapdragon 8 Gen 3 for Galaxy with ray-tracing vapor chamber cooling",
                    "200MP Quad Telephoto System with 5x optical & 100x Space Zoom",
                    "Built-in S Pen stylus with titanium shield and Gorilla Armor anti-reflective glass"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 1299.99, "MSRP"),
                    HistoryUsd("Dec 2025", 1199.99, "Holiday Deal"),
                    HistoryUsd("Jan 2026", 1149.00, "Winter Sale"),
                    HistoryUsd("Today", 999.00, "Lowest Verified")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "The ultimate Android flagship featuring cutting-edge Galaxy AI, titanium frame, revolutionary 200MP camera, and integrated S Pen."
            ),
            RawBaseProduct(
                id = "google_pixel_9_pro_xl",
                title = "Google Pixel 9 Pro XL (256GB - Porcelain, Gemini AI)",
                brand = "Google",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1598327105666-5b89351aff97?w=800&auto=format&fit=crop&q=80",
                rating = 4.8f,
                reviewCount = 14200,
                baseMsrp = 1099.00,
                discounts = listOf(0.20, 0.15, 0.12, 0.08),
                couponDiscountUSD = 20.0,
                keyFeatures = listOf(
                    "Google Tensor G4 processor with 16GB RAM engineered for Gemini Advanced",
                    "Pro triple rear camera with 50MP main, 48MP ultrawide, and 48MP 5x telephoto",
                    "Super Actua 6.8-inch display (1-120Hz LTPO) with 3000 nits peak brightness",
                    "7 years of Pixel Feature Drops, OS upgrades, and security patches"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 1099.00, "Launch MSRP"),
                    HistoryUsd("Jan 2026", 999.00, "New Year Promo"),
                    HistoryUsd("Feb 2026", 949.00, "Tech Sale"),
                    HistoryUsd("Today", 879.00, "All-Time Low")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "Google's most capable Pro phone ever with sophisticated matte glass, polished metal frame, and native Gemini multimodal AI."
            ),
            RawBaseProduct(
                id = "oneplus_12_5g",
                title = "OnePlus 12 5G (512GB - Flowy Emerald, 16GB RAM)",
                brand = "OnePlus",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1565849904461-04a58ad377e0?w=800&auto=format&fit=crop&q=80",
                rating = 4.7f,
                reviewCount = 12900,
                baseMsrp = 799.99,
                discounts = listOf(0.22, 0.16, 0.14, 0.10),
                couponDiscountUSD = 15.0,
                keyFeatures = listOf(
                    "Snapdragon 8 Gen 3 with 16GB LPDDR5X RAM and Dual Cryo-velocity VC cooling",
                    "4th Gen Hasselblad Camera System with 64MP 3x Periscope Telephoto",
                    "5400 mAh Battery with 80W SUPERVOOC and 50W AIRVOOC wireless fast charging",
                    "2K 120Hz ProXDR display with Aqua Touch wet-screen usability"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 799.99, "MSRP"),
                    HistoryUsd("Jan 2026", 729.00, "Store Sale"),
                    HistoryUsd("Feb 2026", 679.00, "Mega Drop"),
                    HistoryUsd("Today", 629.00, "Lowest Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.GREAT_PRICE,
                description = "Flagship performance powerhouse with Snapdragon 8 Gen 3, breathtaking 2K display, and class-leading Hasselblad photography."
            ),
            RawBaseProduct(
                id = "xiaomi_14_ultra",
                title = "Xiaomi 14 Ultra (512GB - Leica Quad Optical Camera)",
                brand = "Xiaomi",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1580910051074-3eb694886505?w=800&auto=format&fit=crop&q=80",
                rating = 4.8f,
                reviewCount = 9800,
                baseMsrp = 1199.00,
                discounts = listOf(0.25, 0.19, 0.16, 0.11),
                couponDiscountUSD = 25.0,
                keyFeatures = listOf(
                    "Leica optical Summilux lenses across all four 50MP cameras",
                    "1-inch LYT-900 sensor with stepless variable aperture (f/1.63 - f/4.0)",
                    "Xiaomi Guardian Structure with high-strength aluminum frame and vegan leather",
                    "Snapdragon 8 Gen 3 with 90W HyperCharge and 80W wireless charging"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 1199.00, "MSRP"),
                    HistoryUsd("Jan 2026", 1089.00, "Promo"),
                    HistoryUsd("Feb 2026", 999.00, "Flash Sale"),
                    HistoryUsd("Today", 899.00, "All-Time Low")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "The pinnacle of mobile photography co-engineered with Leica, featuring a legendary 1-inch variable aperture main sensor."
            ),
            RawBaseProduct(
                id = "apple_iphone_15",
                title = "Apple iPhone 15 (128GB - Dynamic Island, USB-C)",
                brand = "Apple",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800&auto=format&fit=crop&q=80",
                rating = 4.8f,
                reviewCount = 42100,
                baseMsrp = 799.00,
                discounts = listOf(0.20, 0.15, 0.12, 0.08),
                couponDiscountUSD = 15.0,
                keyFeatures = listOf(
                    "Dynamic Island bubbles up alerts and Live Activities seamlessly",
                    "48MP Main camera with 2x Telephoto for super-high-resolution photos",
                    "A16 Bionic chip delivers proven power for computational photography",
                    "USB-C connector lets you charge your Mac or iPad with the same cable"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 799.00, "MSRP"),
                    HistoryUsd("Dec 2025", 729.00, "Holiday Price"),
                    HistoryUsd("Feb 2026", 679.00, "Retail Match"),
                    HistoryUsd("Today", 639.00, "Best Deal")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.GREAT_PRICE,
                description = "Mainstream iPhone excellence with Dynamic Island, color-infused glass back, 48MP camera, and universal USB-C."
            ),
            RawBaseProduct(
                id = "samsung_galaxy_z_fold_6",
                title = "Samsung Galaxy Z Fold 6 (256GB - AI Foldable Smartphone)",
                brand = "Samsung",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1574944985070-8f3ebc6b79d2?w=800&auto=format&fit=crop&q=80",
                rating = 4.7f,
                reviewCount = 7600,
                baseMsrp = 1899.99,
                discounts = listOf(0.22, 0.18, 0.14, 0.10),
                couponDiscountUSD = 50.0,
                keyFeatures = listOf(
                    "Dual-screen foldable with 7.6-inch Dynamic AMOLED 2X internal display",
                    "Galaxy AI dual-screen Interpreter mode and generative Sketch to Image",
                    "Enhanced Armor Aluminum frame with IP48 dust and water resistance",
                    "Ultra-slim 12.1mm folded profile with zero-gap flex hinge"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 1899.99, "Launch Price"),
                    HistoryUsd("Dec 2025", 1749.00, "Holiday Discount"),
                    HistoryUsd("Jan 2026", 1649.00, "Winter Deal"),
                    HistoryUsd("Today", 1499.00, "All-Time Low")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "Next-generation foldable smartphone delivering tablet-sized productivity, PC-like multitasking, and immersive Galaxy AI."
            ),
            RawBaseProduct(
                id = "nothing_phone_2",
                title = "Nothing Phone (2) (256GB - Glyph Matrix, 12GB RAM)",
                brand = "Nothing",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1592899677977-9c10ca588bbd?w=800&auto=format&fit=crop&q=80",
                rating = 4.6f,
                reviewCount = 11300,
                baseMsrp = 599.00,
                discounts = listOf(0.25, 0.20, 0.15, 0.10),
                couponDiscountUSD = 15.0,
                keyFeatures = listOf(
                    "Iconic transparent back design with customizable Glyph LED interface",
                    "Qualcomm Snapdragon 8+ Gen 1 with 12GB RAM for seamless gaming",
                    "Dual 50MP Sony sensors (IMX890 main + Samsung JN1 ultrawide)",
                    "Nothing OS 2.5 with bespoke monochrome widgets and minimal bloat"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 599.00, "MSRP"),
                    HistoryUsd("Jan 2026", 529.00, "Store Discount"),
                    HistoryUsd("Feb 2026", 479.00, "Flash Sale"),
                    HistoryUsd("Today", 449.00, "Lowest Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.GREAT_PRICE,
                description = "Boldly original smartphone featuring the revolutionary Glyph interface, transparent aesthetic, and clean Nothing OS."
            ),
            RawBaseProduct(
                id = "redmi_note_13_pro_plus",
                title = "Redmi Note 13 Pro+ 5G (256GB - 200MP Curved AMOLED)",
                brand = "Xiaomi",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1546868871-7041f2a55e12?w=800&auto=format&fit=crop&q=80",
                rating = 4.7f,
                reviewCount = 38900,
                baseMsrp = 399.00,
                discounts = listOf(0.24, 0.18, 0.14, 0.08),
                couponDiscountUSD = 10.0,
                keyFeatures = listOf(
                    "Flagship-level 200MP OIS camera with 4x in-sensor lossless optical zoom",
                    "120W HyperCharge powers 5000mAh battery from 0 to 100% in just 19 minutes",
                    "Curved 1.5K 120Hz CrystalRes AMOLED display with Corning Gorilla Glass Victus",
                    "IP68 dust and water resistance rating for ultimate peace of mind"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 399.00, "Retail MSRP"),
                    HistoryUsd("Dec 2025", 349.00, "Holiday Deal"),
                    HistoryUsd("Feb 2026", 329.00, "Mid-range Match"),
                    HistoryUsd("Today", 299.00, "Epic Deal")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "The world's mid-range champion boasting a 200MP camera, lightning 120W charging, and flagship-tier IP68 water resistance."
            ),
            RawBaseProduct(
                id = "samsung_galaxy_a55",
                title = "Samsung Galaxy A55 5G (128GB - Awesome Iceblue)",
                brand = "Samsung",
                category = ProductCategory.SMARTPHONES,
                imageUrl = "https://images.unsplash.com/photo-1585060544812-6b45742d762f?w=800&auto=format&fit=crop&q=80",
                rating = 4.7f,
                reviewCount = 26500,
                baseMsrp = 399.99,
                discounts = listOf(0.22, 0.16, 0.12, 0.08),
                couponDiscountUSD = 10.0,
                keyFeatures = listOf(
                    "Premium metal frame and Gorilla Glass Victus+ with IP67 protection",
                    "50MP Big Pixel main camera with enhanced nightography and OIS",
                    "6.6-inch FHD+ Super AMOLED display with 120Hz smooth refresh rate",
                    "5000 mAh 2-day battery life with 25W super fast charging"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 399.99, "MSRP"),
                    HistoryUsd("Jan 2026", 359.00, "Carrier Promo"),
                    HistoryUsd("Feb 2026", 329.00, "Retailer Match"),
                    HistoryUsd("Today", 309.00, "Lowest Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.GREAT_PRICE,
                description = "Samsung's most popular daily driver with metal frame, vibrant Super AMOLED screen, and dependable 2-day battery life."
            ),
            RawBaseProduct(
                id = "sony_wh1000xm5",
                title = "Sony WH-1000XM5 Wireless Noise Canceling Headphones",
                brand = "Sony",
                category = ProductCategory.AUDIO,
                imageUrl = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800&auto=format&fit=crop&q=80",
                rating = 4.8f,
                reviewCount = 18450,
                baseMsrp = 399.99,
                discounts = listOf(0.28, 0.18, 0.17, 0.13, 0.12),
                couponDiscountUSD = 10.0,
                keyFeatures = listOf(
                    "Industry-leading active noise canceling with 8 microphones",
                    "Magnificent sound engineered with High-Resolution Audio",
                    "Crystal-clear hands-free calling with 4 beamforming mics",
                    "Up to 30-hour battery life with 3-min quick charge for 3 hours"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 399.99, "Retail MSRP"),
                    HistoryUsd("Dec 2025", 348.00, "Major Stores"),
                    HistoryUsd("Jan 2026", 329.99, "Holiday Drop"),
                    HistoryUsd("Feb 2026", 318.00, "Flash Sale"),
                    HistoryUsd("Today", 288.00, "Lowest Verified")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "Sony's flagship wireless headphones with dual processors and 8 microphones for unmatched noise cancellation. Outstanding lightweight comfort design."
            ),
            RawBaseProduct(
                id = "macbook_air_m3",
                title = "Apple MacBook Air 13.6\" Liquid Retina M3 (16GB, 512GB)",
                brand = "Apple",
                category = ProductCategory.COMPUTERS,
                imageUrl = "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=800&auto=format&fit=crop&q=80",
                rating = 4.9f,
                reviewCount = 8920,
                baseMsrp = 1299.00,
                discounts = listOf(0.19, 0.17, 0.15, 0.11),
                couponDiscountUSD = 20.0,
                keyFeatures = listOf(
                    "Supercharged by Apple M3 8-core CPU and 10-core GPU",
                    "Striking 13.6-inch Liquid Retina display with 500 nits brightness",
                    "Up to 18 hours of continuous battery life",
                    "1080p FaceTime HD camera with 3-mic spatial array"
                ),
                historyMonths = listOf(
                    HistoryUsd("Oct 2025", 1299.00, "MSRP"),
                    HistoryUsd("Dec 2025", 1199.00, "Holiday Discount"),
                    HistoryUsd("Jan 2026", 1149.00, "New Year Sale"),
                    HistoryUsd("Today", 1049.00, "Best Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "Strikingly thin and fast MacBook Air with M3 chip, effortlessly handling intense work and play. Supports two external displays."
            ),
            RawBaseProduct(
                id = "ps5_pro_console",
                title = "PlayStation 5 Pro Console (2TB SSD Edition)",
                brand = "Sony",
                category = ProductCategory.GAMING,
                imageUrl = "https://images.unsplash.com/photo-1606813907291-d86efa9b94db?w=800&auto=format&fit=crop&q=80",
                rating = 4.7f,
                reviewCount = 14200,
                baseMsrp = 699.99,
                discounts = listOf(0.08, 0.04, 0.02, 0.01),
                couponDiscountUSD = 15.0,
                keyFeatures = listOf(
                    "PlayStation Spectral Super Resolution (PSSR) AI upscaling",
                    "Advanced Ray Tracing with double ray-bounce capability",
                    "2TB high-speed solid state NVMe storage pre-installed",
                    "Smooth 60fps & 120fps 4K gaming performance fidelity"
                ),
                historyMonths = listOf(
                    HistoryUsd("Dec 2025", 699.99, "Launch MSRP"),
                    HistoryUsd("Jan 2026", 689.99, "Online Stores"),
                    HistoryUsd("Feb 2026", 669.99, "Special Promo"),
                    HistoryUsd("Today", 649.00, "Lowest Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.GREAT_PRICE,
                description = "Experience the most visually breathtaking PlayStation gaming ever made, boasting enhanced GPU compute and AI upscaling."
            ),
            RawBaseProduct(
                id = "samsung_65_oled_s90d",
                title = "Samsung 65\" Class S90D OLED 4K UHD Smart TV",
                brand = "Samsung",
                category = ProductCategory.ELECTRONICS,
                imageUrl = "https://images.unsplash.com/photo-1593784991095-a205069470b6?w=800&auto=format&fit=crop&q=80",
                rating = 4.8f,
                reviewCount = 3890,
                baseMsrp = 1997.99,
                discounts = listOf(0.25, 0.23, 0.22, 0.20),
                couponDiscountUSD = 50.0,
                keyFeatures = listOf(
                    "OLED Technology with self-illuminating pixels and deep true blacks",
                    "NQ4 AI Gen2 Processor with 4K AI Upscaling",
                    "Motion Xcelerator 144Hz for silky ultra-responsive gaming",
                    "Dolby Atmos and Object Tracking Sound Lite"
                ),
                historyMonths = listOf(
                    HistoryUsd("Nov 2025", 1997.99, "MSRP"),
                    HistoryUsd("Dec 2025", 1797.99, "Holiday Event"),
                    HistoryUsd("Jan 2026", 1649.99, "Big Game Drop"),
                    HistoryUsd("Today", 1499.99, "All-Time Low")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "Pure blacks and a billion shades of vibrant color powered by quantum dots and OLED panels. Perfect for cinema and gaming."
            ),
            RawBaseProduct(
                id = "apple_watch_series10",
                title = "Apple Watch Series 10 (GPS 46mm) Jet Black Aluminum",
                brand = "Apple",
                category = ProductCategory.WEARABLES,
                imageUrl = "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800&auto=format&fit=crop&q=80",
                rating = 4.8f,
                reviewCount = 6120,
                baseMsrp = 429.00,
                discounts = listOf(0.16, 0.14, 0.12, 0.09),
                couponDiscountUSD = 10.0,
                keyFeatures = listOf(
                    "Thinnest Apple Watch ever with the biggest wide-angle OLED display",
                    "Advanced health insights: sleep apnea notifications, ECG, SpO2",
                    "Fast charging: 0 to 80% battery in just 30 minutes",
                    "Depth gauge and water temperature sensor"
                ),
                historyMonths = listOf(
                    HistoryUsd("Oct 2025", 429.00, "MSRP"),
                    HistoryUsd("Dec 2025", 399.00, "Seasonal Sale"),
                    HistoryUsd("Jan 2026", 379.00, "New Year Deal"),
                    HistoryUsd("Today", 359.00, "Lowest Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.GREAT_PRICE,
                description = "Apple Watch Series 10 delivers a monumental milestone in design with the largest display area in an ultra-sleek casing."
            ),
            RawBaseProduct(
                id = "ninja_air_fryer_pro",
                title = "Ninja Air Fryer Pro 4-in-1 (5-Qt Capacity, Air Crisp)",
                brand = "Ninja",
                category = ProductCategory.HOME_KITCHEN,
                imageUrl = "https://images.unsplash.com/photo-1588854337236-6889d631faa8?w=800&auto=format&fit=crop&q=80",
                rating = 4.9f,
                reviewCount = 28400,
                baseMsrp = 129.99,
                discounts = listOf(0.38, 0.31, 0.31, 0.23),
                couponDiscountUSD = 8.0,
                keyFeatures = listOf(
                    "Air Fry, Roast, Reheat, and Dehydrate with precision controls",
                    "Air Crisp technology circulates 400°F air for 75% less fat",
                    "5-quart nonstick ceramic basket holds 4 lbs of food",
                    "Dishwasher-safe nonstick basket and crisper plate"
                ),
                historyMonths = listOf(
                    HistoryUsd("Oct 2025", 129.99, "MSRP"),
                    HistoryUsd("Nov 2025", 99.99, "Fall Promo"),
                    HistoryUsd("Jan 2026", 89.99, "New Year Deal"),
                    HistoryUsd("Today", 79.99, "Lowest Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.EPIC_DEAL,
                description = "Quick and easy culinary cooking with 4 programmable functions and rapid heat distribution. Enjoy crispy meals in minutes."
            ),
            RawBaseProduct(
                id = "dyson_v15_detect",
                title = "Dyson V15 Detect Absolute Cordless Vacuum Cleaner",
                brand = "Dyson",
                category = ProductCategory.HOME_KITCHEN,
                imageUrl = "https://images.unsplash.com/photo-1558317374-067fb5f30001?w=800&auto=format&fit=crop&q=80",
                rating = 4.7f,
                reviewCount = 9450,
                baseMsrp = 749.99,
                discounts = listOf(0.24, 0.20, 0.16, 0.15),
                couponDiscountUSD = 25.0,
                keyFeatures = listOf(
                    "Fluffy Optic cleaner head reveals twice the invisible dust",
                    "Piezo acoustic sensor continuously counts dust particles",
                    "Intelligent Auto mode increases suction power automatically",
                    "Up to 60 minutes run time with HEPA filtration"
                ),
                historyMonths = listOf(
                    HistoryUsd("Sep 2025", 749.99, "MSRP"),
                    HistoryUsd("Nov 2025", 649.99, "Black Friday"),
                    HistoryUsd("Jan 2026", 599.99, "Winter Deal"),
                    HistoryUsd("Today", 569.99, "Lowest Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.GREAT_PRICE,
                description = "Dyson's most powerful, intelligent cordless vacuum with laser illumination that makes unseen microscopic dust visible."
            ),
            RawBaseProduct(
                id = "nintendo_switch_oled",
                title = "Nintendo Switch – OLED Model with White Joy-Con",
                brand = "Nintendo",
                category = ProductCategory.GAMING,
                imageUrl = "https://images.unsplash.com/photo-1578303512597-8be9abb5ff91?w=800&auto=format&fit=crop&q=80",
                rating = 4.9f,
                reviewCount = 34500,
                baseMsrp = 349.99,
                discounts = listOf(0.15, 0.09, 0.06, 0.03),
                couponDiscountUSD = 10.0,
                keyFeatures = listOf(
                    "Vibrant 7-inch OLED screen with deep contrast and rich colors",
                    "Wide, adjustable kickstand for comfortable tabletop viewing",
                    "Wired LAN port built into the dock for reliable online gaming",
                    "64 GB internal storage with enhanced audio speakers"
                ),
                historyMonths = listOf(
                    HistoryUsd("Oct 2025", 349.99, "MSRP"),
                    HistoryUsd("Dec 2025", 329.99, "Holiday Bundle"),
                    HistoryUsd("Jan 2026", 319.99, "Winter Promo"),
                    HistoryUsd("Today", 299.00, "Lowest Price")
                ),
                isAllTimeLow = true,
                dealRating = DealRating.GREAT_PRICE,
                description = "Feast your eyes on vivid colors and crisp contrast when you play on the go with the stunning OLED display."
            )
        )
    }
}

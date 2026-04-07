package com.gideongeny.scrollable.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("data/2.5/weather")
    suspend fun getCurrentWeather(
        @Query("lat") latitude: Double,
        @Query("lon") longitude: Double,
        @Query("units") units: String = "metric",
        @Query("appid") apiKey: String
    ): OpenWeatherResponse

    companion object {
        const val BASE_URL = "https://api.openweathermap.org/"
    }
}

data class OpenWeatherResponse(
    val weather: List<OpenWeatherCondition>,
    val main: OpenWeatherMain,
    val wind: OpenWeatherWind
)

data class OpenWeatherCondition(
    val id: Int,
    val main: String,
    val description: String,
    val icon: String
)

data class OpenWeatherMain(
    val temp: Double,
    val feels_like: Double,
    val humidity: Int
)

data class OpenWeatherWind(
    val speed: Double // In metric, it's meter/sec
)

// Global cities — 10 per continent + historically significant cities
data class WeatherCity(
    val name: String,
    val country: String,
    val emoji: String,
    val latitude: Double,
    val longitude: Double,
    val imageUrl: String = "https://loremflickr.com/400/300/${name},city,skyline/all"
)

val GLOBAL_CITIES = listOf(
    WeatherCity("Cairo", "Egypt", "🇪🇬", 30.0444, 31.2357, "https://upload.wikimedia.org/wikipedia/commons/thumb/7/72/Cairo_Opera_House%2C_Al_Hurriyah_Park_and_the_Nile_river_%2814797782354%29.jpg/330px-Cairo_Opera_House%2C_Al_Hurriyah_Park_and_the_Nile_river_%2814797782354%29.jpg"),
    WeatherCity("Lagos", "Nigeria", "🇳🇬", 6.5244, 3.3792, "https://upload.wikimedia.org/wikipedia/commons/thumb/f/f4/Tafa_Balewa_Square_%28Onikan%29_in_Lagos._Nigeria.jpg/330px-Tafa_Balewa_Square_%28Onikan%29_in_Lagos._Nigeria.jpg"),
    WeatherCity("Johannesburg", "South Africa", "🇿🇦", -26.2041, 28.0473, "https://upload.wikimedia.org/wikipedia/commons/thumb/9/95/Johannesburg_skyline_2017.jpg/330px-Johannesburg_skyline_2017.jpg"),
    WeatherCity("Nairobi", "Kenya", "🇰🇪", -1.2921, 36.8219, "https://upload.wikimedia.org/wikipedia/commons/thumb/b/be/Nairobi_skyline_from_Gem_Hotel.jpg/330px-Nairobi_skyline_from_Gem_Hotel.jpg"),
    WeatherCity("Casablanca", "Morocco", "🇲🇦", 33.5731, -7.5898, "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6c/Casa_finance_city_6_%28cropped%29.jpg/330px-Casa_finance_city_6_%28cropped%29.jpg"),
    WeatherCity("Addis Ababa", "Ethiopia", "🇪🇹", 9.032, 38.742, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2c/Addis_in_night.jpg/330px-Addis_in_night.jpg"),
    WeatherCity("Accra", "Ghana", "🇬🇭", 5.6037, -0.187, "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0a/Acca.jpg/330px-Acca.jpg"),
    WeatherCity("Dar es Salaam", "Tanzania", "🇹🇿", -6.7924, 39.2083, "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8c/St_Joseph%27s_Catholic_Cathedral_%2834895613805%29.jpg/330px-St_Joseph%27s_Catholic_Cathedral_%2834895613805%29.jpg"),
    WeatherCity("Tunis", "Tunisia", "🇹🇳", 36.8065, 10.1815, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/22/Minaret_et_patio_de_la_mosqu%C3%A9e_Zitouna_au_centre_de_la_M%C3%A9dina_de_Tunis.jpg/330px-Minaret_et_patio_de_la_mosqu%C3%A9e_Zitouna_au_centre_de_la_M%C3%A9dina_de_Tunis.jpg"),
    WeatherCity("Kigali", "Rwanda", "🇷🇼", -1.9441, 30.0619, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2d/High_Angle_View_Of_Kigali_City_Street_on_November_29%2C_2018._Emmanuel_Kwizera.jpg/330px-High_Angle_View_Of_Kigali_City_Street_on_November_29%2C_2018._Emmanuel_Kwizera.jpg"),
    WeatherCity("Tokyo", "Japan", "🇯🇵", 35.6762, 139.6503, "https://upload.wikimedia.org/wikipedia/commons/thumb/b/b2/Skyscrapers_of_Shinjuku_2009_January.jpg/330px-Skyscrapers_of_Shinjuku_2009_January.jpg"),
    WeatherCity("Beijing", "China", "🇨🇳", 39.9042, 116.4074, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2d/Skyline_of_Beijing_CBD_with_B-5906_approaching_%2820211016171955%29_%281%29.jpg/330px-Skyline_of_Beijing_CBD_with_B-5906_approaching_%2820211016171955%29_%281%29.jpg"),
    WeatherCity("Mumbai", "India", "🇮🇳", 19.076, 72.8777, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/27/%E0%A6%93%E0%A6%B0%E0%A6%B2%E0%A6%BF%E0%A6%B0_%E0%A6%97%E0%A6%97%E0%A6%A8%E0%A6%B0%E0%A7%88%E0%A6%96%E0%A6%BF%E0%A6%95_%E0%A6%A6%E0%A7%83%E0%A6%B6%E0%A7%8D%E0%A6%AF.jpg/330px-%E0%A6%93%E0%A6%B0%E0%A6%B2%E0%A6%BF%E0%A6%B0_%E0%A6%97%E0%A6%97%E0%A6%A8%E0%A6%B0%E0%A7%88%E0%A6%96%E0%A6%BF%E0%A6%95_%E0%A6%A6%E0%A7%83%E0%A6%B6%E0%A7%8D%E0%A6%AF.jpg"),
    WeatherCity("Dubai", "UAE", "🇦🇪", 25.2048, 55.2708, "https://upload.wikimedia.org/wikipedia/en/thumb/c/c7/Burj_Khalifa_2021.jpg/330px-Burj_Khalifa_2021.jpg"),
    WeatherCity("Singapore", "Singapore", "🇸🇬", 1.3521, 103.8198, "https://upload.wikimedia.org/wikipedia/commons/thumb/4/48/Flag_of_Singapore.svg/330px-Flag_of_Singapore.svg.png"),
    WeatherCity("Seoul", "South Korea", "🇰🇷", 37.5665, 126.978, "https://upload.wikimedia.org/wikipedia/commons/thumb/3/30/%EC%A4%91%ED%99%94%EC%A0%84%EC%9D%98_%EB%82%AE.jpg/330px-%EC%A4%91%ED%99%94%EC%A0%84%EC%9D%98_%EB%82%AE.jpg"),
    WeatherCity("Bangkok", "Thailand", "🇹🇭", 13.7563, 100.5018, "https://upload.wikimedia.org/wikipedia/commons/thumb/0/02/Bangkok_Montage_2024_2.jpg/330px-Bangkok_Montage_2024_2.jpg"),
    WeatherCity("Istanbul", "Turkey", "🇹🇷", 41.0082, 28.9784, "https://upload.wikimedia.org/wikipedia/commons/thumb/c/cb/Historical_peninsula_and_modern_skyline_of_Istanbul.jpg/330px-Historical_peninsula_and_modern_skyline_of_Istanbul.jpg"),
    WeatherCity("Riyadh", "Saudi Arabia", "🇸🇦", 24.7136, 46.6753, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/20/Riyadh_Skyline.jpg/330px-Riyadh_Skyline.jpg"),
    WeatherCity("Jakarta", "Indonesia", "🇮🇩", -6.2088, 106.8456, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/2d/Bundaran_Hotel_Indonesia_%282025%29.jpg/330px-Bundaran_Hotel_Indonesia_%282025%29.jpg"),
    WeatherCity("London", "UK", "🇬🇧", 51.5074, -0.1278, "https://upload.wikimedia.org/wikipedia/commons/thumb/6/67/London_Skyline_%28125508655%29.jpeg/330px-London_Skyline_%28125508655%29.jpeg"),
    WeatherCity("Paris", "France", "🇫🇷", 48.8566, 2.3522, "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4b/La_Tour_Eiffel_vue_de_la_Tour_Saint-Jacques%2C_Paris_ao%C3%BBt_2014_%282%29.jpg/330px-La_Tour_Eiffel_vue_de_la_Tour_Saint-Jacques%2C_Paris_ao%C3%BBt_2014_%282%29.jpg"),
    WeatherCity("Berlin", "Germany", "🇩🇪", 52.52, 13.405, "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1a/Blue_Hour_in_Berlin.jpg/330px-Blue_Hour_in_Berlin.jpg"),
    WeatherCity("Rome", "Italy", "🇮🇹", 41.9028, 12.4964, "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7e/Trevi_Fountain%2C_Rome%2C_Italy_2_-_May_2007.jpg/330px-Trevi_Fountain%2C_Rome%2C_Italy_2_-_May_2007.jpg"),
    WeatherCity("Madrid", "Spain", "🇪🇸", 40.4168, -3.7038, "https://upload.wikimedia.org/wikipedia/commons/thumb/1/14/Madrid_-_Sky_Bar_360%C2%BA_%28Hotel_Riu_Plaza_Espa%C3%B1a%29%2C_vistas_19.jpg/330px-Madrid_-_Sky_Bar_360%C2%BA_%28Hotel_Riu_Plaza_Espa%C3%B1a%29%2C_vistas_19.jpg"),
    WeatherCity("Moscow", "Russia", "🇷🇺", 55.7558, 37.6173, "https://upload.wikimedia.org/wikipedia/commons/thumb/8/85/Saint_Basil%27s_Cathedral_and_the_Red_Square.jpg/330px-Saint_Basil%27s_Cathedral_and_the_Red_Square.jpg"),
    WeatherCity("Amsterdam", "Netherlands", "🇳🇱", 52.3676, 4.9041, "https://upload.wikimedia.org/wikipedia/commons/thumb/5/57/Imagen_de_los_canales_conc%C3%A9ntricos_en_%C3%81msterdam.png/330px-Imagen_de_los_canales_conc%C3%A9ntricos_en_%C3%81msterdam.png"),
    WeatherCity("Zurich", "Switzerland", "🇨🇭", 47.3769, 8.5417, "https://upload.wikimedia.org/wikipedia/commons/thumb/a/af/Altstadt_Z%C3%BCrich_2015.jpg/330px-Altstadt_Z%C3%BCrich_2015.jpg"),
    WeatherCity("Vienna", "Austria", "🇦🇹", 48.2082, 16.3738, "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5b/Schoenbrunn_philharmoniker_2012.jpg/330px-Schoenbrunn_philharmoniker_2012.jpg"),
    WeatherCity("Athens", "Greece", "🇬🇷", 37.9838, 23.7275, "https://upload.wikimedia.org/wikipedia/commons/thumb/7/74/Monastiraki_Square_and_Acropolis_in_Athens_%2844149181684%29.jpg/330px-Monastiraki_Square_and_Acropolis_in_Athens_%2844149181684%29.jpg"),
    WeatherCity("New York City", "USA", "🇺🇸", 40.7128, -74.006, "https://upload.wikimedia.org/wikipedia/commons/thumb/7/7a/View_of_Empire_State_Building_from_Rockefeller_Center_New_York_City_dllu_%28cropped%29.jpg/330px-View_of_Empire_State_Building_from_Rockefeller_Center_New_York_City_dllu_%28cropped%29.jpg"),
    WeatherCity("Los Angeles", "USA", "🇺🇸", 34.0522, -118.2437, "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5a/Hollywood_Sign_%28Zuschnitt%29.jpg/330px-Hollywood_Sign_%28Zuschnitt%29.jpg"),
    WeatherCity("Chicago", "USA", "🇺🇸", 41.8781, -87.6298, "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a5/Chicago_River_ferry_b.jpg/330px-Chicago_River_ferry_b.jpg"),
    WeatherCity("Toronto", "Canada", "🇨🇦", 43.6532, -79.3832, "https://upload.wikimedia.org/wikipedia/commons/thumb/1/1c/Toronto_Skyline_from_Snake_Island%2C_February_28_2026_%2808%29.jpg/330px-Toronto_Skyline_from_Snake_Island%2C_February_28_2026_%2808%29.jpg"),
    WeatherCity("Mexico City", "Mexico", "🇲🇽", 19.4326, -99.1332, "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4f/Sobrevuelos_CDMX_HJ2A4913_%2825514321687%29_%28cropped%29.jpg/330px-Sobrevuelos_CDMX_HJ2A4913_%2825514321687%29_%28cropped%29.jpg"),
    WeatherCity("Miami", "USA", "🇺🇸", 25.7617, -80.1918, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/25/Villa_Vizcaya_20110228.jpg/330px-Villa_Vizcaya_20110228.jpg"),
    WeatherCity("Vancouver", "Canada", "🇨🇦", 49.2827, -123.1207, "https://upload.wikimedia.org/wikipedia/commons/thumb/5/57/Concord_Pacific_Master_Plan_Area.jpg/330px-Concord_Pacific_Master_Plan_Area.jpg"),
    WeatherCity("Havana", "Cuba", "🇨🇺", 23.1136, -82.3666, "https://upload.wikimedia.org/wikipedia/commons/thumb/1/12/DJI_0197_crp_wiki.jpg/330px-DJI_0197_crp_wiki.jpg"),
    WeatherCity("Washington, D.C.", "USA", "🇺🇸", 38.9072, -77.0369, "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e4/12-07-13-washington-by-RalfR-08.jpg/330px-12-07-13-washington-by-RalfR-08.jpg"),
    WeatherCity("Houston", "USA", "🇺🇸", 29.7604, -95.3698, "https://upload.wikimedia.org/wikipedia/commons/thumb/a/a3/Texas_medical_center.jpg/330px-Texas_medical_center.jpg"),
    WeatherCity("São Paulo", "Brazil", "🇧🇷", -23.5505, -46.6333, "https://upload.wikimedia.org/wikipedia/commons/thumb/7/73/Marginal_Pinheiros_e_Jockey_Club.jpg/330px-Marginal_Pinheiros_e_Jockey_Club.jpg"),
    WeatherCity("Buenos Aires", "Argentina", "🇦🇷", -34.6037, -58.3816, "https://upload.wikimedia.org/wikipedia/commons/thumb/e/ea/Avenida_9_de_Julio%2C_Buenos_Aires_%2840089810910%29.jpg/330px-Avenida_9_de_Julio%2C_Buenos_Aires_%2840089810910%29.jpg"),
    WeatherCity("Bogotá", "Colombia", "🇨🇴", 4.711, -74.0721, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/20/Bogota%2C_Colombia_%2836668708290%29.jpg/330px-Bogota%2C_Colombia_%2836668708290%29.jpg"),
    WeatherCity("Lima", "Peru", "🇵🇪", -12.0464, -77.0428, "https://upload.wikimedia.org/wikipedia/commons/thumb/b/bf/Sanisidroskyscrapers.jpg/330px-Sanisidroskyscrapers.jpg"),
    WeatherCity("Santiago", "Chile", "🇨🇱", -33.4489, -70.6693, "https://upload.wikimedia.org/wikipedia/commons/thumb/2/21/Palacio_de_La_Moneda_-_miguelreflex.jpg/330px-Palacio_de_La_Moneda_-_miguelreflex.jpg"),
    WeatherCity("Caracas", "Venezuela", "🇻🇪", 10.4806, -66.9036, "https://upload.wikimedia.org/wikipedia/commons/thumb/b/bd/Caracas_desde_el_%C3%A1vila.jpg/330px-Caracas_desde_el_%C3%A1vila.jpg"),
    WeatherCity("Montevideo", "Uruguay", "🇺🇾", -34.9011, -56.1645, "https://upload.wikimedia.org/wikipedia/commons/thumb/5/59/PALACIO_LEGISLATIVO_01.JPG/330px-PALACIO_LEGISLATIVO_01.JPG"),
    WeatherCity("Quito", "Ecuador", "🇪🇨", -0.1807, -78.4678, "https://upload.wikimedia.org/wikipedia/commons/thumb/5/5b/FACHADA_ASAMBLEA_NACIONAL._QUITO%2C_20_DE_FEBRERO_2020._01.jpg/330px-FACHADA_ASAMBLEA_NACIONAL._QUITO%2C_20_DE_FEBRERO_2020._01.jpg"),
    WeatherCity("Rio de Janeiro", "Brazil", "🇧🇷", -22.9068, -43.1729, "https://upload.wikimedia.org/wikipedia/commons/thumb/9/98/Cidade_Maravilhosa.jpg/330px-Cidade_Maravilhosa.jpg"),
    WeatherCity("Medellín", "Colombia", "🇨🇴", 6.2518, -75.5636, "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e4/El_Poblado_Medell%C3%ADn.jpg/330px-El_Poblado_Medell%C3%ADn.jpg"),
    WeatherCity("Sydney", "Australia", "🇦🇺", -33.8688, 151.2093, "https://upload.wikimedia.org/wikipedia/commons/thumb/5/53/Sydney_Opera_House_and_Harbour_Bridge_Dusk_%282%29_2019-06-21.jpg/330px-Sydney_Opera_House_and_Harbour_Bridge_Dusk_%282%29_2019-06-21.jpg"),
    WeatherCity("Melbourne", "Australia", "🇦🇺", -37.8136, 144.9631, "https://upload.wikimedia.org/wikipedia/commons/thumb/1/19/Melburnian_Skyline.jpg/330px-Melburnian_Skyline.jpg"),
    WeatherCity("Auckland", "New Zealand", "🇳🇿", -36.8509, 174.7645, "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c9/Auckland_skyline_-_May_2024_%282%29.jpg/330px-Auckland_skyline_-_May_2024_%282%29.jpg"),
    WeatherCity("Brisbane", "Australia", "🇦🇺", -27.4698, 153.0251, "https://upload.wikimedia.org/wikipedia/commons/thumb/0/0f/Brisbane_CBD_seen_from_Kangaroo_Point%2C_2024%2C_01_%282%29.jpg/330px-Brisbane_CBD_seen_from_Kangaroo_Point%2C_2024%2C_01_%282%29.jpg"),
    WeatherCity("Perth", "Australia", "🇦🇺", -31.9505, 115.8605, "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3e/Perth_CBD_skyline_from_State_War_Memorial_Lookout%2C_2023%2C_04_b.jpg/330px-Perth_CBD_skyline_from_State_War_Memorial_Lookout%2C_2023%2C_04_b.jpg"),
    WeatherCity("Wellington", "New Zealand", "🇳🇿", -41.2866, 174.7756, "https://upload.wikimedia.org/wikipedia/commons/thumb/3/32/Seddon_Statue_in_Parliament_Grounds.jpg/330px-Seddon_Statue_in_Parliament_Grounds.jpg"),
    WeatherCity("Suva", "Fiji", "🇫🇯", -18.1416, 178.4415, "https://upload.wikimedia.org/wikipedia/commons/thumb/5/53/Suva%2C_Fiji_77.jpg/330px-Suva%2C_Fiji_77.jpg"),
    WeatherCity("Port Moresby", "Papua NG", "🇵🇬", -9.4438, 147.1803, "https://upload.wikimedia.org/wikipedia/commons/thumb/6/6a/Port_Moresby_Town2_Mschlauch.jpg/330px-Port_Moresby_Town2_Mschlauch.jpg"),
    WeatherCity("Honiara", "Solomon Is.", "🇸🇧", -9.4319, 160.0561, "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3a/Honiara_View.jpg/330px-Honiara_View.jpg"),
    WeatherCity("Nuku'alofa", "Tonga", "🇹🇴", -21.1393, -175.2049, "https://upload.wikimedia.org/wikipedia/commons/thumb/9/94/Royal_Palace%2C_Nuku%27alofa%2C_Nov_18.jpg/330px-Royal_Palace%2C_Nuku%27alofa%2C_Nov_18.jpg"),
    WeatherCity("Jerusalem", "Israel", "🇮🇱", 31.7683, 35.2137, "https://upload.wikimedia.org/wikipedia/commons/thumb/9/94/%D7%94%D7%9E%D7%A6%D7%95%D7%93%D7%94_%D7%91%D7%9C%D7%99%D7%9C%D7%94.jpg/330px-%D7%94%D7%9E%D7%A6%D7%95%D7%93%D7%94_%D7%91%D7%9C%D7%99%D7%9C%D7%94.jpg"),
    WeatherCity("Baghdad", "Iraq", "🇮🇶", 33.3152, 44.3661, "https://upload.wikimedia.org/wikipedia/commons/thumb/4/4b/5628442718_b10fc2c47f_o.jpg/330px-5628442718_b10fc2c47f_o.jpg"),
    WeatherCity("Kyoto", "Japan", "🇯🇵", 35.0116, 135.7681, "https://upload.wikimedia.org/wikipedia/commons/thumb/3/3c/Kiyomizu.jpg/330px-Kiyomizu.jpg"),
    WeatherCity("Machu Picchu", "Peru", "🇵🇪", -13.1631, -72.545, "https://upload.wikimedia.org/wikipedia/commons/thumb/b/bb/Machu_Picchu%2C_2023_%28012%29.jpg/330px-Machu_Picchu%2C_2023_%28012%29.jpg"),
    WeatherCity("Kathmandu", "Nepal", "🇳🇵", 27.7172, 85.324, "https://upload.wikimedia.org/wikipedia/commons/thumb/3/35/Kathmandu-Durbar_Square-06-Mahavishnu-Kuh-Vishnu-Pratapamalla-Jagannath-2007-gje.jpg/330px-Kathmandu-Durbar_Square-06-Mahavishnu-Kuh-Vishnu-Pratapamalla-Jagannath-2007-gje.jpg"),
    WeatherCity("Timbuktu", "Mali", "🇲🇱", 16.7666, -3.0026, "https://upload.wikimedia.org/wikipedia/commons/thumb/6/67/Donkeys%2C_Timbuktu.jpg/330px-Donkeys%2C_Timbuktu.jpg"),
    WeatherCity("Luxor", "Egypt", "🇪🇬", 25.6872, 32.6396, "https://upload.wikimedia.org/wikipedia/commons/thumb/3/35/LuxorHotelsIbnWalidSt.jpg/330px-LuxorHotelsIbnWalidSt.jpg"),
    WeatherCity("Petra", "Jordan", "🇯🇴", 30.3285, 35.4444, "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e8/Al_Deir_Petra.JPG/330px-Al_Deir_Petra.JPG"),
    WeatherCity("Samarkand", "Uzbekistan", "🇺🇿", 39.627, 66.975, "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8c/RegistanSquare_Samarkand.jpg/330px-RegistanSquare_Samarkand.jpg"),
)

// OpenWeather icon mapping to emojis
fun openWeatherToEmoji(iconCode: String): String = when {
    iconCode.startsWith("01") -> "☀️"  // clear sky
    iconCode.startsWith("02") -> "🌤️"  // few clouds
    iconCode.startsWith("03") -> "☁️"  // scattered clouds
    iconCode.startsWith("04") -> "☁️"  // broken clouds
    iconCode.startsWith("09") -> "🌧️"  // shower rain
    iconCode.startsWith("10") -> "🌦️"  // rain
    iconCode.startsWith("11") -> "⛈️"  // thunderstorm
    iconCode.startsWith("13") -> "❄️"  // snow
    iconCode.startsWith("50") -> "🌫️"  // mist
    else -> "🌡️"
}

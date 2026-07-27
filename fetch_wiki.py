import urllib.request
import json
import re
import urllib.parse
import os

cities = [
    # Africa
    ("Cairo", "Egypt", "🇪🇬", 30.0444, 31.2357),
    ("Lagos", "Nigeria", "🇳🇬", 6.5244, 3.3792),
    ("Johannesburg", "South Africa", "🇿🇦", -26.2041, 28.0473),
    ("Nairobi", "Kenya", "🇰🇪", -1.2921, 36.8219),
    ("Casablanca", "Morocco", "🇲🇦", 33.5731, -7.5898),
    ("Addis Ababa", "Ethiopia", "🇪🇹", 9.0320, 38.7420),
    ("Accra", "Ghana", "🇬🇭", 5.6037, -0.1870),
    ("Dar es Salaam", "Tanzania", "🇹🇿", -6.7924, 39.2083),
    ("Tunis", "Tunisia", "🇹🇳", 36.8065, 10.1815),
    ("Kigali", "Rwanda", "🇷🇼", -1.9441, 30.0619),

    # Asia
    ("Tokyo", "Japan", "🇯🇵", 35.6762, 139.6503),
    ("Beijing", "China", "🇨🇳", 39.9042, 116.4074),
    ("Mumbai", "India", "🇮🇳", 19.0760, 72.8777),
    ("Dubai", "UAE", "🇦🇪", 25.2048, 55.2708),
    ("Singapore", "Singapore", "🇸🇬", 1.3521, 103.8198),
    ("Seoul", "South Korea", "🇰🇷", 37.5665, 126.9780),
    ("Bangkok", "Thailand", "🇹🇭", 13.7563, 100.5018),
    ("Istanbul", "Turkey", "🇹🇷", 41.0082, 28.9784),
    ("Riyadh", "Saudi Arabia", "🇸🇦", 24.7136, 46.6753),
    ("Jakarta", "Indonesia", "🇮🇩", -6.2088, 106.8456),

    # Europe
    ("London", "UK", "🇬🇧", 51.5074, -0.1278),
    ("Paris", "France", "🇫🇷", 48.8566, 2.3522),
    ("Berlin", "Germany", "🇩🇪", 52.5200, 13.4050),
    ("Rome", "Italy", "🇮🇹", 41.9028, 12.4964),
    ("Madrid", "Spain", "🇪🇸", 40.4168, -3.7038),
    ("Moscow", "Russia", "🇷🇺", 55.7558, 37.6173),
    ("Amsterdam", "Netherlands", "🇳🇱", 52.3676, 4.9041),
    ("Zurich", "Switzerland", "🇨🇭", 47.3769, 8.5417),
    ("Vienna", "Austria", "🇦🇹", 48.2082, 16.3738),
    ("Athens", "Greece", "🇬🇷", 37.9838, 23.7275),

    # North America
    ("New York City", "USA", "🇺🇸", 40.7128, -74.0060),
    ("Los Angeles", "USA", "🇺🇸", 34.0522, -118.2437),
    ("Chicago", "USA", "🇺🇸", 41.8781, -87.6298),
    ("Toronto", "Canada", "🇨🇦", 43.6532, -79.3832),
    ("Mexico City", "Mexico", "🇲🇽", 19.4326, -99.1332),
    ("Miami", "USA", "🇺🇸", 25.7617, -80.1918),
    ("Vancouver", "Canada", "🇨🇦", 49.2827, -123.1207),
    ("Havana", "Cuba", "🇨🇺", 23.1136, -82.3666),
    ("Washington, D.C.", "USA", "🇺🇸", 38.9072, -77.0369),
    ("Houston", "USA", "🇺🇸", 29.7604, -95.3698),

    # South America
    ("São Paulo", "Brazil", "🇧🇷", -23.5505, -46.6333),
    ("Buenos Aires", "Argentina", "🇦🇷", -34.6037, -58.3816),
    ("Bogotá", "Colombia", "🇨🇴", 4.7110, -74.0721),
    ("Lima", "Peru", "🇵🇪", -12.0464, -77.0428),
    ("Santiago", "Chile", "🇨🇱", -33.4489, -70.6693),
    ("Caracas", "Venezuela", "🇻🇪", 10.4806, -66.9036),
    ("Montevideo", "Uruguay", "🇺🇾", -34.9011, -56.1645),
    ("Quito", "Ecuador", "🇪🇨", -0.1807, -78.4678),
    ("Rio de Janeiro", "Brazil", "🇧🇷", -22.9068, -43.1729),
    ("Medellín", "Colombia", "🇨🇴", 6.2518, -75.5636),

    # Oceania
    ("Sydney", "Australia", "🇦🇺", -33.8688, 151.2093),
    ("Melbourne", "Australia", "🇦🇺", -37.8136, 144.9631),
    ("Auckland", "New Zealand", "🇳🇿", -36.8509, 174.7645),
    ("Brisbane", "Australia", "🇦🇺", -27.4698, 153.0251),
    ("Perth", "Australia", "🇦🇺", -31.9505, 115.8605),
    ("Wellington", "New Zealand", "🇳🇿", -41.2866, 174.7756),
    ("Suva", "Fiji", "🇫🇯", -18.1416, 178.4415),
    ("Port Moresby", "Papua NG", "🇵🇬", -9.4438, 147.1803),
    ("Honiara", "Solomon Is.", "🇸🇧", -9.4319, 160.0561),
    ("Nuku'alofa", "Tonga", "🇹🇴", -21.1393, -175.2049),

    # Historic
    ("Jerusalem", "Israel", "🇮🇱", 31.7683, 35.2137),
    ("Baghdad", "Iraq", "🇮🇶", 33.3152, 44.3661),
    ("Kyoto", "Japan", "🇯🇵", 35.0116, 135.7681),
    ("Machu Picchu", "Peru", "🇵🇪", -13.1631, -72.5450),
    ("Kathmandu", "Nepal", "🇳🇵", 27.7172, 85.3240),
    ("Timbuktu", "Mali", "🇲🇱", 16.7666, -3.0026),
    ("Luxor", "Egypt", "🇪🇬", 25.6872, 32.6396),
    ("Petra", "Jordan", "🇯🇴", 30.3285, 35.4444),
    ("Samarkand", "Uzbekistan", "🇺🇿", 39.6270, 66.9750)
]

output_file = "C:/Users/mukht/Desktop/Android/Scrollable-master/new_cities.txt"

def get_image(city_name):
    query = urllib.parse.quote(city_name)
    url = f"https://en.wikipedia.org/api/rest_v1/page/summary/{query}"
    
    req = urllib.request.Request(url, headers={'User-Agent': 'VividNews/1.0'})
    try:
        with urllib.request.urlopen(req) as response:
            data = json.loads(response.read().decode())
            if 'thumbnail' in data:
                return data['thumbnail']['source']
            else:
                return f"https://loremflickr.com/400/300/{query}"
    except Exception as e:
        return f"https://loremflickr.com/400/300/{query}"

lines = []
for name, country, emoji, lat, lon in cities:
    img = get_image(name)
    line = f'    WeatherCity("{name}", "{country}", "{emoji}", {lat}, {lon}, "{img}"),'
    lines.append(line)
    
with open(output_file, 'w', encoding='utf-8') as f:
    f.write("val GLOBAL_CITIES = listOf(\n")
    f.write("\n".join(lines))
    f.write("\n)\n")
print(f"Done. Wrote to {output_file}")

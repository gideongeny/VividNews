import os
import urllib.request
import json

domains = {
    "aljazeera_en": "aljazeera.com",
    "bbc_news": "bbc.co.uk",
    "cnn_intl": "cnn.com",
    "bloomberg": "bloomberg.com",
    "sky_news": "sky.com",
    "dw_news": "dw.com",
    "france24_en": "france24.com",
    "cgtn": "cgtn.com",
    "rt_news": "rt.com",
    "euronews": "euronews.com",
    "fox_news": "foxnews.com",
    "cbs_news": "cbsnews.com",
    "nbc_news": "nbcnews.com",
    "abc_news": "abcnews.go.com",
    "cnn_us": "cnn.com",
    "newsmax": "newsmax.com",
    "telemundo": "telemundo.com",
    "pbs_news": "pbs.org",
    "france24_fr": "france24.com",
    "dw_europe": "dw.com",
    "trt_world": "trtworld.com",
    "ntv_turkey": "ntv.com.tr",
    "rainews": "rai.it",
    "rfi_world": "rfi.fr",
    "aljazeera_africa": "aljazeera.com",
    "rfi_africa": "rfi.fr",
    "dw_africa": "dw.com",
    "france24_africa": "france24.com",
    "africanews": "africanews.com",
    "bbc_africa": "bbc.co.uk",
    "channels_ng": "channelstv.com",
    "cgtn_africa": "cgtn.com",
    "nhk_world": "nhk.or.jp",
    "arirang_korea": "arirang.com",
    "ndtv_india": "ndtv.com",
    "al_arabiya": "alarabiya.net",
    "trt_arabic": "trtworld.com",
    "aljazeera_arabic": "aljazeera.com",
    "press_tv": "presstv.com",
    "abc_australia": "abc.net.au",
    "sky_aus": "skynews.com.au",
    "nz_news": "tvnz.co.nz",
}

podcasts = {
    "bbc_global": "bbc.co.uk",
    "npr_news": "npr.org",
    "sky_radio": "sky.com",
    "lbc_news": "lbc.co.uk",
    "abc_news_radio": "abcnews.go.com",
    "cbs_news_radio": "cbsnews.com",
    "fox_news_radio": "foxnews.com",
    "bloomberg_radio": "bloomberg.com",
    "wsj_podcast": "wsj.com",
    "cnbc_podcast": "cnbc.com",
    "citizen_radio": "citizen.digital",
    "nation_fm": "nation.africa",
    "radio_maisha": "standardmedia.co.ke",
    "voa_africa": "voaafrica.com",
    "bbc_africa_today": "bbc.co.uk",
    "sabc_news": "sabcnews.com",
    "channel_africa": "channelafrica.co.za",
    "france_inter": "franceinter.fr",
    "dw_podcast": "dw.com",
    "rfi_radio": "rfi.fr",
    "rai_radio": "rai.it",
    "cadenaser": "cadenaser.com",
    "abc_australia_radio": "abc.net.au",
    "rnz_national": "rnz.co.nz",
    "aljazeera_podcast": "aljazeera.com",
    "nhk_radio": "nhk.or.jp",
    "cna_radio": "channelnewsasia.com"
}

# We will use Google's Favicon API which is extremely reliable, returns high-res icons if available.
# Another alternative: DuckDuckGo favicon API (https://icons.duckduckgo.com/ip3/domain.ico)
# Let's use Google Favicon API (https://www.google.com/s2/favicons?domain={domain}&sz=256)

os.makedirs("app/src/main/assets/logos", exist_ok=True)

def fetch_logos(item_dict):
    for key, domain in item_dict.items():
        url = f"https://www.google.com/s2/favicons?domain={domain}&sz=256"
        filepath = f"app/src/main/assets/logos/{key}.png"
        try:
            req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
            with urllib.request.urlopen(req) as response:
                data = response.read()
                with open(filepath, "wb") as f:
                    f.write(data)
            print(f"Downloaded {key}.png")
        except Exception as e:
            print(f"Failed {key}: {e}")

fetch_logos(domains)
fetch_logos(podcasts)

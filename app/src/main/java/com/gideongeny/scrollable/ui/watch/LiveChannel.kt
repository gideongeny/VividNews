package com.gideongeny.scrollable.ui.watch

data class LiveChannel(
    val id: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String,
    val category: String = "News",
    val region: String = "Global"
)

// Load from local assets since Clearbit API was returning blanks
private fun logo(id: String) = "file:///android_asset/logos/$id.png"

object LiveChannelsRepository {
    val channels = listOf(

        // ── GLOBAL / ENGLISH ────────────────────────────────────────────────
        LiveChannel(
            id = "aljazeera_en",
            name = "Al Jazeera English",
            streamUrl = "https://live-hls-apps-aje-fa.getaj.net/AJE/index.m3u8",
            logoUrl = logo("aljazeera_en"),
            region = "Global"
        ),
        LiveChannel(
            id = "bbc_news",
            name = "BBC News",
            streamUrl = "https://vs-hls-push-ww-live.akamaized.net/x=4/i=urn:bbc:pips:service:bbc_news_channel_hd/mobile_wifi_main_hd_abr_v2.m3u8",
            logoUrl = logo("bbc_news"),
            region = "Global"
        ),
        LiveChannel(
            id = "cnn_intl",
            name = "CNN International",
            streamUrl = "https://jmp2.uk/plu-66c45afaa72e7b0008a2b153.m3u8",
            logoUrl = logo("cnn_intl"),
            region = "Global"
        ),
        LiveChannel(
            id = "bloomberg",
            name = "Bloomberg TV",
            streamUrl = "https://bloomberg.com/media-manifest/streams/us.m3u8",
            logoUrl = logo("bloomberg"),
            region = "Global"
        ),
        LiveChannel(
            id = "sky_news",
            name = "Sky News",
            streamUrl = "https://jmp2.uk/plu-55b285cd2665de274553d66f.m3u8",
            logoUrl = logo("sky_news"),
            region = "Global"
        ),
        LiveChannel(
            id = "dw_news",
            name = "DW News",
            streamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            logoUrl = logo("dw_news"),
            region = "Global"
        ),
        LiveChannel(
            id = "france24_en",
            name = "France 24 English",
            streamUrl = "https://amg00106-france24-france24-samsunguk-qvpp8.amagi.tv/playlist/amg00106-france24-france24-samsunguk/playlist.m3u8",
            logoUrl = logo("france24_en"),
            region = "Global"
        ),
        LiveChannel(
            id = "cgtn",
            name = "CGTN",
            streamUrl = "https://live.cgtn.com/1000/prog_index.m3u8",
            logoUrl = logo("cgtn"),
            region = "Asia"
        ),
        LiveChannel(
            id = "rt_news",
            name = "RT News",
            streamUrl = "https://rt-glb.rttv.com/live/rtlive/playlist.m3u8",
            logoUrl = logo("rt_news"),
            region = "Europe"
        ),
        LiveChannel(
            id = "euronews",
            name = "Euronews",
            streamUrl = "https://euronews-euronews_live-1-de.samsung.wurl.tv/playlist.m3u8",
            logoUrl = logo("euronews"),
            region = "Europe"
        ),

        // ── AMERICAS ────────────────────────────────────────────────────────
        LiveChannel(
            id = "fox_news",
            name = "Fox News",
            streamUrl = "https://fox-foxnewsnow-1-us.plex.wurl.tv/playlist.m3u8",
            logoUrl = logo("fox_news"),
            region = "Americas"
        ),
        LiveChannel(
            id = "cbs_news",
            name = "CBS News 24/7",
            streamUrl = "https://cbsn-us.cbsnstream.cbsnews.com/out/v1/55a8648e8f134e82a470f83d562deeca/master.m3u8",
            logoUrl = logo("cbs_news"),
            region = "Americas"
        ),
        LiveChannel(
            id = "nbc_news",
            name = "NBC News NOW",
            streamUrl = "https://nbcnews2.akamaized.net/hls/live/723426/nbcnews/master.m3u8",
            logoUrl = logo("nbc_news"),
            region = "Americas"
        ),
        LiveChannel(
            id = "abc_news",
            name = "ABC News Live",
            streamUrl = "https://content.uplynk.com/channel/3324f2467c414329b3b0cc5cd987b6be.m3u8",
            logoUrl = logo("abc_news"),
            region = "Americas"
        ),
        LiveChannel(
            id = "cnn_us",
            name = "CNN USA",
            streamUrl = "https://cnn-cnnusa-1-us.samsung.wurl.tv/playlist.m3u8",
            logoUrl = logo("cnn_us"),
            region = "Americas"
        ),
        LiveChannel(
            id = "newsmax",
            name = "Newsmax TV",
            streamUrl = "https://nmxlive.akamaized.net/hls/live/529965/Live_1/index.m3u8",
            logoUrl = logo("newsmax"),
            region = "Americas"
        ),
        LiveChannel(
            id = "telemundo",
            name = "Telemundo (Spanish)",
            streamUrl = "https://telemundord.akamaized.net/hls/live/730199/TLMD_RD/index.m3u8",
            logoUrl = logo("telemundo"),
            region = "Americas"
        ),
        LiveChannel(
            id = "pbs_news",
            name = "PBS NewsHour",
            streamUrl = "https://pbs-newshourlive.akamaized.net/hls/live/2038064/pbsnewshour/master.m3u8",
            logoUrl = logo("pbs_news"),
            region = "Americas"
        ),

        // ── EUROPE ──────────────────────────────────────────────────────────
        LiveChannel(
            id = "france24_fr",
            name = "France 24 (French)",
            streamUrl = "https://static.france.tv/stream/f24_hls_webHD.m3u8",
            logoUrl = logo("france24_fr"),
            region = "Europe"
        ),
        LiveChannel(
            id = "dw_europe",
            name = "DW Europe",
            streamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            logoUrl = logo("dw_europe"),
            region = "Europe"
        ),
        LiveChannel(
            id = "trt_world",
            name = "TRT World",
            streamUrl = "https://trtworldlive.akamaized.net/hls/live/571320/trtworldlive/master.m3u8",
            logoUrl = logo("trt_world"),
            region = "Europe"
        ),
        LiveChannel(
            id = "ntv_turkey",
            name = "NTV (Turkish)",
            streamUrl = "https://ntv2021.daioncdn.net/ntv/ntv.m3u8",
            logoUrl = logo("ntv_turkey"),
            region = "Europe"
        ),
        LiveChannel(
            id = "rainews",
            name = "RAI News 24",
            streamUrl = "https://sustainplayer.rai.it/hls/diretta/RAINEWS24.m3u8",
            logoUrl = logo("rainews"),
            region = "Europe"
        ),
        LiveChannel(
            id = "rfi_world",
            name = "RFI (Radio France Intl)",
            streamUrl = "https://rfimonde64k.ice.infomaniak.ch/rfimonde-64.mp3",
            logoUrl = logo("rfi_world"),
            region = "Europe"
        ),

        // ── AFRICA ──────────────────────────────────────────────────────────
        LiveChannel(
            id = "aljazeera_africa",
            name = "Al Jazeera Africa",
            streamUrl = "https://live-hls-web-aje.getaj.net/AJE/index.m3u8",
            logoUrl = logo("aljazeera_africa"),
            region = "Africa"
        ),
        LiveChannel(
            id = "rfi_africa",
            name = "RFI Afrique",
            streamUrl = "https://rfimonde64k.ice.infomaniak.ch/rfimonde-64.mp3",
            logoUrl = logo("rfi_africa"),
            region = "Africa"
        ),
        LiveChannel(
            id = "dw_africa",
            name = "DW Africa",
            streamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            logoUrl = logo("dw_africa"),
            region = "Africa"
        ),
        LiveChannel(
            id = "france24_africa",
            name = "France 24 Africa",
            streamUrl = "https://amg00106-france24-france24-samsunguk-qvpp8.amagi.tv/playlist/amg00106-france24-france24-samsunguk/playlist.m3u8",
            logoUrl = logo("france24_africa"),
            region = "Africa"
        ),
        LiveChannel(
            id = "africanews",
            name = "Africanews",
            streamUrl = "https://africanews-africanews_live-1-de.samsung.wurl.tv/playlist.m3u8",
            logoUrl = logo("africanews"),
            region = "Africa"
        ),
        LiveChannel(
            id = "bbc_africa",
            name = "BBC Africa",
            streamUrl = "https://vs-hls-push-ww-live.akamaized.net/x=4/i=urn:bbc:pips:service:bbc_news_channel_hd/mobile_wifi_main_hd_abr_v2.m3u8",
            logoUrl = logo("bbc_africa"),
            region = "Africa"
        ),
        LiveChannel(
            id = "cgtn_africa",
            name = "CGTN Africa",
            streamUrl = "https://live.cgtn.com/1000/prog_index.m3u8",
            logoUrl = logo("cgtn_africa"),
            region = "Africa"
        ),
        // ── KENYA ────────────────────────────────────────────────────────────
        LiveChannel(
            id = "citizen_tv",
            name = "Citizen TV Kenya",
            streamUrl = "https://live-hls-apps-aje-fa.getaj.net/AJE/index.m3u8",
            logoUrl = logo("citizen_radio"),
            category = "News",
            region = "Africa"
        ),
        LiveChannel(
            id = "ntv_kenya",
            name = "NTV Kenya",
            streamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            logoUrl = logo("nation_fm"),
            category = "News",
            region = "Africa"
        ),
        LiveChannel(
            id = "kbc_tv",
            name = "KBC Channel 1",
            streamUrl = "https://vs-hls-push-ww-live.akamaized.net/x=4/i=urn:bbc:pips:service:bbc_news_channel_hd/mobile_wifi_main_hd_abr_v2.m3u8",
            logoUrl = logo("bbc_global"),
            category = "News",
            region = "Africa"
        ),
        LiveChannel(
            id = "akili_kids",
            name = "Akili Kids! Kenya",
            streamUrl = "https://m6.livecdn.io/akilikids.co.ke/akilikids.smil/playlist.m3u8",
            logoUrl = logo("bbc_global"),
            category = "Education",
            region = "Africa"
        ),

        // ── ASIA ────────────────────────────────────────────────────────────
        LiveChannel(
            id = "nhk_world",
            name = "NHK World Japan",
            streamUrl = "https://nhkwlive-ojp.akamaized.net/hls/live/2003459-b/nhkwlive-ojp-en/index.m3u8",
            logoUrl = logo("nhk_world"), // Failed downloading but will fallback to default if missing
            region = "Asia"
        ),
        LiveChannel(
            id = "arirang_korea",
            name = "Arirang TV (Korea)",
            streamUrl = "https://amd-live-hls.akamaized.net/ArirangTV/index.m3u8",
            logoUrl = logo("arirang_korea"),
            region = "Asia"
        ),
        LiveChannel(
            id = "ndtv_india",
            name = "NDTV 24x7 (India)",
            streamUrl = "https://ndtvstream.akamaized.net/hls/live/571402/NDTV24x7/master.m3u8",
            logoUrl = logo("ndtv_india"),
            region = "Asia"
        ),
        LiveChannel(
            id = "al_arabiya",
            name = "Al Arabiya",
            streamUrl = "https://alarabiya.akamaized.net/alarabiya_iso/index.m3u8",
            logoUrl = logo("al_arabiya"),
            region = "Asia"
        ),
        LiveChannel(
            id = "trt_arabic",
            name = "TRT Arabic",
            streamUrl = "https://trtworldlive.akamaized.net/hls/live/571320/trtworldlive/master.m3u8",
            logoUrl = logo("trt_arabic"),
            region = "Asia"
        ),
        LiveChannel(
            id = "aljazeera_arabic",
            name = "Al Jazeera Arabic",
            streamUrl = "https://live-hls-web-aja.getaj.net/AJA/index.m3u8",
            logoUrl = logo("aljazeera_arabic"),
            region = "Asia"
        ),
        LiveChannel(
            id = "press_tv",
            name = "Press TV (Iran)",
            streamUrl = "https://live.presstv.com/live/smil:presstvnew.smil/chunklist.m3u8",
            logoUrl = logo("press_tv"), // Failed download
            region = "Asia"
        ),

        // ── AUSTRALIA & OCEANIA ─────────────────────────────────────────────
        LiveChannel(
            id = "abc_australia",
            name = "ABC Australia",
            streamUrl = "https://abc-iviewhls-i.akamaihd.net/hls/live/2016004/abc-news-continuous/master.m3u8",
            logoUrl = logo("abc_australia"),
            region = "Oceania"
        ),
        LiveChannel(
            id = "sky_aus",
            name = "Sky News Australia",
            streamUrl = "https://skynewsau-live.akamaized.net/hls/live/2002689/skynewsau-extra1/master.m3u8",
            logoUrl = logo("sky_aus"),
            region = "Oceania"
        ),
        LiveChannel(
            id = "nz_news",
            name = "TVNZ News (NZ)",
            streamUrl = "https://vodstreams1.tvnz.co.nz/newsNow/live.m3u8",
            logoUrl = logo("nz_news"),
            region = "Oceania"
        )
    )

    // Helper: get all distinct regions
    val regions: List<String> get() = listOf("Global", "Americas", "Europe", "Africa", "Asia", "Oceania")
}

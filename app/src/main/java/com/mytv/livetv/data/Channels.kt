package com.mytv.livetv.data

/**
 * Hardcoded channel catalogue.
 *
 * Stream + logo URLs were taken from the public iptv-org project
 * (https://github.com/iptv-org/iptv) country/category .m3u playlists:
 *   - Bangladesh channels  -> countries/bd.m3u
 *   - Star Jalsha / Zee Bangla / Sony / Sangeet Bangla / Star Sports -> countries/in.m3u
 *   - BBC News             -> countries/uk.m3u
 *
 * NOTE ON CNN INTERNATIONAL: it is not present as a public stream in iptv-org,
 * so it is added only as a placeholder with an empty streamUrl. The player
 * detects the empty URL and shows "Channel unavailable" instead of crashing.
 *
 * IPTV streams change/expire over time. If a channel stops working, update its
 * streamUrl here from the latest iptv-org playlist.
 */
object Channels {

    // Section names, kept as constants so UI + player use identical strings.
    const val CAT_BD = "Bangladesh"
    const val CAT_INDIA = "Indian Entertainment"
    const val CAT_SPORTS = "Sports"
    const val CAT_NEWS = "News"

    /** Order of category sections shown on the Home Grid (top to bottom). */
    val CATEGORY_ORDER = listOf(CAT_BD, CAT_INDIA, CAT_SPORTS, CAT_NEWS)

    /**
     * The flat, ordered channel list. The Player screen cycles this whole list
     * with D-pad Up/Down (NOT limited to a single category), in this exact order.
     */
    val ALL: List<Channel> = listOf(

        // ---------------- Bangladesh ----------------
        Channel("bd_aamar", "Aamar Bangla", CAT_BD, "https://jiotvimages.cdn.jio.com/dare_images/images/Amaar_Bangla.png", "https://app.ncare.live/c3VydmVyX8RpbEU9Mi8xNy8yMDE0GIDU6RgzQ6NTAgdEoaeFzbF92YWxIZTO0U0ezN1IzMyfvcGVMZEJCTEFWeVN3PTOmdFsaWRtaW51aiPhnPTI/amarbanglatv.stream/playlist.m3u8"),
        Channel("bd_ananda", "Ananda TV", CAT_BD, "https://i.imgur.com/jkbo7Qe.png", "https://bozztv.com/rongo/rongo-AnandaTV/index.m3u8"),
        Channel("bd_asian", "Asian TV", CAT_BD, "https://i.imgur.com/k2adSjA.png", "https://tvsen6.aynaott.com/asiantv/index.m3u8"),
        Channel("bd_atnbangla", "ATN Bangla", CAT_BD, "https://i.imgur.com/K1HmMRz.png", "https://tvsen5.aynaott.com/atnbangla/index.m3u8"),
        Channel("bd_atnnews", "ATN News", CAT_BD, "https://i.imgur.com/4qZQKjo.png", "https://bozztv.com/rongo/rongo-ATNNews/index.m3u8"),
        Channel("bd_atnmusic", "ATN Music", CAT_BD, "https://www.jagobd.com/wp-content/uploads/2015/12/atnmusic.jpg", "https://app.ncare.live/c3VydmVyX8RpbEU9Mi8xNy8yMDE0GIDU6RgzQ6NTAgdEoaeFzbF92YWxIZTO0U0ezN1IzMyfvcGVMZEJCTEFWeVN3PTOmdFsaWRtaW51aiPhnPTI/atnmusic.stream/playlist.m3u8"),
        Channel("bd_banglatv", "Bangla TV", CAT_BD, "https://i.imgur.com/DLGjTfI.png", "https://tvsen6.aynaott.com/banglatv/index.m3u8"),
        Channel("bd_banglavision", "Bangla Vision", CAT_BD, "https://i.imgur.com/nCWgp38.png", "https://owrcovcrpy.gpcdn.net/bpk-tv/1715/output/index.m3u8"),
        Channel("bd_bijoy", "Bijoy TV", CAT_BD, "https://i.imgur.com/Faetm0C.png", "https://tvsen6.aynaott.com/bijoytv/index.m3u8"),
        Channel("bd_boishakhi", "Boishakhi TV", CAT_BD, "https://i.imgur.com/gxL05Y4.png", "https://tvsen6.aynaott.com/boishakhitv/index.m3u8"),
        Channel("bd_btv", "BTV National", CAT_BD, "https://i.imgur.com/5OE2FDt.png", "https://owrcovcrpy.gpcdn.net/bpk-tv/1709/output/1709.m3u8"),
        Channel("bd_btvnews", "BTV News", CAT_BD, "https://i.imgur.com/5OE2FDt.png", "https://tvsen6.aynaott.com/BTVNews/index.m3u8"),
        Channel("bd_channel9", "Channel 9", CAT_BD, "https://i.imgur.com/Xf5YuoE.png", "https://owrcovcrpy.gpcdn.net/bpk-tv/1729/output/index.m3u8"),
        Channel("bd_channel24", "Channel 24", CAT_BD, "https://i.imgur.com/4JLkaF7.png", "https://bozztv.com/rongo/rongo-Channel24HD/index.m3u8"),
        Channel("bd_channeli", "Channel i", CAT_BD, "https://i.imgur.com/X0JJlOX.png", "https://owrcovcrpy.gpcdn.net/bpk-tv/1723/output/index.m3u8"),
        Channel("bd_dbc", "DBC News", CAT_BD, "https://i.imgur.com/Qbt6q4z.png", "https://owrcovcrpy.gpcdn.net/bpk-tv/1728/output/index.m3u8"),
        Channel("bd_deepto", "Deepto TV", CAT_BD, "https://i.imgur.com/F62GUqS.png", "https://owrcovcrpy.gpcdn.net/bpk-tv/1711/output/index.m3u8"),
        Channel("bd_desh", "Desh TV", CAT_BD, "https://i.imgur.com/ItrZok1.png", "https://bozztv.com/rongo/rongo-DeshTV/index.m3u8"),
        Channel("bd_duronto", "Duronto TV", CAT_BD, "https://i.imgur.com/gXsddRK.png", "https://trs1.aynaott.com/duronto/index.m3u8"),
        Channel("bd_ekattor", "Ekattor TV", CAT_BD, "https://i.imgur.com/zoLwwUK.png", "https://owrcovcrpy.gpcdn.net/bpk-tv/1705/output/1705.m3u8"),
        Channel("bd_ekhon", "Ekhon TV", CAT_BD, "https://i.imgur.com/tRrDh6z.png", "https://tplay.live/out/bangladesh/ekhontv.index.m3u8"),
        Channel("bd_ekushey", "Ekushey TV", CAT_BD, "https://i.imgur.com/lRpkGHj.png", "https://tvsen6.aynaott.com/etv/index.m3u8"),
        Channel("bd_gazi", "Gazi TV", CAT_BD, "https://i.imgur.com/2Lzhiq6.png", "http://tvn1.chowdhury-shaheb.com/gazitv/index.m3u8"),
        Channel("bd_global", "Global TV", CAT_BD, "https://i.imgur.com/oe0pq1R.png", "https://tvsen6.aynaott.com/globaltvhd/index.m3u8"),
        Channel("bd_green", "Green TV", CAT_BD, "https://www.jagobd.com/wp-content/uploads/2022/12/green-tv.jpg", "https://app.ncare.live/c3VydmVyX8RpbEU9Mi8xNy8yMDE0GIDU6RgzQ6NTAgdEoaeFzbF92YWxIZTO0U0ezN1IzMyfvcGVMZEJCTEFWeVN3PTOmdFsaWRtaW51aiPhnPTI2/greentv.stream/live-orgin/greentv.stream/playlist.m3u8"),
        Channel("bd_independent", "Independent TV", CAT_BD, "https://i.imgur.com/POXFhGN.png", "https://bozztv.com/rongo/rongo-IndependentTV/index.m3u8"),
        Channel("bd_jamuna", "Jamuna TV", CAT_BD, "https://www.jamuna.tv/wp-content/themes/jtv-news/img/logo.png", "https://bozztv.com/rongo/rongo-JamunaTelevision/index.m3u8"),
        Channel("bd_maasranga", "Maasranga TV", CAT_BD, "https://i.imgur.com/uVZJMed.png", "https://owrcovcrpy.gpcdn.net/bpk-tv/1722/output/index.m3u8"),
        Channel("bd_mohona", "Mohona TV", CAT_BD, "https://i.imgur.com/E6doEWH.png", "https://bozztv.com/rongo/rongo-MohonaTV/index.m3u8"),
        Channel("bd_mytv", "My TV", CAT_BD, "https://i.imgur.com/475qK5T.png", "https://tvsen6.aynaott.com/mytv/index.m3u8"),
        Channel("bd_news24", "News 24", CAT_BD, "https://i.imgur.com/fkTHh75.png", "https://bozztv.com/rongo/rongo-News24HD/index.m3u8"),
        Channel("bd_ntv", "NTV", CAT_BD, "https://i.imgur.com/l75bDTx.png", "https://owrcovcrpy.gpcdn.net/bpk-tv/1716/output/index.m3u8"),
        Channel("bd_rtv", "RTV", CAT_BD, "https://i.imgur.com/yu8ugqt.png", "https://bozztv.com/rongo/rongo-RTV/index.m3u8"),
        Channel("bd_satv", "SA TV", CAT_BD, "https://i.imgur.com/tL9kxxB.png", "https://tvsen6.aynaott.com/satv/index.m3u8"),
        Channel("bd_sangsad", "Sangsad TV", CAT_BD, "https://i.imgur.com/jkouxLg.png", "https://bozztv.com/rongo/rongo-SangsadTV/index.m3u8"),
        Channel("bd_somoy", "Somoy News TV", CAT_BD, "https://i.imgur.com/i54AQic.png", "https://bozztv.com/rongo/rongo-somoy/index.m3u8"),
        Channel("bd_tsports", "T Sports", CAT_BD, "https://i.imgur.com/2JzlorD.png", "https://trs1.aynaott.com/tsports/index.m3u8"),

        // ---------------- Indian Entertainment ----------------
        Channel("in_starjalsha", "Star Jalsha HD", CAT_INDIA, "https://i.imgur.com/IlufzR5.png", "http://tvsen7.aynascope.net/sjhdbd/index.m3u8"),
        Channel("in_zeebangla", "Zee Bangla HD", CAT_INDIA, "https://xstreamcp-assets-msp.streamready.in/assets/LIVETV/LIVECHANNEL/LIVETV_LIVETVCHANNEL_ZEE_BANGLA/images/LOGO_HD/LOGO_HD_image.png", "http://217.20.112.199:8080/maamovies/index.m3u8"),
        Channel("in_sony", "Sony Entertainment TV", CAT_INDIA, "https://dtil.tmsimg.com/assets/s159096_ld_h15_aa.png", "http://stb-air.wasmer.app/play.php?id=LIVETV_LIVETVCHANNEL_SET_HD&pass=krish-ka&uid=gana-sunega"),
        Channel("in_sangeet", "Sangeet Bangla", CAT_INDIA, "https://ltsk-cdn.s3.eu-west-1.amazonaws.com/jumpstart/Temp_Live/cdn/HLS/Channel/transparentImages/Sangeet%20Bangla.png", "https://cdn-4.pishow.tv/live/1143/master.m3u8"),

        // ---------------- Sports ----------------
        Channel("sp_starsports1", "Star Sports 1", CAT_SPORTS, "https://i.imgur.com/E5jjKHI.png", "https://tvsen7.aynaott.com/sspts1/index.m3u8"),
        Channel("sp_starsports2", "Star Sports 2 HD", CAT_SPORTS, "https://i.imgur.com/kHerF19.png", "https://tvsen7.aynaott.com/ssport2hd/index.m3u8"),

        // ---------------- News ----------------
        Channel("news_bbc", "BBC News", CAT_NEWS, "https://xstreamcp-assets-msp.streamready.in/assets/LIVETV/LIVECHANNEL/LIVETV_LIVETVCHANNEL_BBC_NEWS/images/LOGO_HD/image.png", "http://45.153.96.44:8001"),
        // CNN International placeholder: no public iptv-org stream -> empty URL.
        Channel("news_cnn", "CNN International (not available)", CAT_NEWS, "", "")
    )

    /** Channels belonging to a category, preserving their order in [ALL]. */
    fun byCategory(category: String): List<Channel> = ALL.filter { it.category == category }

    /** Flat index of a channel in [ALL] (used to seed the player). */
    fun indexOf(channel: Channel): Int = ALL.indexOfFirst { it.id == channel.id }
}

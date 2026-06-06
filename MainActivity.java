package com.example.pincam;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import com.example.pincam.R;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;
import java.util.List;

/**
 * MapsActivity
 * Displays Google Maps centered on Quezon Province with cultural heritage pins.
 * Bottom horizontal scroll bar shows location buttons.
 * Tapping a button or marker navigates to LocationDetailActivity.
 */
public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

        private GoogleMap mGoogleMap;
        private final List<Marker> markerList = new ArrayList<>();
        private BottomSheetBehavior<LinearLayout> mBottomSheetBehavior;

        // -----------------------------------------------------------------------
        // Heritage site data – fully integrated from NHCP/NHI records
        // -----------------------------------------------------------------------
        private static final HeritageLocation[] HERITAGE_LOCATIONS = {

                // ── ATIMONAN ────────────────────────────────────────────────────
                new HeritageLocation(
                        "Atimonan Church",
                        "Church of Atimonan",
                        14.0013, 121.9214,
                        "THE FIRST CHURCH HERE AND THE TOWN WERE BURNED BY THE DUTCH IN 1640. " +
                                "THE SECOND CHURCH, BUILT OF STONE IN 1643, WAS PARTIALLY DESTROYED BY FIRE IN 1648. " +
                                "THE THIRD CHURCH, REBUILT IN 1650, LIKEWISE WAS DESTROYED BY EARTHQUAKES. " +
                                "THE PRESENT CHURCH AND THE CONVENT WERE CONSTRUCTED BETWEEN 1687 AND 1700, " +
                                "BUT WERE SERIOUSLY DAMAGED BY THE EARTHQUAKE OF AUGUST 20, 1937.",
                        new String[]{
                                "Location: Atimonan, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: House of Worship",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1939",
                                "Installed by: Philippines Historical Committee (PHC)"
                        }
                ),

                new HeritageLocation(
                        "Iskong Bantay",
                        "Iskong Bantay Defense Tower",
                        14.002781, 121.922139,
                        "THE ONLY OBSERVATION AND DEFENSE TOWER EXISTING OF THE SEVEN BUILT AROUND 1752 " +
                                "IN ATIMONAN, QUEZON (TAYABAS), TO GUARD THE SEA COAST AGAINST PIRATES. " +
                                "REPAIRED, 1948–1951 BY THE MUNICIPALITY OF ATIMONAN, NAMING IT IN MEMORY OF " +
                                "FRANCISCO TANDAS, POPULARLY CALLED ISKONG BANTAY, CHIEF DEFENDER OF THE TOWN " +
                                "IN THE RAID OF 1872.",
                        new String[]{
                                "Location: Iskong Bantay Street cor. Angeles Street, Atimonan, Quezon",
                                "Category: Buildings/Structures",
                                "Type: Structure",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1952",
                                "Installed by: Philippines Historical Committee (PHC)"
                        }
                ),

                // ── DOLORES ─────────────────────────────────────────────────────
                new HeritageLocation(
                        "Macario Sakay",
                        "Macario Sakay (1870–1907)",
                        14.032213, 121.432658,
                        "MAKABAYAN, IPINANGANAK, 1870, TONDO, MAYNILA. UMANIB SA KATIPUNAN, 1894. " +
                                "NAGING KATULONG SA PALIMBAGAN NG KATIPUNAN; NAKIPAGLABAN KASAMA NI ANDRES BONIFACIO " +
                                "SA ILANG LABANAN; ITINALAGANG PANGULO NG SESYONG DAPITAN (MAYNILA) DAHIL SA KANYANG " +
                                "KATAPATAN SA LAYUNIN NG K.K.K. NANATILING NAKIKIBAKA HANGGANG SA DUMATING ANG MGA " +
                                "AMERIKANO. NADAKIP SA KABUNDUKAN NG MORONG, 1901. PINAGKALOONAN AMNESTIYA NGUNIT " +
                                "MULING NAMUNDOK UPANG BUHAYIN ANG LAYUNIN NG KATIPUNAN NI ANDRES BONIFACIO. " +
                                "TAGAPAGTATAG AT PANGULO NG REPUBLIKA NG KATAGALUGAN NA MAY PUNONG HIMPILAN SA " +
                                "BUNDOK SAN CRISTOBAL, 1902. LUMIPAT SA KABUNDUKAN NG MORONG, AGOSTO 1903. " +
                                "BUMABA SA MAYNILA SA PAANYAYA NG GOBERNADOR HENERAL, HULYO 4, 1906; PATAKSIL NA " +
                                "DINAKIP, HULYO 17, 1906. NAMATAY, SETYEMBRE 13, 1907.",
                        new String[]{
                                "Location: Dolores, Quezon",
                                "Category: Personages",
                                "Type: Biographical Marker",
                                "Status: Level II – Historical Marker",
                                "Marker Date: March 27, 1993",
                                "Installed by: National Historical Institute (NHI)"
                        }
                ),

                // ── GENERAL NAKAR ───────────────────────────────────────────────
                new HeritageLocation(
                        "Gen. Guillermo Nakar",
                        "Guillermo Peñamante Nakar (1906–1942)",
                        14.756861, 121.621000,
                        "PINUNO NG 1ST BATALLION NG 71ST INFANTRY DIVISION NG USAFFE NA LUMABAN SA " +
                                "PUWERSANG HAPON SA HILAGANG LUZON NOONG IKALAWANG DIGMAANG PANDAIGDIG. " +
                                "ISINILANG SA BARRIO ANOLING, INFANTA, TAYABAS (NGAYO'Y QUEZON), 10 HUNYO 1906. " +
                                "NAGTAPOS SA PHILIPPINE MILITARY ACADEMY AT NAGING KAPITAN SA PHILIPPINE " +
                                "CONSTABULARY NANG SUMIKLAB ANG DIGMAAN, 1941. NADAKIP SA MINURI, JONES, ISABELA. " +
                                "TUMANGGING MAKIPAGTULUNGAN SA MGA HAPON. DINALA SA MAYNILA KUNG SAAN SIYA BINITAY, " +
                                "SETYEMBRE 1942. GINAWARAN NG RANGGONG BRIGADIER GENERAL NI PANGULONG ELPIDIO " +
                                "QUIRINO, 21 HULYO 1949. IPINANGALAN SA KANYA ANG BAGONG BAYAN NA GEN. NAKAR, " +
                                "QUEZON, 1949 AT ANG SOUTHERN LUZON COMMAND SA LUCENA BILANG KAMPO HENERAL " +
                                "GUILLERMO NAKAR.",
                        new String[]{
                                "Location: General Nakar, Quezon",
                                "Category: Personage",
                                "Type: Biographical Marker",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 10 June 2012"
                        }
                ),

                // ── GUMACA ──────────────────────────────────────────────────────
                new HeritageLocation(
                        "Gumaca Church",
                        "Ang Simbahan ng Gumaca (1582)",
                        13.92174, 122.09939,
                        "UNANG ITINAYO SA POOK NA ITO NOONG 1582 AT INILIPAT SA SILANGA, SAKOP NG PULO NG " +
                                "ALABAT NOONG 1638. SINUNOG NG MGA OLANDES NOONG 1655. MULING ITINAYO ANG SIMBAHAN " +
                                "DITO NOONG 1690 AT NATAPOS NOONG 1747. ANG GUSALI AT KOMBENTO AY INAYOS AT " +
                                "PINAGANDA NOONG 1846. KINIKILALANG PINAKAMALAKI AT PINAKAMATANDANG SIMBAHANG " +
                                "KATOLIKO SA BUONG LALAWIGAN NG TAYABAS, NGAYO'Y QUEZON.",
                        new String[]{
                                "Location: Gumaca, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: House of Worship",
                                "Status: Level II – Historical Marker",
                                "Marker Date: November 23, 1973",
                                "Installed by: National Historical Commission (NHC)",
                                "Notable: Largest and oldest Catholic church in Quezon Province"
                        }
                ),

                new HeritageLocation(
                        "Kutang San Diego",
                        "Kutang San Diego – Gumaca",
                        13.922944, 122.100278,
                        "YARI SA TINABTAB NA BATO AT MAY BUBONG NA TISA, ANG KUTANG ITO ANG TANGING " +
                                "NALALABI NA IPINATAYO NG MGA KASTILA SA PANGANGASIWA NG MGA PARING PRANSISKANO " +
                                "NOONG HULING BAHAGI NG IKA-18 SIGLO UPANG IPAGTANGGOL ANG BAYAN LABAN SA " +
                                "PAGSALAKAY NG MGA TULISANG-DAGAT. SA PAGITAN NG DALAWANG MUOG, SI P. FRANCISCO " +
                                "COSTA AY NAGPATAYO NOONG 1850 NG MATIBAY NA PADER NA YARI SA APOG AT BATO UPANG " +
                                "IPAGSANGGALANG ANG BAYAN BUHAT SA HANGING MULA SA HILAGANG-SILANGAN.",
                        new String[]{
                                "Location: San Diego Fortress, Gumaca, Quezon",
                                "Category: Buildings/Structures",
                                "Type: Fortification",
                                "Status: Level II – Historical Marker",
                                "Marker Date: March 17, 1981",
                                "Installed by: National Historical Institute (NHI)"
                        }
                ),

                new HeritageLocation(
                        "Gumaca 400th Anniversary",
                        "Ika-400 Taong Pagdiriwang ng Pagiging Kristiyano ng Bayan ng Gumaca",
                        13.93525, 122.08428,
                        "IKA-400 TAONG PAGDIRIWANG NG PAGIGING KRISTIYANO NG BAYAN NG GUMACA. " +
                                "COMMEMORATIVE MARKER MARKING 400 YEARS OF CHRISTIANITY IN GUMACA, QUEZON.",
                        new String[]{
                                "Location: Km. 193 Maharlika Highway, Brgy. Rosario, Gumaca, Quezon",
                                "Category: Sites/Events",
                                "Type: Commemorative Marker",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1982",
                                "Installed by: National Historical Institute (NHI)"
                        }
                ),

                // ── LOPEZ ───────────────────────────────────────────────────────
                new HeritageLocation(
                        "Vera's Guerilla Tayabas",
                        "Vera's Guerilla Tayabas – Lopez",
                        13.882194, 122.268139,
                        "TINATAG NI KAPITAN EPIFANIO VERA SA SITIO CABONG, PERIS, GUINAYANGAN, TAYABAS " +
                                "(BUENAVISTA, QUEZON NGAYON), 7 MAYO 1942, AT NAGHIMPIL SA LALAGUNA, LOPEZ, " +
                                "TAYABAS. SUNOD NA PINANGUNAHAN NI SARHENTO GAUDENCIO VERA ANG MGA OPERASYONG " +
                                "GERILYA LABAN SA MGA HAPON SA TANGWAY NG BONDOC, TAYABAS, 1942–1945. NAGBIGAY " +
                                "NG MAHAHALAGANG IMPORMASYON TUNGKOL SA MGA KAGANAPAN SA TAYABAS, 1944–1945. " +
                                "TAGAPAGPALAYA NG LOPEZ, 31 MARSO 1945, AT CALAUAG, TAYABAS, ABRIL 1945. NANGUNA " +
                                "SA MULING PAGBUBUKAS NG 17 PAMAHALAANG BAYAN SA TANGWAY NG BONDOC. TUMULONG SA " +
                                "REHABILITASYON NG TAYABAS, CAMARINES NORTE AT CAMARINES SUR MATAPOS ANG " +
                                "IKALAWANG DIGMAANG PANDAIGDIG.",
                        new String[]{
                                "Location: Lopez, Quezon",
                                "Category: Association/Institution/Organization",
                                "Type: Institutional Marker",
                                "Status: Level II – Historical Marker",
                                "Marker Date: May 7, 2014",
                                "Installed by: National Historical Commission of the Philippines (NHCP)"
                        }
                ),

                // ── LUCBAN ──────────────────────────────────────────────────────
                new HeritageLocation(
                        "La Casa de Doña Ana",
                        "La Casa de Doña Ana – Lucban",
                        14.113967, 121.555378,
                        "SA POOK NA ITO IPINATAYO NG MAG-ASAWANG PEDRO NEPOMUCENO Y VILLASEÑOR AT ANA " +
                                "MARIA HERRERA Y DE LA CONCEPCION ANG ISANG MALAKING BAHAY NA BATO SA ESTILONG " +
                                "NEO-CLASSICAL ILANG TAON MAKARAAN ANG KANILANG KASAL NOONG 1842. NAG-IISANG " +
                                "YARI SA GANITONG ESTILO SA BUONG BAYAN NG LUCBAN ANG BAHAY AY PABORITONG TULUYAN " +
                                "NG MGA KILALANG PANAUHIN MULA SA MAYNILA AT MGA KARATIG BAYAN. LALONG KILALA SA " +
                                "TAWAG NA LA CASA DE DOÑA ANA BILANG PARANGAL SA BUTIHING MAYBAHAY NG NAGTATAG NG " +
                                "HOSPICIO DE POBRES DE LUCBAN. BINILI NG MAG-ASAWANG MARCELO DEALO AT EDUVIGES " +
                                "VELOSO, 1946. MULING IPINAGAWA NG MGA TAGAPAGMANANG SINA ANTONIO AT MILADA " +
                                "DEALO-VALDE, 1994 AT PINANGANLANG LA DOÑA ANA.",
                        new String[]{
                                "Location: Quezon Avenue, Lucban, Quezon",
                                "Category: Buildings/Structures",
                                "Type: House",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1995",
                                "Installed by: National Historical Institute (NHI)",
                                "Architectural Style: Neo-Classical"
                        }
                ),

                new HeritageLocation(
                        "Lucban Church",
                        "Church of Lucban",
                        14.115028, 121.553972,
                        "THE FIRST CHURCH, BUILT IN 1595, WAS RUINED IN 1629. THE SECOND CHURCH WAS " +
                                "CONSTRUCTED BETWEEN 1630 AND 1640, BUT WAS SERIOUSLY DAMAGED BY FIRE IN 1733. " +
                                "THE PRESENT CHURCH WAS COMPLETED IN 1738 AND THE CONVENT IN 1743.",
                        new String[]{
                                "Location: Lucban, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: House of Worship",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1939",
                                "Installed by: Philippines Historical Committee (PHC)",
                                "Notable: Famous for the Pahiyas Festival"
                        }
                ),

                new HeritageLocation(
                        "Apolinario de la Cruz",
                        "Apolinario de la Cruz (1815–1841)",
                        14.120000, 121.554000,
                        "LALONG KILALA SA PANGALANG \"HERMANO PULI\". ISINILANG NOONG HULYO 22, 1815 DITO " +
                                "SA SITIO PANDAK NG BAYAN NG LUCBAN, (TAYABAS) QUEZON. KABILANG SA LABINSIYAM NA " +
                                "DATING HERMANO NA NAGTATAG NG COFRADIA DE SAN JOSE, NA NAGING TAGAPAGTANGGOL NG " +
                                "KALAYAAN SA PANANAMPALATAYA AT NG KARAPATANG PANLIPUNAN. NAMATAY NOONG NOBYEMBRE " +
                                "4, 1841 SA ISANG SAGUPAAN NG MGA PILIPINO AT MGA KASTILA.",
                        new String[]{
                                "Location: Lucban–Luisiana Road, Lucban, Quezon",
                                "Category: Personages",
                                "Type: Biographical Marker",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1977",
                                "Installed by: National Historical Institute (NHI)",
                                "Also known as: Hermano Puli",
                                "Born: July 22, 1815 | Died: November 4, 1841"
                        }
                ),

                new HeritageLocation(
                        "Lucban (1578–1978)",
                        "Lucban Town Marker (1578–1978)",
                        14.113333, 121.556944,
                        "ITINATAG NG MGA PARING PRANSISKANO NOONG 1578 AT NAGING REGULAR NA PAROKYA AT " +
                                "BAYAN NOONG 1595. NANG PANAHONG ITO IPINATAYO ANG UNANG SIMBAHAN SA PATRONATO NI " +
                                "SAN LUIS OBISPO AT UNANG GOBERNADORSILYO SI MARCOS TIGLA. NOONG 1629, ANG BAYAN " +
                                "AY INILIPAT SA KASALUKUYANG KINALALAGYAN NITO. IPINATAYO ANG BAHAY PAMAHALAAN NA " +
                                "YARI SA APOG AT BATO NOONG 1703 NA TINUPOK NG APOY NOONG SETYEMBRE 9, 1859. " +
                                "NOONG PANAHON NG KASTILA, NG AMERIKANO AT NG HAPON, MARAMING ANAK NG LUKBAN ANG " +
                                "NAKIPAGLABAN SA KALAYAAN AT KARAPATAN NG MGA PILIPINO.",
                        new String[]{
                                "Location: Lucban, Quezon",
                                "Category: Sites/Events",
                                "Type: Town Marker",
                                "Status: Level II – Historical Marker",
                                "Marker Date: May 14, 1978",
                                "Installed by: National Historical Institute (NHI)",
                                "Founded: 1578 by Franciscan friars"
                        }
                ),

                new HeritageLocation(
                        "Labanan sa Baryo Piis",
                        "Labanan sa Baryo Piis, Lucban, Quezon",
                        14.148611, 121.595944,
                        "SA POOK NA ITO NAGANAP ANG LABANAN SA PAGITAN NG USAFFE 1ST INFANTRY NG 1ST " +
                                "REGULAR DIVISION KASAMA ANG 2ND PLATOON COMPANY C, 194TH TANK BATALLION AT " +
                                "PWERSANG HAPONES NA GALING SA MAUBAN, 26 DISYEMBRE 1941. TUMAGAL ANG LABANAN " +
                                "MULA UMAGA HANGGANG HAPON AT NAKAABOT SA SANGANG-DAANG MAUBAN AT LUCBAN KUNG " +
                                "SAAN DUMATING ANG TATLONG DAANG PHILIPPINE SCOUTS UPANG TUMULONG SA USAFFE. " +
                                "NANAIG SA LABANAN ANG PWERSANG HAPONES, SUBALI'T NAANTALA NITO ANG PAGSULONG " +
                                "SA MAYNILA.",
                        new String[]{
                                "Location: Lucban, Quezon",
                                "Category: Sites/Events",
                                "Type: Battle Site",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 2010",
                                "Installed by: National Historical Commission of the Philippines (NHCP)",
                                "Date of Battle: December 26, 1941"
                        }
                ),

                // ── LUCENA CITY ─────────────────────────────────────────────────
                new HeritageLocation(
                        "Lucena",
                        "Lucena City Historical Marker",
                        13.935917, 121.612583,
                        "DATING NAYON NG TAYABAS NA SUNOD-SUNOD NA PINANGALANANG BUENAVISTA, OROQUIETA " +
                                "AT COTTA BAGO TINAWAG NA BAYANG LUCENA, 1 HUNYO 1882, NA SIYANG PANGALAN NG " +
                                "BAYANG SINILANGAN SA ESPANYA NI P. MARIANO GRANJA, UNANG PAROKO. FAUSTINO " +
                                "ENRIQUEZ, UNANG PUNONG-BAYAN.",
                        new String[]{
                                "Location: Manuel Quezon Avenue cor. San Fernando Street, Lucena",
                                "Category: Sites/Events",
                                "Type: Site",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1952",
                                "Installed by: Philippines Historical Committee (PHC)",
                                "Named after: Lucena, Spain – hometown of Fr. Mariano Granja"
                        }
                ),

                new HeritageLocation(
                        "Sagrado Corazon College",
                        "Colegio de Sagrado Corazon de Jesus",
                        13.935917, 121.612583,
                        "FUNDADO EL DE ABRIL 1884 POR FAUSTA LABRADOR (1858–1942). EL PRIMER COLEGIO " +
                                "PRIVADO PARA AMBOS SEXOS, ESTABLECIDO EN LA PROVINCIA DE TAYABAS, HOY QUEZON, " +
                                "DONADO POR LA MISMA EN 1937 A LAS HIJAS DE LA CARIDAD DE SAN VICENTE DE PAUL.",
                        new String[]{
                                "Location: Sacred Heart College, Lucena City",
                                "Category: Association/Institution/Organization",
                                "Type: Institutional Marker",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1950",
                                "Installed by: Philippines Historical Committee (PHC)",
                                "Founded: April 1884 by Fausta Labrador",
                                "First private co-educational school in Tayabas (Quezon) Province"
                        }
                ),

                new HeritageLocation(
                        "Simbahan ng Lucena",
                        "Simbahan ng Lucena",
                        13.935750, 121.612944,
                        "ITINATAG ANG PAROKYA NG SAN FERNANDO NO 1 MARSO 1881. SI FR. MARIANO GRANJA " +
                                "ANG UNANG PAROKO. IPINAGAWA ANG SIMBAHANG ITO NOONG MAYO 1882 AT NATAPOS NOONG " +
                                "HULYO, 1884. NASUNONG NOONG 25 MAYO 1887; MULING IPINAGAWA NOONG NOBYEMBRE 1887. " +
                                "ANG DIYOSESIS NG LUCENA AY ITINATAG NOONG 8 SETYEMBRE 1950.",
                        new String[]{
                                "Location: Lucena City, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: House of Worship",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1953",
                                "Installed by: Philippines Historical Committee (PHC)",
                                "Parish founded: March 1, 1881",
                                "Diocese of Lucena established: September 8, 1950"
                        }
                ),

                new HeritageLocation(
                        "Quezon Provincial Capitol",
                        "Quezon Provincial Capitol – National Historical Landmark",
                        13.936667, 121.617500,
                        "DATING TAYABAS CAPITOL NA IPINATAYO SA LOTENG IPINAGKALOOB NI ABOGADO FILEMON E. " +
                                "PEREZ NOONG 1908. GINAWANG KONGKRETO BATAY SA BALANGKAS AT DETALYE NG KASANGGUNING " +
                                "ARKITEKTO AYON SA ITINAKDA NG PUBLIC ACT 1637, APRIL 30, 1907. BINAGO AT PINALAKI " +
                                "NOONG 1930 SA PANUNUNGKULAN NI GOVERNADOR LEON G. GUINTO AT TINAPOS NOONG 1935 SA " +
                                "PANUNUNGKULAN NI GOVERNADOR MAXIMO RODRIGUEZ. NASIRA NOONG IKALAWANG DIGMAANG " +
                                "PANDAIGDIG AT IPINAAYOS SA PAMAMAGITAN NG U.S. PHILIPPINE REHABILITATION (TYDINGS) " +
                                "ACT, APRIL 30, 1946. PINANGALANANG QUEZON PROVINCIAL CAPITOL SA BISA NG REPUBLIC " +
                                "ACT NO. 14 SEPTEMBER 7, 1946.",
                        new String[]{
                                "Location: Lucena City, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: Government Center",
                                "Status: Level I – National Historical Landmark",
                                "Marker Date: August 17, 1987",
                                "Installed by: National Historical Institute (NHI)",
                                "Originally: Tayabas Capitol (built 1908)",
                                "Renamed under: Republic Act No. 14, September 7, 1946"
                        }
                ),

                // ── MAUBAN ──────────────────────────────────────────────────────
                new HeritageLocation(
                        "Mauban Church",
                        "Church of Mauban",
                        14.189194, 121.731444,
                        "THE TOWN, SUCCESSFULLY LOCATED AT THE PINAGBAYANAN, BALAYBALAY, AND SOLEDAD, " +
                                "WAS TRANSFERRED TO THIS SITE IN 1647. THE FIRST CHURCH AND THE FIRST CONVENT, " +
                                "CONSTRUCTED IN 1647, WERE DEMOLISHED IN 1769. THE SECOND CHURCH AND THE SECOND " +
                                "CONVENT WERE COMPLETED IN 1773. THE CONVENT WERE BADLY DAMAGED IN THE EARTHQUAKE " +
                                "OF 1830 AND REBUILT BETWEEN 1836 AND 1845. THE OLD CHURCH COLLAPSED DURING THE " +
                                "EARTHQUAKES OF JULY, 1880. THE PRESENT CHURCH WAS BUILT IN 1891. THE BELFRY, " +
                                "CONSTRUCTED IN 1773, WAS SERIOUSLY DAMAGED DURING THE EARTHQUAKES OF 1880 AND " +
                                "PARTIALLY DESTROYED AGAIN BY THE EARTHQUAKE OF AUGUST 20, 1937.",
                        new String[]{
                                "Location: Mauban, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: House of Worship",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1939",
                                "Installed by: Philippines Historical Committee (PHC)"
                        }
                ),

                new HeritageLocation(
                        "Horacio de la Costa",
                        "Horacio de la Costa, S.J.",
                        14.189528, 121.730306,
                        "IPINANGANAK SA MAUBAN, QUEZON, NOONG 9 MAYO 1916. PARING ISKOLAR AT MANANALAYSAY. " +
                                "NATAMO ANG TITULONG DOKTOR SA PILOSOPIYA SA HARVARD UNIVERSITY, 1951. MAY AKDA: " +
                                "THE JESUITS IN THE PHILIPPINES, 1581–1768. READINGS IN PHILIPPINE HISTORY, " +
                                "BACKGROUND OF NATIONALISM, ASIA AND THE PHILIPPINES AT ILANG SANAYSAY. UNANG " +
                                "PILIPINONG PUNO NG MGA HESWITA SA BANSA, 1964; KATULONG NA PANGKALAHATAN AT " +
                                "TAGAPAYO NG PADRE HENERAL NG MGA HESWITA SA ROMA, 1971. NAMATAY NOONG 20 MARSO 1977.",
                        new String[]{
                                "Location: Plaridel Street cor. San Buenaventura Street, Mauban, Quezon",
                                "Category: Personages",
                                "Type: Biographical Marker",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1982",
                                "Installed by: National Historical Institute (NHI)",
                                "Born: May 9, 1916 | Died: March 20, 1977",
                                "Ph.D. in Philosophy, Harvard University, 1951"
                        }
                ),

                new HeritageLocation(
                        "Manuel S. Enverga",
                        "Manuel S. Enverga (1909–1981)",
                        13.929833, 121.615167,
                        "MAKABAYAN AT LINGKOD-BAYAN. ISINILANG SA MAUBAN, QUEZON, 1 ENERO 1909. NAGTAPOS " +
                                "NG ABOGASYA SA PHILIPPINE LAW SCHOOL, 1938. MASTER OF LAWS SA UNIVERSIDAD NG STO. " +
                                "TOMAS, 1948. GINAWARAN NG DOCTOR OF LAWS NG UNIVERSIDAD CENTRAL DE MADRID, 1950. " +
                                "NAGTATAG NG LUZONIAN COLLEGES, NGAYO'Y MANUEL S. ENVERGA UNIVERSITY FOUNDATION, " +
                                "11 PEBRERO 1947. NAHALAL NA KINATAWAN NG UNANG DISTRITO NG QUEZON, 1953–1969. " +
                                "NAPILING OUTSTANDING CONGRESSMAN NG MGA PAHAYAGAN SA PILIPINAS BILANG PANGUNAHING " +
                                "TAGAPAGMUNGKAHI NG PANUKALANG-BATAS PARA SA PAGBUBUKAS NG KALAKALAN SA PAGITAN " +
                                "NG PILIPINAS AT NG MGA BANSANG KOMUNISTA, 1966. YUMAO, 14 HUNYO 1981.",
                        new String[]{
                                "Location: Mauban, Quezon",
                                "Category: Personages",
                                "Type: Biographical Marker",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 2009",
                                "Born: January 1, 1909 | Died: June 14, 1981",
                                "Founded: Manuel S. Enverga University Foundation (1947)",
                                "Served as Congressman of Quezon 1st District: 1953–1969"
                        }
                ),

                new HeritageLocation(
                        "Rizal Hill Park",
                        "Rizal Hill Park – Mauban",
                        14.187806, 121.728889,
                        "NAKILALA SA TAWAG NA CALVARIO, DATING BAHAGI NG BULUBUNDUKIN NG SIERRA MADRE NA " +
                                "NANG MALAON AY NAHIWALAY SA PAGTATABAS NG LUPA UPANG GAWING KALSADA. PINAKAMATAAS " +
                                "NA BAHAGI NG KABAYANAN NA GINAMIT BILANG BANTAYAN AT SA MGA GAWAING PANRELIHIYON " +
                                "NOONG PANAHON NG ESPANYOL. NAGING PUNONG HIMPILAN NG MGA SUNDALONG AMERIKANO AT " +
                                "BANTAYAN NG PHILIPPINE CONSTABULARY NOONG PANAHON NG AMERIKANO, AT NG CIVILIAN " +
                                "EMERGENCY ADMINISTRATION NOONG PANAHON NG HAPON. ITINAYO ANG BANTAYOG PARA KAY " +
                                "JOSE RIZAL, DISYEMBRE 1925.",
                        new String[]{
                                "Location: Mauban, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: Monument",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 2011",
                                "Installed by: National Historical Commission of the Philippines (NHCP)",
                                "Also known as: Calvario",
                                "Rizal Monument erected: December 1925"
                        }
                ),

                // ── PAGBILAO ────────────────────────────────────────────────────
                new HeritageLocation(
                        "Simbahan ng Pagbilao",
                        "Simbahan ng Pagbilao",
                        13.971083, 121.691722,
                        "ITINATAG ANG PAROKYA NG MGA PRANSISKANO SA BINAHAAN NOONG 1688 AT NAGING MINISTRO " +
                                "SI PADRE CRISTOBAL MORTANCHEZ. INILIPAT ANG SIMBAHAN SA KASALUKUYAN TAYO NG BAYAN " +
                                "SA PATRONA NO STA. CATALINA DE ALEXANDRIA, 1730 AT NAGING KURA PAROKO SI PADRE " +
                                "FRANCISCO XAVIER DE TOLEDO. ITINAYO ANG SIMBAHANG BATO SA PAMAMAHALA NI PADRE " +
                                "VICTORINO PERALIJA, 1845; AT NATAPOS KASAMA ANG KUMBENTO AT TORE, 1877 SA " +
                                "PAMAMAHALA NI PADRE EUGENIO GOMEZ. NAWASAK NOONG LIBERASYON, 1945, AT MULING " +
                                "IPINAAYOS SA PANGAGASIWA NI PADRE VICENTE URLANDA NOONG 1954.",
                        new String[]{
                                "Location: Pagbilao, Quezon",
                                "Category: Buildings/Structures",
                                "Type: House of Worship",
                                "Status: Level II – Historical Marker",
                                "Marker Date: July 4, 1986",
                                "Installed by: National Historical Institute (NHI)",
                                "Parish founded: 1688 by Franciscan friars",
                                "Patron: Santa Catalina de Alexandria"
                        }
                ),

                // ── SARIAYA ─────────────────────────────────────────────────────
                new HeritageLocation(
                        "Sariaya Church",
                        "Church of Sariaya",
                        13.91689, 121.52358,
                        "THE FIRST CHURCH DATES FROM 1599. THE SECOND CHURCH, BUILT IN 1605, WAS REPLACED " +
                                "BY A THIRD IN 1641. IN 1703 THE TOWN WAS TRANSFERRED TO LUMANGBAYAN, BUT THE " +
                                "EARTHQUAKES AND FLOODS OF 1743 DESTROYED THE CHURCH AND THE TOWN AND CAUSED THE " +
                                "PEOPLE TO TRANSFER TO THE PRESENT SITE. THE PRESENT CHURCH WAS BUILT IN 1748.",
                        new String[]{
                                "Location: General Luna Street, Sariaya, Quezon",
                                "Category: Buildings/Structures",
                                "Type: House of Worship",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1938",
                                "Installed by: Historical Research and Markers Committee"
                        }
                ),

                new HeritageLocation(
                        "Natalio Enriquez House",
                        "Natalio Enriquez House – Sariaya",
                        13.91572, 121.52342,
                        "NATALIO ENRIQUEZ HOUSE – DECLARED A HERITAGE HOUSE BY THE NATIONAL HISTORICAL " +
                                "INSTITUTE, 14 MAY 2008. This heritage house in Sariaya, Quezon is recognized for " +
                                "its historical and architectural significance as part of Sariaya's rich colonial heritage.",
                        new String[]{
                                "Location: Sariaya, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: Heritage House",
                                "Status: Heritage House",
                                "Marker Date: March 14, 2008",
                                "Legal Basis: Resolution No. 2, S. 2008",
                                "Installed by: National Historical Commission of the Philippines (NHCP)"
                        }
                ),

                new HeritageLocation(
                        "Rodriguez House",
                        "Rodriguez House – Sariaya",
                        13.91681, 121.52467,
                        "RODRIGUEZ HOUSE – DECLARED A HERITAGE HOUSE BY THE NATIONAL HISTORICAL INSTITUTE, " +
                                "14 MAY 2008. This heritage house is one of several colonial-era structures in " +
                                "Sariaya that reflect the town's prosperous past during the Spanish colonial period.",
                        new String[]{
                                "Location: Sariaya, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: Heritage House",
                                "Status: Heritage House",
                                "Marker Date: May 14, 2008",
                                "Legal Basis: Resolution No. 3, S. 2008",
                                "Installed by: National Historical Institute (NHI)"
                        }
                ),

                new HeritageLocation(
                        "Gala-Rodriguez House",
                        "Gala-Rodriguez House – Sariaya",
                        13.91508, 121.52444,
                        "GALA-RODRIGUEZ HOUSE – DECLARED A HERITAGE HOUSE BY THE NATIONAL HISTORICAL " +
                                "INSTITUTE, 14 MAY 2008. One of the distinguished heritage houses of Sariaya, " +
                                "Quezon, preserving the architectural character of the town's historic district.",
                        new String[]{
                                "Location: Sariaya, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: Heritage House",
                                "Status: Heritage House",
                                "Marker Date: May 14, 2008",
                                "Legal Basis: Resolution No. 6, S. 2008",
                                "Installed by: National Historical Institute (NHI)"
                        }
                ),

                // ── TAYABAS ─────────────────────────────────────────────────────
                new HeritageLocation(
                        "Tayabas",
                        "Tayabas Town Historical Marker",
                        14.02611, 121.58917,
                        "ITINATAG NG MGA PARING PRANSISKANO NOONG 1578, NAGING KABISERA NG LALAWIGAN NOONG " +
                                "1605 NA DATI AY NASA KALILAYAN (NGAYO'Y UNISAN). INILIPAT SA LUCENA, IKA-10 NG " +
                                "MARSO, 1901. NOONG IKA-23 NG OKTUBRE, 1841, SA PAMUMUNO NI APOLINARIO DE LA CRUZ, " +
                                "ISANG LABANAN ANG NAMAGITAN SA KANYANG MGA TAUHAN AT SA PANGKAT NG MGA KASTILA SA " +
                                "BARYO ISABANG. ANG MGA MANGHIHIMAGSIK AY NAGWAGI SA LABANANG IYON AT NAPATAY ANG " +
                                "GOBERNADOR NG KASTILA. ISA PANG LABANAN ANG NAGANAP NOONG IKA-1 NG NOBYEMBRE SA " +
                                "ALITAO KUNG SAAN NADAKIP SI HERMANO PULI AT BINITAY SA KARATIG NA BULWAGANG BAYAN " +
                                "NG TAYABAS NOONG IKA-4 NG NOBYEMBRE. SIYA AY IPINAGBUNYI BILANG UNANG BAYANI NG " +
                                "LALAWIGAN NG TAYABAS AT HARI NG MGA TAGALOG.",
                        new String[]{
                                "Location: Tayabas, Quezon",
                                "Category: Sites/Events",
                                "Type: Site",
                                "Status: Level II – Historical Marker",
                                "Marker Date: January 15, 1978",
                                "Installed by: National Historical Institute (NHI)",
                                "Founded: 1578 by Franciscan friars",
                                "Former provincial capital until moved to Lucena (1901)"
                        }
                ),

                new HeritageLocation(
                        "Simbahan ng Tayabas",
                        "Ang Simbahan ng Tayabas",
                        14.02581, 121.58889,
                        "ANG UNANG SIMBAHAN NA YARI SA KAWAYAN, NIPA AT ANAHAW AY IPINATAYO NG MGA " +
                                "PRAYLENG PRANSISKANO NOONG 1585 SA ILALIM NG PATRONATO NI SAN MIGUEL ARKANGHEL. " +
                                "ITO AY MULING IPINAAYOS NI SAN JUAN BAUTISTA NOONG 1590. NOONG 1600 ISANG " +
                                "SIMBAHANG YARI SA TISA ANG IPINATAYO SUBALIT ITO AY GINIBA NG LINDOL NOONG 1743. " +
                                "NANG SUMUNOD NA MGA TAON ANG SIMBAHAN AY MULING IPINAGAWA AT PINALAKIHAN. ITO AY " +
                                "HIGIT PANG PINALAKI NOONG 1856 SA PAMAMAGITAN NG PAGPAPAGAWA NG TRANSEPTO AT " +
                                "KUPOLA. ANG SIMBAHANG ITO AY ISA SA PINAKAMAGANDANG SIMBAHAN SA PILIPINAS.",
                        new String[]{
                                "Location: Tayabas, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: House of Worship",
                                "Status: Level II – Historical Marker",
                                "Marker Date: November 11, 1982",
                                "Installed by: National Historical Institute (NHI)",
                                "First church built: 1585",
                                "Patron: San Miguel Arkanghel",
                                "Notable: Considered one of the most beautiful churches in the Philippines"
                        }
                ),

                new HeritageLocation(
                        "Casa de Comunidad",
                        "Casa de Comunidad de Tayabas – National Historical Landmark",
                        14.02700, 121.59011,
                        "KILALANG KASA TRIBUNAL NA IPINATAYONG YARI SA MAHIHINANG KAGAMITAN NI GOBERNADOR " +
                                "FRANCISCO LOPEZ, 1776. NAGSILBING BULWAGAN AMBAYAN AT BAHAY TULUYAN NG MGA " +
                                "MANGLALAKABAY. MULING IPINATAYONG YARI SA BATO NI GOBERNADORSILYO DEIG ENRIQUEZ, " +
                                "1831; IPINASINAYAAN AT PINANGANLANG CASA DE COMMUNIDAD, 1835; NATAPOS AT " +
                                "PINALAMUTIAN NG MGA MAGAGANDANG DEKORASYON AT MAMAHALING KASANGKAPAN NI GOBERNADOR " +
                                "JOSE MARIA DELA O, 1837. IPINAAYOS 1855 AT NASUNONG 1877. GINAWANG PAARALANG " +
                                "SENTRAL NOONG PANAHON NG AMERIKANO AT MULING NASUNOG NOONG PANAHON NG PAGPAPALAYA, " +
                                "1945. IPINAHAYAG NA PAMBANSANG PALATANDAANG PANGKASAYSAYAN SA BISA NG KAUTUSAN NG " +
                                "PANGULO BILANG 260, 1 AGOSTO 1973.",
                        new String[]{
                                "Location: Tayabas, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: School / Government Building",
                                "Status: Level I – National Historical Landmark",
                                "Marker Date: September 20, 1988",
                                "Installed by: National Historical Institute (NHI)",
                                "Originally built: 1776 by Governor Francisco Lopez",
                                "Presidential Proclamation No. 260: August 1, 1973"
                        }
                ),

                new HeritageLocation(
                        "Tulay Malagonlong",
                        "Tulay Malagonlong – Tayabas",
                        14.01528, 121.60333,
                        "GINAWA NOONG 1840 SA ILALIM NG PANGAGASIWA NG KURA PAROKO NG TAYABAS, SI P. " +
                                "ANTONIO MATEOS, AT NATAPOS NOONG 1850. ISA SA MGA NALALABING TULAY NA BATO SA " +
                                "BANSA NA IPINAGAWA SA PANAHON NG PANANAKOP NG MGA ESPANYOL.",
                        new String[]{
                                "Location: Tayabas, Quezon (Region IV-A)",
                                "Category: Buildings/Structures",
                                "Type: Bridge",
                                "Status: Level II – Historical Marker",
                                "Marker Date: November 26, 2004",
                                "Installed by: National Historical Institute (NHI)",
                                "Construction began: 1840 under Fr. Antonio Mateos",
                                "Completed: 1850",
                                "Notable: One of the remaining Spanish-era stone bridges in the Philippines"
                        }
                ),

                // ── TIAONG ──────────────────────────────────────────────────────
                new HeritageLocation(
                        "Don Placido Escudero Dam",
                        "Don Placido Escudero Dam – Villa Escudero",
                        13.99264, 121.34181,
                        "DON CIRIACO NADRES, DULY AUTHORIZED BY THE SPANISH GOVERNMENT, CONSTRUCTED HERE " +
                                "IN 1872 A DAM OF ADOBE STONE AND LIME MORTAR FOR IRRIGATING HIS LAND. DON " +
                                "HERMENEGILDO, HIS SON, SOLD THE PROPERTY IN 1890 TO DON PLACIDO ESCUDERO AND HIS " +
                                "WIFE, DOÑA CLAUDIA MARASIGAN, WHO IN 1904 RECONSTRUCTED THIS DAM WITH HARD STONE " +
                                "AND CEMENT MORTAR. THEIR ONLY SON DON ARSENIO AND DOÑA ROSARIO ADAP, HIS WIFE, " +
                                "REBUILT THIS DAM IN 1937 FOR IRRIGATION, AND FOR THE HYDRO-ELECTRIC PLANT, " +
                                "SUPPLYING POWER AND LIGHT TO THE \"COOPERATIVE COCONUT PRODUCTS, INC.\", AND TO " +
                                "\"VILLA ESCUDERO\".",
                        new String[]{
                                "Location: Villa Escudero, Km. 91, Pan-Philippine Highway, Tiaong, Quezon",
                                "Category: Buildings/Structures",
                                "Type: Dam",
                                "Status: Level II – Historical Marker",
                                "Marker Date: 1938",
                                "Installed by: Historical Research and Markers Committee",
                                "Original dam: 1872 (adobe stone and lime mortar)",
                                "Rebuilt: 1937 for irrigation and hydro-electric plant"
                        }
                ),

                new HeritageLocation(
                        "Villa Escudero",
                        "Villa Escudero – Tiaong, Quezon",
                        13.992642, 121.341814,
                        "OCCUPYING A VAST TRACT OF LAND THAT IS PART OF SAN PABLO CITY IN LAGUNA AND THE " +
                                "TOWNS OF TIAONG AND DOLORES IN QUEZON, VILLA ESCUDERO WAS PURCHASED IN 1880 BY " +
                                "PLACIDO ESCUDERO, A SPANIARD, AND HIS WIFE CLAUDIA MARASIGAN. IT SERVED AS A " +
                                "SANCTUARY TO THE REVOLUTIONIST AGAINST THE SPANIARDS AND THE AMERICANS, 1897–1901. " +
                                "ARSENIO ESCUDERO AND HIS WIFE ROSARIO ADAP PROVIDED REFUGE TO FILIPINO AND " +
                                "AMERICAN SOLDIERS WHO RETREATED FROM THE SOUTH AND PROCEEDED TO BATAAN IN 1941. " +
                                "FOR ORGANIZING A GROUP OF GUERILLAS WHO FOUGHT AGAINST THE JAPANESE IN 1942, BOTH " +
                                "PLACIDO AND ARSENIO ESCUDERO WERE ARRESTED AND TORTURED BY THE ENEMY. A HISTORICAL " +
                                "VILLA OF FREEDOM DURING THE SPANISH, AMERICAN AND JAPANESE OCCUPATION.",
                        new String[]{
                                "Location: Villa Escudero, Km. 91, Pan-Philippine Highway, Tiaong, Quezon",
                                "Category: Sites/Events",
                                "Type: Site",
                                "Status: Level II – Historical Marker",
                                "Marker Date: June 3, 1984",
                                "Installed by: National Historical Institute (NHI)",
                                "Purchased: 1880 by Placido Escudero & Claudia Marasigan",
                                "Served as: Sanctuary for revolutionaries (1897–1901) and WWII soldiers"
                        }
                ),

                new HeritageLocation(
                        "Claro M. Recto",
                        "Claro Recto y Mayo (1890–1960) – National Historical Site",
                        14.739722, 121.644444,
                        "MAKABAYAN, ESTADISTA, PARLAMENTARYAN, HUKOM, MAMBABATAS, AWTOR AT ORADOR. " +
                                "ISINILANG SA TIAONG, QUEZON, NOONG PEBRERO 8, 1890. NAGTAPOS NG A.B. SA ATENEO " +
                                "DE MANILA, 1909; LL.B. AT LL.M., PAMANTASAN NG SANTO TOMAS, 1913 AT 1914. " +
                                "KINATAWAN NG BATANGAS AT LIDER NG MINORYA NG MABABANG KAPULUNGAN. SENADOR AT " +
                                "PANSAMANTALANG PANGULO AT LIDER MAYORYA NG SENADO NG PILIPINAS. PANGULO, " +
                                "KONSTITUSYONAL KUMBENSYON AT AMA NG SALIGANG-BATAS NG PILIPINAS, 1934–1935. " +
                                "MAY-AKDA NG TULANG BAJO LOS COCOTEROS, DULANG SOLO ENTRE LAS SOMBRAS, AT MARAMING " +
                                "AKLAT PAMBATAS AT PANGKASAYSAYAN. NAMATAY SA ROMA NOONG OKTUBRE 2, 1960.",
                        new String[]{
                                "Location: Tiaong, Quezon (Region IV-A)",
                                "Category: Sites/Events",
                                "Type: Site",
                                "Status: Level I – National Historical Site",
                                "Legal Basis: Resolution No. 5, s. 1995",
                                "Marker Date: February 8, 1984",
                                "Installed by: National Historical Institute (NHI)",
                                "Born: February 8, 1890, Tiaong, Quezon | Died: October 2, 1960, Rome",
                                "Title: Father of the Philippine Constitution (1934–1935)"
                        }
                )
        };

        @Override
        protected void onCreate(Bundle savedInstanceState) {

                super.onCreate(savedInstanceState);
                setContentView(R.layout.activity_main);

                // Toolbar with back button
                Toolbar toolbar = findViewById(R.id.toolbar);
                setSupportActionBar(toolbar);
                ImageButton backBtn = findViewById(R.id.btn_back);
                backBtn.setOnClickListener(v -> onBackPressed());

                ImageButton profileBtn = findViewById(R.id.btn_profile);
                profileBtn.setOnClickListener(v -> {
                        Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
                        startActivity(intent);
                });

                if (getSupportActionBar() != null) {
                        getSupportActionBar().setDisplayHomeAsUpEnabled(false);
                        getSupportActionBar().setTitle("Quezon Heritage");
                        getSupportActionBar().setSubtitle("Heritage Sites Map");
                }

                // Initialize map fragment
                SupportMapFragment mapFragment = (SupportMapFragment)
                        getSupportFragmentManager().findFragmentById(R.id.id_map);
                if (mapFragment != null) {
                        mapFragment.getMapAsync(this);
                }

                // Build location selector buttons
                buildLocationButtons();

                // ── Bottom sheet behavior ──────────────────────────────────────────
                LinearLayout bottomSheet = findViewById(R.id.bottom_sheet);
                ImageView ivArrow = findViewById(R.id.iv_sheet_arrow);
                mBottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
                mBottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);

                mBottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                        @Override
                        public void onStateChanged(@NonNull View bottomSheet, int newState) {
                                // flip arrow when fully expanded
                                if (newState == BottomSheetBehavior.STATE_EXPANDED) {
                                        ivArrow.animate().rotation(180f).setDuration(250).start();
                                } else if (newState == BottomSheetBehavior.STATE_COLLAPSED) {
                                        ivArrow.animate().rotation(0f).setDuration(250).start();
                                }
                        }
                        @Override
                        public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                                // smoothly rotate arrow as user drags (0=collapsed, 1=expanded)
                                ivArrow.setRotation(slideOffset * 180f);
                        }
                });

                // Tapping the header toggles expand/collapse
                View sheetHeader = bottomSheet.getChildAt(1); // the header LinearLayout
                sheetHeader.setOnClickListener(v -> {
                        if (mBottomSheetBehavior.getState() == BottomSheetBehavior.STATE_EXPANDED) {
                                mBottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                        } else {
                                mBottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
                        }
                });
        }

        /**
         * Inflates item_site_card.xml for each heritage site and adds it to the
         * vertical ScrollView inside the bottom sheet.
         * Tapping a card: flies the map camera to the site and opens the detail screen.
         */
        private void buildLocationButtons() {
                LinearLayout container = findViewById(R.id.location_button_container);

                for (int i = 0; i < HERITAGE_LOCATIONS.length; i++) {
                        HeritageLocation loc = HERITAGE_LOCATIONS[i];
                        final int index = i;

                        View card = LayoutInflater.from(this)
                                .inflate(R.layout.item_site_card, container, false);

                        TextView tvName     = card.findViewById(R.id.tv_card_name);
                        TextView tvSubtitle = card.findViewById(R.id.tv_card_subtitle);

                        tvName.setText(loc.shortName);

                        // Use first fact line (the Location: line) as subtitle when available
                        String subtitle = (loc.facts != null && loc.facts.length > 0)
                                ? loc.facts[0].replace("Location: ", "")
                                : loc.fullName;
                        tvSubtitle.setText(subtitle);

                        card.setOnClickListener(v -> {
                                // Fly map camera to site
                                if (mGoogleMap != null) {
                                        LatLng target = new LatLng(loc.latitude, loc.longitude);
                                        mGoogleMap.animateCamera(CameraUpdateFactory.newLatLngZoom(target, 14));

                                        if (index < markerList.size() && markerList.get(index) != null) {
                                                markerList.get(index).showInfoWindow();
                                        }
                                }
                                // Collapse the sheet so map is visible, then open detail
                                if (mBottomSheetBehavior != null) {
                                        mBottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
                                }
                                openLocationDetail(loc);
                        });

                        container.addView(card);
                }
        }

        @Override
        public void onMapReady(@NonNull GoogleMap googleMap) {
                googleMap.setMapType(GoogleMap.MAP_TYPE_HYBRID);
                mGoogleMap = googleMap;

                LatLngBounds.Builder boundsBuilder = new LatLngBounds.Builder();

                for (HeritageLocation loc : HERITAGE_LOCATIONS) {
                        LatLng position = new LatLng(loc.latitude, loc.longitude);

                        BitmapDrawable bitmapdraw = (BitmapDrawable) getResources().getDrawable(R.drawable.pin);
                        Bitmap b = bitmapdraw.getBitmap();
                        Bitmap smallMarker = Bitmap.createScaledBitmap(b, 80, 80, false);

                        Marker marker = googleMap.addMarker(new MarkerOptions()
                                .position(position)
                                .title(loc.shortName)
                                .snippet(loc.fullName)
                                .icon(BitmapDescriptorFactory.fromBitmap(smallMarker))
                        );

                        if (marker != null) markerList.add(marker);
                        boundsBuilder.include(position);
                }

                // Zoom to fit all markers
                LatLngBounds bounds = boundsBuilder.build();
                int padding = 150;
                googleMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, padding));

                // Clicking a marker info window navigates to detail
                googleMap.setOnInfoWindowClickListener(marker -> {
                        String title = marker.getTitle();
                        for (HeritageLocation loc : HERITAGE_LOCATIONS) {
                                if (loc.shortName.equals(title)) {
                                        openLocationDetail(loc);
                                        break;
                                }
                        }
                });

                // Show info window on marker click
                googleMap.setOnMarkerClickListener(marker -> {
                        marker.showInfoWindow();
                        return false;
                });
        }

        private void openLocationDetail(HeritageLocation loc) {
                Intent intent = new Intent(this, LocationDetailActivity.class);
                intent.putExtra(LocationDetailActivity.EXTRA_NAME, loc.shortName);
                intent.putExtra(LocationDetailActivity.EXTRA_FULL_NAME, loc.fullName);
                intent.putExtra(LocationDetailActivity.EXTRA_LATITUDE, loc.latitude);
                intent.putExtra(LocationDetailActivity.EXTRA_LONGITUDE, loc.longitude);
                intent.putExtra(LocationDetailActivity.EXTRA_DESCRIPTION, loc.description);
                intent.putExtra(LocationDetailActivity.EXTRA_FACTS, loc.facts);
                startActivity(intent);
        }

        // -----------------------------------------------------------------------
        // Quit confirmation dialog – triggered by both the back button and the
        // toolbar's up/back arrow.
        // -----------------------------------------------------------------------
        private void showQuitDialog() {
                new AlertDialog.Builder(this)
                        .setTitle("Quit Application")
                        .setMessage("Do you want to quit the application?")
                        .setPositiveButton("Yes", (dialog, which) -> finishAffinity())
                        .setNegativeButton("No", (dialog, which) -> dialog.dismiss())
                        .setCancelable(false)
                        .show();
        }

        @Override
        public void onBackPressed() {
                showQuitDialog();
        }

        @Override
        public boolean onSupportNavigateUp() {
                showQuitDialog();
                return true;
        }

        // -----------------------------------------------------------------------
        // Data model for heritage locations
        // -----------------------------------------------------------------------
        public static class HeritageLocation {
                public final String shortName;
                public final String fullName;
                public final double latitude;
                public final double longitude;
                public final String description;
                public final String[] facts;

                public HeritageLocation(String shortName, String fullName,
                                        double latitude, double longitude,
                                        String description, String[] facts) {
                        this.shortName   = shortName;
                        this.fullName    = fullName;
                        this.latitude    = latitude;
                        this.longitude   = longitude;
                        this.description = description;
                        this.facts       = facts;
                }
        }
}
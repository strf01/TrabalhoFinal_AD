/* =========================================================================
   CONFIGURACAO GLOBAL E ESTADO PARTILHADO
   -------------------------------------------------------------------------
   Carregado em todas as paginas. Define o endpoint da API e as variaveis
   de estado que sao usadas pelos restantes modulos.
   ========================================================================= */

// Ponto de entrada unico da API (API Gateway)
const API_URL = "http://localhost:8080";

// Mapa de preferencias do condutor (icones + texto)
const PREF_MAP = {
    'NON_SMOKER':    { icon: '\u{1F6AD}', text: 'Nao Fumador' },
    'PET_FRIENDLY':  { icon: '\u{1F436}', text: 'Aceita Animais' },
    'MUSIC_LOVER':   { icon: '\u{1F3B5}', text: 'Ouve Musica' },
    'CHATTY':        { icon: '\u{1F4AC}', text: 'Conversador' },
    'FEMALE_DRIVER': { icon: '\u{1F469}', text: 'Condutora' },
    'LGBT_FRIENDLY': { icon: '\u{1F308}', text: 'LGBT Friendly' },
    'AC_LOVER':      { icon: '\u{2744}',  text: 'Ar Condicionado' }
};

/* ------------------------------------------------------------------ */
/* Estado global partilhado entre modulos                             */
/* ------------------------------------------------------------------ */
let currentUser = null;
let activeRentalId = null;
let tripInterval = null;
let tripStartTime = null;
let currentCarPrice = 0;
let userLat = null;
let userLon = null;
let tripRouteLayer = null;
let selectingType = null;
let originMarker = null;
let destMarker = null;
let myFullFleet = [];

// Elementos Leaflet (a null para evitar crash em paginas sem mapa)
let map = null;
let sharingMarkers = null;
let poolingMarkers = null;
let userMarker = null;
let iconUser = null;

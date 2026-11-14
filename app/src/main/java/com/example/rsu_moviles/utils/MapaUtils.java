package com.example.rsu_moviles.utils;

import android.content.Context;

import androidx.core.content.ContextCompat;
import androidx.core.graphics.ColorUtils;

import com.example.rsu_moviles.BuildConfig;
import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.model.Coordenada;
import com.example.rsu_moviles.data.network.response.CiudadanoResponses;

import org.osmdroid.config.Configuration;
import org.osmdroid.config.IConfigurationProvider;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polygon;
import org.osmdroid.views.overlay.Polyline;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

// Ayudas para el mapa de OpenStreetMap (osmdroid)
public final class MapaUtils {
    // José Leonardo Ortiz, Chiclayo: centro por defecto cuando aún no hay puntos
    public static final GeoPoint CENTRO_JLO = new GeoPoint(-6.7600, -79.8400);
    private static final double ZOOM_INICIAL = 15.0;
    private static final double ZOOM_SEGUIMIENTO = 17.0;
    private static final double ZOOM_MAXIMO_ENCUADRE = 18.0;
    private static final double SPAN_MINIMO = 0.0005;   // ~50 m: por debajo se trata como un solo punto

    private MapaUtils() { }

    // Debe llamarse antes de inflar un MapView. La política de uso de OpenStreetMap exige que la app
    // se identifique con un nombre propio y un contacto: un identificador genérico (como el paquete
    // "com.example...") recibe el mosaico "403 Access blocked" en vez del mapa.
    public static void configurar(Context context) {
        IConfigurationProvider config = Configuration.getInstance();
        config.setUserAgentValue("RecolectaJLO/" + BuildConfig.VERSION_NAME
                + " (Municipalidad Distrital de Jose Leonardo Ortiz; +https://kiara.website)");
        // Caché nueva: la anterior pudo guardar los mosaicos bloqueados
        config.setOsmdroidTileCache(new File(context.getCacheDir(), "mapa-teselas-v2"));
    }

    public static void prepararMapa(MapView mapa) {
        mapa.setTileSource(TileSourceFactory.MAPNIK);
        mapa.setMultiTouchControls(true);
        mapa.getController().setZoom(ZOOM_INICIAL);
        mapa.getController().setCenter(CENTRO_JLO);
    }

    public static List<GeoPoint> aGeoPoints(List<Coordenada> coordenadas) {
        List<GeoPoint> puntos = new ArrayList<>();
        for (Coordenada c : coordenadas) {
            puntos.add(new GeoPoint(c.getLatitud(), c.getLongitud()));
        }
        return puntos;
    }

    // Perímetro de una zona (lista de puntos de la API) a puntos del mapa
    public static List<GeoPoint> perimetroAGeoPoints(List<CiudadanoResponses.Punto> perimetro) {
        List<GeoPoint> puntos = new ArrayList<>();
        for (CiudadanoResponses.Punto p : perimetro) {
            puntos.add(new GeoPoint(p.getLatitud(), p.getLongitud()));
        }
        return puntos;
    }

    // Puntos GPS del camión (seguimiento del ciudadano) a puntos del mapa
    public static List<GeoPoint> gpsAGeoPoints(List<CiudadanoResponses.PuntoGps> coordenadas) {
        List<GeoPoint> puntos = new ArrayList<>();
        for (CiudadanoResponses.PuntoGps c : coordenadas) {
            puntos.add(new GeoPoint(c.getLatitud(), c.getLongitud()));
        }
        return puntos;
    }

    // Zona de recolección: relleno azul translúcido con borde azul (resaltada si es la elegida)
    public static Polygon crearZona(Context context, List<GeoPoint> perimetro, boolean resaltada) {
        Polygon zona = new Polygon();
        zona.setPoints(perimetro);
        int azul = ContextCompat.getColor(context, R.color.ruta);
        zona.getFillPaint().setColor(ColorUtils.setAlphaComponent(azul, resaltada ? 70 : 30));
        zona.getOutlinePaint().setColor(resaltada ? azul : ColorUtils.setAlphaComponent(azul, 140));
        zona.getOutlinePaint().setStrokeWidth(resaltada ? 6f : 3f);
        zona.getOutlinePaint().setAntiAlias(true);
        return zona;
    }

    public static Polyline crearLinea(Context context) {
        Polyline linea = new Polyline();
        linea.getOutlinePaint().setColor(ContextCompat.getColor(context, R.color.ruta));
        linea.getOutlinePaint().setStrokeWidth(10f);
        linea.getOutlinePaint().setAntiAlias(true);
        return linea;
    }

    public static Marker crearMarcador(MapView mapa, GeoPoint punto, int icono, String titulo) {
        Marker marcador = new Marker(mapa);
        marcador.setPosition(punto);
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcador.setIcon(ContextCompat.getDrawable(mapa.getContext(), icono));
        marcador.setTitle(titulo);
        return marcador;
    }

    public static void seguir(MapView mapa, GeoPoint punto) {
        if (mapa.getZoomLevelDouble() < ZOOM_SEGUIMIENTO - 1) {
            mapa.getController().setZoom(ZOOM_SEGUIMIENTO);
        }
        mapa.getController().animateTo(punto);
    }

    // Encuadra toda la trayectoria
    public static void encuadrar(MapView mapa, List<GeoPoint> puntos) {
        if (puntos.isEmpty()) return;
        BoundingBox caja = BoundingBox.fromGeoPointsSafe(puntos);

        // Todos los puntos en el mismo sitio (vehículo detenido): con este y oeste iguales, osmdroid
        // cree que la caja cruza la línea de cambio de fecha (mide 360°) y muestra el otro lado del
        // mundo. En ese caso se centra en el punto con zoom de calle.
        if (Math.abs(caja.getLatNorth() - caja.getLatSouth()) < SPAN_MINIMO
                && Math.abs(caja.getLonEast() - caja.getLonWest()) < SPAN_MINIMO) {
            mapa.getController().setZoom(ZOOM_SEGUIMIENTO);
            mapa.getController().setCenter(puntos.get(puntos.size() - 1));
            return;
        }

        // zoomToBoundingBox necesita el tamaño real del mapa: si aún no se dibujó, espera
        Runnable aplicar = () -> mapa.zoomToBoundingBox(caja.increaseByScale(1.3f), false, 0, ZOOM_MAXIMO_ENCUADRE, null);
        if (mapa.getWidth() > 0 && mapa.getHeight() > 0) {
            aplicar.run();
        } else {
            mapa.addOnFirstLayoutListener((v, izquierda, arriba, derecha, abajo) -> aplicar.run());
        }
    }
}

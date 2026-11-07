package com.example.rsu_moviles.utils;

import android.content.Context;

import androidx.core.content.ContextCompat;

import com.example.rsu_moviles.R;
import com.example.rsu_moviles.data.model.Coordenada;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.BoundingBox;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.List;

// Ayudas para el mapa de OpenStreetMap (osmdroid)
public final class MapaUtils {
    // José Leonardo Ortiz, Chiclayo: centro por defecto cuando aún no hay puntos
    public static final GeoPoint CENTRO_JLO = new GeoPoint(-6.7600, -79.8400);
    private static final double ZOOM_INICIAL = 15.0;
    private static final double ZOOM_SEGUIMIENTO = 17.0;

    private MapaUtils() { }

    // Debe llamarse antes de inflar un MapView (política de uso de OpenStreetMap: identificar la app)
    public static void configurar(Context context) {
        Configuration.getInstance().setUserAgentValue(context.getPackageName());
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
        if (puntos.size() == 1) {
            mapa.getController().setZoom(ZOOM_SEGUIMIENTO);
            mapa.getController().setCenter(puntos.get(0));
            return;
        }
        BoundingBox caja = BoundingBox.fromGeoPointsSafe(puntos);
        // Espera a que el mapa tenga tamaño antes de encuadrar
        mapa.post(() -> mapa.zoomToBoundingBox(caja.increaseByScale(1.3f), false));
    }
}

package com.vehicare.app.fragments

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.vehicare.app.R
import com.vehicare.app.services.LocationTrackingService
import org.osmdroid.api.IMapController
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Polyline
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider

class TrackingFragment : Fragment() {

    private lateinit var mapView: MapView
    private lateinit var tvTrackingDistance: TextView
    private lateinit var btnStartTracking: Button
    private lateinit var btnStopTracking: Button
    private lateinit var mapController: IMapController
    private lateinit var myLocationOverlay: MyLocationNewOverlay
    
    private var isTracking = false
    private val routePolyline = Polyline()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true) {
            startTrackingService()
        } else {
            Toast.makeText(requireContext(), "Izin lokasi dibutuhkan", Toast.LENGTH_SHORT).show()
        }
    }

    private val locationReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "LocationUpdates") {
                val distance = intent.getFloatExtra("distance", 0f)
                val lat = intent.getDoubleExtra("lat", 0.0)
                val lon = intent.getDoubleExtra("lon", 0.0)
                
                tvTrackingDistance.text = String.format("%.2f KM", distance)
                
                if (lat != 0.0 && lon != 0.0) {
                    val geoPoint = GeoPoint(lat, lon)
                    routePolyline.addPoint(geoPoint)
                    mapView.invalidate()
                    
                    // Auto-center map if tracking
                    mapController.animateTo(geoPoint)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_tracking, container, false)
        mapView = view.findViewById(R.id.mapView)
        tvTrackingDistance = view.findViewById(R.id.tvTrackingDistance)
        btnStartTracking = view.findViewById(R.id.btnStartTracking)
        btnStopTracking = view.findViewById(R.id.btnStopTracking)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Setup OSMDroid
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapController = mapView.controller
        mapController.setZoom(18.0)
        
        // Setup My Location Overlay
        myLocationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(requireContext()), mapView)
        myLocationOverlay.enableMyLocation()
        mapView.overlays.add(myLocationOverlay)

        // Setup Polyline
        routePolyline.outlinePaint.color = android.graphics.Color.BLUE
        routePolyline.outlinePaint.strokeWidth = 10f
        mapView.overlays.add(routePolyline)

        // Default location (e.g., Jakarta)
        mapController.setCenter(GeoPoint(-6.200000, 106.816666))

        btnStartTracking.setOnClickListener {
            if (!isTracking) {
                checkPermissionsAndStart()
            }
        }

        btnStopTracking.setOnClickListener {
            if (isTracking) {
                stopTrackingService()
            }
        }
    }

    private fun checkPermissionsAndStart() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            startTrackingService()
        } else {
            requestPermissionLauncher.launch(arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    private fun startTrackingService() {
        isTracking = true
        routePolyline.setPoints(emptyList()) // Clear route
        mapView.invalidate()
        
        val serviceIntent = Intent(requireContext(), LocationTrackingService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            requireContext().startForegroundService(serviceIntent)
        } else {
            requireContext().startService(serviceIntent)
        }
        Toast.makeText(requireContext(), "Pelacakan dimulai", Toast.LENGTH_SHORT).show()
    }

    private fun stopTrackingService() {
        isTracking = false
        val serviceIntent = Intent(requireContext(), LocationTrackingService::class.java)
        requireContext().stopService(serviceIntent)
        Toast.makeText(requireContext(), "Pelacakan dihentikan", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
        LocalBroadcastManager.getInstance(requireContext())
            .registerReceiver(locationReceiver, IntentFilter("LocationUpdates"))
    }

    override fun onPause() {
        super.onPause()
        mapView.onPause()
        LocalBroadcastManager.getInstance(requireContext())
            .unregisterReceiver(locationReceiver)
    }
}

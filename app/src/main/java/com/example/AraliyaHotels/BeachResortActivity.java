package com.example.AraliyaHotels;

import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import android.widget.ImageView;
import java.util.Timer;
import java.util.TimerTask;

public class BeachResortActivity extends AppCompatActivity implements OnMapReadyCallback {

    private ViewPager2 imageViewPager;
    private MapView mapView;
    private GoogleMap googleMap;

    // Coordinates for Araliya Beach Resort & Spa, Unawatuna
    private static final double RESORT_LAT = 6.0099392;
    private static final double RESORT_LNG = 80.242043;

    private int[] imageResources = {
            R.drawable.img_41,
            R.drawable.img_42,
            R.drawable.img_36,
            R.drawable.img_43,
            R.drawable.img_13,
    };

    private int currentImageIndex = 0;
    private Timer imageTimer;
    private Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_beach_resort);

        initializeViews();
        setupImageSlider();
        setupMapView(savedInstanceState);
    }

    private void initializeViews() {
        imageViewPager = findViewById(R.id.imageViewPager);
        mapView = findViewById(R.id.mapView);
    }

    private void setupImageSlider() {
        ImageSliderAdapter adapter = new ImageSliderAdapter(imageResources);
        imageViewPager.setAdapter(adapter);
        startAutoSlide();
    }

    private void startAutoSlide() {
        imageTimer = new Timer();
        imageTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                handler.post(() -> {
                    currentImageIndex = (currentImageIndex + 1) % imageResources.length;
                    imageViewPager.setCurrentItem(currentImageIndex, true);
                });
            }
        }, 3000, 3000);
    }

    private void setupMapView(Bundle savedInstanceState) {
        if (mapView != null) {
            mapView.onCreate(savedInstanceState);
            mapView.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;

        try {
            LatLng resortLocation = new LatLng(RESORT_LAT, RESORT_LNG);
            googleMap.addMarker(new MarkerOptions()
                    .position(resortLocation)
                    .title("Araliya Beach Resort & Spa")
                    .snippet("Yaddehimulla Rd, Unawatuna"));

            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(resortLocation, 15));
            googleMap.getUiSettings().setZoomControlsEnabled(true);
            googleMap.getUiSettings().setMyLocationButtonEnabled(false);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // RecyclerView Adapter for the image slider ...
    private class ImageSliderAdapter extends androidx.recyclerview.widget.RecyclerView.Adapter<ImageSliderAdapter.ImageViewHolder> {
        private int[] images;

        public ImageSliderAdapter(int[] images) {
            this.images = images;
        }

        @Override
        public ImageViewHolder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            ImageView imageView = new ImageView(BeachResortActivity.this);
            imageView.setLayoutParams(new android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT));
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            return new ImageViewHolder(imageView);
        }

        @Override
        public void onBindViewHolder(ImageViewHolder holder, int position) {
            holder.imageView.setImageResource(images[position]);
        }

        @Override
        public int getItemCount() {
            return images.length;
        }

        class ImageViewHolder extends androidx.recyclerview.widget.RecyclerView.ViewHolder {
            ImageView imageView;

            ImageViewHolder(ImageView itemView) {
                super(itemView);
                this.imageView = itemView;
            }
        }
    }

    // MapView lifecycle methods
    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) mapView.onPause();
        if (imageTimer != null) imageTimer.cancel();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mapView != null) mapView.onDestroy();
        if (imageTimer != null) imageTimer.cancel();
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        if (mapView != null) mapView.onLowMemory();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (mapView != null) mapView.onSaveInstanceState(outState);
    }
}

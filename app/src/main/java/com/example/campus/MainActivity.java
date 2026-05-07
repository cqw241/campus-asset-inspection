package com.example.campus;

import android.Manifest;
import android.view.View;
import android.content.Intent;
import android.net.Uri;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.maps.AMap;
import com.amap.api.maps.CameraUpdateFactory;
import com.amap.api.maps.MapView;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.LatLng;
import com.amap.api.maps.model.MarkerOptions;
import com.amap.api.maps.model.MyLocationStyle;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSIONS = 9527;

    private MapView mapView;
    private AMap aMap;
    private ProgressBar progressBar;
    private DatabaseHelper dbHelper;
    
    private RecyclerView rvHistory;
    private AssetAdapter adapter;
    private List<AssetItem> assetList = new ArrayList<>();
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private TextView tvMapStatus;
    private TextView tvAssetCount;
    private TextView tvHistoryCount;
    private TextView tvHistorySummary;
    private TextView tvHistoryEmpty;

    private String currentPhotoPath;
    private ImageView currentPhotoPreview;
    private ActivityResultLauncher<Intent> takePhotoLauncher;
    private BottomSheetDialog addAssetSheetDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // 隐私合规检查 (高德地图 SDK 规定)
        try {
            AMapLocationClient.updatePrivacyShow(this, true, true);
            AMapLocationClient.updatePrivacyAgree(this, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        setContentView(R.layout.activity_main);

        mapView = findViewById(R.id.map);
        mapView.onCreate(savedInstanceState);
        
        progressBar = findViewById(R.id.progress_bar);
        dbHelper = new DatabaseHelper(this);

        initMap();
        initHistoryList();
        initCameraLauncher();
        checkPermissions();
        initUI();
        loadAssets();
    }

    private void initCameraLauncher() {
        takePhotoLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK) {
                        if (currentPhotoPreview != null && currentPhotoPath != null) {
                            currentPhotoPreview.setImageURI(Uri.fromFile(new File(currentPhotoPath)));
                        }
                    }
                }
        );
    }

    private void initMap() {
        if (aMap == null) {
            aMap = mapView.getMap();
        }

        MyLocationStyle myLocationStyle = new MyLocationStyle();
        myLocationStyle.myLocationType(MyLocationStyle.LOCATION_TYPE_LOCATION_ROTATE_NO_CENTER);
        myLocationStyle.interval(2000);
        myLocationStyle.strokeColor(Color.argb(0, 0, 0, 0));
        myLocationStyle.radiusFillColor(Color.argb(0, 0, 0, 0));
        
        aMap.setMyLocationStyle(myLocationStyle);
        aMap.getUiSettings().setMyLocationButtonEnabled(false);
        aMap.setMyLocationEnabled(true);
        aMap.moveCamera(CameraUpdateFactory.zoomTo(16));
        aMap.setTrafficEnabled(false);
    }

    private void initHistoryList() {
        View bottomSheet = findViewById(R.id.history_bottom_sheet);
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        
        tvHistoryCount = findViewById(R.id.tv_history_count);
        tvHistorySummary = findViewById(R.id.tv_history_summary);
        tvHistoryEmpty = findViewById(R.id.tv_history_empty);
        rvHistory = findViewById(R.id.rv_history);
        rvHistory.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AssetAdapter(assetList, item -> {
            LatLng latLng = new LatLng(item.getLatitude(), item.getLongitude());
            aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 18));
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
        });
        rvHistory.setAdapter(adapter);
    }

    private void initUI() {
        tvMapStatus = findViewById(R.id.tv_map_status);
        tvAssetCount = findViewById(R.id.tv_asset_count);

        FloatingActionButton fabLocate = findViewById(R.id.fab_locate);
        fabLocate.setOnClickListener(v -> {
            if (aMap != null && aMap.getMyLocation() != null) {
                LatLng latLng = new LatLng(aMap.getMyLocation().getLatitude(), aMap.getMyLocation().getLongitude());
                aMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 18));
                tvMapStatus.setText(R.string.msg_locate_ready);
            } else {
                Toast.makeText(this, R.string.msg_location_not_ready, Toast.LENGTH_SHORT).show();
            }
        });

        FloatingActionButton fabLayers = findViewById(R.id.fab_layers);
        fabLayers.setOnClickListener(v -> {
            if (aMap.isTrafficEnabled()) {
                aMap.setTrafficEnabled(false);
                aMap.setMapType(AMap.MAP_TYPE_NORMAL);
                Toast.makeText(this, R.string.msg_map_type_normal, Toast.LENGTH_SHORT).show();
            } else if (aMap.getMapType() == AMap.MAP_TYPE_NORMAL) {
                aMap.setMapType(AMap.MAP_TYPE_SATELLITE);
                Toast.makeText(this, R.string.msg_map_type_satellite, Toast.LENGTH_SHORT).show();
            } else {
                aMap.setMapType(AMap.MAP_TYPE_NORMAL);
                aMap.setTrafficEnabled(true);
                Toast.makeText(this, R.string.msg_map_type_traffic, Toast.LENGTH_SHORT).show();
            }
        });

        EditText etSearch = findViewById(R.id.et_search);
        etSearch.setOnEditorActionListener((v, actionId, event) -> {
            String query = etSearch.getText().toString().trim();
            filterAssets(query);
            return true;
        });

        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fab_add);
        fabAdd.setOnClickListener(v -> {
            if (aMap.getMyLocation() != null) {
                showAddAssetSheet(aMap.getMyLocation().getLatitude(), aMap.getMyLocation().getLongitude());
            } else {
                Toast.makeText(this, R.string.msg_location_not_ready, Toast.LENGTH_SHORT).show();
            }
        });

        aMap.setOnMapLongClickListener(latLng -> showAddAssetSheet(latLng.latitude, latLng.longitude));
    }

    private void filterAssets(String query) {
        aMap.clear();
        assetList.clear();
        List<AssetItem> allData = dbHelper.getAllAssets();
        if (query.isEmpty()) {
            assetList.addAll(allData);
        } else {
            for (AssetItem item : allData) {
                if (item.getName().contains(query) || item.getType().contains(query)) {
                    assetList.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
        for (AssetItem asset : assetList) {
            addMarker(asset);
        }
        updateDashboard();
        if (assetList.isEmpty()) {
            Toast.makeText(this, R.string.msg_no_result, Toast.LENGTH_SHORT).show();
        } else {
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
        }
    }

    private void showAddAssetSheet(double lat, double lon) {
        View view = getLayoutInflater().inflate(R.layout.dialog_add_asset, null);
        EditText etName = view.findViewById(R.id.et_asset_name);
        Spinner spinnerType = view.findViewById(R.id.spinner_type);
        CheckBox cbStatus = view.findViewById(R.id.cb_status);
        TextView tvCoordsPreview = view.findViewById(R.id.tv_asset_coords_preview);
        TextView btnCancel = view.findViewById(R.id.btn_cancel);
        View btnSave = view.findViewById(R.id.btn_save_asset);
        currentPhotoPreview = view.findViewById(R.id.iv_photo_preview);
        currentPhotoPath = null;
        tvCoordsPreview.setText(getString(
                R.string.label_coord_preview) + "  " + String.format(Locale.getDefault(), "%.6f, %.6f", lat, lon));

        currentPhotoPreview.setOnClickListener(v -> dispatchTakePictureIntent());

        addAssetSheetDialog = new BottomSheetDialog(this);
        addAssetSheetDialog.setContentView(view);
        addAssetSheetDialog.setOnDismissListener(dialog -> tvMapStatus.setText(R.string.label_map_status_ready));
        addAssetSheetDialog.show();
        tvMapStatus.setText(R.string.msg_ready_to_collect);

        btnCancel.setOnClickListener(v -> addAssetSheetDialog.dismiss());
        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String type = spinnerType.getSelectedItem().toString();
            int status = cbStatus.isChecked() ? 1 : 0;

            if (name.isEmpty()) {
                Toast.makeText(this, R.string.msg_input_name, Toast.LENGTH_SHORT).show();
                return;
            }

            AssetItem item = new AssetItem(name, type, lat, lon, status, currentPhotoPath, System.currentTimeMillis());
            long id = dbHelper.addAsset(item);
            item.setId((int) id);

            addMarker(item);
            assetList.add(0, item);
            adapter.notifyItemInserted(0);
            rvHistory.scrollToPosition(0);
            updateDashboard();
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            tvMapStatus.setText(R.string.label_map_status_ready);

            Toast.makeText(this, R.string.msg_save_success, Toast.LENGTH_SHORT).show();
            addAssetSheetDialog.dismiss();
        });
    }

    private void dispatchTakePictureIntent() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        File photoFile = null;
        try {
            photoFile = createImageFile();
        } catch (IOException ex) {
            Toast.makeText(this, R.string.msg_camera_error, Toast.LENGTH_SHORT).show();
        }
        if (photoFile != null) {
            Uri photoURI = FileProvider.getUriForFile(this,
                    "com.example.campus.fileprovider",
                    photoFile);
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
            takePhotoLauncher.launch(takePictureIntent);
        }
    }

    private File createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(imageFileName, ".jpg", storageDir);
        currentPhotoPath = image.getAbsolutePath();
        return image;
    }

    private void addMarker(AssetItem item) {
        aMap.addMarker(new MarkerOptions()
                .position(new LatLng(item.getLatitude(), item.getLongitude()))
                .title(item.getName())
                .snippet(item.getType() + (item.getStatus() == 1 ? " [故障]" : " [正常]"))
                .icon(BitmapDescriptorFactory.defaultMarker(
                        item.getStatus() == 1 ? BitmapDescriptorFactory.HUE_RED : BitmapDescriptorFactory.HUE_AZURE)));
    }

    private void loadAssets() {
        assetList.clear();
        List<AssetItem> data = dbHelper.getAllAssets();
        assetList.addAll(data);
        adapter.notifyDataSetChanged();
        
        for (AssetItem asset : assetList) {
            addMarker(asset);
        }
        updateDashboard();
    }

    private void updateDashboard() {
        int count = assetList.size();
        tvAssetCount.setText(getString(R.string.label_asset_count, count));
        tvHistoryCount.setText(getString(R.string.label_history_count, count));
        tvHistorySummary.setText(count == 0
                ? getString(R.string.history_empty)
                : getString(R.string.label_history_summary));
        tvHistoryEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);
        rvHistory.setVisibility(count == 0 ? View.GONE : View.VISIBLE);
    }

    private void checkPermissions() {
        String[] permissions = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.CAMERA
        };
        
        List<String> toRequest = new ArrayList<>();
        for (String p : permissions) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                toRequest.add(p);
            }
        }

        if (!toRequest.isEmpty()) {
            ActivityCompat.requestPermissions(this, toRequest.toArray(new String[0]), REQUEST_PERMISSIONS);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_PERMISSIONS) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                if (aMap != null) {
                    aMap.setMyLocationEnabled(true);
                }
            } else {
                Toast.makeText(this, R.string.msg_perm_denied, Toast.LENGTH_LONG).show();
            }
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mapView.onDestroy();
    }
}

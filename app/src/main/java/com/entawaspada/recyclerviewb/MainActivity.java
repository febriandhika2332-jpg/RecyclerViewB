package com.entawaspada.recyclerviewb;


import android.content.Intent;
import android.os.Bundle;
import android.view.KeyEvent;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.loopj.android.http.AsyncHttpClient;
import com.loopj.android.http.AsyncHttpResponseHandler;

import java.util.ArrayList;
import java.util.List;

import cz.msebera.android.httpclient.Header;

public class MainActivity extends AppCompatActivity {

    private FloatingActionButton _addButton, _refreshButton;
    private RecyclerView _recyclerView1;
    private List<MahasiswaModel> _mahasiswaModelList = new ArrayList<>();
    private MahasiswaAdapter _ma;
    private TextView _txtMahasiswaCount;
    private EditText _txtSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        _recyclerView1 = findViewById(R.id.recyclerView1);
        _txtMahasiswaCount = findViewById(R.id.txtMahasiswaCount);
        _txtSearch = findViewById(R.id.txtSearch);
        _addButton = findViewById(R.id.addButton);
        _refreshButton = findViewById(R.id.refreshButton);

        _recyclerView1.setLayoutManager(new LinearLayoutManager(this));
        _ma = new MahasiswaAdapter(_mahasiswaModelList);
        _recyclerView1.setAdapter(_ma);

        loadRecyclerView();
        initAddButton();
        initRefreshButton();
        initSearch();
    }

    private void initSearch() {
        _txtSearch.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_ENTER) {
                String filterText = _txtSearch.getText().toString().trim();
                if (!filterText.isEmpty()) {
                    filter(filterText);
                } else {
                    _ma.filter(_mahasiswaModelList);
                }
                return true;
            }
            return false;
        });
    }

    private void filter(String text) {
        List<MahasiswaModel> filteredList = new ArrayList<>();
        if (_mahasiswaModelList == null) return;

        for (MahasiswaModel item : _mahasiswaModelList) {
            if (item.getNama() != null && item.getNama().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(item);
            }
        }

        if (filteredList.isEmpty()) {
            Toast.makeText(this, "No Data Found...", Toast.LENGTH_SHORT).show();
        }
        _ma.filter(filteredList);
    }

    private void loadRecyclerView() {
        AsyncHttpClient ahc = new AsyncHttpClient();
        String url = "https://stmikpontianak.cloud/011100862/tampilMahasiswa.php";

        ahc.get(url, new AsyncHttpResponseHandler() {
            @Override
            public void onSuccess(int statusCode, Header[] headers, byte[] responseBody) {
                try {
                    Gson g = new Gson();
                    List<MahasiswaModel> result = g.fromJson(new String(responseBody), new TypeToken<List<MahasiswaModel>>(){}.getType());
                    _mahasiswaModelList.clear();
                    if (result != null) {
                        _mahasiswaModelList.addAll(result);
                    }
                    _ma.filter(_mahasiswaModelList);
                    _txtMahasiswaCount.setText("Total Mahasiswa : " + _mahasiswaModelList.size());
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(int statusCode, Header[] headers, byte[] responseBody, Throwable error) {
                Toast.makeText(MainActivity.this, "Error : " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void initAddButton() {
        _addButton.setOnClickListener(view -> {
            startActivity(new Intent(MainActivity.this, AddMahasiswaActivity.class));
        });
    }

    private void initRefreshButton() {
        _refreshButton.setOnClickListener(view -> loadRecyclerView());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRecyclerView();
    }
}
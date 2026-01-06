package com.example.pretest1;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etHari, etMapel, etJam, etTugas;
    Button btnTambah;
    ListView listData;

    ArrayList<String> data;
    ArrayAdapter<String> adapter;

    SharedPreferences sp;
    SharedPreferences.Editor editor;

    static final String PREF_NAME = "JADWAL_PREF";
    static final String KEY_DATA = "DATA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etHari = findViewById(R.id.etHari);
        etMapel = findViewById(R.id.etMapel);
        etJam = findViewById(R.id.etJam);
        etTugas = findViewById(R.id.etTugas);
        btnTambah = findViewById(R.id.btnTambah);
        listData = findViewById(R.id.listData);

        data = new ArrayList<>();

        // Adapter dengan format & warna
        adapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_list_item_1,
                data
        ) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                TextView tv = view.findViewById(android.R.id.text1);

                tv.setText(Html.fromHtml(formatTampilan(data.get(position))));
                tv.setPadding(24, 24, 24, 24);
                tv.setLineSpacing(8f, 1f);

                return view;
            }
        };

        listData.setAdapter(adapter);

        sp = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        editor = sp.edit();

        loadData();

        // Tambah jadwal
        btnTambah.setOnClickListener(v -> {
            String hari = etHari.getText().toString().trim();
            String[] mapel = etMapel.getText().toString().split("\n");
            String[] jam = etJam.getText().toString().split("\n");
            String[] tugas = etTugas.getText().toString().split("\n");

            if (hari.isEmpty() || mapel.length != jam.length || mapel.length != tugas.length) {
                Toast.makeText(this,
                        "Jumlah baris Mapel, Jam, dan Tugas harus sama!",
                        Toast.LENGTH_LONG).show();
                return;
            }

            String simpan = hari + "|" +
                    String.join(",", mapel) + "|" +
                    String.join(",", jam) + "|" +
                    String.join(",", tugas);

            data.add(simpan);
            adapter.notifyDataSetChanged();
            saveData();

            etHari.setText("");
            etMapel.setText("");
            etJam.setText("");
            etTugas.setText("");
        });

        // EDIT & ✅ SELESAI TUGAS
        listData.setOnItemClickListener((parent, view, position, id) -> {

            String dataLama = data.get(position);
            String[] bagian = dataLama.split("\\|");

            String hari = bagian[0];
            String[] mapel = bagian[1].split(",");
            String[] jam = bagian[2].split(",");
            String[] tugas = bagian[3].split(",");

            String[] pilihan = {"✏️ Edit Tugas", "✅ Tandai Selesai"};

            new AlertDialog.Builder(this)
                    .setTitle("Aksi Tugas")
                    .setItems(pilihan, (dialog, which) -> {

                        // ✏️ Edit tugas
                        if (which == 0) {
                            EditText input = new EditText(this);
                            input.setHint("Isi tugas baru (1 baris = 1 tugas)");

                            new AlertDialog.Builder(this)
                                    .setTitle("Edit Tugas")
                                    .setView(input)
                                    .setPositiveButton("Simpan", (d, w) -> {

                                        String[] tugasBaru = input.getText().toString().split("\n");

                                        if (tugasBaru.length != tugas.length) {
                                            Toast.makeText(this,
                                                    "Jumlah tugas harus sama!",
                                                    Toast.LENGTH_SHORT).show();
                                            return;
                                        }

                                        String simpanBaru = hari + "|" +
                                                String.join(",", mapel) + "|" +
                                                String.join(",", jam) + "|" +
                                                String.join(",", tugasBaru);

                                        data.set(position, simpanBaru);
                                        adapter.notifyDataSetChanged();
                                        saveData();
                                    })
                                    .setNegativeButton("Batal", null)
                                    .show();
                        }

                        // ✅ Tandai selesai
                        else {
                            for (int i = 0; i < tugas.length; i++) {
                                if (!tugas[i].startsWith("✔ ")) {
                                    tugas[i] = "✔ " + tugas[i];
                                }
                            }

                            String simpanBaru = hari + "|" +
                                    String.join(",", mapel) + "|" +
                                    String.join(",", jam) + "|" +
                                    String.join(",", tugas);

                            data.set(position, simpanBaru);
                            adapter.notifyDataSetChanged();
                            saveData();
                        }
                    })
                    .show();
        });
    }

    // Format tampilan berwarna & rapi
    private String formatTampilan(String dataPolos) {
        String[] bagian = dataPolos.split("\\|");

        String hari = bagian[0];
        String[] mapel = bagian[1].split(",");
        String[] jam = bagian[2].split(",");
        String[] tugas = bagian[3].split(",");

        StringBuilder hasil = new StringBuilder();

        hasil.append("<b><font color='#D81B60' size='5'>")
                .append(hari.toUpperCase())
                .append("</font></b><br><br>");

        for (int i = 0; i < mapel.length; i++) {
            hasil.append("• <b><font color='#7E57C2'>")
                    .append(mapel[i])
                    .append("</font></b><br>")
                    .append("<font color='#616161'>  Jam   : ")
                    .append(jam[i])
                    .append("</font><br>")
                    .append("<font color='#F06292'>  Tugas : ")
                    .append(tugas[i])
                    .append("</font><br><br>");
        }

        hasil.append("<font color='#E0E0E0'>────────────────────────</font>");

        return hasil.toString();
    }

    // Simpan data
    private void saveData() {
        StringBuilder sb = new StringBuilder();
        for (String s : data) sb.append(s).append(";");
        editor.putString(KEY_DATA, sb.toString());
        editor.apply();
    }

    // Load data
    private void loadData() {
        String saved = sp.getString(KEY_DATA, "");
        if (!saved.isEmpty()) {
            String[] items = saved.split(";");
            for (String s : items) {
                if (!s.isEmpty()) data.add(s);
            }
            adapter.notifyDataSetChanged();
        }
    }
}

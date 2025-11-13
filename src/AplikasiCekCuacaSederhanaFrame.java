
import java.awt.Image;
import java.awt.event.ItemEvent;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import javax.imageio.ImageIO;
import javax.swing.DefaultComboBoxModel;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import org.json.JSONArray;
import org.json.JSONObject;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */

/**
 *
 * @author USER
 */
public class AplikasiCekCuacaSederhanaFrame extends javax.swing.JFrame {

    private final DefaultTableModel model;

    /**
     * Creates new form AplikasiCekCuacaSederhanaFrame
     */
    public AplikasiCekCuacaSederhanaFrame() {
        initComponents();
        muatKotaFavorit();
        
        model = new DefaultTableModel(new String[]{"Kota", "Suhu (°C)", "Kondisi"}, 0);
        tblCuaca.setModel(model);
    }
    
    private void muatKotaFavorit() {
        try (BufferedReader reader = new BufferedReader(new FileReader("favorit.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                cmbFavorit.addItem(line);
            }
        } catch (IOException e) {
            System.out.println("Belum ada file favorit, akan dibuat otomatis.");
        }
    }

    
    private void tampilkanCuaca(String jsonResponse) {
        try {
            JSONObject obj = new JSONObject(jsonResponse);
            JSONObject main = obj.getJSONObject("main");
            JSONArray weatherArr = obj.getJSONArray("weather");
            JSONObject weather = weatherArr.getJSONObject(0);

            double temp = main.getDouble("temp");
            String kondisi = weather.getString("main");
            String kota = obj.getString("name");

            // tampil di label
            lblHasil.setText("Suhu: " + temp + "°C | Cuaca: " + kondisi);
            tampilkanGambarCuaca(kondisi);

            // tampil juga di JTable
            DefaultTableModel model = (DefaultTableModel) tblCuaca.getModel();
            model.addRow(new Object[]{kota, temp, kondisi});

        } catch (Exception e) {
            lblHasil.setText("Gagal menampilkan data cuaca");
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    private String getWeather(String city) {
        String apiKey = "aca8571fee2b267b037c1499021173e3";
        String urlString = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + apiKey + "&units=metric";
        try {
            URL url = new URL(urlString);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
//            System.out.println(response.toString());
            return response.toString();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private void tampilkanGambarCuaca(String kondisi) {
        try {
            String imageUrl = "";

            if (kondisi.equalsIgnoreCase("Clear")) 
                imageUrl = "https://cdn-icons-png.flaticon.com/512/869/869869.png"; // ☀️ cerah
            else if (kondisi.equalsIgnoreCase("Clouds")) 
                imageUrl = "https://cdn-icons-png.flaticon.com/512/414/414825.png"; // ☁️ berawan
            else if (kondisi.equalsIgnoreCase("Rain")) 
                imageUrl = "https://cdn-icons-png.flaticon.com/512/1163/1163624.png"; // 🌧️ hujan
            else if (kondisi.equalsIgnoreCase("Thunderstorm")) 
                imageUrl = "https://cdn-icons-png.flaticon.com/512/1146/1146860.png"; // ⛈️ badai
            else if (kondisi.equalsIgnoreCase("Snow")) 
                imageUrl = "https://cdn-icons-png.flaticon.com/512/642/642102.png"; // ❄️ salju
            else 
                imageUrl = "https://cdn-icons-png.flaticon.com/512/869/869869.png"; // default cerah

            // 🔹 Ambil gambar dari URL
            URL url = new URL(imageUrl);
            Image image = ImageIO.read(url);

            // 🔹 Ubah ukuran gambar agar pas di label (misalnya 100x100 pixel)
            Image scaledImage = image.getScaledInstance(20, 20, Image.SCALE_SMOOTH);

            // 🔹 Set gambar ke JLabel
            lblGambarCuaca.setIcon(new ImageIcon(scaledImage));

        } catch (Exception e) {
            System.out.println("Gagal memuat gambar: " + e.getMessage());
        }
    }


    private void tambahKotaFavorit(String kota) {
        if (kota != null && !kota.isEmpty()) {
            DefaultComboBoxModel model = (DefaultComboBoxModel) cmbFavorit.getModel();
            boolean sudahAda = false;

            // cek apakah kota sudah ada
            for (int i = 0; i < model.getSize(); i++) {
                if (model.getElementAt(i).toString().equalsIgnoreCase(kota)) {
                    sudahAda = true;
                    break;
                }
            }

            if (!sudahAda) {
                cmbFavorit.addItem(kota);
                simpanKotaFavorit(); // otomatis simpan ke file
                JOptionPane.showMessageDialog(this, "Kota " + kota + " ditambahkan ke favorit!");
            } else {
                JOptionPane.showMessageDialog(this, "Kota sudah ada di daftar favorit!");
            }
        }
    }
    
    private void simpanKotaFavorit() {
        try (FileWriter writer = new FileWriter("favorit.txt")) {
            for (int i = 0; i < cmbFavorit.getItemCount(); i++) {
                writer.write(cmbFavorit.getItemAt(i).toString() + "\n");
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan daftar favorit!");
        }
    }

    
    private void simpanDataKeCSV() {
        try (FileWriter writer = new FileWriter("data_cuaca.csv")) {
            DefaultTableModel model = (DefaultTableModel) tblCuaca.getModel();
            for (int i = 0; i < model.getRowCount(); i++) {
                writer.write(
                    model.getValueAt(i, 0) + "," +
                    model.getValueAt(i, 1) + "," +
                    model.getValueAt(i, 2) + "\n"
                );
            }
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan data!");
        }
    }
    
    private void muatDataDariCSV() {
        DefaultTableModel model = (DefaultTableModel) tblCuaca.getModel();
        model.setRowCount(0);
        try (BufferedReader br = new BufferedReader(new FileReader("data_cuaca.csv"))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                model.addRow(data);
            }
            JOptionPane.showMessageDialog(this, "Data berhasil dimuat!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data!");
        }
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudul = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        txtKota = new javax.swing.JTextField();
        btnCekCuaca = new javax.swing.JButton();
        cmbFavorit = new javax.swing.JComboBox<>();
        lblHasil = new javax.swing.JLabel();
        lblGambarCuaca = new javax.swing.JLabel();
        btnSimpan = new javax.swing.JButton();
        btnMuat = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblCuaca = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblJudul.setText("Aplikasi Cek Cuaca Sederhana");

        jLabel1.setText("Kota");

        btnCekCuaca.setText("Cek Cuaca");
        btnCekCuaca.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCekCuacaActionPerformed(evt);
            }
        });

        cmbFavorit.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbFavoritItemStateChanged(evt);
            }
        });

        lblHasil.setText("Hasil");

        lblGambarCuaca.setText("Gambar Cuaca");

        btnSimpan.setText("Export");
        btnSimpan.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanActionPerformed(evt);
            }
        });

        btnMuat.setText("Import");
        btnMuat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMuatActionPerformed(evt);
            }
        });

        tblCuaca.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane1.setViewportView(tblCuaca);

        jButton1.setText("Simpan Kota Favorit");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(140, 140, 140)
                        .addComponent(lblJudul))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(42, 42, 42)
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblHasil)
                                .addGap(78, 78, 78)
                                .addComponent(lblGambarCuaca))
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtKota, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(21, 21, 21)
                                        .addComponent(btnCekCuaca)))
                                .addGap(38, 38, 38)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(cmbFavorit, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(27, 27, 27)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 431, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(22, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnSimpan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnMuat)
                .addGap(21, 21, 21))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblJudul)
                .addGap(41, 41, 41)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtKota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbFavorit, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnCekCuaca)
                    .addComponent(jButton1))
                .addGap(38, 38, 38)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblHasil)
                    .addComponent(lblGambarCuaca))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnSimpan)
                    .addComponent(btnMuat))
                .addContainerGap(88, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnCekCuacaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCekCuacaActionPerformed
        String kota = txtKota.getText().trim();
        if (kota.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan nama kota terlebih dahulu!");
            return;
        }
        String hasil = getWeather(kota);
        tampilkanCuaca(hasil);;
    }//GEN-LAST:event_btnCekCuacaActionPerformed

    private void cmbFavoritItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbFavoritItemStateChanged
        if (evt.getStateChange() == ItemEvent.SELECTED) {
            txtKota.setText(cmbFavorit.getSelectedItem().toString());
        }
    }//GEN-LAST:event_cmbFavoritItemStateChanged

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        simpanDataKeCSV();
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnMuatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMuatActionPerformed
        muatDataDariCSV();
    }//GEN-LAST:event_btnMuatActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        String kota = txtKota.getText().trim();
        tambahKotaFavorit(kota);
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaSederhanaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaSederhanaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaSederhanaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(AplikasiCekCuacaSederhanaFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new AplikasiCekCuacaSederhanaFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCekCuaca;
    private javax.swing.JButton btnMuat;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cmbFavorit;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblGambarCuaca;
    private javax.swing.JLabel lblHasil;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JTable tblCuaca;
    private javax.swing.JTextField txtKota;
    // End of variables declaration//GEN-END:variables
}

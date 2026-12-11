public class HpUltraZoom extends UnitHandphone{
   private String kemampuanZoom;
   
   public HpUltraZoom(String imei, String merk, String tipeHp, String storage, double tarifPerHari, String gambar, String status, String kemampuanZoom) {
        super(imei, merk, tipeHp, storage, tarifPerHari, gambar, status);
        this.kemampuanZoom = kemampuanZoom;
    }

    public String getKemampuanZoom() { 
        return kemampuanZoom; 
    }
    public void setKemampuanZoom(String kemampuanZoom) { 
        this.kemampuanZoom = kemampuanZoom; 
    }

    @Override
    public String getKategori() {
        return "ULTRA_ZOOM";
    }

    @Override
    public String getFiturUnggulan() {
        return kemampuanZoom;
    }

    @Override
    public double hitungBiayaSewa(int hari, double biayaAksesoris) {
        double subtotal = getTarifPerHari()*hari;
        if (hari >= 3){
          subtotal = subtotal * 0.90;  
        }
        return subtotal + biayaAksesoris;
    }

    @Override
    public double hitungDenda(int hariTelat) {
        if (hariTelat<=0){
           return 0; 
        }
        return hariTelat * (getTarifPerHari() + 50000);
    }
}

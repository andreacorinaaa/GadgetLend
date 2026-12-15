public class HpProVideo extends UnitHandphone{
    private String fiturVideo;

    public HpProVideo(String imei, String merk, String tipeHp, String storage, double tarifPerHari, String gambar, String status, String fiturVideo) {
        super(imei, merk, tipeHp, storage, tarifPerHari, gambar, status);
        this.fiturVideo = fiturVideo;
    }

    public String getFiturVideo() { 
        return fiturVideo; 
    }
    public void setFiturVideo(String fiturVideo) { 
        this.fiturVideo = fiturVideo; 
    }

    @Override
    public String getKategori() {
        return "PRO_VIDEO";
    }

    @Override
    public String getFiturUnggulan() {
        return fiturVideo;
    }

    @Override
    public double hitungBiayaSewa(int hari, double biayaAksesoris) {
        double asuransiLensa = 15000 * hari;
        return (getTarifPerHari()*hari)+ asuransiLensa + biayaAksesoris;
    }

    @Override
    public double hitungDenda(int hariTelat) {
       if (hariTelat<=0){
           return 0; 
        }
        return hariTelat * (getTarifPerHari() + 75000); 
    }

}

public abstract class UnitHandphone {
    private String imei;
    private String merk;
    private String tipeHp;
    private String storage;
    private double tarifPerHari;
    private String gambar;
    private String status;

    public UnitHandphone(String imei, String merk, String tipeHp, String storage, double tarifPerHari, String gambar, String status) {
        this.imei = imei;
        this.merk = merk;
        this.tipeHp = tipeHp;
        this.storage = storage;
        this.tarifPerHari = tarifPerHari;
        this.gambar = gambar;
        this.status = status;
    }

    public String getImei() { 
        return imei; 
    }

    public void setImei(String imei) { 
        this.imei = imei; 
    }

    public String getMerk() { 
        return merk; 
    }
    public void setMerk(String merk) {
         this.merk = merk; 
    }

    public String getTipeHp() { 
        return tipeHp; 
    }
    public void setTipeHp(String tipeHp) { 
        this.tipeHp = tipeHp; 
    }

    public String getStorage() { 
        return storage; 
    }
    public void setStorage(String storage) { 
        this.storage = storage; 
    }

    public double getTarifPerHari() { 
        return tarifPerHari; 
    }
    public void setTarifPerHari(double tarifPerHari) { 
        this.tarifPerHari = tarifPerHari; 
    }

    public String getGambar() { 
        return gambar; 
    }
    public void setGambar(String gambar) {
         this.gambar = gambar; 
    }

    public String getStatus() { 
        return status; 
    }
    public void setStatus(String status) { 
        this.status = status; 
    }

    public abstract String getKategori();
    public abstract String getFiturUnggulan();
    public abstract double hitungBiayaSewa(int hari, double biayaAksesoris);
    public abstract double hitungDenda(int hariTelat);
}

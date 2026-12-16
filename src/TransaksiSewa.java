import java.time.*;
import java.time.temporal.*; //buat ngitung selisih kalendernya

public class TransaksiSewa {
    private int idSewa;
    private UnitHandphone unitHp;
    private Penyewa penyewa;
    private LocalDate tglSewa;
    private LocalDate tglJatuhTempo;
    private String paketAksesoris;
    private double totalBiaya;
    private double denda;
    private String metodeBayar;
    private String statusSewa;

    public TransaksiSewa(int idSewa, UnitHandphone unitHp, Penyewa penyewa, LocalDate tglSewa, LocalDate tglJatuhTempo, String paketAksesoris, double totalBiaya, double denda, String metodeBayar, String statusSewa) {
        this.idSewa = idSewa;
        this.unitHp = unitHp;
        this.penyewa = penyewa;
        this.tglSewa = tglSewa;
        this.tglJatuhTempo = tglJatuhTempo;
        this.paketAksesoris = paketAksesoris;
        this.totalBiaya = totalBiaya;
        this.denda = denda;
        this.metodeBayar = metodeBayar;
        this.statusSewa = statusSewa;
    }

    public int hitungHariTelat(LocalDate tglKembali) {
        long selisih = ChronoUnit.DAYS.between(tglJatuhTempo, tglKembali);
        if (selisih>0){
            return (int) selisih;
        }else{
            return 0;
        }
        
    }
    
    public int getIdSewa() { 
        return idSewa; 
    }
    public void setIdSewa(int idSewa) { 
        this.idSewa = idSewa; 
    }

    public UnitHandphone getUnitHp() { 
        return unitHp; 
    }
    public void setUnitHp(UnitHandphone unitHp) {
        this.unitHp = unitHp; 
    }

    public Penyewa getPenyewa() {
        return penyewa; 
    }
    public void setPenyewa(Penyewa penyewa) {
        this.penyewa = penyewa; 
    }

    public LocalDate getTglSewa() {
        return tglSewa; 
    }
    public void setTglSewa(LocalDate tglSewa) {
        this.tglSewa = tglSewa; 
    }

    public LocalDate getTglJatuhTempo() {
        return tglJatuhTempo; 
    }
    public void setTglJatuhTempo(LocalDate tglJatuhTempo) { 
        this.tglJatuhTempo = tglJatuhTempo; 
    }

    public String getPaketAksesoris() { 
        return paketAksesoris; 
    }
    public void setPaketAksesoris(String paketAksesoris) { 
        this.paketAksesoris = paketAksesoris; 
    }

    public double getTotalBiaya() { 
        return totalBiaya; 
    }
    public void setTotalBiaya(double totalBiaya) { 
        this.totalBiaya = totalBiaya; 
    }

    public double getDenda() { 
        return denda; 
    }
    public void setDenda(double denda) { 
        this.denda = denda; 
    }

    public String getMetodeBayar() { 
        return metodeBayar; 
    }
    public void setMetodeBayar(String metodeBayar) { 
        this.metodeBayar = metodeBayar; 
    }

    public String getStatusSewa() { 
        return statusSewa; 
    }
    public void setStatusSewa(String statusSewa) { 
        this.statusSewa = statusSewa; 
    }
}

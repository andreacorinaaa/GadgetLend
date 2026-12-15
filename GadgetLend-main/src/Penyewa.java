public class Penyewa {
    private int idPenyewa;
    private String namaPenyewa;
    private String noHp;
    private String jenisJaminan; 
    
    public Penyewa(int idPenyewa, String namaPenyewa, String noHp, String jenisJaminan){
        this.idPenyewa = idPenyewa;
        this.namaPenyewa = namaPenyewa;
        this.noHp = noHp;
        this.jenisJaminan = jenisJaminan; 
    }

    public int getIdPenyewa() { 
        return idPenyewa; 
    }
    public void setIdPenyewa(int idPenyewa) { 
        this.idPenyewa = idPenyewa; 
    }

    public String getNamaPenyewa() { 
        return namaPenyewa; 
    }
    public void setNamaPenyewa(String namaPenyewa) { 
        this.namaPenyewa = namaPenyewa; 
    }

    public String getNoHp() { 
        return noHp; 
    }
    public void setNoHp(String noHp) {
        this.noHp = noHp; 
    }

    public String getJenisJaminan() {
        return jenisJaminan; 
    }
    public void setJenisJaminan(String jenisJaminan) { 
        this.jenisJaminan = jenisJaminan; 
    }
}

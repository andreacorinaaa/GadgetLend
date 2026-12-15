public class Tunai implements Pembayaran{
    @Override
    public double prosesBayar(double totalTagihan, double uangBayar) {
        if(uangBayar < totalTagihan){
            return -1;
        }
        return uangBayar - totalTagihan;
    }

    @Override
    public String getNamaMetode() {
        return "TUNAI";
    }
}

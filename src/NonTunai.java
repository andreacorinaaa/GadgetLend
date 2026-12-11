public class NonTunai implements Pembayaran{
    
    public double prosesBayar(double totalTagihan, double uangBayar) {
        return 0.0;
    }

    public String getNamaMetode() {
        return "NON_TUNAI";
    }
}

public interface Pembayaran {
    double prosesBayar(double totalTagihan, double uangBayar);
    String getNamaMetode();
}
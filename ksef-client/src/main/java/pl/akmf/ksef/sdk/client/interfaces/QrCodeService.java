package pl.akmf.ksef.sdk.client.interfaces;

import pl.akmf.ksef.sdk.client.model.ApiException;

public interface QrCodeService {

    /**
     * Generuje kwadratowy obraz PNG z kodem QR.
     *
     * @param payloadUrl Adres do zakodowania.
     * @param pixelsPerModule Rozmiar pojedynczego modułu w pikselach przed przeskalowaniem.
     * @param qrCodeWidthAndHeight Długość boku wynikowego obrazu w pikselach.
     * @return Bajty obrazu PNG.
     * @throws ApiException jeśli nie uda się zakodować adresu lub zapisać obrazu PNG.
     */
    byte[] generateQrCode(String payloadUrl, int pixelsPerModule, int qrCodeWidthAndHeight) throws ApiException;

    byte[] generateQrCode(String payloadUrl) throws ApiException;

    /**
     * Dodaje wyśrodkowany podpis pod kodem QR.
     *
     * @param qrCodePng Bajty obrazu PNG zawierającego kod QR.
     * @param label Tekst do umieszczenia pod kodem.
     * @param fontSizePx Rozmiar czcionki podpisu.
     * @param fontName Nazwa czcionki podpisu.
     * @return Bajty obrazu PNG z kodem i podpisem.
     * @throws ApiException jeśli nie uda się odczytać obrazu lub zapisać wyniku.
     */
    byte[] addLabelToQrCode(byte[] qrCodePng, String label, int fontSizePx, String fontName) throws ApiException;

    byte[] addLabelToQrCode(byte[] qrCodePng, String label) throws ApiException;
}

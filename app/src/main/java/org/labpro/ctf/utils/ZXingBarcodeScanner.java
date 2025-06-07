package org.labpro.ctf.utils;

import com.github.sarxos.webcam.Webcam;
import com.google.zxing.*;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;

/** Simple ZXing‐based barcode scanner using Webcam‐Capture, with null‐camera guard. */
public class ZXingBarcodeScanner {

    public static void main(String[] args) {
        // 1) List all detected webcams
        List<Webcam> webcams = Webcam.getWebcams();

        // 2) If none found, pop up an error dialog and exit
        if (webcams.isEmpty()) {
            SwingUtilities.invokeLater(
                    () ->
                            JOptionPane.showMessageDialog(
                                    null,
                                    "No webcam detected! Please connect a camera and try again.",
                                    "Camera Error",
                                    JOptionPane.ERROR_MESSAGE));
            return;
        }

        // 3) Pick the first camera and set a reasonable resolution
        Webcam webcam = webcams.get(0);
        webcam.setViewSize(new Dimension(640, 480));
        webcam.open();

        // 4) Prepare ZXing reader with hints for EAN-13 & Code 128
        Map<DecodeHintType, Object> hints = new EnumMap<>(DecodeHintType.class);
        hints.put(
                DecodeHintType.POSSIBLE_FORMATS,
                List.of(BarcodeFormat.EAN_13, BarcodeFormat.CODE_128));
        MultiFormatReader reader = new MultiFormatReader();
        reader.setHints(hints);

        // 5) Capture & decode loop
        while (true) {
            BufferedImage image = webcam.getImage();
            if (image == null) continue;

            try {
                LuminanceSource source = new BufferedImageLuminanceSource(image);
                BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));
                Result result = reader.decode(bitmap);

                System.out.printf(
                        "Decoded [%s]: %s%n", result.getBarcodeFormat(), result.getText());

                // Optionally break here if you only want one scan:
                // break;

            } catch (NotFoundException e) {
                // No barcode in this frame or invalid checksum → ignore
            }

            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {
            }
        }
    }
}

package org.labpro.ctf.plugin_bad_apple;

import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import org.jcodec.api.FrameGrab;
import org.jcodec.api.JCodecException;
import org.jcodec.common.io.NIOUtils;
import org.jcodec.common.model.Picture;
import org.jcodec.scale.AWTUtil;
import org.labpro.ctf.plugins.AppPlugin;
import org.labpro.ctf.state.AppState;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BadApplePlugin implements AppPlugin {
    private AppState appState;
    private ScheduledExecutorService scheduler;
    private volatile boolean isPlaying = false;
    private volatile boolean isPaused = false;
    private volatile boolean isLoading = false;
    private int currentFrame = 0;
    private File tempVideoFile;
    private Button playButton;
    private ProgressBar progressBar;
    private List<String> precomputedFrames = new ArrayList<>();
    private int totalFrames = 0;

    @Override
    public String getPluginName() {
        return "Bad Apple Plugin";
    }

    @Override
    public Node getView() {
        TextArea textArea = new TextArea();
        textArea.setEditable(false);
        textArea.setWrapText(false);
        textArea.setFont(Font.font("Monospaced", 8));
        textArea.setStyle("-fx-control-inner-background: black; -fx-text-fill: white;");
        textArea.setPrefColumnCount(80);
        textArea.setPrefRowCount(40);

        ScrollPane scrollPane = new ScrollPane(textArea);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        
        playButton = new Button("Load Bad Apple");
        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(200);
        progressBar.setVisible(false);
        
        VBox container = new VBox(5);
        container.getChildren().addAll(playButton, progressBar, scrollPane);
        
        textArea.setText("Bad Apple ASCII Animation Plugin\n\nClick 'Load Bad Apple' to pre-process all frames.\nThis will take a moment but enables smooth playback with audio.");
        
        playButton.setOnAction(event -> {
            if (isLoading) return;
            
            if (precomputedFrames.isEmpty()) {
                startLoading(textArea);
            } else if (!isPlaying) {
                startPlayback(textArea);
            } else {
                if (isPaused) {
                    resumePlayback();
                } else {
                    pausePlayback();
                }
            }
        });

        return container;
    }

    private void startLoading(TextArea textArea) {
        if (isLoading) return;
        
        isLoading = true;
        playButton.setText("Loading...");
        playButton.setDisable(true);
        progressBar.setVisible(true);
        progressBar.setProgress(0);
        
        textArea.setText("Loading and converting video frames to ASCII...\nThis may take 30-60 seconds depending on video length.");
        
        CompletableFuture.runAsync(() -> {
            try {
                tempVideoFile = copyResourceToTempFile("/bad_apple.mp4");
                if (tempVideoFile == null) {
                    Platform.runLater(() -> {
                        textArea.setText("Error: Could not find bad_apple.mp4 resource");
                        resetLoadingState();
                    });
                    return;
                }

                FrameGrab frameGrab = FrameGrab.createFrameGrab(NIOUtils.readableChannel(tempVideoFile));
                totalFrames = frameGrab.getVideoTrack().getMeta().getTotalFrames();
                precomputedFrames = new ArrayList<>(totalFrames);
                
                Platform.runLater(() -> {
                    textArea.setText("Converting " + totalFrames + " frames to ASCII...\nProgress: 0/" + totalFrames);
                });

                for (int i = 0; i < totalFrames; i++) {
                    try {
                        Picture picture = frameGrab.getNativeFrame();
                        if (picture != null) {
                            BufferedImage img = AWTUtil.toBufferedImage(picture);
                            String ascii = AsciiConverter.convert(img, 80);
                            precomputedFrames.add(ascii);
                        } else {
                            precomputedFrames.add(""); // empty frame
                        }
                        
                        if (i % 50 == 0 || i == totalFrames - 1) {
                            final int currentI = i;
                            Platform.runLater(() -> {
                                double progress = (double) (currentI + 1) / totalFrames;
                                progressBar.setProgress(progress);
                                textArea.setText("Converting frames to ASCII...\nProgress: " + (currentI + 1) + "/" + totalFrames + 
                                    " (" + String.format("%.1f", progress * 100) + "%)");
                            });
                        }
                    } catch (IOException e) {
                        Platform.runLater(() -> {
                            textArea.setText("Error during frame conversion: " + e.getMessage());
                            resetLoadingState();
                        });
                        return;
                    }
                }

                Platform.runLater(() -> {
                    textArea.setText("Loading complete! " + precomputedFrames.size() + " frames ready.\nClick 'Play Bad Apple' to start!");
                    playButton.setText("Play Bad Apple");
                    playButton.setDisable(false);
                    progressBar.setVisible(false);
                    isLoading = false;
                });

            } catch (IOException | JCodecException e) {
                Platform.runLater(() -> {
                    textArea.setText("Error loading video: " + e.getMessage());
                    resetLoadingState();
                });
            }
        });
    }

    private void startPlayback(TextArea textArea) {
        if (isPlaying || precomputedFrames.isEmpty()) return;
        
        isPlaying = true;
        isPaused = false;
        currentFrame = 0;
        playButton.setText("Pause");

        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(() -> {
            if (!isPlaying || isPaused) return;
            
            if (currentFrame >= precomputedFrames.size()) {
                currentFrame = 0; // loop
            }
            
            String ascii = precomputedFrames.get(currentFrame);
            Platform.runLater(() -> {
                if (isPlaying && !isPaused) {
                    textArea.setText(ascii);
                }
            });
            currentFrame++;
            
        }, 0, 33, TimeUnit.MILLISECONDS); // ~30 FPS for smooth playback
    }

    private void pausePlayback() {
        isPaused = true;
        playButton.setText("Resume");
    }

    private void resumePlayback() {
        isPaused = false;
        playButton.setText("Pause");
    }

    private File copyResourceToTempFile(String resourcePath) {
        try (InputStream inputStream = getClass().getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                return null;
            }

            File tempFile = Files.createTempFile("bad_apple_", ".mp4").toFile();
            tempFile.deleteOnExit();

            try (FileOutputStream outputStream = new FileOutputStream(tempFile)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }

            return tempFile;
        } catch (IOException e) {
            return null;
        }
    }

    private void resetLoadingState() {
        isLoading = false;
        playButton.setText("Load Bad Apple");
        playButton.setDisable(false);
        progressBar.setVisible(false);
        progressBar.setProgress(0);
    }

    private void resetPlaybackState() {
        isPlaying = false;
        isPaused = false;
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdownNow();
        }
        
        Platform.runLater(() -> {
            if (precomputedFrames.isEmpty()) {
                playButton.setText("Load Bad Apple");
            } else {
                playButton.setText("Play Bad Apple");
            }
        });
    }

    private void stopPlayback() {
        resetPlaybackState();
        
        // clean up temporary file
        if (tempVideoFile != null && tempVideoFile.exists()) {
            tempVideoFile.delete();
        }
    }

    @Override
    public Node getIcon() {
        return null;
    }

    @Override
    public void setState(AppState appState) {
        this.appState = appState;
    }

    public void shutdown() {
        stopPlayback();
    }
}

class AsciiConverter {
    private static final char[] CHARS = {'#', 'A', '@', '%', 'S', '<', '*', ':', ',', '.'};

    private AsciiConverter() {
        // static helper
    }

    public static String convert(BufferedImage image, int width) {
        int imgW = image.getWidth();
        int imgH = image.getHeight();
        int newH = (int) (imgH * ((double) width / imgW) * 0.5);
        BufferedImage scaled = new BufferedImage(width, newH, BufferedImage.TYPE_BYTE_GRAY);
        scaled.getGraphics().drawImage(image, 0, 0, width, newH, null);

        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < newH; y++) {
            for (int x = 0; x < width; x++) {
                int gray = new java.awt.Color(scaled.getRGB(x, y)).getRed();
                sb.append(CHARS[(gray * (CHARS.length - 1)) / 255]);
            }
            sb.append("\n");
        }
        return sb.toString();
    }
}

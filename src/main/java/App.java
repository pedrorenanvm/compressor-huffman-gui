import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;

public class App extends Application {

    private File selectedFile;
    private Label lblStatus;
    private Label lblFileInfo;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Compressor Huffman - Estrutura de Dados");

        // --- Componentes da Tela ---

        // Título
        Label title = new Label("Huffman Compressor");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));

        // Labels de Status
        lblStatus = new Label("Nenhum arquivo selecionado.");
        lblFileInfo = new Label("");
        lblStatus.setWrapText(true);

        // Botões
        Button btnSelect = new Button("Selecionar Arquivo");
        Button btnCompress = new Button("Comprimir Arquivo (.huff)");
        Button btnDecompress = new Button("Descomprimir Arquivo");

        // Estilização básica dos botões
        String btnStyle = "-fx-font-size: 14px; -fx-padding: 10px 20px;";
        btnSelect.setStyle(btnStyle);
        btnCompress.setStyle(btnStyle + "-fx-background-color: #4CAF50; -fx-text-fill: white;");
        btnDecompress.setStyle(btnStyle + "-fx-background-color: #2196F3; -fx-text-fill: white;");

        // Desabilitar botões até selecionar arquivo
        btnCompress.setDisable(true);
        btnDecompress.setDisable(true);

        // --- Ações dos Botões ---

        // 1. Ação de Selecionar
        btnSelect.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Escolha um arquivo");
            selectedFile = fileChooser.showOpenDialog(stage);

            if (selectedFile != null) {
                lblStatus.setText("Arquivo: " + selectedFile.getName());
                lblFileInfo.setText("Tamanho: " + formatSize(selectedFile.length()));

                // Habilita os botões
                btnCompress.setDisable(false);
                btnDecompress.setDisable(false);
            }
        });

        // 2. Ação de Comprimir
        btnCompress.setOnAction(e -> {
            if (selectedFile == null) return;
            try {
                String inputPath = selectedFile.getAbsolutePath();
                // Simplesmente adiciona .huff ao final
                String outputPath = inputPath + ".huff";

                // CHAMA O BACKEND
                HuffmanCompressor.compressFile(inputPath, outputPath);

                File original = new File(inputPath);
                File compressed = new File(outputPath);
                double ratio = 100.0 - ((double) compressed.length() / original.length() * 100);

                showAlert(Alert.AlertType.INFORMATION, "Sucesso!",
                        "Arquivo comprimido gerado:\n" + compressed.getName() +
                                "\n\nTamanho Original: " + formatSize(original.length()) +
                                "\nTamanho Comprimido: " + formatSize(compressed.length()) +
                                "\nTaxa de Compressão: " + String.format("%.2f", ratio) + "% de redução");

            } catch (IOException ex) {
                showAlert(Alert.AlertType.ERROR, "Erro", "Falha ao comprimir: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        // 3. Ação de Descomprimir (A CORREÇÃO ESTÁ AQUI)
        btnDecompress.setOnAction(e -> {
            if (selectedFile == null) return;
            try {
                String inputPath = selectedFile.getAbsolutePath();
                File file = new File(inputPath);
                String directory = file.getParent();
                String fileName = file.getName();

                // Passo 1: Se o arquivo termina com .huff, removemos essa extensão primeiro
                // Ex: "foto.jpg.huff" vira "foto.jpg"
                if (fileName.endsWith(".huff")) {
                    fileName = fileName.substring(0, fileName.length() - 5);
                }

                // Passo 2: Inserir "_recuperado" ANTES da extensão original
                String newName;
                int lastDotIndex = fileName.lastIndexOf('.');

                if (lastDotIndex > 0) {
                    // Tem extensão (ex: foto.jpg)
                    String namePart = fileName.substring(0, lastDotIndex); // "foto"
                    String extPart = fileName.substring(lastDotIndex);     // ".jpg"
                    newName = namePart + "_recuperado" + extPart;          // "foto_recuperado.jpg"
                } else {
                    // Não tem extensão ou começa com ponto (ex: arquivo_sem_extensao)
                    newName = fileName + "_recuperado";
                }

                String outputPath = directory + File.separator + newName;

                // CHAMA O BACKEND
                HuffmanCompressor.decompressFile(inputPath, outputPath);

                showAlert(Alert.AlertType.INFORMATION, "Sucesso!",
                        "Arquivo recuperado salvo como:\n" + newName);

            } catch (IOException ex) {
                showAlert(Alert.AlertType.ERROR, "Erro", "Falha ao descomprimir:\n" + ex.getMessage());
                ex.printStackTrace();
            }
        });

        // --- Layout ---
        VBox layout = new VBox(20);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(title, btnSelect, lblStatus, lblFileInfo, btnCompress, btnDecompress);

        Scene scene = new Scene(layout, 500, 400);
        stage.setScene(scene);
        stage.show();
    }

    private String formatSize(long v) {
        if (v < 1024) return v + " B";
        int z = (63 - Long.numberOfLeadingZeros(v)) / 10;
        return String.format("%.1f %sB", (double)v / (1L << (z*10)), " KMGTPE".charAt(z));
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}
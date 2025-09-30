import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.stage.FileChooser;
import java.io.*;
import java.util.*;
import java.nio.file.Files;

public class GUI extends Application {
    private TextArea inputArea;
    private TextArea outputArea;
    private TextArea errorArea;
    private Assembler assembler;
    private Simulator simulator;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        assembler = new Assembler();
        simulator = new Simulator();

        // Ana düzen
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Üst menü
        MenuBar menuBar = createMenuBar();
        root.setTop(menuBar);

        // Sol panel - Assembly kodu girişi
        VBox leftPanel = new VBox(10);
        leftPanel.setPadding(new Insets(10));

        Label inputLabel = new Label("Assembly Kodu:");
        inputArea = new TextArea();
        inputArea.setPrefRowCount(20);
        inputArea.setPrefColumnCount(40);

        leftPanel.getChildren().addAll(inputLabel, inputArea);

        // Sağ panel - Makine kodu çıktısı ve hatalar
        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(10));

        Label outputLabel = new Label("Makine Kodu:");
        outputArea = new TextArea();
        outputArea.setPrefRowCount(10);
        outputArea.setEditable(false);

        Label errorLabel = new Label("Hatalar:");
        errorArea = new TextArea();
        errorArea.setPrefRowCount(10);
        errorArea.setEditable(false);
        errorArea.setStyle("-fx-text-fill: red;");

        rightPanel.getChildren().addAll(outputLabel, outputArea, errorLabel, errorArea);

        // Butonlar
        HBox buttonBox = new HBox(10);
        Button assembleButton = new Button("Derle");
        assembleButton.setOnAction(e -> assembleCode());

        Button simulateButton = new Button("Simüle Et");
        simulateButton.setOnAction(e -> simulateCode());

        Button clearButton = new Button("Temizle");
        clearButton.setOnAction(e -> clearAll());

        buttonBox.getChildren().addAll(assembleButton, simulateButton, clearButton);

        // Ana düzeni oluştur
        HBox mainContent = new HBox(20);
        mainContent.getChildren().addAll(leftPanel, rightPanel);

        root.setCenter(mainContent);
        root.setBottom(buttonBox);

        // Sahneyi oluştur
        Scene scene = new Scene(root, 1000, 600);
        primaryStage.setTitle("Motorola 6800 Assembler");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();

        // Dosya menüsü
        Menu fileMenu = new Menu("Dosya");
        MenuItem newItem = new MenuItem("Yeni");
        newItem.setOnAction(e -> newFile());

        MenuItem openItem = new MenuItem("Aç");
        openItem.setOnAction(e -> openFile());

        MenuItem saveItem = new MenuItem("Kaydet");
        saveItem.setOnAction(e -> saveFile());

        MenuItem exitItem = new MenuItem("Çıkış");
        exitItem.setOnAction(e -> System.exit(0));

        fileMenu.getItems().addAll(newItem, openItem, saveItem, new SeparatorMenuItem(), exitItem);

        // Yardım menüsü
        Menu helpMenu = new Menu("Yardım");
        MenuItem aboutItem = new MenuItem("Hakkında");
        aboutItem.setOnAction(e -> showAbout());
        helpMenu.getItems().add(aboutItem);

        menuBar.getMenus().addAll(fileMenu, helpMenu);

        return menuBar;
    }

    private void newFile() {
        clearAll();
    }

    private void openFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Assembly Dosyası Aç");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Assembly Dosyaları", "*.asm", "*.s"));

        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            try {
                String content = new String(Files.readAllBytes(file.toPath()));
                inputArea.setText(content);
            } catch (IOException e) {
                showError("Dosya Açma Hatası", "Dosya açılırken bir hata oluştu: " + e.getMessage());
            }
        }
    }

    private void saveFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Assembly Dosyası Kaydet");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Assembly Dosyaları", "*.asm"));

        File file = fileChooser.showSaveDialog(primaryStage);
        if (file != null) {
            try {
                Files.write(file.toPath(), inputArea.getText().getBytes());
            } catch (IOException e) {
                showError("Dosya Kaydetme Hatası", "Dosya kaydedilirken bir hata oluştu: " + e.getMessage());
            }
        }
    }

    private void showAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Hakkında");
        alert.setHeaderText("Motorola 6800 Assembler");
        alert.setContentText("Motorola 6800 Assembly dili için assembler ve simülatör\nVersiyon 1.0");
        alert.showAndWait();
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void assembleCode() {
        String sourceCode = inputArea.getText();
        List<String> lines = Arrays.asList(sourceCode.split("\n"));

        List<Instruction> instructions = assembler.parseAssembly(lines);
        List<String> objectCode = assembler.generateObjectCode(instructions);

        // Çıktıyı göster
        outputArea.clear();
        for (String code : objectCode) {
            outputArea.appendText(code + "\n");
        }

        // Hataları göster
        errorArea.clear();
        if (assembler.hasErrors()) {
            for (String error : assembler.getErrors()) {
                errorArea.appendText(error + "\n");
            }
        }
    }

    private void simulateCode() {
        String sourceCode = inputArea.getText();
        List<String> lines = Arrays.asList(sourceCode.split("\n"));

        List<Instruction> instructions = assembler.parseAssembly(lines);
        List<String> objectCode = assembler.generateObjectCode(instructions);

        if (assembler.hasErrors()) {
            showError("Simülasyon Hatası", "Program hatalı olduğu için simüle edilemiyor.");
            return;
        }

        // Makine kodunu simülatöre yükle
        int[] program = new int[objectCode.size()];
        for (int i = 0; i < objectCode.size(); i++) {
            String[] parts = objectCode.get(i).split(" ");
            program[i] = Integer.parseInt(parts[0], 16);
        }

        simulator.loadProgram(program, 0);
        simulator.run();

        // Simülasyon sonuçlarını göster
        showSimulationResults();
    }

    private void showSimulationResults() {
        StringBuilder results = new StringBuilder();
        results.append("Simülasyon Sonuçları:\n\n");
        results.append("Register Değerleri:\n");
        results.append("A: ").append(String.format("%02X", simulator.getRegister(Simulator.A))).append("\n");
        results.append("B: ").append(String.format("%02X", simulator.getRegister(Simulator.B))).append("\n");
        results.append("X: ").append(String.format("%04X", simulator.getRegister(Simulator.X))).append("\n");
        results.append("PC: ").append(String.format("%04X", simulator.getRegister(Simulator.PC))).append("\n");
        results.append("SP: ").append(String.format("%02X", simulator.getRegister(Simulator.SP))).append("\n\n");

        results.append("Flag Durumları:\n");
        results.append("C: ").append(simulator.getFlag(Simulator.CARRY) ? "1" : "0").append("\n");
        results.append("V: ").append(simulator.getFlag(Simulator.OVERFLOW) ? "1" : "0").append("\n");
        results.append("Z: ").append(simulator.getFlag(Simulator.ZERO) ? "1" : "0").append("\n");
        results.append("N: ").append(simulator.getFlag(Simulator.NEGATIVE) ? "1" : "0").append("\n");
        results.append("H: ").append(simulator.getFlag(Simulator.HALF_CARRY) ? "1" : "0").append("\n");
        results.append("I: ").append(simulator.getFlag(Simulator.INTERRUPT) ? "1" : "0").append("\n");

        outputArea.setText(results.toString());
    }

    private void clearAll() {
        inputArea.clear();
        outputArea.clear();
        errorArea.clear();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

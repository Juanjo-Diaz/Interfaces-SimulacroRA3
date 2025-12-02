package com.profesor.matricula;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.UnaryOperator;

public class MainController implements Initializable {

    @FXML
    private TextField inputMatricula;
    @FXML
    private TextField txtNumeros;
    @FXML
    private TextField txtLetras;
    @FXML
    private Label lblResultado;

    private static final String REGEX_ESP = "\\d{4}[BCDFGHJKLMNPRSTVWXYZ]{3}"; // Sin vocales, Ñ ni Q

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Configura el input para permitir 4 números y 3 letras (en mayúsculas)
        UnaryOperator<TextFormatter.Change> filter = change -> {
            String newText = change.getControlNewText();

            // Máximo 7 caracteres
            if (newText.length() > 7) {
                showAlert("Longitud máxima", "La matrícula solo puede tener 7 caracteres (4 números y 3 letras).");
                return null;
            }


            if (change.isDeleted() || change.getText().isEmpty()) {
                return change;
            }

            int start = change.getRangeStart();
            // Carácter/es que se intenta introducir
            String inserted = change.getText();
            StringBuilder accepted = new StringBuilder();

            for (int i = 0; i < inserted.length(); i++) {
                char c = inserted.charAt(i);
                int pos = start + accepted.length();
                if (pos < 4) {
                    if (Character.isDigit(c)) {
                        accepted.append(c);
                    } else {
                        showAlert("Formato incorrecto", "En las primeras 4 posiciones solo se permiten números.");
                    }
                } else {
                    if (Character.isLetter(c)) {
                        char up = Character.toUpperCase(c);
                        if ("AEIOUÑQaeiouñq".indexOf(c) >= 0) {
                            showAlert("Letra no permitida", "Las letras no pueden contener vocales, Ñ ni Q.");
                        } else {
                            accepted.append(up);
                        }
                    } else {
                        showAlert("Formato incorrecto", "En las últimas 3 posiciones solo se permiten letras.");
                    }
                }
            }

            if (accepted.length() == 0) {
                return null; // nada válido a aplicar
            }

            change.setText(accepted.toString());
            // Forzar mayúsculas en el fragmento aplicado
            change.setRange(change.getRangeStart(), change.getRangeEnd());
            return change;
        };

        inputMatricula.setTextFormatter(new TextFormatter<>(filter));
    }

    public void handlerGenerarMatriculas(ActionEvent actionEvent) {
        String text = inputMatricula.getText() == null ? "" : inputMatricula.getText().trim();
        if (text.length() != 7) {
            showAlert("Matrícula incompleta", "Debe introducir 4 números y 3 letras.");
            lblResultado.setText("");
            txtNumeros.clear();
            txtLetras.clear();
            return;
        }

        // Divide y muestra en los huecos
        txtNumeros.setText(text.substring(0, 4));
        txtLetras.setText(text.substring(4));

        if (text.matches(REGEX_ESP)) {
            lblResultado.setText("Es española");
        } else {
            lblResultado.setText("No es española");
        }
    }

    @FXML
    public void handlerCerrar() {
        Platform.exit();
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.show();
    }
}

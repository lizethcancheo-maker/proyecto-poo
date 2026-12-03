package com.clinica;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/*es el punto de entrada. Solo abre la pantalla de Login*/
public class App extends Application {

    @Override
    public void start(Stage escenario) throws Exception {

        FXMLLoader cargador = new FXMLLoader(getClass().getResource("/com/clinica/vista/Login.fxml"));

        Scene escena = new Scene(cargador.load());

        escenario.setTitle("PetVet - Inicio de sesión");
        escenario.setScene(escena);
        escenario.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

package cl.duoc.afinarte;

import cl.duoc.afinarte.config.Variantes;
import cl.duoc.afinarte.controller.PrincipalController;
import cl.duoc.afinarte.dao.ReparacionJdbcDAO;
import cl.duoc.afinarte.repository.ReparacionRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {
    public static final String VISTAS = "/cl/duoc/afinarte/view/";

    @Override
    public void start(Stage ventana) throws Exception {
        Variantes variantes;
        try {
            variantes = Variantes.cargar();
        } catch (Exception e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR, "Revisa variantes.properties: " + e.getMessage());
            alerta.getDialogPane().getStylesheets().add(App.class.getResource(VISTAS + "estilos.css").toExternalForm());
            alerta.showAndWait();
            return;
        }
        ReparacionRepository repositorio = new ReparacionRepository(new ReparacionJdbcDAO(), variantes);
        FXMLLoader cargador = new FXMLLoader(App.class.getResource(VISTAS + "principal.fxml"));
        Parent vista = cargador.load();
        PrincipalController controller = cargador.getController();
        controller.configurar(repositorio, variantes);
        Scene escena = new Scene(vista);
        aplicarEstilos(escena, variantes);
        ventana.setTitle("Afinarte — Taller de instrumentos musicales");
        ventana.setMinWidth(800);
        ventana.setMinHeight(540);
        ventana.setScene(escena);
        ventana.show();
    }

    public static void aplicarEstilos(Scene escena, Variantes variantes) {
        escena.getStylesheets().add(App.class.getResource(VISTAS + "estilos.css").toExternalForm());
        if (variantes.esInterfaz("I1")) escena.getRoot().getStyleClass().add("tema-musical");
    }
}

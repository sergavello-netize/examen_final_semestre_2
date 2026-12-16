package cl.duoc.afinarte.controller;

import cl.duoc.afinarte.App;
import cl.duoc.afinarte.config.Variantes;
import cl.duoc.afinarte.dao.PersistenciaException;
import cl.duoc.afinarte.model.*;
import cl.duoc.afinarte.repository.ReparacionRepository;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;

public class PrincipalController {
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltro;
    @FXML private Label lblVariante, lblEstado, lblCantidad, lblTotal;
    @FXML private HBox cajaFiltro, cajaIndicadores;
    @FXML private TableView<ReparacionInstrumento> tblReparaciones;
    @FXML private TableColumn<ReparacionInstrumento, String> colCodigo, colTipo, colPropietario, colEstado, colDescripcion;
    @FXML private TableColumn<ReparacionInstrumento, LocalDate> colFecha;
    @FXML private TableColumn<ReparacionInstrumento, Integer> colValor;
    @FXML private Button btnAgregar, btnEditar, btnEliminar;

    private ReparacionRepository repositorio;
    private Variantes variantes;
    private final ObservableList<ReparacionInstrumento> reparaciones = FXCollections.observableArrayList();
    private FilteredList<ReparacionInstrumento> filtradas;
    private boolean datosDisponibles;
    private final NumberFormat pesos = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getTipo()));
        colPropietario.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getPropietario().getNombre()));
        colEstado.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getEstado().toString()));
        colDescripcion.setCellValueFactory(d -> new ReadOnlyStringWrapper(d.getValue().getDescripcion()));
        colFecha.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(d.getValue().getFechaRegistro()));
        colValor.setCellValueFactory(d -> new ReadOnlyObjectWrapper<>(repositorio.calcularValorFinal(d.getValue(), reparaciones)));
        colValor.setCellFactory(col -> new TableCell<ReparacionInstrumento, Integer>() {
            @Override protected void updateItem(Integer valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : pesos.format(valor));
            }
        });
        filtradas = new FilteredList<>(reparaciones, r -> true);
        SortedList<ReparacionInstrumento> ordenadas = new SortedList<>(filtradas);
        ordenadas.comparatorProperty().bind(tblReparaciones.comparatorProperty());
        tblReparaciones.setItems(ordenadas);
        cmbFiltro.setItems(FXCollections.observableArrayList("Todos", "Cuerda", "Viento"));
        cmbFiltro.getSelectionModel().selectFirst();
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> filtrar());
        cmbFiltro.valueProperty().addListener((obs, anterior, nuevo) -> filtrar());
        tblReparaciones.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nuevo) -> actualizarBotones());
        actualizarBotones();
    }

    // App entrega el mismo Repository a ambas ventanas.
    public void configurar(ReparacionRepository repositorio, Variantes variantes) {
        this.repositorio = repositorio;
        this.variantes = variantes;
        lblVariante.setText("Variantes activas: " + variantes.getRegla() + " · " + variantes.getInterfaz());
        cajaFiltro.setVisible(variantes.esInterfaz("I3"));
        cajaFiltro.setManaged(cajaFiltro.isVisible());
        cajaIndicadores.setVisible(variantes.esInterfaz("I4"));
        cajaIndicadores.setManaged(cajaIndicadores.isVisible());
        if (variantes.esInterfaz("I2")) configurarColores();
        recargar("Datos cargados desde SQL.");
    }

    private void configurarColores() {
        tblReparaciones.setRowFactory(tabla -> new TableRow<ReparacionInstrumento>() {
            @Override protected void updateItem(ReparacionInstrumento reparacion, boolean vacia) {
                super.updateItem(reparacion, vacia);
                getStyleClass().removeAll("estado-registrado", "estado-en_proceso", "estado-listo", "estado-cerrado");
                if (!vacia && reparacion != null) {
                    getStyleClass().add("estado-" + reparacion.getEstado().name().toLowerCase(Locale.ROOT));
                }
            }
        });
    }

    private void filtrar() {
        String texto = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        String tipo = cmbFiltro.getValue();
        filtradas.setPredicate(r -> {
            boolean coincideTexto = r.getCodigo().toLowerCase(Locale.ROOT).contains(texto)
                    || r.getPropietario().getNombre().toLowerCase(Locale.ROOT).contains(texto);
            boolean coincideTipo = tipo == null || "Todos".equals(tipo) || r.getTipo().equals(tipo);
            return coincideTexto && coincideTipo;
        });
    }

    private void actualizarBotones() {
        ReparacionInstrumento seleccion = tblReparaciones.getSelectionModel().getSelectedItem();
        boolean cerrado = seleccion != null && variantes != null && variantes.esRegla("R1")
                && seleccion.getEstado() == Estado.CERRADO;
        btnAgregar.setDisable(!datosDisponibles);
        btnEditar.setDisable(!datosDisponibles || seleccion == null || cerrado);
        btnEliminar.setDisable(!datosDisponibles || seleccion == null || cerrado);
    }

    private void recargar(String mensaje) {
        try {
            reparaciones.setAll(repositorio.listar());
            datosDisponibles = true;
            tblReparaciones.getSelectionModel().clearSelection();
            tblReparaciones.refresh();
            actualizarIndicadores();
            lblEstado.setText(mensaje + " Total: " + reparaciones.size() + " reparaciones.");
        } catch (PersistenciaException e) {
            reparaciones.clear();
            datosDisponibles = false;
            lblCantidad.setText("Cantidad: no disponible");
            lblTotal.setText("Valor total: no disponible");
            lblEstado.setText(mensaje.startsWith("Datos") ? e.getMessage() : mensaje + " No se pudo recargar: " + e.getMessage());
        }
        actualizarBotones();
    }

    private void actualizarIndicadores() {
        long suma = 0;
        for (ReparacionInstrumento reparacion : reparaciones) {
            suma += repositorio.calcularValorFinal(reparacion, reparaciones);
        }
        lblCantidad.setText("Cantidad: " + reparaciones.size());
        lblTotal.setText("Valor total: " + pesos.format(suma));
    }

    @FXML private void onRecargar() { recargar("Datos cargados desde SQL."); }
    @FXML private void onAgregar() { abrirFormulario(null); }
    @FXML private void onEditar() {
        ReparacionInstrumento seleccion = tblReparaciones.getSelectionModel().getSelectedItem();
        if (seleccion != null) abrirFormulario(seleccion);
    }

    private void abrirFormulario(ReparacionInstrumento actual) {
        try {
            FXMLLoader cargador = new FXMLLoader(App.class.getResource(App.VISTAS + "formulario.fxml"));
            Parent vista = cargador.load();
            FormularioController formulario = cargador.getController();
            Stage ventana = new Stage();
            ventana.setTitle(actual == null ? "Registrar reparación" : "Editar reparación");
            ventana.initOwner(tblReparaciones.getScene().getWindow());
            ventana.initModality(Modality.WINDOW_MODAL);
            Scene escena = new Scene(vista);
            App.aplicarEstilos(escena, variantes);
            ventana.setScene(escena);
            ventana.setMinWidth(520);
            ventana.setMinHeight(520);
            formulario.configurar(ventana, repositorio, variantes, actual);
            ventana.showAndWait();
            if (formulario.isGuardado()) recargar("Reparación guardada correctamente.");
        } catch (IOException | PersistenciaException e) {
            lblEstado.setText("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        ReparacionInstrumento seleccion = tblReparaciones.getSelectionModel().getSelectedItem();
        if (seleccion == null) return;
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.initOwner(tblReparaciones.getScene().getWindow());
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar " + seleccion.getCodigo());
        confirmacion.setContentText("¿Deseas eliminar esta reparación? El propietario se conservará.");
        confirmacion.getDialogPane().getStylesheets().add(App.class.getResource(App.VISTAS + "estilos.css").toExternalForm());
        if (variantes.esInterfaz("I1")) confirmacion.getDialogPane().getStyleClass().add("tema-musical");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        try {
            repositorio.eliminar(seleccion.getCodigo());
            recargar("Reparación eliminada correctamente.");
        } catch (PersistenciaException | IllegalArgumentException e) {
            lblEstado.setText(e.getMessage());
        }
    }
}

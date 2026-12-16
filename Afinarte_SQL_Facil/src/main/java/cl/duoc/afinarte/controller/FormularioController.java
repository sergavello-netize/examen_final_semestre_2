package cl.duoc.afinarte.controller;

import cl.duoc.afinarte.config.Variantes;
import cl.duoc.afinarte.dao.PersistenciaException;
import cl.duoc.afinarte.model.*;
import cl.duoc.afinarte.repository.ReparacionRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FormularioController {
    @FXML private TextField txtCodigo, txtDescripcion, txtPiezas, txtLlaves, txtCodigoPropietario, txtNombrePropietario;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Familia> cmbFamilia;
    @FXML private ComboBox<Material> cmbMaterial;
    @FXML private ComboBox<Estado> cmbEstado;
    @FXML private ComboBox<Propietario> cmbPropietario;
    @FXML private DatePicker dpFecha;
    @FXML private CheckBox chkNuevoPropietario;
    @FXML private GridPane panelCuerda, panelViento, panelNuevoPropietario;
    @FXML private Label lblTitulo, lblError;

    private Stage ventana;
    private ReparacionRepository repositorio;
    private ReparacionInstrumento actual;
    private boolean guardado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Cuerda", "Viento"));
        cmbFamilia.setItems(FXCollections.observableArrayList(Familia.values()));
        cmbMaterial.setItems(FXCollections.observableArrayList(Material.values()));
        cmbEstado.setItems(FXCollections.observableArrayList(Estado.values()));
        cmbEstado.setValue(Estado.REGISTRADO);
        dpFecha.setValue(LocalDate.now());
        dpFecha.setEditable(false);
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarTipo());
        chkNuevoPropietario.selectedProperty().addListener((obs, anterior, nuevo) -> actualizarPropietario());
        cmbTipo.getSelectionModel().selectFirst();
        actualizarTipo();
        actualizarPropietario();
    }

    public void configurar(Stage ventana, ReparacionRepository repositorio, Variantes variantes, ReparacionInstrumento actual) {
        this.ventana = ventana;
        this.repositorio = repositorio;
        this.actual = actual;
        cmbPropietario.setItems(FXCollections.observableArrayList(repositorio.listarPropietarios()));
        if (actual == null) {
            cmbEstado.setDisable(true);
            if (cmbPropietario.getItems().isEmpty()) chkNuevoPropietario.setSelected(true);
            else cmbPropietario.getSelectionModel().selectFirst();
        } else {
            lblTitulo.setText("Editar reparación " + actual.getCodigo());
            txtCodigo.setText(actual.getCodigo());
            txtCodigo.setDisable(true);
            txtDescripcion.setText(actual.getDescripcion());
            dpFecha.setValue(actual.getFechaRegistro());
            for (Propietario propietario : cmbPropietario.getItems()) {
                if (propietario.getCodigo().equals(actual.getPropietario().getCodigo())) {
                    cmbPropietario.setValue(propietario);
                    break;
                }
            }
            if (variantes.esRegla("R1")) {
                List<Estado> permitidos = new ArrayList<>();
                Estado estado = actual.getEstado();
                permitidos.add(estado);
                if (estado != Estado.CERRADO) permitidos.add(Estado.values()[estado.ordinal() + 1]);
                cmbEstado.setItems(FXCollections.observableArrayList(permitidos));
            }
            cmbEstado.setValue(actual.getEstado());
            if (actual instanceof Cuerda cuerda) {
                cmbTipo.setValue("Cuerda");
                cmbFamilia.setValue(cuerda.getFamilia());
                txtPiezas.setText(String.valueOf(cuerda.getPiezasReemplazadas()));
            } else if (actual instanceof Viento viento) {
                cmbTipo.setValue("Viento");
                cmbMaterial.setValue(viento.getMaterial());
                txtLlaves.setText(String.valueOf(viento.getLlavesRevisadas()));
            }
        }
        actualizarTipo();
        actualizarPropietario();
    }

    private void actualizarTipo() {
        panelCuerda.setDisable(!"Cuerda".equals(cmbTipo.getValue()));
        panelViento.setDisable(!"Viento".equals(cmbTipo.getValue()));
    }

    private void actualizarPropietario() {
        boolean nuevo = chkNuevoPropietario.isSelected();
        cmbPropietario.setDisable(nuevo);
        panelNuevoPropietario.setDisable(!nuevo);
    }

    private int leerEntero(TextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + " debe ser un número entero.");
        }
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            boolean propietarioNuevo = chkNuevoPropietario.isSelected();
            Propietario propietario;
            if (propietarioNuevo) {
                propietario = new Propietario(txtCodigoPropietario.getText(), txtNombrePropietario.getText());
            } else {
                propietario = cmbPropietario.getValue();
            }
            String codigo = actual == null ? txtCodigo.getText().trim() : actual.getCodigo();
            String descripcion = txtDescripcion.getText();
            LocalDate fecha = dpFecha.getValue();
            Estado estado = actual == null ? Estado.REGISTRADO : cmbEstado.getValue();
            ReparacionInstrumento reparacion;
            if ("Cuerda".equals(cmbTipo.getValue())) {
                int piezas = leerEntero(txtPiezas, "Piezas reemplazadas");
                reparacion = new Cuerda(codigo, descripcion, fecha, propietario, estado, cmbFamilia.getValue(), piezas);
            } else if ("Viento".equals(cmbTipo.getValue())) {
                int llaves = leerEntero(txtLlaves, "Llaves revisadas");
                reparacion = new Viento(codigo, descripcion, fecha, propietario, estado, cmbMaterial.getValue(), llaves);
            } else {
                throw new IllegalArgumentException("Selecciona un tipo de instrumento.");
            }
            if (actual == null) repositorio.agregar(reparacion, propietarioNuevo);
            else repositorio.actualizar(reparacion, propietarioNuevo);
            guardado = true;
            ventana.close();
        } catch (IllegalArgumentException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    public boolean isGuardado() { return guardado; }
    @FXML private void onCancelar() { ventana.close(); }
}

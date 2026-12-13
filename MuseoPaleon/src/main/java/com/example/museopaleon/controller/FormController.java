package com.example.museopaleon.controller;

import com.example.museopaleon.dao.PersistenciaException;
import com.example.museopaleon.model.Paleontologo;
import com.example.museopaleon.repository.FosilRepository;
import com.example.museopaleon.repository.PaleontologoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

public class FormController {

    private final PaleontologoRepository repository = new PaleontologoRepository();
    private final FosilRepository fosilRepository = new FosilRepository();

    @FXML private TextField txtRut;
    @FXML private TextField txtNombreCompleto;
    @FXML private ComboBox<String> cmbEspecialidad;
    @FXML private TextField txtCorreo;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Paleontologo> tabla;
    @FXML private TableColumn<Paleontologo, String> colRut;
    @FXML private TableColumn<Paleontologo, String> colNombre;
    @FXML private TableColumn<Paleontologo, String> colEspecialidad;
    @FXML private TableColumn<Paleontologo, String> colCorreo;

    @FXML private Label lblMensaje;

    private Paleontologo enEdicion;

    @FXML
    private void initialize() {
        cmbEspecialidad.setItems(FXCollections.observableArrayList(
                "Vertebrados", "Invertebrados", "Paleobotánica", "Geología"));

        btnRegistrar.setOnAction(e -> onRegistrar());
        btnCancelar.setOnAction(e -> onCancelar());
        btnEditar.setOnAction(e -> onEditar());
        btnEliminar.setOnAction(e -> onEliminar());

        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRut()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colEspecialidad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEspecialidad()));
        colCorreo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCorreoInstitucional()));
        tabla.setPlaceholder(new Label("No hay paleontólogos para mostrar."));

        limpiarFormulario();
        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onRegistrar() {
        if (!hayRepository()) {
            return;
        }
        Paleontologo paleontologo;
        try {
            paleontologo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                if (repository.buscarPorRut(paleontologo.getRut()) != null) {
                    mostrarError("Ya existe un paleontólogo con ese RUT.");
                    return;
                }
                repository.agregar(paleontologo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(paleontologo) + " registrado correctamente.");
            } else {
                paleontologo.setRut(enEdicion.getRut());
                repository.actualizar(paleontologo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(paleontologo) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Paleontologo seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un paleontólogo de la tabla para editar.");
            return;
        }
        enEdicion = seleccionada;
        txtRut.setText(seleccionada.getRut());
        txtRut.setDisable(true);
        txtNombreCompleto.setText(seleccionada.getNombreCompleto());
        cmbEspecialidad.setValue(seleccionada.getEspecialidad());
        txtCorreo.setText(seleccionada.getCorreoInstitucional());

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtNombreCompleto.requestFocus();
        mostrarInfo("Editando " + describir(seleccionada)
                + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        if (!hayRepository()) {
            return;
        }
        Paleontologo seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un paleontólogo de la tabla para eliminar.");
            return;
        }
        try {
            if (fosilRepository.contarPorPaleontologo(seleccionada.getRut()) > 0) {
                mostrarError("No se puede eliminar el paleontólogo porque tiene fósiles asignados.");
                return;
            }
            repository.eliminar(seleccionada.getRut());
            if (enEdicion != null && enEdicion.getRut().equals(seleccionada.getRut())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    private void cargarTabla() {
        if (!hayRepository()) {
            tabla.getItems().clear();
            return;
        }
        try {
            tabla.setItems(FXCollections.observableArrayList(repository.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private boolean hayRepository() {
        if (repository == null) {
            mostrarError("Aún no hay una implementación de PaleontologoRepository asignada en FormController.");
            return false;
        }
        return true;
    }

    private Paleontologo crearDesdeFormulario() {
        String rut = txtRut.getText().trim().toUpperCase();
        if (!validarRut(rut)) {
            throw new IllegalArgumentException("RUT: ingresa un RUT chileno válido sin puntos y con guion.");
        }
        String nombreCompleto = txtNombreCompleto.getText().trim();
        if (!nombreCompleto.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ.\\s]{5,60}$")) {
            throw new IllegalArgumentException("Nombre: debe tener entre 5 y 60 caracteres.");
        }
        String especialidad = cmbEspecialidad.getValue();
        if (especialidad == null) {
            throw new IllegalArgumentException("Selecciona la especialidad.");
        }
        String correo = txtCorreo.getText().trim();
        if (!correo.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Correo: ingresa un correo institucional válido.");
        }
        return new Paleontologo(rut, nombreCompleto, especialidad, correo);
    }

    private boolean validarRut(String rut) {
        if (!rut.matches("^\\d{7,8}-[0-9K]$")) {
            return false;
        }
        String[] partes = rut.split("-");
        int cuerpo = Integer.parseInt(partes[0]);
        char dvIngresado = partes[1].charAt(0);

        int suma = 0;
        int multiplicador = 2;
        while (cuerpo > 0) {
            suma += (cuerpo % 10) * multiplicador;
            cuerpo /= 10;
            multiplicador = (multiplicador == 7) ? 2 : multiplicador + 1;
        }

        int resto = 11 - (suma % 11);
        char dvCalculado = (resto == 11) ? '0' : (resto == 10 ? 'K' : (char) ('0' + resto));
        return dvIngresado == dvCalculado;
    }

    private void limpiarFormulario() {
        enEdicion = null;
        txtRut.setDisable(false);
        txtRut.clear();
        txtNombreCompleto.clear();
        cmbEspecialidad.setValue(null);
        txtCorreo.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Paleontologo registro) {
        return registro.getNombreCompleto() + " (" + registro.getRut() + ")";
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
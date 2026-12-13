package com.example.museopaleon.controller;

import com.example.museopaleon.App;
import com.example.museopaleon.dao.PersistenciaException;
import com.example.museopaleon.model.Fosil;
import com.example.museopaleon.model.FosilInvertebrado;
import com.example.museopaleon.model.FosilVertebrado;
import com.example.museopaleon.model.Icnofosil;
import com.example.museopaleon.model.Paleontologo;
import com.example.museopaleon.repository.FosilRepository;
import com.example.museopaleon.repository.PaleontologoRepository;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.Locale;

/**
 * Controlador de la ventana principal: formulario, tabla y área de mensajes.
 */
public class MainController {

    private final FosilRepository fosilRepository = new FosilRepository();
    private final PaleontologoRepository paleontologoRepository = new PaleontologoRepository();
    private final ObservableList<Fosil> listaFosiles = FXCollections.observableArrayList();
    private FilteredList<Fosil> listaFiltrada;
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtIdCatalogo;
    @FXML private TextField txtEspecie;
    @FXML private TextField txtAntiguedad;
    @FXML private TextField txtPeso;
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<Paleontologo> cmbPaleontologo;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private ComboBox<String> cmbTipoEstructura;
    @FXML private TextField txtCompletitud;

    @FXML private ComboBox<String> cmbTipoFosilizacion;
    @FXML private ComboBox<String> cmbCalidadDetalle;

    @FXML private ComboBox<String> cmbTipoRastro;
    @FXML private TextField txtLargoMuestra;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnNuevoPaleontologo;

    @FXML private TableView<Fosil> tabla;
    @FXML private TableColumn<Fosil, String> colidCatalogo;
    @FXML private TableColumn<Fosil, String> colTipo;
    @FXML private TableColumn<Fosil, String> colEspecie;
    @FXML private TableColumn<Fosil, Integer> colAntiguedad;
    @FXML private TableColumn<Fosil, Double> colPeso;
    @FXML private TableColumn<Fosil, String> colDetalle;
    @FXML private TableColumn<Fosil, String> colPaleontologo;
    @FXML private TableColumn<Fosil, String> colEstado;
    @FXML private TableColumn<Fosil, String> colSeguro;

    @FXML private Label lblMensaje;

    /** Registro que se está editando; null cuando el formulario registra uno nuevo. */
    private Fosil enEdicion = null;

    @FXML
    private void initialize() {

        // Agregar opciones a combobox
        cmbTipo.setItems(FXCollections.observableArrayList("Vertebrado", "Invertebrado", "Icnofosil"));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cmbEstado.setItems(FXCollections.observableArrayList("En limpieza", "En estudio", "En vitrina", "En bóveda"));
        cmbTipoEstructura.setItems(FXCollections.observableArrayList("Cráneo", "Esqueleto parcial", "Vértebra", "Extremidad"));
        cmbTipoFosilizacion.setItems(FXCollections.observableArrayList("Molde", "Mineralización", "Ámbar", "Impresión"));
        cmbCalidadDetalle.setItems(FXCollections.observableArrayList("Alta", "Media", "Baja"));
        cmbTipoRastro.setItems(FXCollections.observableArrayList("Huella", "Madriguera", "Coprolito"));

        btnRegistrar.setOnAction(e -> onRegistrar());
        btnCancelar.setOnAction(e -> onCancelar());
        btnEditar.setOnAction(e -> onEditar());
        btnEliminar.setOnAction(e -> onEliminar());
        btnNuevoPaleontologo.setOnAction(e -> onAbrirPaleontologos());

        colidCatalogo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getIdCatalogo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoFosil()));
        colEspecie.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEspecie()));
        colAntiguedad.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAntiguedad()));
        colPeso.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getPeso()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleEspecifico()));
        colPaleontologo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombrePaleontologo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colSeguro.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularSeguroConservacion())));
        tabla.setPlaceholder(new Label("No hay fósiles para mostrar."));

        cargarPaleontologos();
        limpiarFormulario();

        listaFiltrada = new FilteredList<>(listaFosiles, f -> true);
        if (txtBuscar != null) {
            txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
                String filtro = (nuevo == null) ? "" : nuevo.trim().toLowerCase();
                listaFiltrada.setPredicate(fosil -> {
                    if (filtro.isEmpty()) {
                        return true;
                    }
                    return fosil.getIdCatalogo().toLowerCase().contains(filtro)
                            || fosil.getTipoFosil().toLowerCase().contains(filtro)
                            || fosil.getEspecie().toLowerCase().contains(filtro)
                            || fosil.getEstado().toLowerCase().contains(filtro)
                            || (fosil.getPaleontologo() != null
                            && fosil.getPaleontologo().getNombreCompleto().toLowerCase().contains(filtro));
                });
            });
        }

        SortedList<Fosil> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(listaOrdenada);
        cargarTabla();
    }

    @FXML
    private void onAbrirPaleontologos() {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("form-paleontologo.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setTitle("Museo Paleon — Registro de paleontólogos");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();

            Paleontologo seleccionadoPrevio = cmbPaleontologo.getValue();
            cargarPaleontologos();
            if (seleccionadoPrevio != null) {
                for (Paleontologo p : cmbPaleontologo.getItems()) {
                    if (p.getRut().equals(seleccionadoPrevio.getRut())) {
                        cmbPaleontologo.setValue(p);
                        break;
                    }
                }
            }
            cargarTabla();
        } catch (Exception e) {
            Throwable causa = (e.getCause() != null) ? e.getCause() : e;
            mostrarError("Error al abrir registro de paleontólogos: " + causa.getMessage());
        }
    }

    @FXML
    private void onRegistrar() {
        if (!hayRepository()) {
            return;
        }
        Fosil fosil;
        try {
            fosil = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                if (fosilRepository.buscar(fosil.getIdCatalogo()) != null) {
                    mostrarError("Ya existe un fósil con ese ID Catálogo!");
                    return;
                }
                if (fosilRepository.contarPorPaleontologo(fosil.getPaleontologo().getRut()) >= 5) {
                    mostrarError("El paleontólogo ya tiene el máximo de 5 fósiles asignados.");
                    return;
                }
                int limite = "Vertebrado".equals(fosil.getTipoFosil()) ? 15 : ("Invertebrado".equals(fosil.getTipoFosil()) ? 25 : 10);
                if (fosilRepository.contarActivosPorTipo(fosil.getTipoFosil()) >= limite) {
                    mostrarError("Capacidad máxima alcanzada para el tipo " + fosil.getTipoFosil() + ".");
                    return;
                }

                fosil.setEstado("En limpieza");
                fosilRepository.agregar(fosil);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(fosil) + " registrado correctamente.");
            } else {
                if ("En bóveda".equals(enEdicion.getEstado())) {
                    mostrarError("Un fósil en bóveda no puede editarse!");
                    return;
                }
                int idxActual = cmbEstado.getItems().indexOf(enEdicion.getEstado());
                int idxNuevo = cmbEstado.getItems().indexOf(fosil.getEstado());
                if (idxNuevo < idxActual || idxNuevo > idxActual + 1) {
                    mostrarError("El estado solo puede mantenerse o avanzar al siguiente.");
                    return;
                }
                if (!enEdicion.getPaleontologo().getRut().equals(fosil.getPaleontologo().getRut())
                        && fosilRepository.contarPorPaleontologo(fosil.getPaleontologo().getRut()) >= 5) {
                    mostrarError("El paleontólogo ya tiene el máximo de 5 fósiles asignados.");
                    return;
                }

                fosil.setIdCatalogo(enEdicion.getIdCatalogo());
                fosilRepository.actualizar(fosil);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(fosil) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Fosil seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un fósil de la tabla para editar.");
            return;
        }
        if ("En bóveda".equals(seleccionada.getEstado())) {
            mostrarError("Un fósil en bóveda no puede editarse!");
            return;
        }
        enEdicion = seleccionada;
        cmbTipo.setValue(seleccionada.getTipoFosil());
        cmbTipo.setDisable(true);
        txtIdCatalogo.setText(seleccionada.getIdCatalogo());
        txtIdCatalogo.setDisable(true);
        txtEspecie.setText(seleccionada.getEspecie());
        txtAntiguedad.setText(String.valueOf(seleccionada.getAntiguedad()));
        txtPeso.setText(String.valueOf(seleccionada.getPeso()));

        for (Paleontologo p : cmbPaleontologo.getItems()) {
            if (p.getRut().equals(seleccionada.getPaleontologo().getRut())) {
                cmbPaleontologo.setValue(p);
                break;
            }
        }

        cmbEstado.setDisable(false);
        cmbEstado.setValue(seleccionada.getEstado());

        if (seleccionada instanceof FosilVertebrado fv) {
            cmbTipoEstructura.setValue(fv.getTipoEstructura());
            txtCompletitud.setText(String.valueOf(fv.getPorcentajeCompletitud()));
        } else if (seleccionada instanceof FosilInvertebrado fi) {
            cmbTipoFosilizacion.setValue(fi.getTipoFosilizacion());
            cmbCalidadDetalle.setValue(fi.getCalidadDetalle());
        } else if (seleccionada instanceof Icnofosil ic) {
            cmbTipoRastro.setValue(ic.getTipoRastro());
            txtLargoMuestra.setText(String.valueOf(ic.getLargoMuestra()));
        }
        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtEspecie.requestFocus();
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
        Fosil seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona un fósil de la tabla para eliminar.");
            return;
        }
        if ("En bóveda".equals(seleccionada.getEstado())) {
            mostrarError("Un fósil en bóveda no puede eliminarse.");
            return;
        }
        try {
            fosilRepository.eliminar(seleccionada.getIdCatalogo());
            if (enEdicion != null && enEdicion.getIdCatalogo().equals(seleccionada.getIdCatalogo())) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionada) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            listaFosiles.setAll(fosilRepository.obtenerTodos());
        } catch (PersistenciaException e) {
            listaFosiles.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void cargarPaleontologos() {
        try {
            cmbPaleontologo.setItems(FXCollections.observableArrayList(paleontologoRepository.obtenerTodos()));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar paleontólogos: " + e.getMessage());
        }
    }

    private boolean hayRepository() {
        if (fosilRepository == null) {
            mostrarError("Aún no hay una implementación de FosilRepository asignada en MainController.");
            return false;
        }
        return true;
    }

    private Fosil crearDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo.");
        }
        String idCatalogo = txtIdCatalogo.getText().trim().toUpperCase();
        if (!idCatalogo.matches("^FOS-\\d{4}$")) {
            throw new IllegalArgumentException("ID Catálogo: debe tener formato FOS-XXXX.");
        }
        String especie = txtEspecie.getText().trim();
        if (!especie.matches("^[a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\\s]{3,50}$")) {
            throw new IllegalArgumentException("Especie: debe tener entre 3 y 50 letras.");
        }
        int antiguedad = leerEntero(txtAntiguedad.getText(), "Antigüedad: debe ser un número entero.");
        if (antiguedad < 1 || antiguedad > 600) {
            throw new IllegalArgumentException("Antigüedad: debe estar entre 1 y 600.");
        }
        double peso = leerDecimal(txtPeso.getText(), "Peso: debe ser un número decimal.");
        if (peso < 0.1 || peso > 5000.0) {
            throw new IllegalArgumentException("Peso: debe estar entre 0.1 y 5000.0.");
        }
        Paleontologo paleontologo = cmbPaleontologo.getValue();
        if (paleontologo == null) {
            throw new IllegalArgumentException("Selecciona un paleontólogo.");
        }
        String estado = (enEdicion == null) ? "En limpieza" : cmbEstado.getValue();
        if (estado == null) {
            throw new IllegalArgumentException("Selecciona el estado.");
        }

        if ("Vertebrado".equals(tipo)) {
            if (cmbTipoEstructura.getValue() == null) {
                throw new IllegalArgumentException("Selecciona la estructura ósea.");
            }
            int completitud = leerEntero(txtCompletitud.getText(), "Completitud: debe ser un número entero.");
            if (completitud < 1 || completitud > 100) {
                throw new IllegalArgumentException("Completitud: debe estar entre 1 y 100.");
            }
            return new FosilVertebrado(idCatalogo, especie, antiguedad, peso, paleontologo, estado, cmbTipoEstructura.getValue(), completitud);
        }
        if ("Invertebrado".equals(tipo)) {
            if (cmbTipoFosilizacion.getValue() == null || cmbCalidadDetalle.getValue() == null) {
                throw new IllegalArgumentException("Selecciona fosilización y calidad de detalle.");
            }
            return new FosilInvertebrado(idCatalogo, especie, antiguedad, peso, paleontologo, estado, cmbTipoFosilizacion.getValue(), cmbCalidadDetalle.getValue());
        }
        if (cmbTipoRastro.getValue() == null) {
            throw new IllegalArgumentException("Selecciona el tipo de rastro.");
        }
        double largo = leerDecimal(txtLargoMuestra.getText(), "Largo muestra: debe ser un número decimal.");
        if (largo < 0.1 || largo > 500.0) {
            throw new IllegalArgumentException("Largo muestra: debe estar entre 0.1 y 500.0.");
        }
        return new Icnofosil(idCatalogo, especie, antiguedad, peso, paleontologo, estado, cmbTipoRastro.getValue(), largo);
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private double leerDecimal(String texto, String mensajeError) {
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esTipo1 = "Vertebrado".equals(cmbTipo.getValue());
        boolean esTipo2 = "Invertebrado".equals(cmbTipo.getValue());
        boolean esTipo3 = "Icnofosil".equals(cmbTipo.getValue());
        cmbTipoEstructura.setDisable(!esTipo1);
        txtCompletitud.setDisable(!esTipo1);
        cmbTipoFosilizacion.setDisable(!esTipo2);
        cmbCalidadDetalle.setDisable(!esTipo2);
        cmbTipoRastro.setDisable(!esTipo3);
        txtLargoMuestra.setDisable(!esTipo3);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtIdCatalogo.setDisable(false);
        txtIdCatalogo.clear();
        txtEspecie.clear();
        txtAntiguedad.clear();
        txtPeso.clear();
        cmbPaleontologo.setValue(null);
        cmbEstado.setValue("En limpieza");
        cmbEstado.setDisable(true);
        cmbTipoEstructura.setValue(null);
        txtCompletitud.clear();
        cmbTipoFosilizacion.setValue(null);
        cmbCalidadDetalle.setValue(null);
        cmbTipoRastro.setValue(null);
        txtLargoMuestra.clear();
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Fosil registro) {
        return registro.getEspecie() + " (" + registro.getTipoFosil() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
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
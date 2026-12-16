package com.salinas.demo.controller;

import com.salinas.demo.model.Chaqueta;
import com.salinas.demo.model.Pantalon;
import com.salinas.demo.model.Polera;
import com.salinas.demo.model.Prenda;
import com.salinas.demo.repository.PrendaRepository;
import com.salinas.demo.repository.RepositoryException;
import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyLongWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.List;

public class TiendaController {

    private static final String CLASE_ERROR = "campo-error";

    private final PrendaRepository repo = new PrendaRepository();
    private Prenda seleccionada;

    // Datos de la tabla + filtro en vivo
    private final ObservableList<Prenda> datos = FXCollections.observableArrayList();
    private FilteredList<Prenda> filtrados;

    // Controles que están marcados en rojo en este momento
    private final List<Control> controlesConError = new ArrayList<>();

    @FXML
    public TextField txtId;
    @FXML
    public Button btnBuscar;
    @FXML
    public Button btnDetalle;
    @FXML
    public ComboBox<String> cmbTipo;
    //txt opc
    @FXML
    public TextField txtDescripcion;
    @FXML
    public TextField txtStock;
    @FXML
    public TextField txtPrecio;
    @FXML
    public CheckBox chkTemporada;

    //POLERA
    @FXML
    public HBox boxPolera;
    @FXML
    public CheckBox chkMangaLarga;
    @FXML
    public ComboBox<String> cmbTalla;

    //PANTALON
    @FXML
    public HBox boxPantalon;
    @FXML
    public CheckBox chkBolsillos;
    @FXML
    public ComboBox<String> cmbCorte;

    //CHAQUETA
    @FXML
    public FlowPane boxChaqueta;
    @FXML
    public TextField txtMaterial;
    @FXML
    public CheckBox chkCapucha;
    @FXML
    public TextField txtNumBolsillos;
    @FXML
    public TextField txtPeso;

    //mensajes de validación
    @FXML
    public Label lblErrores;

    //los botones
    @FXML
    public Button btnCrear;
    @FXML
    public Button btnActualizar;
    @FXML
    public Button btnEliminar;
    @FXML
    public Button btnLimpiar;

    //filtro
    @FXML
    public TextField txtFiltro;
    @FXML
    public ComboBox<String> cmbFiltroTipo;
    @FXML
    public Label lblConteo;

    //tabla
    @FXML
    public TableView<Prenda> tblPrendas;
    @FXML
    public TableColumn<Prenda, Number> colId;
    @FXML
    public TableColumn<Prenda, String> colTipo;
    @FXML
    public TableColumn<Prenda, String> colDescripcion;
    @FXML
    public TableColumn<Prenda, String> colTemporada;
    @FXML
    public TableColumn<Prenda, Number> colStock;
    @FXML
    public TableColumn<Prenda, Number> colPrecio;
    @FXML
    public TableColumn<Prenda, String> colPrecioFinal;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Polera", "Pantalon", "Chaqueta");
        cmbTalla.getItems().addAll(Polera.TALLAS);
        cmbCorte.getItems().addAll(Pantalon.CORTES);
        cmbFiltroTipo.getItems().addAll("Todos", "Polera", "Pantalon", "Chaqueta");
        cmbFiltroTipo.setValue("Todos");

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> mostrarCamposSegunTipo(nuevo));
        configurarColumnas();
        configurarFiltro();
        configurarLimpiezaDeErrores();

        tblPrendas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, nueva) -> {
            if (nueva != null) {
                seleccionada = nueva;
                cargarEnFormulario(nueva);
            }
        });

        listar();
    }

    private void configurarColumnas() {
        colId.setCellValueFactory(c -> new ReadOnlyLongWrapper(c.getValue().getId()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getDescripcion()));
        colTemporada.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                c.getValue().isEsTemporada() ? "Sí" : "No"));
        colStock.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().getStock()));
        colPrecio.setCellValueFactory(c -> new ReadOnlyDoubleWrapper(c.getValue().getPrecio()));
        colPrecioFinal.setCellValueFactory(c -> new ReadOnlyStringWrapper(
                String.format("%.2f", c.getValue().getPrecioFinal())));
    }

    // FILTROOOOOOO (Propuesta Libre)

    private void configurarFiltro() {
        filtrados = new FilteredList<>(datos, p -> true);
        SortedList<Prenda> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tblPrendas.comparatorProperty());
        tblPrendas.setItems(ordenados);

        txtFiltro.textProperty().addListener((obs, a, n) -> aplicarFiltro());
        cmbFiltroTipo.valueProperty().addListener((obs, a, n) -> aplicarFiltro());
    }

    private void aplicarFiltro() {
        String texto = txtFiltro.getText() == null ? "" : txtFiltro.getText().trim().toLowerCase();
        String tipo = cmbFiltroTipo.getValue();

        filtrados.setPredicate(p -> {
            boolean okTipo = tipo == null || tipo.equals("Todos") || p.getTipo().equals(tipo);
            boolean okTexto = texto.isEmpty()
                    || p.getDescripcion().toLowerCase().contains(texto);
            return okTipo && okTexto;
        });
        lblConteo.setText("Mostrando " + filtrados.size() + " de " + datos.size() + " prendas");
    }

    private void listar() {
        try {
            datos.setAll(repo.listar());
            aplicarFiltro();
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void handleCrear(ActionEvent event) {
        if (!validarFormulario()) {
            return;
        }
        try {
            Prenda prenda = construirDesdeFormulario();
            repo.crear(prenda);
            mostrarInfo("Prenda creada con ID " + prenda.getId() + ".");
            listar();
            limpiarFormulario();
        } catch (IllegalArgumentException | RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void handleActualizar(ActionEvent event) {
        if (seleccionada == null) {
            mostrarError("Seleccione una prenda de la tabla.");
            return;
        }
        if (!validarFormulario()) {
            return;
        }
        try {
            Prenda prenda = construirDesdeFormulario();
            prenda.setId(seleccionada.getId());
            if (!confirmar("¿Actualizar la prenda con ID " + prenda.getId() + "?")) {
                return;
            }
            repo.actualizar(prenda);
            mostrarInfo("Prenda actualizada.");
            listar();
            limpiarFormulario();
        } catch (IllegalArgumentException | RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void handleEliminar(ActionEvent event) {
        if (seleccionada == null) {
            mostrarError("Seleccione una prenda de la tabla.");
            return;
        }
        if (!confirmar("¿Desea eliminar la prenda con ID " + seleccionada.getId() + "?")) {
            return;
        }
        try {
            repo.eliminar(seleccionada.getId());
            mostrarInfo("Prenda eliminada.");
            listar();
            limpiarFormulario();
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void handleBuscar(ActionEvent event) {
        limpiarErrores();
        try {
            long id;
            try {
                id = Long.parseLong(txtId.getText().trim());
            } catch (NumberFormatException e) {
                marcarError(txtId, "El ID debe ser un número entero.");
                throw new IllegalArgumentException("El ID debe ser un número entero.");
            }
            Prenda prenda = repo.buscarPorId(id);
            seleccionada = prenda;
            cargarEnFormulario(prenda);
        } catch (IllegalArgumentException | RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    //Mejora 2  --  Detalle en alert
    @FXML
    public void handleDetalle(ActionEvent event) {
        if (seleccionada == null) {
            mostrarError("Seleccione una prenda de la tabla.");
            return;
        }
        try {
            Prenda prenda = repo.buscarPorId(seleccionada.getId());
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Detalle de la prenda");
            alert.setHeaderText(prenda.getTipo() + " - ID " + prenda.getId());
            alert.setContentText(prenda.getDetalle());
            alert.showAndWait();
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    public void handleLimpiar(ActionEvent event) {
        limpiarFormulario();
    }

    // ===================== VALIDACIONES (Controller) =====================

    /**
     * Valida todos los campos del formulario. Los campos inválidos se marcan en rojo,
     * reciben un tooltip con el motivo y se listan en el panel rojo de errores.
     *
     * @return true si el formulario es válido
     */
    private boolean validarFormulario() {
        limpiarErrores();
        List<String> errores = new ArrayList<>();

        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            errores.add(marcarError(cmbTipo, "Seleccione el tipo de prenda."));
        }

        String desc = txtDescripcion.getText() == null ? "" : txtDescripcion.getText().trim();
        if (desc.isEmpty()) {
            errores.add(marcarError(txtDescripcion, "La descripción es obligatoria."));
        } else if (desc.length() > 200) {
            errores.add(marcarError(txtDescripcion, "La descripción no puede superar los 200 caracteres."));
        }

        Integer stock = parsearEntero(txtStock.getText());
        if (stock == null) {
            errores.add(marcarError(txtStock, "El stock debe ser un número entero."));
        } else if (stock < 0) {
            errores.add(marcarError(txtStock, "El stock no puede ser negativo."));
        }

        Double precio = parsearDecimal(txtPrecio.getText());
        if (precio == null) {
            errores.add(marcarError(txtPrecio, "El precio debe ser un número (ej: 12990 o 12990.50)."));
        } else if (precio <= 0) {
            errores.add(marcarError(txtPrecio, "El precio debe ser mayor a 0."));
        }

        if ("Polera".equals(tipo) && cmbTalla.getValue() == null) {
            errores.add(marcarError(cmbTalla, "Seleccione la talla de la polera."));
        }
        if ("Pantalon".equals(tipo) && cmbCorte.getValue() == null) {
            errores.add(marcarError(cmbCorte, "Seleccione el corte del pantalón."));
        }
        if ("Chaqueta".equals(tipo)) {
            validarChaqueta(errores);
        }

        mostrarErrores(errores);
        return errores.isEmpty();
    }

    private void validarChaqueta(List<String> errores) {
        String material = txtMaterial.getText() == null ? "" : txtMaterial.getText().trim();
        if (material.isEmpty()) {
            errores.add(marcarError(txtMaterial, "El material es obligatorio."));
        } else if (material.length() < 3 || material.length() > 30) {
            errores.add(marcarError(txtMaterial, "El material debe tener entre 3 y 30 caracteres."));
        } else if (!material.matches("[\\p{L} ]+")) {
            errores.add(marcarError(txtMaterial, "El material solo puede contener letras y espacios."));
        }

        Integer bolsillos = parsearEntero(txtNumBolsillos.getText());
        if (bolsillos == null) {
            errores.add(marcarError(txtNumBolsillos, "El número de bolsillos debe ser un entero."));
        } else if (bolsillos < 0 || bolsillos > Chaqueta.MAX_BOLSILLOS) {
            errores.add(marcarError(txtNumBolsillos,
                    "Los bolsillos deben estar entre 0 y " + Chaqueta.MAX_BOLSILLOS + "."));
        }

        Double peso = parsearDecimal(txtPeso.getText());
        if (peso == null) {
            errores.add(marcarError(txtPeso, "El peso debe ser un número (ej: 1.5)."));
        } else if (peso <= 0 || peso > Chaqueta.PESO_MAX_KG) {
            errores.add(marcarError(txtPeso,
                    "El peso debe ser mayor a 0 y máximo " + Chaqueta.PESO_MAX_KG + " kg."));
        }
    }

    private Integer parsearEntero(String texto) {
        try {
            return Integer.parseInt(texto == null ? "" : texto.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Double parsearDecimal(String texto) {
        try {
            double valor = Double.parseDouble((texto == null ? "" : texto.trim()).replace(',', '.'));
            return Double.isFinite(valor) ? valor : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // ===================== FEEDBACK VISUAL =====================

    /**
     * Pinta el control en rojo, le pone un tooltip con el motivo y devuelve el mismo mensaje.
     */
    private String marcarError(Control control, String mensaje) {
        if (!control.getStyleClass().contains(CLASE_ERROR)) {
            control.getStyleClass().add(CLASE_ERROR);
        }
        control.setTooltip(new Tooltip(mensaje));
        if (!controlesConError.contains(control)) {
            controlesConError.add(control);
        }
        return mensaje;
    }

    private void quitarError(Control control) {
        control.getStyleClass().remove(CLASE_ERROR);
        control.setTooltip(null);
        controlesConError.remove(control);
        if (controlesConError.isEmpty()) {
            ocultarPanelErrores();
        }
    }

    private void limpiarErrores() {
        for (Control c : new ArrayList<>(controlesConError)) {
            c.getStyleClass().remove(CLASE_ERROR);
            c.setTooltip(null);
        }
        controlesConError.clear();
        ocultarPanelErrores();
    }

    private void mostrarErrores(List<String> errores) {
        if (errores.isEmpty()) {
            ocultarPanelErrores();
            return;
        }
        lblErrores.setText("Corrija los siguientes campos:\n• " + String.join("\n• ", errores));
        lblErrores.setVisible(true);
        lblErrores.setManaged(true);
    }

    private void ocultarPanelErrores() {
        lblErrores.setText("");
        lblErrores.setVisible(false);
        lblErrores.setManaged(false);
    }

    /**
     * Cuando el usuario corrige un campo, se le quita el rojo automáticamente.
     */
    private void configurarLimpiezaDeErrores() {
        for (TextField tf : List.of(txtId, txtDescripcion, txtStock, txtPrecio,
                txtMaterial, txtNumBolsillos, txtPeso)) {
            tf.textProperty().addListener((obs, a, n) -> quitarError(tf));
        }
        for (ComboBox<String> cb : List.of(cmbTipo, cmbTalla, cmbCorte)) {
            cb.valueProperty().addListener((obs, a, n) -> quitarError(cb));
        }
    }


    private Prenda construirDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de prenda.");
        }

        Prenda prenda;
        if (tipo.equals("Polera")) {
            Polera pol = new Polera();
            pol.setMangaLarga(chkMangaLarga.isSelected());
            pol.setTalla(cmbTalla.getValue());
            prenda = pol;
        } else if (tipo.equals("Pantalon")) {
            Pantalon pan = new Pantalon();
            pan.setTieneBolsillos(chkBolsillos.isSelected());
            pan.setCorte(cmbCorte.getValue());
            prenda = pan;
        } else {
            Chaqueta cha = new Chaqueta();
            cha.setMaterial(txtMaterial.getText());
            cha.setTieneCapucha(chkCapucha.isSelected());
            cha.setNumeroBolsillos(parsearEntero(txtNumBolsillos.getText()));
            cha.setPesoKg(parsearDecimal(txtPeso.getText()));
            prenda = cha;
        }

        // Los setters del modelo vuelven a validar (segunda capa de validación)
        prenda.setDescripcion(txtDescripcion.getText());
        prenda.setStock(parsearEntero(txtStock.getText()));
        prenda.setPrecio(parsearDecimal(txtPrecio.getText()));
        prenda.setEsTemporada(chkTemporada.isSelected());
        return prenda;
    }

    private void cargarEnFormulario(Prenda p) {
        limpiarErrores();
        txtId.setText(String.valueOf(p.getId()));
        txtDescripcion.setText(p.getDescripcion());
        txtStock.setText(String.valueOf(p.getStock()));
        txtPrecio.setText(String.valueOf(p.getPrecio()));
        chkTemporada.setSelected(p.isEsTemporada());

        if (p instanceof Polera pol) {
            cmbTipo.setValue("Polera");
            chkMangaLarga.setSelected(pol.isMangaLarga());
            cmbTalla.setValue(pol.getTalla());
        } else if (p instanceof Pantalon pan) {
            cmbTipo.setValue("Pantalon");
            chkBolsillos.setSelected(pan.isTieneBolsillos());
            cmbCorte.setValue(pan.getCorte());
        } else if (p instanceof Chaqueta cha) {
            cmbTipo.setValue("Chaqueta");
            txtMaterial.setText(cha.getMaterial());
            chkCapucha.setSelected(cha.isTieneCapucha());
            txtNumBolsillos.setText(String.valueOf(cha.getNumeroBolsillos()));
            txtPeso.setText(String.valueOf(cha.getPesoKg()));
        }

        cmbTipo.setDisable(true);
        btnActualizar.setDisable(false);
        btnEliminar.setDisable(false);
        btnDetalle.setDisable(false);
    }

    private void limpiarFormulario() {
        seleccionada = null;
        tblPrendas.getSelectionModel().clearSelection();

        txtId.clear();
        txtDescripcion.clear();
        txtStock.clear();
        txtPrecio.clear();
        chkTemporada.setSelected(false);
        chkMangaLarga.setSelected(false);
        chkBolsillos.setSelected(false);
        txtMaterial.clear();
        chkCapucha.setSelected(false);
        txtNumBolsillos.clear();
        txtPeso.clear();
        cmbTalla.setValue(null);
        cmbCorte.setValue(null);
        cmbTipo.setValue(null);

        cmbTipo.setDisable(false);
        btnActualizar.setDisable(true);
        btnEliminar.setDisable(true);
        btnDetalle.setDisable(true);
        limpiarErrores();
    }

    private void mostrarCamposSegunTipo(String tipo) {
        mostrar(boxPolera, "Polera".equals(tipo));
        mostrar(boxPantalon, "Pantalon".equals(tipo));
        mostrar(boxChaqueta, "Chaqueta".equals(tipo));
    }

    private void mostrar(Node nodo, boolean visible) {
        nodo.setVisible(visible);
        nodo.setManaged(visible);
    }

    // ===================== ALERTS =====================

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR, mensaje);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private void mostrarInfo(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, mensaje);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    private boolean confirmar(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mensaje);
        alert.setHeaderText(null);
        return alert.showAndWait().filter(b -> b == ButtonType.OK).isPresent();
    }
}
